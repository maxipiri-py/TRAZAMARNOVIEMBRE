@file:OptIn(ExperimentalMaterial3Api::class)

package cl.aldemar.trazamar.ui.screens.nuevamuestra

import cl.aldemar.trazamar.ui.components.fondoMarino
import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import cl.aldemar.trazamar.ui.components.TrazaMarTopBar
import cl.aldemar.trazamar.ui.theme.*
import cl.aldemar.trazamar.util.Reglas
import java.io.File
import java.text.SimpleDateFormat
import java.util.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.filled.Image

@Composable
fun NuevaMuestraScreen(
    onFinalizado: () -> Unit,
    onVolverHome: () -> Unit,
    viewModel: NuevaMuestraViewModel = viewModel(),
) {
    val estado by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(estado.enviadaConExito) {
        if (estado.enviadaConExito) onFinalizado()
    }

    Scaffold(
        topBar = {
            TrazaMarTopBar(
                titulo = "Nueva muestra",
                subtitulo = tituloPaso(estado.paso),
                alVolver = { if (estado.paso == PasoRegistro.FORMULARIO) onVolverHome() else viewModel.volverPaso() },
            )
        },
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        modifier = androidx.compose.ui.Modifier.fondoMarino(),
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            IndicadorPasos(estado.paso)

            if (estado.error != null) {
                Surface(color = ErrorSoft, modifier = Modifier.fillMaxWidth().padding(16.dp, 4.dp)) {
                    Text(estado.error!!, color = ErrorRed, modifier = Modifier.padding(10.dp))
                }
            }

            Box(Modifier.weight(1f)) {
                when (estado.paso) {
                    PasoRegistro.FORMULARIO -> PasoFormulario(estado, viewModel)
                    PasoRegistro.FOTOGRAFIA -> PasoFotografia(estado, viewModel, context)
                    PasoRegistro.CONTEO -> PasoConteo(estado, viewModel)
                    PasoRegistro.RESUMEN -> PasoResumen(estado, viewModel)
                }
            }
        }
    }
}

private fun tituloPaso(paso: PasoRegistro) = when (paso) {
    PasoRegistro.FORMULARIO -> "Paso 1 de 4 · Datos de trazabilidad"
    PasoRegistro.FOTOGRAFIA -> "Paso 2 de 4 · Evidencia fotográfica"
    PasoRegistro.CONTEO -> "Paso 3 de 4 · Conteo y mediciones"
    PasoRegistro.RESUMEN -> "Paso 4 de 4 · Resumen y envío"
}

