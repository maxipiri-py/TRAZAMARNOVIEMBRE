package cl.aldemar.trazamar.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.aldemar.trazamar.ui.screens.login.LoginScreen
import cl.aldemar.trazamar.ui.theme.TrazaMarTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas funcionales de la pantalla de Login (Jetpack Compose).
 * Un "robot" abre la pantalla, escribe en los campos y aprieta botones.
 */
@RunWith(AndroidJUnit4::class)
class LoginScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun muestraCamposYBotonIngresar() {
        composeRule.setContent { TrazaMarTheme { LoginScreen(onLoginExitoso = {}) } }

        composeRule.onNodeWithText("Iniciar sesión").assertIsDisplayed()
        composeRule.onNodeWithText("Usuario").assertIsDisplayed()
        composeRule.onNodeWithText("Contraseña").assertIsDisplayed()
        composeRule.onNodeWithText("Ingresar").assertIsDisplayed()
    }

    @Test
    fun camposVacios_muestraMensajeDeError() {
        composeRule.setContent { TrazaMarTheme { LoginScreen(onLoginExitoso = {}) } }

        composeRule.onNodeWithText("Ingresar").performClick()

        composeRule.onNodeWithText("Ingresa tu usuario y contraseña.").assertIsDisplayed()
    }

    @Test
    fun loginOperador_navegaConRolOperador() {
        var rolRecibido: String? = null
        composeRule.setContent { TrazaMarTheme { LoginScreen(onLoginExitoso = { rolRecibido = it }) } }

        composeRule.onNodeWithText("Usuario").performTextInput("OP-01")
        composeRule.onNodeWithText("Contraseña").performTextInput("1234")
        composeRule.onNodeWithText("Ingresar").performClick()

        // Funciona con el backend encendido o en modo offline (usuarios guardados en Room)
        composeRule.waitUntil(timeoutMillis = 15_000) { rolRecibido != null }
        assertEquals("operador", rolRecibido)
    }
    @Test
    fun soloUsuarioSinClave_muestraMensajeDeError() {
        composeRule.setContent { TrazaMarTheme { LoginScreen(onLoginExitoso = {}) } }

        composeRule.onNodeWithText("Usuario").performTextInput("OP-01")
        composeRule.onNodeWithText("Ingresar").performClick()

        composeRule.onNodeWithText("Ingresa tu usuario y contraseña.").assertIsDisplayed()
    }
}
