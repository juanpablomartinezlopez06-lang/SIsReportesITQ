package com.example.sisreportes

import com.example.sisreportes.model.Incidencia
import com.example.sisreportes.model.Usuario
import com.example.sisreportes.utils.EdificiosData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas unitarias locales para la lógica de negocio de FixITQ (JUnit 4).
 */
class LocationUtilsTest {

    @Test
    fun testCatalogoEdificiosContiene28Zonas() {
        val lista = EdificiosData.LISTA_EDIFICIOS
        assertEquals(28, lista.size)
    }

    @Test
    fun testBuscarEdificioExistenteRetornaInfo() {
        val edificio = EdificiosData.buscarEdificio("Lab. Cómputo")
        assertNotNull(edificio)
        assertEquals("Laboratorios", edificio?.categoria)
    }

    @Test
    fun testFormatoNombreCompletoUsuario() {
        val usuario = Usuario(nombre = "Juan", apellidos = "Pérez")
        assertEquals("Juan Pérez", usuario.getNombreCompleto())
    }

    @Test
    fun testMensajeDistanciaIncidencia() {
        val incidencia = Incidencia(edificio = "Edificio X", distanciaAproxMetros = 38)
        assertTrue(incidencia.getMensajeDistancia().contains("38 metros"))
    }
}
