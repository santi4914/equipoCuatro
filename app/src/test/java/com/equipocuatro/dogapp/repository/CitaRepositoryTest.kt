package com.equipocuatro.dogapp.repository

import com.equipocuatro.dogapp.data.CitaDao
import com.equipocuatro.dogapp.model.Cita
import com.equipocuatro.dogapp.webservice.ApiService
import com.google.android.gms.tasks.Tasks
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations

class CitaRepositoryTest {
    @Mock lateinit var dao: CitaDao
    @Mock lateinit var api: ApiService
    @Mock lateinit var firestore: FirebaseFirestore
    @Mock lateinit var collection: CollectionReference
    @Mock lateinit var document: DocumentReference
    @Mock lateinit var snapshot: DocumentSnapshot
    @Mock lateinit var query: QuerySnapshot
    private lateinit var mocks: AutoCloseable
    private lateinit var repository: CitaRepository

    private val cita = Cita(
        id = 17, nombreMascota = "Cory", raza = "akita", nombrePropietario = "Walter",
        telefono = "3001234567", sintoma = "No come", urlImagen = "https://images.dog.ceo/akita.jpg"
    )
    private val fields: Map<String, Any> = mapOf(
        "id" to 17, "nombreMascota" to "Cory", "raza" to "akita",
        "nombrePropietario" to "Walter", "telefono" to "3001234567",
        "sintoma" to "No come", "urlImagen" to "https://images.dog.ceo/akita.jpg"
    )

    @Before
    fun setUp() {
        mocks = MockitoAnnotations.openMocks(this)
        `when`(firestore.collection("citas")).thenReturn(collection)
        repository = CitaRepository(dao, api, firestore)
    }

    @After
    fun tearDown() { mocks.close() }

    @Test
    fun `saveCita guarda en Firestore todos los campos y el turno generado por Room`() = runBlocking {
        // given
        `when`(dao.saveCita(cita.copy(id = 0))).thenReturn(17L)
        `when`(collection.add(fields)).thenReturn(Tasks.forResult(document))

        // when
        repository.saveCita(cita.copy(id = 0))

        // then
        verify(collection).add(fields)
        Unit
    }

    @Test
    fun `getListCitas conserva la clave real del documento para detalle y eliminacion`() = runBlocking {
        // given
        `when`(collection.get()).thenReturn(Tasks.forResult(query))
        `when`(query.documents).thenReturn(listOf(snapshot))
        `when`(snapshot.id).thenReturn("clave-aleatoria")
        fields.forEach { (key, value) -> `when`(snapshot.get(key)).thenReturn(value) }

        // when
        val result = repository.getListCitas().single()

        // then
        assertEquals(cita, result)
        assertEquals("clave-aleatoria", result.firestoreId)
    }

    @Test
    fun `deleteCita usa la clave de Firestore aunque el turno sea distinto`() = runBlocking {
        // given
        cita.firestoreId = "clave-aleatoria"
        `when`(collection.document("clave-aleatoria")).thenReturn(document)
        `when`(document.delete()).thenReturn(Tasks.forResult<Void>(null))

        // when
        repository.deleteCita(cita)

        // then
        verify(document).delete()
        Unit
    }

    @Test
    fun `saveCita propaga un rechazo de Firestore en lugar de informar exito`() = runBlocking {
        // given
        `when`(dao.saveCita(cita.copy(id = 0))).thenReturn(17L)
        val error = IllegalStateException("permission denied")
        `when`(collection.add(fields)).thenReturn(Tasks.forException(error))

        // when
        val result = runCatching { repository.saveCita(cita.copy(id = 0)) }

        // then
        assertEquals(IllegalStateException::class.java, result.exceptionOrNull()?.javaClass)
        assertEquals("permission denied", result.exceptionOrNull()?.message)
    }
}
