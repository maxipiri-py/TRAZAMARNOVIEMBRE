package cl.aldemar.trazamar

import cl.aldemar.trazamar.data.local.entities.UsuarioEntity
import cl.aldemar.trazamar.data.remote.MarineActual
import cl.aldemar.trazamar.data.remote.MarineResponse
import cl.aldemar.trazamar.data.remote.MeteoApi
import cl.aldemar.trazamar.data.repository.ClimaMarinoRepository
import cl.aldemar.trazamar.data.repository.ResultadoApi
import cl.aldemar.trazamar.data.repository.aUsuarioDto
import cl.aldemar.trazamar.data.repository.hashPassword
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas de utilidades de autenticación (hash de la clave, igual al del backend)
 * y de casos extra de la API externa Open-Meteo.
 */
class AuthUtilTest {

    @Test
    fun `el hash SHA-256 de 1234 coincide con el que usa el backend`() {
        assertEquals(
            "03ac674216f3e15c761ee1a5e255f067953623c8b388b4459e13f978d7c846f4",
            hashPassword("1234"),
        )
    }

    @Test
    fun `claves distintas generan hash distinto y de 64 caracteres`() {
        val a = hashPassword("1234")
        val b = hashPassword("12345")
        assertNotEquals(a, b)
        assertEquals(64, b.length)
    }

    @Test
    fun `un usuario guardado en Room se convierte a DTO sin la clave`() {
        val entidad = UsuarioEntity(
            id = 7, username = "SUP-01", nombreCompleto = "Supervisor Uno",
            rol = "supervisor", passwordHash = hashPassword("1234"), activo = false, createdAt = "2026-12-01",
        )
        val dto = entidad.aUsuarioDto()
        assertEquals(7, dto.id)
        assertEquals("SUP-01", dto.username)
        assertEquals("supervisor", dto.rol)
        assertEquals(false, dto.activo)
        assertEquals("2026-12-01", dto.createdAt)
    }

    @Test
    fun `si la API no trae fecha se muestra un guion y se aceptan datos parciales`() = runTest {
        val api = mockk<MeteoApi>()
        coEvery { api.condicionesActuales(any(), any(), any(), any()) } returns
            MarineResponse(MarineActual(time = null, alturaOla = 0.8, temperaturaMar = null))

        val resultado = ClimaMarinoRepository(api).obtenerCondiciones()

        assertTrue(resultado is ResultadoApi.Exito)
        val clima = (resultado as ResultadoApi.Exito).datos
        assertEquals("—", clima.fechaHora)
        assertEquals(0.8, clima.alturaOla!!, 0.001)
        assertNull(clima.temperaturaMar)
    }
}
