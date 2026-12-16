package com.example.doki_doki.model

// estado de la pantalla Quehacer CENAMAD (indicadores, proyectos, publicaciones y transferencia)
data class InvestigacionEstado(
    val seccion: String = "Indicadores",
    val busqueda: String = "",
    val lineaSeleccionada: String? = null,
    val lineas: List<String> = emptyList(),
    val proyectos: List<Proyecto> = emptyList(),
    val proyectosFiltrados: List<Proyecto> = emptyList(),
    val publicaciones: List<Publicacion> = emptyList(),
    val publicacionesFiltradas: List<Publicacion> = emptyList(),
    val transferencias: List<TransferenciaTecnologica> = emptyList(),
    val transferenciasFiltradas: List<TransferenciaTecnologica> = emptyList(),
    val proyectoSeleccionado: Proyecto? = null,
    val publicacionSeleccionada: Publicacion? = null,
    val transferenciaSeleccionada: TransferenciaTecnologica? = null,
    val cargando: Boolean = true
)
