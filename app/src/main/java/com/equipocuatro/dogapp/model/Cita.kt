package com.equipocuatro.dogapp.model

import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity
data class Cita(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombreMascota: String,
    val raza: String,
    val nombrePropietario: String,
    val telefono: String,
    val sintoma: String,
    val urlImagen: String
) : Serializable {
    // Firestore genera esta clave; el id numérico de Room solo es el turno visible.
    @Ignore
    var firestoreId: String = ""
}
