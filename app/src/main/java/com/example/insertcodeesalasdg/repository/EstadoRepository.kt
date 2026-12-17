package com.example.insertcodeesalasdg.repository

import com.example.insertcodeesalasdg.model.AccionRegistro
import com.example.insertcodeesalasdg.model.EstadoAtencion
import com.example.insertcodeesalasdg.model.EventoAlerta
import com.example.insertcodeesalasdg.model.Prioridad
import com.example.insertcodeesalasdg.network.ActualizarEventoRequest
import com.example.insertcodeesalasdg.network.EventoDto
import com.example.insertcodeesalasdg.network.EventoRequest
import com.example.insertcodeesalasdg.network.EventosMsApi
import com.example.insertcodeesalasdg.network.MsClient

class EstadoRepository(
    private val api: EventosMsApi = MsClient.eventosApi
) {

    suspend fun obtenerEventos(): List<EventoAlerta> =
        api.listar().sortedByDescending { it.id }.map { it.aEvento() }

    suspend fun obtenerAcciones(): List<AccionRegistro> =
        api.acciones().sortedByDescending { it.id }.take(20).map {
            AccionRegistro(
                id = it.id,
                eventoId = it.eventoId,
                usuario = it.usuarioEmail ?: "desconocido",
                accion = it.accion,
                fecha = (it.creadoEn ?: "").take(16).replace("T", " ")
            )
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
}