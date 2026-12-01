package cl.aldemar.trazamar.data.remote

import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

/**
 * API EXTERNA: Open-Meteo Marine (gratis, sin API key).
 * Entrega variables marinas ESTIMADAS por un modelo (no son mediciones del centro de cultivo).
 * Es distinta de nuestro microservicio propio (Spring Boot): esta API no la controlamos nosotros.
 */
interface MeteoApi {
    @GET("v1/marine")
    suspend fun condicionesActuales(
        @Query("latitude") latitud: Double,
        @Query("longitude") longitud: Double,
        @Query("current") variables: String = "wave_height,sea_surface_temperature",
        @Query("timezone") zonaHoraria: String = "America/Santiago",
    ): MarineResponse
}

// Forma del JSON de Open-Meteo. @SerializedName conecta el nombre del JSON con el de Kotlin
data class MarineResponse(val current: MarineActual?)

data class MarineActual(
    val time: String?,
    @SerializedName("wave_height") val alturaOla: Double?,
    @SerializedName("sea_surface_temperature") val temperaturaMar: Double?,
)

// Segundo cliente Retrofit: otra URL base, la de Open-Meteo
object MeteoInstance {
    const val BASE_URL = "https://marine-api.open-meteo.com/"

    private val cliente = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    val api: MeteoApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MeteoApi::class.java)
    }
}
