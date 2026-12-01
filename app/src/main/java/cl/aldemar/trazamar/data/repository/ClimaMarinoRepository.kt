package cl.aldemar.trazamar.data.repository

import cl.aldemar.trazamar.data.remote.MeteoApi
import cl.aldemar.trazamar.data.remote.MeteoInstance

// Datos ya listos para mostrar en pantalla
data class ClimaMarino(
    val temperaturaMar: Double?,
    val alturaOla: Double?,
    val fechaHora: String,
)

/**
 * Repositorio de la API externa. Recibe la API por el constructor:
 * así en las pruebas le pasamos un "doble" hecho con MockK, sin internet.
 */
class ClimaMarinoRepository(private val api: MeteoApi = MeteoInstance.api) {

    companion object {
        // Ubicación aproximada: Seno de Reloncaví (Puerto Montt). Dato referencial.
        const val LATITUD = -41.6
        const val LONGITUD = -72.9
    }

    suspend fun obtenerCondiciones(): ResultadoApi<ClimaMarino> = try {
        val actual = api.condicionesActuales(LATITUD, LONGITUD).current
        if (actual == null || (actual.temperaturaMar == null && actual.alturaOla == null)) {
            ResultadoApi.Error("Open-Meteo no tiene datos para esta ubicación.")
        } else {
            ResultadoApi.Exito(
                ClimaMarino(
                    temperaturaMar = actual.temperaturaMar,
                    alturaOla = actual.alturaOla,
                    fechaHora = actual.time?.replace("T", " ") ?: "—",
                )
            )
        }
    } catch (e: Exception) {
        // Sin internet o la API falló: la app sigue funcionando y muestra un mensaje
        ResultadoApi.Error("No se pudieron obtener las condiciones marinas (sin conexión).")
    }
}