@Composable
private fun IndicadorPasos(pasoActual: PasoRegistro) {
    val pasos = PasoRegistro.entries
    Row(Modifier.fillMaxWidth().padding(20.dp, 12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        pasos.forEach { paso ->
            val activo = paso.ordinal <= pasoActual.ordinal
            Box(
                Modifier
                    .weight(1f)
                    .height(4.dp)
                    .background(if (activo) KelpSecondary else LineSubtle, RoundedCornerShape(2.dp))
            )
        }
    }
}

// ---------------------------------------------------------------------------
// PASO 1: Formulario de trazabilidad
// ---------------------------------------------------------------------------
@Composable
private fun PasoFormulario(estado: NuevaMuestraUiState, vm: NuevaMuestraViewModel) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        if (estado.cargandoCatalogos) {
            Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            return@Column
        }

        SelectorDesplegable(
            etiqueta = "Centro de cultivo",
            opciones = estado.centros.map { it.id to it.nombre },
            seleccionId = estado.centroId,
            onSeleccionar = vm::seleccionarCentro,
        )
        Spacer(Modifier.height(14.dp))
        SelectorDesplegable(
            etiqueta = "Tren",
            opciones = estado.centroSeleccionado?.trenes?.map { it.id to it.nombre } ?: emptyList(),
            seleccionId = estado.trenId,
            onSeleccionar = vm::seleccionarTren,
            habilitado = estado.centroId != null,
        )
        Spacer(Modifier.height(14.dp))
        SelectorDesplegable(
            etiqueta = "Línea",
            opciones = estado.trenSeleccionado?.lineas?.map { it.id to it.nombre } ?: emptyList(),
            seleccionId = estado.lineaId,
            onSeleccionar = vm::seleccionarLinea,
            habilitado = estado.trenId != null,
        )

        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(
                value = estado.fecha,
                onValueChange = {},
                readOnly = true,
                enabled = false,
                label = { Text("Fecha (Red)") },
                trailingIcon = { Icon(Icons.Default.Lock, contentDescription = "No editable", tint = InkMuted) },
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = Ink,
                    disabledBorderColor = LineSubtle,
                    disabledLabelColor = InkMuted,
                    disabledContainerColor = BaySoft.copy(alpha = 0.25f),
                ),
            )
            OutlinedTextField(
                value = estado.hora,
                onValueChange = {},
                readOnly = true,
                enabled = false,
                label = { Text("Hora (Red)") },
                trailingIcon = { Icon(Icons.Default.Lock, contentDescription = "No editable", tint = InkMuted) },
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = Ink,
                    disabledBorderColor = LineSubtle,
                    disabledLabelColor = InkMuted,
                    disabledContainerColor = BaySoft.copy(alpha = 0.25f),
                ),
            )
        }
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Schedule,
                contentDescription = null,
                tint = KelpSecondary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (estado.cargandoFechaRed) "Obteniendo timestamp de red..." else "Fecha y hora obtenidas automáticamente por red",
                style = MaterialTheme.typography.labelSmall,
                color = InkMuted
            )
        }

        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            estado.tramoMetros, vm::onTramoChange,
            label = { Text("Tramo muestreado (metros)") },
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(28.dp))
        Button(
            onClick = { if (vm.validarFormularioYAvanzar()) vm.crearBorrador() },
            enabled = !estado.guardando,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BayPrimary),
        ) {
            if (estado.guardando) CircularProgressIndicator(Modifier.size(20.dp), color = androidx.compose.ui.graphics.Color.White, strokeWidth = 2.dp)
            else Text("Continuar a fotografía", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun SelectorDesplegable(
    etiqueta: String,
    opciones: List<Pair<Int, String>>,
    seleccionId: Int?,
    onSeleccionar: (Int) -> Unit,
    habilitado: Boolean = true,
) {
    var expandido by remember { mutableStateOf(false) }
    val textoSeleccion = opciones.find { it.first == seleccionId }?.second ?: ""

    ExposedDropdownMenuBox(expanded = expandido && habilitado, onExpandedChange = { if (habilitado) expandido = it }) {
        OutlinedTextField(
            value = textoSeleccion,
            onValueChange = {},
            readOnly = true,
            enabled = habilitado,
            label = { Text(etiqueta) },
            modifier = Modifier.fillMaxWidth().menuAnchor(),
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
        )
        ExposedDropdownMenu(expanded = expandido && habilitado, onDismissRequest = { expandido = false }) {
            opciones.forEach { (id, nombre) ->
                DropdownMenuItem(text = { Text(nombre) }, onClick = { onSeleccionar(id); expandido = false })
            }
        }
    }
}

// ---------------------------------------------------------------------------
// PASO 2: Fotografía (cámara o galería)
// ---------------------------------------------------------------------------
@Composable
private fun PasoFotografia(estado: NuevaMuestraUiState, vm: NuevaMuestraViewModel, context: Context) {
    var rutaArchivoTemporal by rememberSaveable { mutableStateOf<String?>(null) }
    var mostrarDialogoRationale by remember { mutableStateOf(false) }
    var mostrarDialogoAjustes by remember { mutableStateOf(false) }

    val activity = remember(context) { context.findActivity() }

    val lanzadorCamara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { exito ->
        val ruta = rutaArchivoTemporal
        if (exito && ruta != null) vm.fotoCapturada(ruta)
    }

    fun intentarAbrirCamara() {
        try {
            val archivo = crearArchivoTemporal(context)
            rutaArchivoTemporal = archivo.absolutePath
            val uri = FileProvider.getUriForFile(context, "cl.aldemar.trazamar.fileprovider", archivo)
            lanzadorCamara.launch(uri)
        } catch (_: SecurityException) {
            vm.mostrarError("Se requiere el permiso de cámara para tomar la fotografía.")
        } catch (_: ActivityNotFoundException) {
            vm.mostrarError("No se encontró una aplicación de cámara disponible en el dispositivo.")
        }
    }

    val lanzadorPermisoCamara = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            vm.limpiarError()
            intentarAbrirCamara()
        } else {
            val debeMostrarExplicacion = activity != null &&
                ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.CAMERA)
            if (!debeMostrarExplicacion) {
                mostrarDialogoAjustes = true
            } else {
                vm.mostrarError("El permiso de cámara es necesario para capturar la fotografía de la muestra.")
            }
        }
    }

    fun solicitarPermisoOAbrirCamara() {
        val permiso = Manifest.permission.CAMERA
        val tienePermiso = ContextCompat.checkSelfPermission(context, permiso) == PackageManager.PERMISSION_GRANTED
        when {
            tienePermiso -> {
                vm.limpiarError()
                intentarAbrirCamara()
            }
            activity != null && ActivityCompat.shouldShowRequestPermissionRationale(activity, permiso) -> {
                mostrarDialogoRationale = true
            }
            else -> {
                lanzadorPermisoCamara.launch(permiso)
            }
        }
    }

    val lanzadorGaleria = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val archivo = copiarUriAArchivo(context, uri)
            if (archivo != null) vm.fotoCapturada(archivo.absolutePath)
            else vm.mostrarError("No se pudo cargar la imagen seleccionada.")
        }
    }

    if (mostrarDialogoRationale) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoRationale = false },
            title = { Text("Permiso de cámara requerido") },
            text = {
                Text("TrazaMar necesita acceso a la cámara para tomar la fotografía de evidencia de la muestra.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        mostrarDialogoRationale = false
                        lanzadorPermisoCamara.launch(Manifest.permission.CAMERA)
                    }
                ) {
                    Text("Continuar")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoRationale = false }) {
                    Text("Cancelar")
                }
            },
        )
    }

    if (mostrarDialogoAjustes) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoAjustes = false },
            title = { Text("Permiso de cámara denegado") },
            text = {
                Text("El permiso de cámara fue denegado permanentemente. Habilítalo en los ajustes de la aplicación para usar la cámara.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        mostrarDialogoAjustes = false
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        context.startActivity(intent)
                    }
                ) {
                    Text("Ir a Ajustes")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoAjustes = false }) {
                    Text("Cancelar")
                }
            },
        )
    }

    Column(Modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = BaySoft,
            modifier = Modifier.fillMaxWidth().height(260.dp),
        ) {
            if (estado.fotoPath != null) {
                AsyncImage(
                    model = File(estado.fotoPath),
                    contentDescription = "Evidencia de la muestra",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null, tint = BayPrimary, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("Aún no hay fotografía", color = InkMuted)
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = { solicitarPermisoOAbrirCamara() },
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Default.CameraAlt, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Cámara")
            }
            OutlinedButton(
                onClick = {
                    lanzadorGaleria.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Filled.Image, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Galería")
            }
        }

        Spacer(Modifier.weight(1f))

        Button(
            onClick = vm::avanzarAConteo,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BayPrimary),
        ) {
            Text("Continuar al conteo", fontWeight = FontWeight.Bold)
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun crearArchivoTemporal(context: Context): File {
    val carpeta = File(context.cacheDir, "fotos").apply { mkdirs() }
    val nombre = "muestra_" + SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date()) + ".jpg"
    return File(carpeta, nombre)
}

private fun copiarUriAArchivo(context: Context, uri: Uri): File? {
    return try {
        val destino = crearArchivoTemporal(context)
        context.contentResolver.openInputStream(uri)?.use { input ->
            destino.outputStream().use { output -> input.copyTo(output) }
        }
        destino
    } catch (e: Exception) {
        null
    }
}

// ---------------------------------------------------------------------------
// PASO 3: Conteo y mediciones
// ---------------------------------------------------------------------------
@Composable
private fun PasoConteo(estado: NuevaMuestraUiState, vm: NuevaMuestraViewModel) {
    val tramoM = estado.tramoMetros.toDoubleOrNull() ?: 1.0
    val conteoInt = estado.conteoIndividuos.toIntOrNull() ?: 0
    val densidadCalc = Reglas.densidad(conteoInt, tramoM)

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        OutlinedTextField(
            estado.conteoIndividuos, vm::onConteoChange,
            label = { Text("Conteo de individuos *") },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = { vm.sumarConteo(1) }) { Text("+1") }
            OutlinedButton(onClick = { vm.sumarConteo(10) }) { Text("+10") }
            OutlinedButton(onClick = { vm.sumarConteo(50) }) { Text("+50") }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Densidad estimada: ${"%.1f".format(Locale.US, densidadCalc)} ind/m",
            style = MaterialTheme.typography.bodyMedium,
            color = KelpSecondary,
            fontWeight = FontWeight.Bold,
        )

        Spacer(Modifier.height(16.dp))
        Text("Calibre (opcional, en mm)", style = MaterialTheme.typography.titleMedium, color = Ink)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(estado.calibreMin, vm::onCalibreMin, label = { Text("Mín") }, modifier = Modifier.weight(1f))
            OutlinedTextField(estado.calibrePromedio, vm::onCalibreProm, label = { Text("Prom") }, modifier = Modifier.weight(1f))
            OutlinedTextField(estado.calibreMax, vm::onCalibreMax, label = { Text("Máx") }, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            estado.pesoMuestra, vm::onPeso,
            label = { Text("Peso de la muestra (kg, opcional)") },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            estado.observaciones, vm::onObservaciones,
            label = { Text("Observaciones") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = vm::avanzarAResumen,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BayPrimary),
        ) {
            Text("Ver resumen", fontWeight = FontWeight.Bold)
        }
    }
}

