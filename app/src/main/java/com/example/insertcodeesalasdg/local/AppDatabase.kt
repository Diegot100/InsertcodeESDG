package com.example.insertcodeesalasdg.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [EventoEntity::class, CamaraEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun eventoDao(): EventoDao
    abstract fun camaraDao(): CamaraDao
}