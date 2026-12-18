package com.example.insertcodeesalasdg.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValidacionCorreoTest {

    @Test
    fun correoValidoNoTieneError() {
        assertNull(validarCorreo("operador@guardian.cl"))
    }

    @Test
    fun correoVacioPideCorreo() {
        assertEquals("El correo es obligatorio", validarCorreo("   "))
    }

    @Test
    fun correoSinDominioEsInvalido() {
        assertEquals("Ingresa un correo válido", validarCorreo("operador@guardian"))
    }
}