package com.equipocuatro.dogapp.data

import androidx.room.Database
import androidx.room.RoomDatabase
import com.equipocuatro.dogapp.model.Cita

@Database(entities = [Cita::class], version = 1, exportSchema = false)
abstract class CitaDB : RoomDatabase() {
    abstract fun citaDao(): CitaDao
}
