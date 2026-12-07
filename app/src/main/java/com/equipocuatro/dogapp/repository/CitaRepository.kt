package com.equipocuatro.dogapp.repository

import android.content.Context
import com.equipocuatro.dogapp.R
import com.equipocuatro.dogapp.data.CitaDao
import com.equipocuatro.dogapp.model.Cita
import com.equipocuatro.dogapp.utils.Constants.COLECCION_CITAS
import com.equipocuatro.dogapp.webservice.ApiService
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

class CitaRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val citaDao: CitaDao,
    private val apiService: ApiService,
    private val firestore: FirebaseFirestore
) {

    suspend fun saveCita(cita: Cita, messageResponse: (String) -> Unit) {
        try {
            withContext(Dispatchers.IO) {
                citaDao.saveCita(cita)
            }
            messageResponse(context.getString(R.string.citaGuardada))
        } catch (e: Exception) {
            messageResponse(context.getString(R.string.errorGuardarCita, e.message))
        }
    }

    suspend fun getListCitas(): MutableList<Cita> {
        return withContext(Dispatchers.IO) {
            try {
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
                listCitas
            } catch (e: Exception) {
                e.printStackTrace()
                mutableListOf()
            }
        }
    }

    suspend fun deleteCita(cita: Cita) {
        withContext(Dispatchers.IO) {
            citaDao.deleteCita(cita)
        }
    }

    suspend fun updateCita(cita: Cita) {
        withContext(Dispatchers.IO) {
            citaDao.updateCita(cita)
        }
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
