package com.example.doki_doki.model

// estado de la pantalla Terreno (bitácora offline con cámara y calculadora de carbono)
data class TerrenoEstado(
    val seccion: String = "Bitácora",
    val registros: List<RegistroTerreno> = emptyList(),
    val proyectos: List<Proyecto> = emptyList(),
    val mostrarFormulario: Boolean = false,
    val titulo: String = "",
    val proyectoElegido: String = "",
    val lineaElegida: String = "Construcción en madera",
    val ubicacion: String = "",
    val observacion: String = "",
    val fotoRuta: String? = null,
    val errorTitulo: String? = null,
    val errorUbicacion: String? = null,
    val errorObservacion: String? = null,
    val metrosInput: String = "120",
    val errorMetros: String? = null,
    val co2CapturadoTon: Double = 21.6,
    val co2EvitadoTon: Double = 28.8
)
