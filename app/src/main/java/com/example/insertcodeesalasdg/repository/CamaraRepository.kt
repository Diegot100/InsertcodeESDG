package com.example.insertcodeesalasdg.repository

import com.example.insertcodeesalasdg.InsercodeApp
import com.example.insertcodeesalasdg.local.CamaraDao
import com.example.insertcodeesalasdg.local.CamaraEntity
import com.example.insertcodeesalasdg.model.Camara
import com.example.insertcodeesalasdg.model.EstadoCamara
import com.example.insertcodeesalasdg.network.ActualizarCamaraRequest
import com.example.insertcodeesalasdg.network.CamaraDto
import com.example.insertcodeesalasdg.network.CamaraRequest
import com.example.insertcodeesalasdg.network.CamarasMsApi
import com.example.insertcodeesalasdg.network.MsClient
import java.io.IOException

class CamaraRepository(
    private val api: CamarasMsApi = MsClient.camarasApi,
    private val dao: CamaraDao = InsercodeApp.baseDatos.camaraDao()
) {

    var simularError: Boolean = false

    var desdeCache: Boolean = false
        private set

    private fun revisarConexion() {
        if (simularError) throw IOException("Sin conexión")
    }

    suspend fun obtenerCamaras(): List<Camara> {
        val remotas = try {
            revisarConexion()
            api.listar()
        } catch (e: IOException) {
            return leerCache(e)
        }
        val lista = remotas.map { it.aCamara() }
        dao.limpiar()
        dao.guardar(lista.map { it.aEntidad() })
        desdeCache = false
        return lista
    }

    private suspend fun leerCache(causa: IOException): List<Camara> {
        val guardadas = dao.todas()
        if (guardadas.isEmpty()) throw causa
        desdeCache = true
        return guardadas.map { it.aCamara() }
    }

    suspend fun limpiarCache() {
        dao.limpiar()
    }

    suspend fun actualizarGrabacion(id: Int, grabando: Boolean): Camara {
        revisarConexion()
        val camara = api.grabacion(id, ActualizarCamaraRequest(grabando)).aCamara()
        dao.guardar(listOf(camara.aEntidad()))
        return camara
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

    private fun Camara.aEntidad(): CamaraEntity =
        CamaraEntity(id, nombre, zona, estado.name, grabando)

    private fun CamaraEntity.aCamara(): Camara {
        val estadoCamara = EstadoCamara.values().find { it.name == estado } ?: EstadoCamara.SIN_CONEXION
        return Camara(id, nombre, zona, estadoCamara, grabando)
    }
}