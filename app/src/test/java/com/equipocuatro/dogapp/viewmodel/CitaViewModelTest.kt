package com.equipocuatro.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.equipocuatro.dogapp.model.Cita
import com.equipocuatro.dogapp.repository.CitaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations

@OptIn(ExperimentalCoroutinesApi::class)
class CitaViewModelTest {

    @get:Rule
    val rule = InstantTaskExecutorRule()

    private lateinit var citaViewModel: CitaViewModel

    @Mock
    lateinit var citaRepository: CitaRepository

    private lateinit var mocks: AutoCloseable

    @Before
    fun setUp() {
        mocks = MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(UnconfinedTestDispatcher())
        citaViewModel = CitaViewModel(citaRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
        mocks.close()
    }

    @Test
    fun `getListCitas publica la lista que entrega el repositorio`() = runBlocking {
        // given
        val listCitas = mutableListOf(
            Cita(
                id = 1,
                nombreMascota = "Firulais",
                raza = "pug",
                nombrePropietario = "Walter Medina",
                telefono = "3001234567",
                sintoma = "No come",
                urlImagen = "https://images.dog.ceo/breeds/pug/n02110958_1975.jpg"
            )
        )
        `when`(citaRepository.getListCitas()).thenReturn(listCitas)

        // when
        citaViewModel.getListCitas()

        // then
        verify(citaRepository).getListCitas()
        assertEquals(listCitas, citaViewModel.listCitas.value)
        assertEquals(false, citaViewModel.progressState.value)
    }

    @Test
    fun `getListCitas sin citas publica una lista vacia`() = runBlocking {
        // given
        `when`(citaRepository.getListCitas()).thenReturn(mutableListOf())

        // when
        citaViewModel.getListCitas()

        // then
        assertTrue(citaViewModel.listCitas.value!!.isEmpty())
        assertEquals(false, citaViewModel.progressState.value)
    }

    private fun nuevaCita() = Cita(
        nombreMascota = "Cory", raza = " Akita ", nombrePropietario = "Walter",
        telefono = "3001234567", sintoma = "No come", urlImagen = ""
    )

    @Test
    fun `saveCita obtiene imagen de la raza y publica exito despues de guardar`() = runBlocking {
        // given
        val cita = nuevaCita()
        val guardada = cita.copy(urlImagen = "https://images.dog.ceo/akita.jpg")
        `when`(citaRepository.getImagenRaza("akita")).thenReturn(guardada.urlImagen)
        `when`(citaRepository.saveCita(guardada)).thenAnswer {
            assertEquals(true, citaViewModel.progressState.value)
            assertEquals(null, citaViewModel.saveResult.value)
            Unit
        }

        // when
        citaViewModel.saveCita(cita)

        // then
        verify(citaRepository).saveCita(guardada)
        assertEquals(CitaViewModel.SaveResult.SAVED, citaViewModel.saveResult.value)
        assertEquals(false, citaViewModel.progressState.value)
        citaViewModel.consumeSaveResult()
        assertEquals(null, citaViewModel.saveResult.value)
    }

    @Test
    fun `saveCita sin imagen no guarda y permite reintentar`() = runBlocking {
        // given
        val cita = nuevaCita()
        `when`(citaRepository.getImagenRaza("akita")).thenReturn("")

        // when
        citaViewModel.saveCita(cita)

        // then
        verify(citaRepository, never()).saveCita(cita)
        assertEquals(CitaViewModel.SaveResult.IMAGE_ERROR, citaViewModel.saveResult.value)
        assertEquals(false, citaViewModel.progressState.value)
    }

    @Test
    fun `saveCita con error de Firestore publica error y detiene el loading`() = runBlocking {
        // given
        val cita = nuevaCita()
        val url = "https://images.dog.ceo/akita.jpg"
        `when`(citaRepository.getImagenRaza("akita")).thenReturn(url)
        `when`(citaRepository.saveCita(cita.copy(urlImagen = url)))
            .thenThrow(IllegalStateException("permission denied"))

        // when
        citaViewModel.saveCita(cita)

        // then
        assertEquals(CitaViewModel.SaveResult.SAVE_ERROR, citaViewModel.saveResult.value)
        assertEquals(false, citaViewModel.progressState.value)
    }

    @Test
    fun `saveCita ignora dos pulsaciones mientras esta guardando`() = runTest {
        // given
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        val cita = nuevaCita()
        val guardada = cita.copy(urlImagen = "https://images.dog.ceo/akita.jpg")
        `when`(citaRepository.getImagenRaza("akita")).thenReturn(guardada.urlImagen)

        // when
        citaViewModel.saveCita(cita)
        citaViewModel.saveCita(cita)
        assertEquals(true, citaViewModel.progressState.value)
        runCurrent()

        // then
        verify(citaRepository).saveCita(guardada)
        assertEquals(CitaViewModel.SaveResult.SAVED, citaViewModel.saveResult.value)
        assertEquals(false, citaViewModel.progressState.value)
    }

    @Test
    fun `deleteCita publica exito solo despues de eliminar`() = runBlocking {
        // given
        val cita = nuevaCita().apply { firestoreId = "documento-aleatorio" }
        `when`(citaRepository.deleteCita(cita)).thenAnswer {
            assertEquals(true, citaViewModel.progressState.value)
            assertEquals(null, citaViewModel.deleteResult.value)
            Unit
        }

        // when
        citaViewModel.deleteCita(cita)

        // then
        verify(citaRepository).deleteCita(cita)
        assertEquals(true, citaViewModel.deleteResult.value)
        assertEquals(false, citaViewModel.progressState.value)
        citaViewModel.consumeDeleteResult()
        assertEquals(null, citaViewModel.deleteResult.value)
    }

    @Test
    fun `deleteCita con error conserva la pantalla y permite reintentar`() = runBlocking {
        // given
        val cita = nuevaCita()
        `when`(citaRepository.deleteCita(cita)).thenThrow(IllegalStateException("offline"))

        // when
        citaViewModel.deleteCita(cita)

        // then
        assertEquals(false, citaViewModel.deleteResult.value)
        assertEquals(false, citaViewModel.progressState.value)
    }

    @Test
    fun `getRazas publica las sugerencias de la API`() = runBlocking {
        // given
        val razas = mutableListOf("akita", "pug")
        `when`(citaRepository.getRazas()).thenReturn(razas)

        // when
        citaViewModel.getRazas()

        // then
        assertEquals(razas, citaViewModel.listRazas.value)
        assertEquals(false, citaViewModel.progressState.value)
    }

    @Test
    fun `getListCitas con error no lo presenta como lista vacia`() = runBlocking {
        // given
        `when`(citaRepository.getListCitas()).thenThrow(IllegalStateException("offline"))

        // when
        citaViewModel.getListCitas()

        // then
        assertEquals(true, citaViewModel.listError.value)
        assertEquals(null, citaViewModel.listCitas.value)
        assertEquals(false, citaViewModel.progressState.value)
    }

    @Test
    fun `updateCita actualiza la cita y notifica exito`() = runBlocking {
        // Given: una cita existente en Firestore
        val cita = nuevaCita().apply {
            firestoreId = "documento-hu5"
        }

        `when`(citaRepository.updateCita(cita)).thenAnswer {
            assertEquals(true, citaViewModel.progressState.value)
            Unit
        }

        var resultado: Boolean? = null

        // When: se solicita actualizar la cita
        citaViewModel.updateCita(cita) { exito ->
            resultado = exito
        }

        // Then: se invoca el repositorio y se informa exito
        verify(citaRepository).updateCita(cita)
        assertEquals(true, resultado)
        assertEquals(false, citaViewModel.progressState.value)
    }

    @Test
    fun `updateCita notifica error si falla Firestore`() = runBlocking {
        // Given: el repositorio devuelve un error
        val cita = nuevaCita().apply {
            firestoreId = "documento-hu5"
        }

        `when`(citaRepository.updateCita(cita))
            .thenThrow(IllegalStateException("permission denied"))

        var resultado: Boolean? = null

        // When: se intenta actualizar la cita
        citaViewModel.updateCita(cita) { exito ->
            resultado = exito
        }

        // Then: se informa el fallo y finaliza el loading
        verify(citaRepository).updateCita(cita)
        assertEquals(false, resultado)
        assertEquals(false, citaViewModel.progressState.value)
    }

    @Test
    fun `updateCita ignora solicitudes duplicadas mientras actualiza`() = runTest {
        // Given: una cita existente en Firestore
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))

        val cita = nuevaCita().apply {
            firestoreId = "documento-hu5"
        }

        var cantidadRespuestas = 0

        // When: el usuario solicita actualizar dos veces
        citaViewModel.updateCita(cita) {
            cantidadRespuestas++
        }

        citaViewModel.updateCita(cita) {
            cantidadRespuestas++
        }

        assertEquals(true, citaViewModel.progressState.value)

        runCurrent()

        // Then: el repositorio solo recibe una actualización
        verify(citaRepository).updateCita(cita)
        assertEquals(1, cantidadRespuestas)
        assertEquals(false, citaViewModel.progressState.value)
    }

}
