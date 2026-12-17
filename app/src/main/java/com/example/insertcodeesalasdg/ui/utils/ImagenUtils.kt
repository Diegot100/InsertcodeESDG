package com.example.insertcodeesalasdg.ui.utils

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

fun crearUriImagen(context: Context): Uri {
    val carpeta = File(context.cacheDir, "images").apply { mkdirs() }
    val archivo = File(carpeta, "foto_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        archivo
    )
}

fun copiarImagenAInterno(context: Context, origen: Uri, usuarioId: String): File? {
    return try {
        val carpeta = File(context.filesDir, "perfil").apply { mkdirs() }
        val destino = File(carpeta, "foto_${usuarioId}_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(origen)?.use { entrada ->
            destino.outputStream().use { salida -> entrada.copyTo(salida) }
        } ?: return null
        carpeta.listFiles()
            ?.filter { it.name.startsWith("foto_${usuarioId}_") && it != destino }
            ?.forEach { it.delete() }
        destino
    } catch (e: Exception) {
        null
    }
}