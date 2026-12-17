package com.example.insertcodeesalasdg

import android.app.Application
import androidx.room.Room
import com.example.insertcodeesalasdg.local.AppDatabase

class InsercodeApp : Application() {

    override fun onCreate() {
        super.onCreate()
        baseDatos = Room.databaseBuilder(this, AppDatabase::class.java, "insercode.db").build()
    }

    companion object {
        lateinit var baseDatos: AppDatabase
            private set
    }
}