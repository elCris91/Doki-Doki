package com.example.doki_doki.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.doki_doki.model.Proyecto
import com.example.doki_doki.model.RegistroTerreno
import com.example.doki_doki.model.TerrenoEstado
import com.example.doki_doki.repository.CenamadRepository
import com.example.doki_doki.repository.ValidadorFormulario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// lógica para guardar registros offline en terreno y simular captura de carbono en madera
class TerrenoViewModel(private val cenamadRepository: CenamadRepository) : ViewModel() {

    private val _estado = MutableStateFlow(TerrenoEstado())
    val estado: StateFlow<TerrenoEstado> = _estado.asStateFlow()

    init {
        cargarDatos()
    }

    private fun cargarDatos() {
        viewModelScope.launch {
            val registros = cenamadRepository.obtenerRegistrosTerreno()
            val proyectos = cenamadRepository.obtenerProyectos()
            val primero = proyectos.firstOrNull()
            _estado.update {
                it.copy(
                    registros = registros,
                    proyectos = proyectos,
                    proyectoElegido = primero?.titulo ?: "Proyecto general",
                    lineaElegida = primero?.linea ?: "Construcción en madera"
                )
            }
        }
    }

    fun alCambiarSeccion(seccion: String) = _estado.update { it.copy(seccion = seccion) }
    fun abrirFormulario() = _estado.update { it.copy(mostrarFormulario = true) }
    fun cerrarFormulario() = _estado.update { it.copy(mostrarFormulario = false) }

    fun alCambiarTitulo(v: String) = _estado.update { it.copy(titulo = v, errorTitulo = null) }
    fun alCambiarUbicacion(v: String) = _estado.update { it.copy(ubicacion = v, errorUbicacion = null) }
    fun alCambiarObservacion(v: String) = _estado.update { it.copy(observacion = v, errorObservacion = null) }
    fun alCapturarFoto(ruta: String?) = _estado.update { it.copy(fotoRuta = ruta) }

    fun alElegirProyecto(proyecto: Proyecto) {
        _estado.update { it.copy(proyectoElegido = proyecto.titulo, lineaElegida = proyecto.linea) }
    }

    fun guardarRegistro(autorCorreo: String = "demo@cenamad.cl") {
        val actual = _estado.value
        val errorTitulo = ValidadorFormulario.validarTituloTerreno(actual.titulo)
        val errorUbicacion = ValidadorFormulario.validarUbicacionTerreno(actual.ubicacion)
        val errorObservacion = ValidadorFormulario.validarObservacionTerreno(actual.observacion)

        if (errorTitulo != null || errorUbicacion != null || errorObservacion != null) {
            _estado.update {
                it.copy(
                    errorTitulo = errorTitulo,
                    errorUbicacion = errorUbicacion,
                    errorObservacion = errorObservacion
                )
            }
            return
        }

        val nuevo = RegistroTerreno(
            titulo = actual.titulo.trim(),
            proyectoTitulo = actual.proyectoElegido,
            linea = actual.lineaElegida,
            ubicacion = actual.ubicacion.trim(),
            observacion = actual.observacion.trim(),
            fotoRuta = actual.fotoRuta,
            fecha = "Registro local",
            autorCorreo = autorCorreo
        )

        viewModelScope.launch {
            cenamadRepository.guardarRegistroTerreno(nuevo)
            val actualizados = cenamadRepository.obtenerRegistrosTerreno()
            _estado.update {
                it.copy(
                    registros = actualizados,
                    mostrarFormulario = false,
                    titulo = "",
                    ubicacion = "",
                    observacion = "",
                    fotoRuta = null
                )
            }
        }
    }

    // recalcula las toneladas de CO2 cuando el usuario escribe los metros cuadrados
    fun alCambiarMetros(texto: String) {
        val error = ValidadorFormulario.validarMetrosCuadrados(texto)
        if (error != null) {
            _estado.update { it.copy(metrosInput = texto, errorMetros = error) }
            return
        }
        val metros = texto.replace(",", ".").toDouble()
        val (capturado, evitado) = cenamadRepository.calcularCarbono(metros)
        _estado.update {
            it.copy(
                metrosInput = texto,
                errorMetros = null,
                co2CapturadoTon = capturado,
                co2EvitadoTon = evitado
            )
        }
    }

    companion object {
        fun fabrica(cenamadRepository: CenamadRepository) = viewModelFactory {
            initializer { TerrenoViewModel(cenamadRepository) }
        }
    }
}
