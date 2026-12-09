package cl.aldemar.trazamar

import cl.aldemar.trazamar.util.Reglas
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas unitarias que recorren TODOS los casos de las reglas de negocio
 * (densidad, estados y permisos por rol), incluidos los casos límite.
 */
class ReglasCompletasTest {

    private val yo = "OP-01"
    private val otro = "OP-02"

    // ---------- Densidad ----------

    @Test
    fun `densidad con tramo negativo devuelve cero`() {
        assertEquals(0.0, Reglas.densidad(10, -1.0), 0.001)
    }

    @Test
    fun `densidad en centimetros con tramo cero o negativo devuelve cero`() {
        assertEquals(0.0, Reglas.densidadCm(10, 0), 0.001)
        assertEquals(0.0, Reglas.densidadCm(10, -5), 0.001)
    }

    @Test
    fun `densidad en metros y centimetros dan el mismo resultado`() {
        // 30 individuos en 20 cm = 30 individuos en 0.2 m = 150 ind/m
        assertEquals(Reglas.densidad(30, 0.2), Reglas.densidadCm(30, 20), 0.001)
    }

    // ---------- Estado al enviar ----------

    @Test
    fun `al enviar una muestra corregida o pendiente queda pendiente`() {
        assertEquals("pendiente", Reglas.estadoAlEnviar("pendiente"))
        assertEquals("pendiente", Reglas.estadoAlEnviar("corregida"))
    }

    // ---------- Editar ----------

    @Test
    fun `operador puede editar su muestra sin dueno registrado`() {
        assertTrue(Reglas.puedeEditar("operador", null, yo, "borrador"))
        assertTrue(Reglas.puedeEditar("operador", "", yo, "observada"))
    }

    @Test
    fun `operador no puede editar muestras de otro operador`() {
        assertFalse(Reglas.puedeEditar("operador", otro, yo, "borrador"))
    }

    @Test
    fun `operador no puede editar muestras pendientes`() {
        assertFalse(Reglas.puedeEditar("operador", yo, yo, "pendiente"))
    }

    @Test
    fun `otros roles no pueden editar muestras`() {
        assertFalse(Reglas.puedeEditar("supervisor", yo, yo, "borrador"))
        assertFalse(Reglas.puedeEditar("analista", yo, yo, "borrador"))
        assertFalse(Reglas.puedeEditar("admin", yo, yo, "observada"))
    }

    // ---------- Eliminar ----------

    @Test
    fun `operador puede eliminar solo sus borradores`() {
        assertTrue(Reglas.puedeEliminar("operador", yo, yo, "borrador"))
        assertTrue(Reglas.puedeEliminar("OPERADOR", null, yo, "BORRADOR"))
    }

    @Test
    fun `operador no puede eliminar muestras enviadas ni ajenas`() {
        assertFalse(Reglas.puedeEliminar("operador", yo, yo, "pendiente"))
        assertFalse(Reglas.puedeEliminar("operador", yo, yo, "observada"))
        assertFalse(Reglas.puedeEliminar("operador", otro, yo, "borrador"))
    }

    @Test
    fun `supervisor no puede eliminar muestras`() {
        assertFalse(Reglas.puedeEliminar("supervisor", yo, yo, "borrador"))
    }

    // ---------- Revisar ----------

    @Test
    fun `admin tambien puede revisar muestras pendientes`() {
        assertTrue(Reglas.puedeRevisar("admin", "pendiente"))
        assertTrue(Reglas.puedeRevisar("ADMIN", "CORREGIDA"))
    }

    @Test
    fun `no se revisan borradores ni muestras ya validadas u observadas`() {
        assertFalse(Reglas.puedeRevisar("supervisor", "borrador"))
        assertFalse(Reglas.puedeRevisar("supervisor", "validada"))
        assertFalse(Reglas.puedeRevisar("supervisor", "observada"))
    }

    @Test
    fun `analista no puede revisar muestras`() {
        assertFalse(Reglas.puedeRevisar("analista", "pendiente"))
    }

    // ---------- Visibilidad ----------

    @Test
    fun `operador ve muestras sin dueno registrado`() {
        assertTrue(Reglas.esVisible("operador", null, yo, "pendiente"))
    }

    @Test
    fun `admin ve todo excepto borradores`() {
        assertTrue(Reglas.esVisible("admin", otro, yo, "validada"))
        assertFalse(Reglas.esVisible("admin", otro, yo, "borrador"))
    }

    @Test
    fun `un rol desconocido no ve ninguna muestra`() {
        assertFalse(Reglas.esVisible("invitado", yo, yo, "validada"))
    }
}
