package com.example.insertcodeesalasdg.model.roles

import com.example.insertcodeesalasdg.model.Rol

abstract class PerfilRol(val rol: Rol) {

    abstract val titulo: String
    abstract val descripcion: String
    abstract val textoBoton: String
    abstract val permisos: Set<Permiso>

    open val destinoPrincipal: DestinoPrincipal = DestinoPrincipal.ALERTAS
    open val detalles: List<String> = emptyList()

    abstract fun indicadores(total: Int, pendientes: Int, atendidos: Int): List<Pair<String, String>>

    fun tiene(permiso: Permiso): Boolean = permiso in permisos
}

abstract class PerfilGestion(rol: Rol) : PerfilRol(rol) {

    fun avance(total: Int, atendidos: Int): Int =
        if (total == 0) 0 else atendidos * 100 / total
}

abstract class PerfilOperativo(rol: Rol) : PerfilRol(rol) {

    override fun indicadores(total: Int, pendientes: Int, atendidos: Int): List<Pair<String, String>> =
        listOf(
            "Pendientes" to "$pendientes",
            "Atendidos" to "$atendidos"
        )
}
