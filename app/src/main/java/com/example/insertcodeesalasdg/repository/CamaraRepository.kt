package com.example.insertcodeesalasdg.repository

import com.example.insertcodeesalasdg.model.Camara
import com.example.insertcodeesalasdg.model.EstadoCamara
import com.example.insertcodeesalasdg.network.ActualizarCamaraRequest
import com.example.insertcodeesalasdg.network.CamaraDto
import com.example.insertcodeesalasdg.network.CamaraRequest
import com.example.insertcodeesalasdg.network.CamarasMsApi
import com.example.insertcodeesalasdg.network.MsClient
import java.io.IOException

class CamaraRepository(
    private val api: CamarasMsApi = MsClient.camarasApi
) {

    var simularError: Boolean = false

    private fun revisarConexion() {
        if (simularError) throw IOException("Sin conexión")
    }

    suspend fun obtenerCamaras(): List<Camara> {
        revisarConexion()
        return api.listar().map { it.aCamara() }
    }

    suspend fun actualizarGrabacion(id: Int, grabando: Boolean): Camara {
        revisarConexion()
        return api.grabacion(id, ActualizarCamaraRequest(grabando)).aCamara()
    }

    suspend fun crear(nombre: String, zona: String, estado: EstadoCamara): Camara {
        revisarConexion()
        return api.crear(CamaraRequest(nombre.trim(), zona.trim(), estado.name, false)).aCamara()
    }

    suspend fun editar(id: Int, nombre: String, zona: String, estado: EstadoCamara, grabando: Boolean): Camara {
        revisarConexion()
        val grabaValido = grabando && estado == EstadoCamara.EN_LINEA
        return api.editar(id, CamaraRequest(nombre.trim(), zona.trim(), estado.name, grabaValido)).aCamara()
    }

    suspend fun eliminar(id: Int) {
        revisarConexion()
        api.eliminar(id)
    }

    private fun CamaraDto.aCamara(): Camara {
        val estadoCamara = EstadoCamara.values().find { it.name == estado } ?: EstadoCamara.SIN_CONEXION
        return Camara(id, nombre, zona, estadoCamara, grabando)
    }
}