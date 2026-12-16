package com.example.doki_doki.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.doki_doki.model.InvestigacionEstado
import com.example.doki_doki.viewmodel.InvestigacionViewModel
import kotlin.math.roundToInt

// pantalla del quehacer de CENAMAD: indicadores, proyectos, publicaciones y transferencia
@Composable
fun InvestigacionScreen(viewModel: InvestigacionViewModel) {
    val estado by viewModel.estado.collectAsState()
    val secciones = listOf("Indicadores", "Proyectos", "Publicaciones", "Transferencia")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Quehacer CENAMAD",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))

        // chips para elegir qué área del centro consultar
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            secciones.forEach { nombre ->
                FilterChip(
                    selected = estado.seccion == nombre,
                    onClick = { viewModel.alCambiarSeccion(nombre) },
                    label = { Text(nombre) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (estado.cargando) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (estado.seccion == "Indicadores") {
            VistaIndicadores(estado = estado)
        } else {
            // buscador y filtro por línea igual que en la pantalla de investigadores
            OutlinedTextField(
                value = estado.busqueda,
                onValueChange = viewModel::alCambiarBusqueda,
                label = { Text("Buscar en ${estado.seccion.lowercase()}") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = estado.lineaSeleccionada == null,
                    onClick = { viewModel.alSeleccionarLinea(null) },
                    label = { Text("Todas") }
                )
                estado.lineas.forEach { linea ->
                    FilterChip(
                        selected = estado.lineaSeleccionada == linea,
                        onClick = { viewModel.alSeleccionarLinea(linea) },
                        label = { Text(linea) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            when (estado.seccion) {
                "Proyectos" -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(estado.proyectosFiltrados, key = { it.id }) { proyecto ->
                            Card(
                                onClick = { viewModel.abrirProyecto(proyecto) },
                                modifier = Modifier.fillMaxWidth(),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "${proyecto.codigoAnid} · ${proyecto.estado} (${proyecto.anio})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Text(
                                        text = proyecto.titulo,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = proyecto.linea,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    LinearProgressIndicator(
                                        progress = { (proyecto.avance / 100f).coerceIn(0f, 1f) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Text(
                                        text = "Avance: ${proyecto.avance}%",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }

                "Publicaciones" -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(estado.publicacionesFiltradas, key = { it.id }) { pub ->
                            Card(
                                onClick = { viewModel.abrirPublicacion(pub) },
                                modifier = Modifier.fillMaxWidth(),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "${pub.indexacion} · ${pub.revista} (${pub.anio})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Text(
                                        text = pub.titulo,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = pub.autores,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(estado.transferenciasFiltradas, key = { it.id }) { tr ->
                            Card(
                                onClick = { viewModel.abrirTransferencia(tr) },
                                modifier = Modifier.fillMaxWidth(),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "${tr.tipo} · TRL ${tr.nivelTrl}/9",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.secondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = tr.nombre,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Aliado: ${tr.aliadoIndustrial}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    LinearProgressIndicator(
                                        progress = { (tr.nivelTrl / 9f).coerceIn(0f, 1f) },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // modales con el detalle completo al tocar cada tarjeta
    estado.proyectoSeleccionado?.let { proyecto ->
        AlertDialog(
            onDismissRequest = viewModel::cerrarProyecto,
            title = { Text(proyecto.titulo) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "${proyecto.linea} · ${proyecto.anio}",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Código: ${proyecto.codigoAnid}")
                    Text("Estado: ${proyecto.estado} (${proyecto.avance}% de avance)")
                    Text(proyecto.descripcion)
                }
            },
            confirmButton = {
                TextButton(onClick = viewModel::cerrarProyecto) { Text("Cerrar") }
            }
        )
    }

    estado.publicacionSeleccionada?.let { pub ->
        AlertDialog(
            onDismissRequest = viewModel::cerrarPublicacion,
            title = { Text(pub.titulo) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "${pub.revista} (${pub.anio}) · ${pub.indexacion}",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Autores: ${pub.autores}")
                    Text(pub.resumen)
                    Text("DOI: ${pub.doi}", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                TextButton(onClick = viewModel::cerrarPublicacion) { Text("Cerrar") }
            }
        )
    }

    estado.transferenciaSeleccionada?.let { tr ->
        AlertDialog(
            onDismissRequest = viewModel::cerrarTransferencia,
            title = { Text(tr.nombre) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "${tr.tipo} · Madurez TRL ${tr.nivelTrl}/9",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Aliado receptor: ${tr.aliadoIndustrial}")
                    Text("Estado: ${tr.estado}")
                    Text(tr.impacto)
                }
            },
            confirmButton = {
                TextButton(onClick = viewModel::cerrarTransferencia) { Text("Cerrar") }
            }
        )
    }
}

// resumen visual de indicadores y resultados por línea de investigación
@Composable
private fun VistaIndicadores(estado: InvestigacionEstado) {
    val enCurso = estado.proyectos.count { !it.estado.equals("Finalizado", ignoreCase = true) }
    val finalizados = estado.proyectos.count { it.estado.equals("Finalizado", ignoreCase = true) }
    val avancePromedio = if (estado.proyectos.isNotEmpty()) {
        estado.proyectos.map { it.avance }.average().roundToInt()
    } else 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Proyectos I+D", style = MaterialTheme.typography.labelLarge)
                    Text(
                        text = "${estado.proyectos.size}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text("$enCurso en curso · $finalizados fin.", style = MaterialTheme.typography.bodySmall)
                }
            }
            Card(
                modifier = Modifier.weight(1f),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Publicaciones", style = MaterialTheme.typography.labelLarge)
                    Text(
                        text = "${estado.publicaciones.size}",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text("Artículos WoS / Scopus", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Transferencia Tecnológica: ${estado.transferencias.size} iniciativas",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text("Avance promedio de proyectos del centro: $avancePromedio%")
                LinearProgressIndicator(
                    progress = { (avancePromedio / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // barras de visualización de resultados agrupados por cada línea de investigación
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Visualización de resultados por línea",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                val totalResultados = (
                    estado.proyectos.size + estado.publicaciones.size + estado.transferencias.size
                    ).coerceAtLeast(1)

                estado.lineas.forEach { linea ->
                    val cantProyectos = estado.proyectos.count { it.linea.equals(linea, ignoreCase = true) }
                    val cantPubs = estado.publicaciones.count { it.linea.equals(linea, ignoreCase = true) }
                    val cantTrans = estado.transferencias.count { it.linea.equals(linea, ignoreCase = true) }
                    val sumaLinea = cantProyectos + cantPubs + cantTrans

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "$linea ($sumaLinea resultados)",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "$cantProyectos proy. · $cantPubs publ. · $cantTrans transf.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LinearProgressIndicator(
                            progress = { (sumaLinea.toFloat() / totalResultados.toFloat()).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}
