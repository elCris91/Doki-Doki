package com.example.doki_doki.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// tabla para la bitácora en terreno, guarda hallazgos offline con cámara y coordenadas GPS
@Entity(tableName = "registros_terreno")
data class RegistroTerreno(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titulo: String,
    val proyectoTitulo: String,
    val linea: String,
    val ubicacion: String,
    val observacion: String,
    val fotoRuta: String? = null,
    val fecha: String,
    val autorCorreo: String
)
