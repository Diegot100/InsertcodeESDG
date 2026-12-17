package com.example.insertcodeesalasdg.model

import com.example.insertcodeesalasdg.model.roles.PerfilAdmin
import com.example.insertcodeesalasdg.model.roles.PerfilGuardian
import com.example.insertcodeesalasdg.model.roles.PerfilOperador
import com.example.insertcodeesalasdg.model.roles.PerfilRol
import com.example.insertcodeesalasdg.model.roles.PerfilSupervisor

enum class Rol(val etiqueta: String, val registrable: Boolean) {
    ADMIN("Admin", false),
    SUPERVISOR("Supervisor", false),
    OPERADOR("Operador", true),
    GUARDIAN("Guardián", true);

    fun perfil(): PerfilRol = when (this) {
        ADMIN -> PerfilAdmin()
        SUPERVISOR -> PerfilSupervisor()
        OPERADOR -> PerfilOperador()
        GUARDIAN -> PerfilGuardian()
    }
}
