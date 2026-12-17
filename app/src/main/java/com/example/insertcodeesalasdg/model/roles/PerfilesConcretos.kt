package com.example.insertcodeesalasdg.model.roles

import com.example.insertcodeesalasdg.model.Rol

class PerfilAdmin : PerfilGestion(Rol.ADMIN) {
    override val titulo = "Panel de Administrador"
    override val descripcion = "Gestiona usuarios, roles y permisos, y supervisa todos los eventos."
    override val textoBoton = "Ver alertas y eventos"
    override val permisos = Permiso.values().toSet()
    override val detalles = listOf(
        "Admin: gestiona usuarios y permisos",
        "Supervisor: revisa indicadores y seguimiento",
        "Operador: atiende alertas y registra acciones",
        "Guardián: reporta incidentes y consulta cámaras"
    )

    override fun indicadores(total: Int, pendientes: Int, atendidos: Int) = listOf(
        "Total eventos" to "$total",
        "Pendientes" to "$pendientes",
        "Atendidos" to "$atendidos"
    )
}

class PerfilSupervisor : PerfilGestion(Rol.SUPERVISOR) {
    override val titulo = "Panel de Supervisor"
    override val descripcion = "Revisa estados, eventos e indicadores y da seguimiento a su atención."
    override val textoBoton = "Revisar seguimiento"
    override val permisos = setOf(
        Permiso.VER_EVENTOS,
        Permiso.EDITAR_EVENTO,
        Permiso.VER_CAMARAS,
        Permiso.VER_INDICADORES
    )

    override fun indicadores(total: Int, pendientes: Int, atendidos: Int) = listOf(
        "Total" to "$total",
        "Pendientes" to "$pendientes",
        "Avance" to "${avance(total, atendidos)}%"
    )
}

class PerfilOperador : PerfilOperativo(Rol.OPERADOR) {
    override val titulo = "Panel de Operador"
    override val descripcion = "Consulta cámaras, revisa eventos y registra acciones de atención."
    override val textoBoton = "Atender alertas"
    override val permisos = setOf(
        Permiso.VER_EVENTOS,
        Permiso.CREAR_EVENTO,
        Permiso.CAMBIAR_ESTADO,
        Permiso.VER_CAMARAS,
        Permiso.CONTROLAR_GRABACION
    )
}

class PerfilGuardian : PerfilOperativo(Rol.GUARDIAN) {
    override val titulo = "Panel de Guardián"
    override val descripcion = "Recorre tu zona, consulta las cámaras y reporta incidentes en terreno."
    override val textoBoton = "Ver cámaras"
    override val permisos = setOf(
        Permiso.VER_EVENTOS,
        Permiso.CREAR_EVENTO,
        Permiso.VER_CAMARAS
    )
    override val destinoPrincipal = DestinoPrincipal.CAMARAS

    override fun indicadores(total: Int, pendientes: Int, atendidos: Int) = listOf(
        "Alertas activas" to "$pendientes",
        "Total" to "$total"
    )
}
