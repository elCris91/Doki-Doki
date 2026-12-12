package com.example.doki_doki.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.doki_doki.model.InvestigacionEstado
import com.example.doki_doki.model.Proyecto
import com.example.doki_doki.model.Publicacion
import com.example.doki_doki.model.TransferenciaTecnologica
import com.example.doki_doki.repository.CenamadRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// lógica para mostrar indicadores, proyectos, publicaciones y transferencia tecnológica
class InvestigacionViewModel(private val cenamadRepository: CenamadRepository) : ViewModel() {

    private val _estado = MutableStateFlow(InvestigacionEstado())
    val estado: StateFlow<InvestigacionEstado> = _estado.asStateFlow()

    init {
        cargarDatos()
    }

    private fun cargarDatos() {
        viewModelScope.launch {
            val proyectos = cenamadRepository.obtenerProyectos()
            val publicaciones = cenamadRepository.obtenerPublicaciones()
            val transferencias = cenamadRepository.obtenerTransferencias()

            val lineas = (proyectos.map { it.linea } + publicaciones.map { it.linea })
                .map { it.trim() }
                .distinctBy { it.lowercase() }

            _estado.update {
                it.copy(
                    lineas = lineas,
                    proyectos = proyectos,
                    proyectosFiltrados = proyectos,
                    publicaciones = publicaciones,
                    publicacionesFiltradas = publicaciones,
                    transferencias = transferencias,
                    transferenciasFiltradas = transferencias,
                    cargando = false
                )
            }
        }
    }

    fun alCambiarSeccion(nuevaSeccion: String) {
        _estado.update { it.copy(seccion = nuevaSeccion) }
    }

    fun alCambiarBusqueda(texto: String) {
        _estado.update { it.copy(busqueda = texto) }
        aplicarFiltros()
    }

    fun alSeleccionarLinea(linea: String?) {
        _estado.update { it.copy(lineaSeleccionada = linea) }
        aplicarFiltros()
    }

    // filtra las listas igual que en ListadoViewModel
    private fun aplicarFiltros() {
        _estado.update { actual ->
            val texto = actual.busqueda.trim()

            val proyFiltrados = actual.proyectos.filter { p ->
                val coincideLinea = actual.lineaSeleccionada == null ||
                    p.linea.equals(actual.lineaSeleccionada, ignoreCase = true)
                val coincideTexto = texto.isBlank() ||
                    p.titulo.contains(texto, ignoreCase = true)
                coincideLinea && coincideTexto
            }

            val pubFiltradas = actual.publicaciones.filter { pub ->
                val coincideLinea = actual.lineaSeleccionada == null ||
                    pub.linea.equals(actual.lineaSeleccionada, ignoreCase = true)
                val coincideTexto = texto.isBlank() ||
                    pub.titulo.contains(texto, ignoreCase = true) ||
                    pub.autores.contains(texto, ignoreCase = true)
                coincideLinea && coincideTexto
            }

            val transFiltradas = actual.transferencias.filter { tr ->
                val coincideLinea = actual.lineaSeleccionada == null ||
                    tr.linea.equals(actual.lineaSeleccionada, ignoreCase = true)
                val coincideTexto = texto.isBlank() ||
                    tr.nombre.contains(texto, ignoreCase = true) ||
                    tr.aliadoIndustrial.contains(texto, ignoreCase = true)
                coincideLinea && coincideTexto
            }

            actual.copy(
                proyectosFiltrados = proyFiltrados,
                publicacionesFiltradas = pubFiltradas,
                transferenciasFiltradas = transFiltradas
            )
        }
    }

    fun abrirProyecto(proyecto: Proyecto) = _estado.update { it.copy(proyectoSeleccionado = proyecto) }
    fun cerrarProyecto() = _estado.update { it.copy(proyectoSeleccionado = null) }

    fun abrirPublicacion(publicacion: Publicacion) = _estado.update { it.copy(publicacionSeleccionada = publicacion) }
    fun cerrarPublicacion() = _estado.update { it.copy(publicacionSeleccionada = null) }

    fun abrirTransferencia(tr: TransferenciaTecnologica) = _estado.update { it.copy(transferenciaSeleccionada = tr) }
    fun cerrarTransferencia() = _estado.update { it.copy(transferenciaSeleccionada = null) }

    companion object {
        fun fabrica(cenamadRepository: CenamadRepository) = viewModelFactory {
            initializer { InvestigacionViewModel(cenamadRepository) }
        }
    }
}
