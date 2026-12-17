package com.example.insertcodeesalasdg.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "eventos")
data class EventoEntity(
    @PrimaryKey val id: Long,
    val camaraNumero: Int,
    val ubicacion: String,
    val prioridad: String,
    val estado: String,
    val descripcion: String
)