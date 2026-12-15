package com.equipocuatro.dogapp.model

import java.io.Serializable

// El id es el turno que se muestra; firestoreId es la clave del documento en Firestore
data class Cita(
    val id: Int = 0,
    val nombreMascota: String,
    val raza: String,
    val nombrePropietario: String,
    val telefono: String,
    val sintoma: String,
    val urlImagen: String
) : Serializable {
    var firestoreId: String = ""
}
