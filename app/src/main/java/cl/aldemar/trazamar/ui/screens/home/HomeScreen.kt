@file:OptIn(ExperimentalMaterial3Api::class)

package cl.aldemar.trazamar.ui.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.aldemar.trazamar.R
import cl.aldemar.trazamar.data.session.SesionUsuario
import cl.aldemar.trazamar.ui.theme.*
import cl.aldemar.trazamar.ui.components.FondoMarino
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.text.style.TextOverflow

private data class Acceso(val titulo: String, val descripcion: String, val icono: ImageVector, val color: Color, val onClick: () -> Unit)

private val ROL_LABEL = mapOf(
    "admin" to "Administrador",
    "operador" to "Operador de muestreo",
    "supervisor" to "Supervisor técnico",
    "analista" to "Analista de reportes",
)

@Composable
fun HomeScreen(
    sesion: SesionUsuario,
    onNuevaMuestra: () -> Unit,
    onHistorial: () -> Unit,
    onResumen: () -> Unit = {},
    onAdminUsuarios: () -> Unit,
    onAdminCatalogos: () -> Unit,
    onCerrarSesion: () -> Unit,
) {
    val accesos = buildList {
        when (sesion.rol) {
            "operador" -> {
                add(Acceso("Nueva muestra", "Registrar muestreo en terreno", Icons.Default.AddAPhoto, BayPrimary, onNuevaMuestra))
                add(Acceso("Mi historial", "Ver mis muestras y su estado", Icons.Default.History, KelpSecondary, onHistorial))
                add(Acceso("Resumen", "Indicadores de mis muestras", Icons.Default.PieChart, Amber, onResumen))
            }
            "supervisor" -> {
                add(Acceso("Revisión técnica", "Validar u observar muestras", Icons.Default.FactCheck, Amber, onHistorial))
                add(Acceso("Historial completo", "Trazabilidad por centro/tren/línea", Icons.Default.History, KelpSecondary, onHistorial))
                add(Acceso("Resumen", "Indicadores generales de muestras", Icons.Default.PieChart, BayPrimary, onResumen))
            }
            "analista" -> {
                add(Acceso("Historial y reportes", "Filtrar y analizar", Icons.Default.QueryStats, KelpSecondary, onHistorial))
                add(Acceso("Resumen general", "Métricas y densidades", Icons.Default.PieChart, BayPrimary, onResumen))
            }
            "admin" -> {
                add(Acceso("Cuentas de usuario", "Crear y administrar roles", Icons.Default.ManageAccounts, BayPrimary, onAdminUsuarios))
                add(Acceso("Centros / trenes / líneas", "Administrar catálogos", Icons.Default.Category, KelpSecondary, onAdminCatalogos))
                add(Acceso("Historial general", "Ver todas las muestras", Icons.Default.History, Amber, onHistorial))
                add(Acceso("Resumen de indicadores", "Totales y sincronización", Icons.Default.PieChart, BayPrimary, onResumen))
            }
        }
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.logo),
                            contentDescription = "Logo TrazaMar",
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("TrazaMar", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = onCerrarSesion) {
                        Icon(Icons.Default.Logout, contentDescription = "Cerrar sesión", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BayPrimary),
            )
        }
    ) { padding ->
        // Fondo con dibujos de mar; el contenido va encima en tarjetas blancas bien definidas
        FondoMarino(Modifier.padding(padding)) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Usuario en sesión
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(shape = CircleShape, color = KelpSecondary, modifier = Modifier.size(42.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    sesion.nombreCompleto?.firstOrNull()?.toString() ?: "?",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(sesion.nombreCompleto ?: "", fontWeight = FontWeight.Bold, color = Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(ROL_LABEL[sesion.rol] ?: sesion.rol ?: "", color = InkMuted, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                TarjetaClimaMarino()

                Text(
                    "¿Qué necesitas hacer hoy?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Ink,
                    modifier = Modifier.padding(top = 4.dp),
                )

                // Accesos en formato LISTA: cada tarjeta ocupa todo el ancho y entre todas
                // se reparten el alto disponible (weight), así no queda espacio vacío abajo
                Column(
                    Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    accesos.forEach { acceso -> TarjetaAcceso(acceso, Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun TarjetaAcceso(acceso: Acceso, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, acceso.color.copy(alpha = 0.30f)),
        onClick = acceso.onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 72.dp),
    ) {
        Row(
            Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(shape = CircleShape, color = acceso.color.copy(alpha = 0.15f), modifier = Modifier.size(56.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(acceso.icono, contentDescription = null, tint = acceso.color, modifier = Modifier.size(30.dp))
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(acceso.titulo, fontWeight = FontWeight.Bold, color = Ink, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(acceso.descripcion, color = InkMuted, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = InkMuted)
        }
    }
}

/**
 * Tarjeta de la API EXTERNA Open-Meteo Marine.
 * Muestra la temperatura del mar y la altura de ola ESTIMADAS (referenciales, no medición del centro).
 */
@Composable
private fun TarjetaClimaMarino(vm: ClimaMarinoViewModel = viewModel()) {
    val estado by vm.uiState.collectAsState()
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = BayPrimary,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Waves, contentDescription = null, tint = Color.White)
                Spacer(Modifier.width(8.dp))
                Text("Condiciones marinas · Seno de Reloncaví", color = Color.White, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(8.dp))
            when {
                estado.cargando -> LinearProgressIndicator(Modifier.fillMaxWidth(), color = Color.White)
                estado.clima != null -> {
                    val c = estado.clima!!
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        Column {
                            Text("${c.temperaturaMar ?: "—"} °C", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Text("Temperatura del mar", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
                        }
                        Column {
                            Text("${c.alturaOla ?: "—"} m", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Text("Altura de ola", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text("Dato estimado Open-Meteo · ${c.fechaHora} · referencial, no es medición del centro",
                        color = Color.White.copy(alpha = 0.75f), style = MaterialTheme.typography.labelSmall)
                }
                else -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(estado.error ?: "Sin datos", color = Color.White, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    TextButton(onClick = { vm.cargar() }) { Text("Reintentar", color = Color.White) }
                }
            }
        }
    }
}
