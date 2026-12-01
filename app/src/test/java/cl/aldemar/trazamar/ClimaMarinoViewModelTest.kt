package cl.aldemar.trazamar

import cl.aldemar.trazamar.data.repository.ClimaMarino
import cl.aldemar.trazamar.data.repository.ClimaMarinoRepository
import cl.aldemar.trazamar.data.repository.ResultadoApi
import cl.aldemar.trazamar.ui.screens.home.ClimaMarinoViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

/** Prueba del ViewModel: el repositorio se reemplaza por un mock de MockK. */
@OptIn(ExperimentalCoroutinesApi::class)
class ClimaMarinoViewModelTest {

    // Las corrutinas del ViewModel usan el hilo "Main": en pruebas lo reemplazamos por uno de test
    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    private val repo = mockk<ClimaMarinoRepository>()

    @Test
    fun `al iniciar carga el clima y lo deja en el estado`() {
        coEvery { repo.obtenerCondiciones() } returns ResultadoApi.Exito(ClimaMarino(15.6, 1.1, "2026-12-01 10:00"))

        val vm = ClimaMarinoViewModel(repo)
        val estado = vm.uiState.value

        assertFalse(estado.cargando)
        assertEquals(15.6, estado.clima!!.temperaturaMar!!, 0.001)
        assertNull(estado.error)
    }

    @Test
    fun `si falla muestra el mensaje de error y reintentar vuelve a consultar`() {
        coEvery { repo.obtenerCondiciones() } returns ResultadoApi.Error("sin conexión")

        val vm = ClimaMarinoViewModel(repo)
        assertEquals("sin conexión", vm.uiState.value.error)

        vm.cargar() // botón "Reintentar"
        coVerify(exactly = 2) { repo.obtenerCondiciones() }
    }
}
