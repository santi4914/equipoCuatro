package com.equipocuatro.dogapp.repository

import com.equipocuatro.dogapp.model.Cita
import com.equipocuatro.dogapp.utils.Constants.CAMPO_ULTIMO_TURNO
import com.equipocuatro.dogapp.utils.Constants.COLECCION_CITAS
import com.equipocuatro.dogapp.utils.Constants.COLECCION_CONTADORES
import com.equipocuatro.dogapp.utils.Constants.DOCUMENTO_CONTADOR_CITAS
import com.equipocuatro.dogapp.webservice.ApiService
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

class CitaRepository @Inject constructor(
    private val apiService: ApiService,
    private val firestore: FirebaseFirestore
) {

    suspend fun saveCita(cita: Cita) {
        withContext(Dispatchers.IO) {
            val turnoMasAlto = turnoMasAltoGuardado()
            val contador = firestore.collection(COLECCION_CONTADORES).document(DOCUMENTO_CONTADOR_CITAS)
            val nuevaCita = firestore.collection(COLECCION_CITAS).document()
            // El turno sale de un contador en Firestore para que no se repita entre celulares
            firestore.runTransaction { transaccion ->
                val ultimoTurno = transaccion.get(contador).getLong(CAMPO_ULTIMO_TURNO) ?: 0L
                val turno = maxOf(ultimoTurno, turnoMasAlto) + 1
                transaccion.set(contador, mapOf(CAMPO_ULTIMO_TURNO to turno))
                transaccion.set(nuevaCita, cita.copy(id = turno.toInt()).toDocument())
            }.await()
        }
    }

    // Las citas guardadas antes del contador ya tienen turno: se sigue desde el mayor
    private suspend fun turnoMasAltoGuardado(): Long {
        val resultado = firestore.collection(COLECCION_CITAS)
            .orderBy("id", Query.Direction.DESCENDING)
            .limit(1)
            .get()
            .await()
        return resultado.documents.firstOrNull()?.getLong("id") ?: 0L
    }

    suspend fun getListCitas(): MutableList<Cita> {
        return withContext(Dispatchers.IO) {
            val result = firestore.collection(COLECCION_CITAS).get().await()
            val listCitas = mutableListOf<Cita>()
            for (document in result.documents) {
                val cita = Cita(
                    id = document.get("id").toString().toInt(),
                    nombreMascota = document.get("nombreMascota").toString(),
                    raza = document.get("raza").toString(),
                    nombrePropietario = document.get("nombrePropietario").toString(),
                    telefono = document.get("telefono").toString(),
                    sintoma = document.get("sintoma").toString(),
                    urlImagen = document.get("urlImagen").toString()
                ).apply { firestoreId = document.id }
                listCitas.add(cita)
            }
            listCitas.sortedBy { it.id }.toMutableList()
        }
    }

    suspend fun deleteCita(cita: Cita) {
        withContext(Dispatchers.IO) {
            require(cita.firestoreId.isNotBlank()) { "La cita no tiene documento en Firestore" }
            firestore.collection(COLECCION_CITAS).document(cita.firestoreId).delete().await()
        }
    }

    suspend fun updateCita(cita: Cita) {
        withContext(Dispatchers.IO) {
            require(cita.firestoreId.isNotBlank()) { "La cita no tiene documento en Firestore" }
            firestore.collection(COLECCION_CITAS).document(cita.firestoreId)
                .update(cita.toDocument()).await()
        }
    }

    suspend fun getRazas(): MutableList<String> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getRazas()
                response.message.keys.toMutableList()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                e.printStackTrace()
                mutableListOf()
            }
        }
    }

    suspend fun getImagenRaza(raza: String): String {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getImagenRaza(raza)
                response.message
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                e.printStackTrace()
                ""
            }
        }
    }

    private fun Cita.toDocument(): Map<String, Any> = mapOf(
        "id" to id,
        "nombreMascota" to nombreMascota,
        "raza" to raza,
        "nombrePropietario" to nombrePropietario,
        "telefono" to telefono,
        "sintoma" to sintoma,
        "urlImagen" to urlImagen
    )
}
