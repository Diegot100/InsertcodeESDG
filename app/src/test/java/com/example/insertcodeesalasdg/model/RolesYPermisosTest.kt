package com.example.insertcodeesalasdg.model

import com.example.insertcodeesalasdg.model.roles.DestinoPrincipal
import com.example.insertcodeesalasdg.model.roles.PerfilAdmin
import com.example.insertcodeesalasdg.model.roles.PerfilGuardian
import com.example.insertcodeesalasdg.model.roles.PerfilOperador
import com.example.insertcodeesalasdg.model.roles.PerfilSupervisor
import com.example.insertcodeesalasdg.model.roles.Permiso
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RolesYPermisosTest {

    @Test
    fun rolesRegistrablesSoloOperadorYGuardian() {
        assertFalse(Rol.ADMIN.registrable)
        assertFalse(Rol.SUPERVISOR.registrable)
        assertTrue(Rol.OPERADOR.registrable)
        assertTrue(Rol.GUARDIAN.registrable)
    }

    @Test
    fun fabricaDePerfilesDevuelveSubclaseCorrecta() {
        assertTrue(Rol.ADMIN.perfil() is PerfilAdmin)
        assertTrue(Rol.SUPERVISOR.perfil() is PerfilSupervisor)
        assertTrue(Rol.OPERADOR.perfil() is PerfilOperador)
        assertTrue(Rol.GUARDIAN.perfil() is PerfilGuardian)
    }

    @Test
    fun adminTieneTodosLosPermisosYDestinoAlertas() {
        val admin = Rol.ADMIN.perfil()
        assertEquals(Permiso.values().toSet(), admin.permisos)
        assertTrue(admin.tiene(Permiso.GESTIONAR_USUARIOS))
        assertTrue(admin.tiene(Permiso.ELIMINAR_EVENTO))
        assertEquals(DestinoPrincipal.ALERTAS, admin.destinoPrincipal)
        assertEquals(4, admin.detalles.size)
        assertEquals(
            listOf("Total eventos" to "10", "Pendientes" to "4", "Atendidos" to "6"),
            admin.indicadores(total = 10, pendientes = 4, atendidos = 6)
        )
    }

    @Test
    fun supervisorCalculaAvanceYRestringePermisos() {
        val supervisor = Rol.SUPERVISOR.perfil() as PerfilSupervisor
        assertTrue(supervisor.tiene(Permiso.VER_INDICADORES))
        assertFalse(supervisor.tiene(Permiso.GESTIONAR_USUARIOS))
        assertFalse(supervisor.tiene(Permiso.ELIMINAR_EVENTO))
        assertEquals(0, supervisor.avance(total = 0, atendidos = 5))
        assertEquals(50, supervisor.avance(total = 10, atendidos = 5))
        assertEquals(
            listOf("Total" to "10", "Pendientes" to "5", "Avance" to "50%"),
            supervisor.indicadores(total = 10, pendientes = 5, atendidos = 5)
        )
    }

    @Test
    fun operadorUsaIndicadoresOperativosYPermisosCorrectos() {
        val operador = Rol.OPERADOR.perfil()
        assertTrue(operador.tiene(Permiso.CAMBIAR_ESTADO))
        assertTrue(operador.tiene(Permiso.CONTROLAR_GRABACION))
        assertFalse(operador.tiene(Permiso.GESTIONAR_CAMARAS))
        assertEquals(DestinoPrincipal.ALERTAS, operador.destinoPrincipal)
        assertEquals(
            listOf("Pendientes" to "3", "Atendidos" to "7"),
            operador.indicadores(total = 10, pendientes = 3, atendidos = 7)
        )
    }

    @Test
    fun guardianVaACamarasYNoTieneControlDeGrabacion() {
        val guardian = Rol.GUARDIAN.perfil()
        assertEquals(DestinoPrincipal.CAMARAS, guardian.destinoPrincipal)
        assertTrue(guardian.tiene(Permiso.VER_CAMARAS))
        assertTrue(guardian.tiene(Permiso.CREAR_EVENTO))
        assertFalse(guardian.tiene(Permiso.CONTROLAR_GRABACION))
        assertEquals(
            listOf("Alertas activas" to "2", "Total" to "8"),
            guardian.indicadores(total = 8, pendientes = 2, atendidos = 6)
        )
    }
}