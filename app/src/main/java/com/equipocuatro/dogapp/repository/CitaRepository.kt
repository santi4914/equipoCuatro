package com.equipocuatro.dogapp.repository

import com.equipocuatro.dogapp.data.CitaDao
import com.equipocuatro.dogapp.model.Cita
import com.equipocuatro.dogapp.utils.Constants.COLECCION_CITAS
import com.equipocuatro.dogapp.webservice.ApiService
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

class CitaRepository @Inject constructor(
    private val citaDao: CitaDao,
    private val apiService: ApiService,
    private val firestore: FirebaseFirestore
) {

    suspend fun saveCita(cita: Cita) {
        withContext(Dispatchers.IO) {
            // Room asigna el turno; Firestore es la fuente de las citas del Home.
            val turno = citaDao.saveCita(cita.copy(id = 0)).toInt()
            firestore.collection(COLECCION_CITAS).add(cita.copy(id = turno).toDocument()).await()
        }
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
