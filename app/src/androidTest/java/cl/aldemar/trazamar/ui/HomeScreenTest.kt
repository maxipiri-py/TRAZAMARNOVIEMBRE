package cl.aldemar.trazamar.ui

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.aldemar.trazamar.data.session.SesionUsuario
import cl.aldemar.trazamar.ui.screens.home.HomeScreen
import cl.aldemar.trazamar.ui.theme.TrazaMarTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas funcionales de la pantalla de Inicio:
 * cada rol debe ver SOLO sus accesos.
 */
@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun abrirInicio(rol: String, alNuevaMuestra: () -> Unit = {}) {
        val sesion = SesionUsuario(token = "token_prueba", id = 1, username = "USR", nombreCompleto = "Usuario Prueba", rol = rol)
        composeRule.setContent {
            TrazaMarTheme {
                HomeScreen(
                    sesion = sesion,
                    onNuevaMuestra = alNuevaMuestra,
                    onHistorial = {},
                    onResumen = {},
                    onAdminUsuarios = {},
                    onAdminCatalogos = {},
                    onCerrarSesion = {},
                )
            }
        }
    }

    @Test
    fun operador_veNuevaMuestraYNoVeAdministracion() {
        abrirInicio("operador")
        composeRule.onNodeWithText("Operador de muestreo").assertExists()
        composeRule.onNodeWithText("Nueva muestra").assertExists()
        composeRule.onNodeWithText("Mi historial").assertExists()
        composeRule.onAllNodesWithText("Cuentas de usuario").assertCountEquals(0)
        composeRule.onAllNodesWithText("Revisión técnica").assertCountEquals(0)
    }

    @Test
    fun supervisor_veRevisionTecnica() {
        abrirInicio("supervisor")
        composeRule.onNodeWithText("Supervisor técnico").assertExists()
        composeRule.onNodeWithText("Revisión técnica").assertExists()
        composeRule.onAllNodesWithText("Nueva muestra").assertCountEquals(0)
    }

    @Test
    fun analista_veReportes() {
        abrirInicio("analista")
        composeRule.onNodeWithText("Historial y reportes").assertExists()
        composeRule.onNodeWithText("Resumen general").assertExists()
        composeRule.onAllNodesWithText("Nueva muestra").assertCountEquals(0)
    }

    @Test
    fun admin_veAdministracionDeUsuariosYCatalogos() {
        abrirInicio("admin")
        composeRule.onNodeWithText("Cuentas de usuario").assertExists()
        composeRule.onNodeWithText("Centros / trenes / líneas").assertExists()
    }

    @Test
    fun operador_tocaNuevaMuestra_ejecutaNavegacion() {
        var navego = false
        abrirInicio("operador", alNuevaMuestra = { navego = true })
        composeRule.onNodeWithText("Nueva muestra").performClick()
        composeRule.waitForIdle()
        assertTrue(navego)
    }
}
