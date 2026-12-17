package com.example.insertcodeesalasdg.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface CamaraDao {

    @Query("SELECT * FROM camaras ORDER BY id ASC")
    suspend fun todas(): List<CamaraEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(camaras: List<CamaraEntity>)

    @Query("DELETE FROM camaras")
    suspend fun limpiar()
}