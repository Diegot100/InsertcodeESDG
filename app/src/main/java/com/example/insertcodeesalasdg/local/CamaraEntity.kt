package com.example.insertcodeesalasdg.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "camaras")
data class CamaraEntity(
    @PrimaryKey val id: Int,
    val nombre: String,
    val zona: String,
    val estado: String,
    val grabando: Boolean
)