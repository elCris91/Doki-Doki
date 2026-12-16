package com.example.doki_doki.ui

import android.Manifest
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.example.doki_doki.viewmodel.TerrenoViewModel
import java.io.File

// herramientas exclusivas para el celular: bitácora offline con cámara y calculadora de carbono
@Composable
fun TerrenoScreen(
    viewModel: TerrenoViewModel,
    correoUsuario: String
) {
    val estado by viewModel.estado.collectAsState()
    val context = LocalContext.current
    var fotoUri by remember { mutableStateOf<Uri?>(null) }
    var archivoTemporal by remember { mutableStateOf<File?>(null) }

    // mismo flujo de cámara con FileProvider usado en PerfilUsuarioScreen
    val tomarFotoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { exito ->
        if (exito && archivoTemporal != null) {
            viewModel.alCapturarFoto(archivoTemporal!!.name)
        }
    }

    val permisoCamaraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            val archivo = File.createTempFile("evidencia_terreno", ".jpg", context.cacheDir)
            val uri = FileProvider.getUriForFile(
                context,
                context.packageName + ".provider",
                archivo
            )
            archivoTemporal = archivo
            fotoUri = uri
            tomarFotoLauncher.launch(uri)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Herramientas de Terreno",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Bitácora", "Calculadora CO₂").forEach { nombre ->
                FilterChip(
                    selected = estado.seccion == nombre,
                    onClick = { viewModel.alCambiarSeccion(nombre) },
                    label = { Text(nombre) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (estado.seccion == "Bitácora") {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                item {
                    Text(
                        text = "Registra observaciones y fotos en obra o bosque sin depender de internet (se guarda en Room).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                item {
                    if (!estado.mostrarFormulario) {
                        Button(
                            onClick = viewModel::abrirFormulario,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Nuevo registro en terreno")
                        }
                    } else {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("Proyecto asociado:", fontWeight = FontWeight.SemiBold)
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    estado.proyectos.forEach { proyecto ->
                                        FilterChip(
                                            selected = estado.proyectoElegido == proyecto.titulo,
                                            onClick = { viewModel.alElegirProyecto(proyecto) },
                                            label = { Text(proyecto.titulo) }
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = estado.titulo,
                                    onValueChange = viewModel::alCambiarTitulo,
                                    label = { Text("Título de la muestra o ensayo") },
                                    isError = estado.errorTitulo != null,
                                    supportingText = { estado.errorTitulo?.let { Text(it) } },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = estado.ubicacion,
                                    onValueChange = viewModel::alCambiarUbicacion,
                                    label = { Text("Sector / Ubicación en terreno") },
                                    isError = estado.errorUbicacion != null,
                                    supportingText = { estado.errorUbicacion?.let { Text(it) } },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = estado.observacion,
                                    onValueChange = viewModel::alCambiarObservacion,
                                    label = { Text("Observación técnica") },
                                    isError = estado.errorObservacion != null,
                                    supportingText = { estado.errorObservacion?.let { Text(it) } },
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedButton(
                                    onClick = { permisoCamaraLauncher.launch(Manifest.permission.CAMERA) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.CameraAlt, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        if (estado.fotoRuta != null) "Foto adjunta (${estado.fotoRuta})"
                                        else "Tomar foto de evidencia"
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(onClick = viewModel::cerrarFormulario) {
                                        Text("Cancelar")
                                    }
                                    Button(onClick = { viewModel.guardarRegistro(correoUsuario) }) {
                                        Text("Guardar offline")
                                    }
                                }
                            }
                        }
                    }
                }

                items(estado.registros, key = { it.id }) { reg ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = reg.linea,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = reg.titulo,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Proyecto: ${reg.proyectoTitulo}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = "Ubicación: ${reg.ubicacion}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(reg.observacion)
                            if (reg.fotoRuta != null) {
                                Text(
                                    text = "📷 Evidencia guardada: ${reg.fotoRuta}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // calculadora móvil para estimar captura de carbono en construcciones de madera
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Simulador de Carbono en Madera",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Calcula en terreno o reuniones cuánto CO₂ almacena una obra en madera frente al hormigón.",
                            style = MaterialTheme.typography.bodySmall
                        )

                        OutlinedTextField(
                            value = estado.metrosInput,
                            onValueChange = viewModel::alCambiarMetros,
                            label = { Text("Superficie construida (m²)") },
                            isError = estado.errorMetros != null,
                            supportingText = { estado.errorMetros?.let { Text(it) } },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                val totalBeneficio = estado.co2CapturadoTon + estado.co2EvitadoTon
                val maximo = maxOf(estado.co2EvitadoTon, 1.0)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Resultado ambiental estimado", style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = "${"%.1f".format(totalBeneficio)} ton de CO₂",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Text("CO₂ almacenado en la madera: ${estado.co2CapturadoTon} ton")
                        LinearProgressIndicator(
                            progress = { (estado.co2CapturadoTon / maximo).toFloat().coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text("CO₂ evitado frente a hormigón: ${estado.co2EvitadoTon} ton")
                        LinearProgressIndicator(
                            progress = { 1f },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Button(
                            onClick = {
                                val resumen = "Simulación CENAMAD (${estado.metrosInput} m² en madera): " +
                                    "${estado.co2CapturadoTon} ton CO₂ almacenadas y " +
                                    "${estado.co2EvitadoTon} ton CO₂ evitadas vs hormigón."
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, resumen)
                                }
                                context.startActivity(Intent.createChooser(intent, "Compartir cálculo"))
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Compartir resultado")
                        }
                    }
                }
            }
        }
    }
}
