package com.equipocuatro.dogapp.repository

import com.equipocuatro.dogapp.model.Cita
import com.equipocuatro.dogapp.webservice.ApiService
import com.google.android.gms.tasks.Tasks
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.Transaction
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.Mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations

class CitaRepositoryTest {
    @Mock lateinit var api: ApiService
    @Mock lateinit var firestore: FirebaseFirestore
    @Mock lateinit var collection: CollectionReference
    @Mock lateinit var document: DocumentReference
    @Mock lateinit var snapshot: DocumentSnapshot
    @Mock lateinit var query: QuerySnapshot
    @Mock lateinit var contadores: CollectionReference
    @Mock lateinit var contador: DocumentReference
    @Mock lateinit var contadorSnapshot: DocumentSnapshot
    @Mock lateinit var nuevaCita: DocumentReference
    @Mock lateinit var turnoMasAlto: Query
    @Mock lateinit var turnoMasAltoSnapshot: QuerySnapshot
    @Mock lateinit var transaccion: Transaction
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
        repository = CitaRepository(api, firestore)
    }

    @After
    fun tearDown() { mocks.close() }

    // Prepara el contador de turnos y el turno mas alto que ya hay en la coleccion de citas
    private fun prepararTurnos(ultimoTurno: Long?, turnoGuardado: Long?, rechazo: Exception? = null) {
        `when`(firestore.collection("contadores")).thenReturn(contadores)
        `when`(contadores.document("citas")).thenReturn(contador)
        `when`(collection.document()).thenReturn(nuevaCita)
        `when`(collection.orderBy("id", Query.Direction.DESCENDING)).thenReturn(turnoMasAlto)
        `when`(turnoMasAlto.limit(1)).thenReturn(turnoMasAlto)
        `when`(turnoMasAlto.get()).thenReturn(Tasks.forResult(turnoMasAltoSnapshot))
        val guardadas = if (turnoGuardado == null) emptyList() else listOf(snapshot)
        `when`(turnoMasAltoSnapshot.documents).thenReturn(guardadas)
        `when`(snapshot.getLong("id")).thenReturn(turnoGuardado)
        `when`(transaccion.get(contador)).thenReturn(contadorSnapshot)
        `when`(contadorSnapshot.getLong("ultimoTurno")).thenReturn(ultimoTurno)
        `when`(firestore.runTransaction(any<Transaction.Function<Transaction>>())).thenAnswer { invocacion ->
            if (rechazo != null) {
                Tasks.forException<Transaction>(rechazo)
            } else {
                val funcion = invocacion.getArgument<Transaction.Function<Transaction>>(0)
                Tasks.forResult(funcion.apply(transaccion))
            }
        }
    }

    @Test
    fun `saveCita guarda en Firestore todos los campos con el siguiente turno del contador`() = runBlocking {
        // given
        prepararTurnos(ultimoTurno = 16L, turnoGuardado = 16L)

        // when
        repository.saveCita(cita.copy(id = 0))

        // then
        verify(transaccion).set(contador, mapOf("ultimoTurno" to 17L))
        verify(transaccion).set(nuevaCita, fields)
        Unit
    }

    @Test
    fun `saveCita sin contador sigue desde el turno mas alto ya guardado`() = runBlocking {
        // given
        prepararTurnos(ultimoTurno = null, turnoGuardado = 16L)

        // when
        repository.saveCita(cita.copy(id = 0))

        // then
        verify(transaccion).set(contador, mapOf("ultimoTurno" to 17L))
        verify(transaccion).set(nuevaCita, fields)
        Unit
    }

    @Test
    fun `saveCita en una coleccion vacia asigna el turno 1`() = runBlocking {
        // given
        prepararTurnos(ultimoTurno = null, turnoGuardado = null)

        // when
        repository.saveCita(cita.copy(id = 0))

        // then
        verify(transaccion).set(contador, mapOf("ultimoTurno" to 1L))
        verify(transaccion).set(nuevaCita, fields + ("id" to 1))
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
        val error = IllegalStateException("permission denied")
        prepararTurnos(ultimoTurno = 16L, turnoGuardado = 16L, rechazo = error)

        // when
        val result = runCatching { repository.saveCita(cita.copy(id = 0)) }

        // then
        assertEquals(IllegalStateException::class.java, result.exceptionOrNull()?.javaClass)
        assertEquals("permission denied", result.exceptionOrNull()?.message)
        verify(transaccion, never()).set(nuevaCita, fields)
        Unit
    }
}
