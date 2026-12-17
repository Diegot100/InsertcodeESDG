package com.example.insertcodeesalasdg.repository

import com.example.insertcodeesalasdg.InsercodeApp
import com.example.insertcodeesalasdg.local.EventoDao
import com.example.insertcodeesalasdg.local.EventoEntity
import com.example.insertcodeesalasdg.model.AccionRegistro
import com.example.insertcodeesalasdg.model.EstadoAtencion
import com.example.insertcodeesalasdg.model.EventoAlerta
import com.example.insertcodeesalasdg.model.Prioridad
import com.example.insertcodeesalasdg.network.ActualizarEventoRequest
import com.example.insertcodeesalasdg.network.EventoDto
import com.example.insertcodeesalasdg.network.EventoRequest
import com.example.insertcodeesalasdg.network.EventosMsApi
import com.example.insertcodeesalasdg.network.MsClient
import java.io.IOException

class EstadoRepository(
    private val api: EventosMsApi = MsClient.eventosApi,
    private val dao: EventoDao = InsercodeApp.baseDatos.eventoDao()
) {

    var desdeCache: Boolean = false
        private set

    suspend fun obtenerEventos(): List<EventoAlerta> {
        val remotos = try {
            api.listar()
        } catch (e: IOException) {
            return leerCache(e)
        }
        val lista = remotos.sortedByDescending { it.id }.map { it.aEvento() }
        dao.limpiar()
        dao.guardar(lista.map { it.aEntidad() })
        desdeCache = false
        return lista
    }

    private suspend fun leerCache(causa: IOException): List<EventoAlerta> {
        val guardados = dao.todos()
        if (guardados.isEmpty()) throw causa
        desdeCache = true
        return guardados.map { it.aEvento() }
    }

    suspend fun limpiarCache() {
        dao.limpiar()
    }

    suspend fun obtenerAcciones(): List<AccionRegistro> =
        try {
            api.acciones().sortedByDescending { it.id }.take(20).map {
                AccionRegistro(
                    id = it.id,
                    eventoId = it.eventoId,
                    usuario = it.usuarioEmail ?: "desconocido",
                    accion = it.accion,
                    fecha = (it.creadoEn ?: "").take(16).replace("T", " ")
                )
            }
        } catch (e: IOException) {
            emptyList()
        }

    suspend fun cambiarEstado(id: String, nuevoEstado: EstadoAtencion): EventoAlerta =
        api.cambiarEstado(id.toLong(), ActualizarEventoRequest(nuevoEstado.name)).aEvento()

    suspend fun crearEvento(
        camaraId: Int,
        ubicacion: String,
        prioridad: Prioridad,
        descripcion: String
    ): EventoAlerta =
        api.crear(EventoRequest(camaraId, ubicacion.trim(), prioridad.name, descripcion.trim())).aEvento()

    suspend fun editarEvento(
        id: String,
        camaraId: Int,
        ubicacion: String,
        prioridad: Prioridad,
        descripcion: String
    ): EventoAlerta =
        api.editar(id.toLong(), EventoRequest(camaraId, ubicacion.trim(), prioridad.name, descripcion.trim())).aEvento()

    suspend fun eliminarEvento(id: String) {
        api.eliminar(id.toLong())
    }

    private fun EventoDto.aEvento(): EventoAlerta {
        val prioridadEvento = Prioridad.values().find { it.name == prioridad } ?: Prioridad.BAJA
        val estado = EstadoAtencion.values().find { it.name == estadoAtencion } ?: EstadoAtencion.PENDIENTE
        return EventoAlerta(
            id = id.toString(),
            camaraId = "CAM-%02d".format(camaraId ?: 0),
            ubicacionReferencial = ubicacionReferencial,
            prioridad = prioridadEvento,
            estadoAtencion = estado,
            descripcion = descripcion,
            camaraNumero = camaraId ?: 0
        )
    }

    private fun EventoAlerta.aEntidad(): EventoEntity =
        EventoEntity(
            id = id.toLong(),
            camaraNumero = camaraNumero,
            ubicacion = ubicacionReferencial,
            prioridad = prioridad.name,
            estado = estadoAtencion.name,
            descripcion = descripcion
        )

    private fun EventoEntity.aEvento(): EventoAlerta {
        val prioridadEvento = Prioridad.values().find { it.name == prioridad } ?: Prioridad.BAJA
        val estadoEvento = EstadoAtencion.values().find { it.name == estado } ?: EstadoAtencion.PENDIENTE
        return EventoAlerta(
            id = id.toString(),
            camaraId = "CAM-%02d".format(camaraNumero),
            ubicacionReferencial = ubicacion,
            prioridad = prioridadEvento,
            estadoAtencion = estadoEvento,
            descripcion = descripcion,
            camaraNumero = camaraNumero
        )
    }
}