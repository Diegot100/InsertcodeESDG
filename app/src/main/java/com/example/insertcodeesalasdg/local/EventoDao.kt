package com.example.insertcodeesalasdg.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface EventoDao {

    @Query("SELECT * FROM eventos ORDER BY id DESC")
    suspend fun todos(): List<EventoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(eventos: List<EventoEntity>)

    @Query("DELETE FROM eventos")
    suspend fun limpiar()
}