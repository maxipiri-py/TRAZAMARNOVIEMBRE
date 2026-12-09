package cl.aldemar.trazamar.ui

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.aldemar.trazamar.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Prueba de flujo completo: abre la app real, inicia sesión como supervisor
 * y comprueba que llega al Inicio con sus accesos.
 */
@RunWith(AndroidJUnit4::class)
class FlujoLoginInicioTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun supervisorIniciaSesion_llegaAlInicioConRevisionTecnica() {
        composeRule.onNodeWithText("Usuario").performTextInput("SUP-01")
        composeRule.onNodeWithText("Contraseña").performTextInput("1234")
        composeRule.onNodeWithText("Ingresar").performClick()

        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodesWithText("Revisión técnica").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Supervisor técnico").assertExists()
    }
}
