package com.equipocuatro.dogapp.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.equipocuatro.dogapp.model.Cita
import com.equipocuatro.dogapp.repository.CitaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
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
}
