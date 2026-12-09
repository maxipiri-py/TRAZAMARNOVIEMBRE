package cl.aldemar.trazamar

import cl.aldemar.trazamar.util.Validador
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas unitarias del validador del formulario "Nueva muestra"
 * y del comentario del supervisor.
 */
class ValidadorTest {

    private fun validar(
        centroId: Int? = 1,
        trenId: Int? = 1,
        lineaId: Int? = 1,
        tramo: Double? = 0.2,
        conteo: Int? = 25,
        foto: String? = "/fotos/muestra.jpg",
        enviar: Boolean = true,
    ) = Validador.validarFormulario(centroId, trenId, lineaId, tramo, conteo, foto, enviar)

    @Test
    fun `formulario completo para enviar no tiene errores`() {
        assertTrue(validar().isEmpty())
    }

    @Test
    fun `sin centro, tren ni linea marca los tres errores`() {
        val errores = validar(centroId = null, trenId = null, lineaId = null)
        assertEquals(setOf("centro", "tren", "linea"), errores.keys)
    }

    @Test
    fun `tramo nulo, cero, negativo o mayor a 50 metros es invalido`() {
        assertTrue(validar(tramo = null).containsKey("tramo"))
        assertTrue(validar(tramo = 0.0).containsKey("tramo"))
        assertTrue(validar(tramo = -1.0).containsKey("tramo"))
        assertTrue(validar(tramo = 50.5).containsKey("tramo"))
    }

    @Test
    fun `tramo en los limites validos se acepta`() {
        assertFalse(validar(tramo = 0.1).containsKey("tramo"))
        assertFalse(validar(tramo = 50.0).containsKey("tramo"))
    }

    @Test
    fun `para enviar a revision el conteo nulo es invalido`() {
        assertTrue(validar(conteo = null).containsKey("conteo"))
    }

    @Test
    fun `para enviar a revision la foto en blanco es invalida`() {
        assertTrue(validar(foto = "   ").containsKey("foto"))
    }

    @Test
    fun `en borrador un conteo negativo es invalido`() {
        val errores = validar(conteo = -3, foto = null, enviar = false)
        assertEquals("El conteo no puede ser negativo", errores["conteo"])
    }

    @Test
    fun `en borrador el conteo nulo y sin foto es valido`() {
        assertTrue(validar(conteo = null, foto = null, enviar = false).isEmpty())
    }

    @Test
    fun `comentario del supervisor nulo o con espacios es invalido`() {
        assertFalse(Validador.comentarioSupervisorValido(null))
        assertFalse(Validador.comentarioSupervisorValido("   ab   "))
    }

    @Test
    fun `comentario de exactamente 5 letras es valido`() {
        assertTrue(Validador.comentarioSupervisorValido("Falta"))
    }
}
