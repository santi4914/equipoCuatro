package com.equipocuatro.dogapp.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.equipocuatro.dogapp.model.Cita

@Dao
interface CitaDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCita(cita: Cita): Long

    @Query("SELECT * FROM Cita ORDER BY id")
    suspend fun getListCitas(): MutableList<Cita>

    @Delete
    suspend fun deleteCita(cita: Cita)

    @Update
    suspend fun updateCita(cita: Cita)
}
