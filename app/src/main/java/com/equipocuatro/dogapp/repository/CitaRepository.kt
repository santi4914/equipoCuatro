package com.equipocuatro.dogapp.repository

import com.equipocuatro.dogapp.model.Cita
import com.equipocuatro.dogapp.utils.Constants.COLECCION_CITAS
import com.equipocuatro.dogapp.webservice.ApiService
import com.google.firebase.firestore.FirebaseFirestore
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
            // El turno es el mayor guardado + 1 y el documento se llama igual que el turno
            val listCitas = getListCitas()
            val turno = if (listCitas.isEmpty()) 1 else listCitas.last().id + 1
            guardarCita(cita.copy(id = turno))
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
                )
                listCitas.add(cita)
            }
            listCitas.sortedBy { it.id }.toMutableList()
        }
    }

    suspend fun deleteCita(cita: Cita) {
        withContext(Dispatchers.IO) {
            firestore.collection(COLECCION_CITAS).document(cita.id.toString()).delete().await()
        }
    }

    suspend fun updateCita(cita: Cita) {
        withContext(Dispatchers.IO) {
            guardarCita(cita)
        }
    }

    private suspend fun guardarCita(cita: Cita) {
        firestore.collection(COLECCION_CITAS).document(cita.id.toString()).set(
            hashMapOf(
                "id" to cita.id,
                "nombreMascota" to cita.nombreMascota,
                "raza" to cita.raza,
                "nombrePropietario" to cita.nombrePropietario,
                "telefono" to cita.telefono,
                "sintoma" to cita.sintoma,
                "urlImagen" to cita.urlImagen
            )
        ).await()
    }

    suspend fun getRazas(): MutableList<String> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getRazas()
                response.message.keys.toMutableList()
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
            } catch (e: Exception) {
                e.printStackTrace()
                ""
            }
        }
    }
}
