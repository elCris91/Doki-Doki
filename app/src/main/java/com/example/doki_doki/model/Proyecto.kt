package com.example.doki_doki.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// tabla de proyectos, el estado puede ser en curso o finalizado
// avance va de 0 a 100 y codigoAnid identifica el proyecto dentro del centro
@Entity(tableName = "proyectos")
data class Proyecto(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val titulo: String,
    val descripcion: String,
    val linea: String,
    val anio: Int,
    val estado: String,
    val avance: Int = 100,
    val codigoAnid: String = ""
)