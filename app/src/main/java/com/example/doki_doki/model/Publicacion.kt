package com.example.doki_doki.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// tabla de publicaciones científicas del centro (artículos WoS / Scopus)
@Entity(tableName = "publicaciones")
data class Publicacion(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titulo: String,
    val autores: String,
    val revista: String,
    val indexacion: String,
    val anio: Int,
    val linea: String,
    val doi: String,
    val resumen: String
)