// ---------------------------------------------------------------------------
// PASO 4: Resumen y envío
// ---------------------------------------------------------------------------
@Composable
private fun PasoResumen(estado: NuevaMuestraUiState, vm: NuevaMuestraViewModel) {
    val tramoM = estado.tramoMetros.toDoubleOrNull() ?: 1.0
    val conteoInt = estado.conteoIndividuos.toIntOrNull() ?: 0
    val densidadCalc = Reglas.densidad(conteoInt, tramoM)

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Surface(shape = RoundedCornerShape(16.dp), color = androidx.compose.ui.graphics.Color.White, tonalElevation = 1.dp) {
            Column(Modifier.padding(18.dp)) {
                FilaResumen("Centro", estado.centroSeleccionado?.nombre ?: "—")
                FilaResumen("Tren / Línea", "${estado.trenSeleccionado?.nombre ?: "—"} / ${estado.lineaSeleccionada?.nombre ?: "—"}")
                FilaResumen("Fecha / Hora", "${estado.fecha} ${estado.hora}")
                FilaResumen("Tramo", if (estado.tramoMetros.isBlank()) "—" else "${estado.tramoMetros} m")
                FilaResumen("Conteo", "${estado.conteoIndividuos} individuos")
                FilaResumen("Densidad calculada", "${"%.1f".format(Locale.US, densidadCalc)} ind/m")
                FilaResumen("Calibre (mín/prom/máx)", "${estado.calibreMin.ifBlank { "—" }} / ${estado.calibrePromedio.ifBlank { "—" }} / ${estado.calibreMax.ifBlank { "—" }}")
                FilaResumen("Peso muestra", if (estado.pesoMuestra.isBlank()) "—" else "${estado.pesoMuestra} kg")
                FilaResumen("Observaciones", estado.observaciones.ifBlank { "—" })
                FilaResumen("Fotografía", if (estado.fotoPath != null) "Adjunta ✓" else "Sin adjuntar")
            }
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = vm::confirmarYEnviar,
            enabled = !estado.guardando,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = KelpSecondary),
        ) {
            if (estado.guardando) {
                CircularProgressIndicator(Modifier.size(20.dp), color = androidx.compose.ui.graphics.Color.White, strokeWidth = 2.dp)
            } else {
                Icon(Icons.Default.CheckCircle, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Enviar a revisión", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun FilaResumen(etiqueta: String, valor: String) {
    Column(Modifier.padding(vertical = 6.dp)) {
        Text(etiqueta, color = InkMuted, style = MaterialTheme.typography.labelMedium)
        Text(valor, color = Ink, style = MaterialTheme.typography.bodyLarge)
    }
    Divider(color = LineSubtle)
}
