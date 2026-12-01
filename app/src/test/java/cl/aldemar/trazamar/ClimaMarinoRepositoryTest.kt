package cl.aldemar.trazamar

import cl.aldemar.trazamar.data.remote.MarineActual
import cl.aldemar.trazamar.data.remote.MarineResponse
import cl.aldemar.trazamar.data.remote.MeteoApi
import cl.aldemar.trazamar.data.repository.ClimaMarinoRepository
import cl.aldemar.trazamar.data.repository.ResultadoApi
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

/**
 * Pruebas del repositorio de la API externa usando MockK.
 * El "doble" (mock) reemplaza a Open-Meteo: no se usa internet y el resultado es siempre el mismo.
 */
class ClimaMarinoRepositoryTest {

    private val api = mockk<MeteoApi>()
    private val repo = ClimaMarinoRepository(api)

    @Test
    fun `cuando la API responde, entrega temperatura, ola y fecha legible`() = runTest {
        // DADO: la API externa responde datos
        coEvery { api.condicionesActuales(any(), any(), any(), any()) } returns
            MarineResponse(MarineActual(time = "2026-12-01T10:00", alturaOla = 1.2, temperaturaMar = 15.6))

        // CUANDO: el repositorio pide las condiciones
        val resultado = repo.obtenerCondiciones()

        // ENTONCES: es un éxito con los datos transformados
        assertTrue(resultado is ResultadoApi.Exito)
        val clima = (resultado as ResultadoApi.Exito).datos
        assertEquals(15.6, clima.temperaturaMar!!, 0.001)
        assertEquals(1.2, clima.alturaOla!!, 0.001)
        assertEquals("2026-12-01 10:00", clima.fechaHora)
        // y se consultó la ubicación del Seno de Reloncaví una sola vez
        coVerify(exactly = 1) {
            api.condicionesActuales(ClimaMarinoRepository.LATITUD, ClimaMarinoRepository.LONGITUD, any(), any())
        }
    }

    @Test
    fun `sin internet devuelve un error controlado y la app no se cae`() = runTest {
        coEvery { api.condicionesActuales(any(), any(), any(), any()) } throws IOException("sin red")

        val resultado = repo.obtenerCondiciones()

        assertTrue(resultado is ResultadoApi.Error)
        assertTrue((resultado as ResultadoApi.Error).mensaje.contains("sin conexión"))
    }

    @Test
    fun `si la API no trae datos para la ubicacion devuelve error`() = runTest {
        coEvery { api.condicionesActuales(any(), any(), any(), any()) } returns
            MarineResponse(MarineActual(time = "2026-12-01T10:00", alturaOla = null, temperaturaMar = null))

        val resultado = repo.obtenerCondiciones()

        assertTrue(resultado is ResultadoApi.Error)
    }

    @Test
    fun `si la respuesta viene vacia devuelve error`() = runTest {
        coEvery { api.condicionesActuales(any(), any(), any(), any()) } returns MarineResponse(null)

        assertTrue(repo.obtenerCondiciones() is ResultadoApi.Error)
    }
}
