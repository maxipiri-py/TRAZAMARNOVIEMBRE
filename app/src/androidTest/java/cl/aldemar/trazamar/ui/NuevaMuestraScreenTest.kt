package cl.aldemar.trazamar.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import cl.aldemar.trazamar.ui.screens.nuevamuestra.NuevaMuestraScreen
import cl.aldemar.trazamar.ui.theme.TrazaMarTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Pruebas funcionales del formulario "Nueva muestra" (paso 1 de 4).
 */
@RunWith(AndroidJUnit4::class)
class NuevaMuestraScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun abrirFormulario() {
        composeRule.setContent { TrazaMarTheme { NuevaMuestraScreen(onFinalizado = {}, onVolverHome = {}) } }
        // Espera a que terminen de cargar los catálogos (centros, trenes, líneas)
        composeRule.waitUntil(timeoutMillis = 15_000) {
            composeRule.onAllNodesWithText("Continuar a fotografía").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun muestraPaso1ConSusCampos() {
        abrirFormulario()
        composeRule.onNodeWithText("Paso 1 de 4 · Datos de trazabilidad").assertIsDisplayed()
        composeRule.onNodeWithText("Centro de cultivo").assertExists()
        composeRule.onNodeWithText("Tren").assertExists()
        composeRule.onNodeWithText("Tramo muestreado (metros)").assertExists()
    }

    @Test
    fun continuarSinDatos_noAvanzaYMuestraError() {
        abrirFormulario()
        composeRule.onNodeWithText("Continuar a fotografía").performScrollTo().performClick()

        composeRule.onNodeWithText("Completa centro, tren, línea y fecha para continuar.").assertIsDisplayed()
        // Sigue en el paso 1: no pasó a la fotografía
        composeRule.onNodeWithText("Paso 1 de 4 · Datos de trazabilidad").assertIsDisplayed()
    }
}
