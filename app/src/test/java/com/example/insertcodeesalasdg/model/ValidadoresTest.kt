package com.example.insertcodeesalasdg.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidadoresTest {

    // --- validarNombrePerfil ---
    @Test
    fun nombrePerfilValido() {
        assertNull(validarNombrePerfil("Enzo Salas"))
    }

    @Test
    fun nombrePerfilVacio() {
        assertEquals("El nombre no puede estar vacío", validarNombrePerfil("   "))
    }

    @Test
    fun nombrePerfilMuyCorto() {
        assertEquals("Mínimo 3 caracteres", validarNombrePerfil("En"))
    }

    @Test
    fun nombrePerfilMuyLargo() {
        assertEquals("Máximo 60 caracteres", validarNombrePerfil("a".repeat(61)))
    }

    // --- validarCamara ---
    @Test
    fun camaraValidaNoTieneErrores() {
        val errores = validarCamara("Cámara Entrada", "Sector Norte")
        assertFalse(errores.hayErrores)
        assertNull(errores.nombre)
        assertNull(errores.zona)
    }

    @Test
    fun camaraVaciaMarcaErrores() {
        val errores = validarCamara("   ", "")
        assertTrue(errores.hayErrores)
        assertEquals("El nombre es obligatorio", errores.nombre)
        assertEquals("La zona es obligatoria", errores.zona)
    }

    @Test
    fun camaraExcedeMaximo() {
        val largo = "x".repeat(81)
        val errores = validarCamara(largo, largo)
        assertTrue(errores.hayErrores)
        assertEquals("Máximo 80 caracteres", errores.nombre)
        assertEquals("Máximo 80 caracteres", errores.zona)
    }

    // --- validarEvento ---
    @Test
    fun eventoValidoNoTieneErrores() {
        val errores = validarEvento(
            camaraId = 1,
            ubicacion = "Pasillo Principal",
            prioridad = Prioridad.values().first(),
            descripcion = "Movimiento detectado en puerta"
        )
        assertFalse(errores.hayErrores)
        assertNull(errores.camara)
        assertNull(errores.ubicacion)
        assertNull(errores.prioridad)
        assertNull(errores.descripcion)
    }

    @Test
    fun eventoConDatosFaltantesMarcaTodosLosErrores() {
        val errores = validarEvento(
            camaraId = null,
            ubicacion = "   ",
            prioridad = null,
            descripcion = "abc"
        )
        assertTrue(errores.hayErrores)
        assertEquals("Selecciona una cámara", errores.camara)
        assertEquals("La ubicación es obligatoria", errores.ubicacion)
        assertEquals("Elige una prioridad", errores.prioridad)
        assertEquals("Describe el evento (mínimo 5 caracteres)", errores.descripcion)
    }

    @Test
    fun eventoExcedeLongitudesMaximas() {
        val errores = validarEvento(
            camaraId = 2,
            ubicacion = "u".repeat(121),
            prioridad = Prioridad.values().first(),
            descripcion = "d".repeat(501)
        )
        assertTrue(errores.hayErrores)
        assertNull(errores.camara)
        assertNull(errores.prioridad)
        assertEquals("Máximo 120 caracteres", errores.ubicacion)
        assertEquals("Máximo 500 caracteres", errores.descripcion)
    }
}