package cl.aldemar.trazamar.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.drawBehind

/** Color de fondo "bruma marina": distinto del blanco de las tarjetas para que se vean bien definidas. */
val BrumaMarina = Color(0xFFDDEEEC)
private val TrazoMarino = Color(0xFF0D6E8C).copy(alpha = 0.10f)

/**
 * Fondo con dibujos de mar (olas, peces, choritos, burbujas y estrellas), al estilo del fondo de WhatsApp.
 * Los dibujos son muy suaves para no distraer del contenido.
 */
@Composable
fun FondoMarino(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(modifier.fillMaxSize().background(BrumaMarina)) {
        Canvas(Modifier.fillMaxSize()) {
            val tile = 180.dp.toPx()
            val trazo = Stroke(width = 1.6.dp.toPx())
            var y = 0f
            var fila = 0
            while (y < size.height) {
                // Las filas impares se desplazan para que el patrón no se vea cuadriculado
                var x = if (fila % 2 == 0) 0f else -tile / 2
                while (x < size.width) {
                    translate(x, y) { dibujarMosaico(tile, trazo) }
                    x += tile
                }
                y += tile
                fila++
            }
        }
        content()
    }
}

/** Mismo fondo, pero como Modifier: se aplica a cualquier pantalla con una línea (ej: en un Scaffold). */
fun Modifier.fondoMarino(): Modifier = this.drawBehind {
    drawRect(BrumaMarina)
    val tile = 180.dp.toPx()
    val trazo = Stroke(width = 1.6.dp.toPx())
    var y = 0f
    var fila = 0
    while (y < size.height) {
        var x = if (fila % 2 == 0) 0f else -tile / 2
        while (x < size.width) {
            translate(x, y) { dibujarMosaico(tile, trazo) }
            x += tile
        }
        y += tile
        fila++
    }
}

private fun DrawScope.dibujarMosaico(t: Float, trazo: Stroke) {
    // Ola
    val ola = Path().apply {
        moveTo(t * 0.05f, t * 0.18f)
        quadraticBezierTo(t * 0.13f, t * 0.08f, t * 0.21f, t * 0.18f)
        quadraticBezierTo(t * 0.29f, t * 0.28f, t * 0.37f, t * 0.18f)
        quadraticBezierTo(t * 0.45f, t * 0.08f, t * 0.53f, t * 0.18f)
    }
    drawPath(ola, TrazoMarino, style = trazo)

    // Pez
    translate(t * 0.62f, t * 0.12f) {
        drawOval(TrazoMarino, topLeft = Offset.Zero, size = Size(t * 0.20f, t * 0.10f), style = trazo)
        val cola = Path().apply {
            moveTo(t * 0.20f, t * 0.05f)
            lineTo(t * 0.28f, 0f)
            lineTo(t * 0.28f, t * 0.10f)
            close()
        }
        drawPath(cola, TrazoMarino, style = trazo)
        drawCircle(TrazoMarino, radius = t * 0.012f, center = Offset(t * 0.05f, t * 0.04f))
    }

    // Chorito (mejillón): óvalo alargado e inclinado con una línea al centro
    translate(t * 0.12f, t * 0.45f) {
        rotate(-35f, pivot = Offset(t * 0.08f, t * 0.12f)) {
            drawOval(TrazoMarino, topLeft = Offset.Zero, size = Size(t * 0.14f, t * 0.26f), style = trazo)
            drawLine(TrazoMarino, Offset(t * 0.07f, t * 0.02f), Offset(t * 0.07f, t * 0.24f), strokeWidth = trazo.width)
        }
    }

    // Burbujas
    drawCircle(TrazoMarino, radius = t * 0.035f, center = Offset(t * 0.55f, t * 0.50f), style = trazo)
    drawCircle(TrazoMarino, radius = t * 0.022f, center = Offset(t * 0.60f, t * 0.40f), style = trazo)
    drawCircle(TrazoMarino, radius = t * 0.014f, center = Offset(t * 0.63f, t * 0.33f), style = trazo)

    // Estrella de mar (5 puntas)
    val cx = t * 0.80f
    val cy = t * 0.62f
    val estrella = Path()
    for (i in 0 until 10) {
        val radio = if (i % 2 == 0) t * 0.08f else t * 0.035f
        val ang = Math.toRadians(-90.0 + i * 36.0)
        val px = cx + (radio * Math.cos(ang)).toFloat()
        val py = cy + (radio * Math.sin(ang)).toFloat()
        if (i == 0) estrella.moveTo(px, py) else estrella.lineTo(px, py)
    }
    estrella.close()
    drawPath(estrella, TrazoMarino, style = trazo)

    // Ola pequeña abajo
    val ola2 = Path().apply {
        moveTo(t * 0.30f, t * 0.88f)
        quadraticBezierTo(t * 0.36f, t * 0.81f, t * 0.42f, t * 0.88f)
        quadraticBezierTo(t * 0.48f, t * 0.95f, t * 0.54f, t * 0.88f)
    }
    drawPath(ola2, TrazoMarino, style = trazo)
}
