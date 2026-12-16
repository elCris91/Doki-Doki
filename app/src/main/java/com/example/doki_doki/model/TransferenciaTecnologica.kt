package com.example.doki_doki.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// tabla de transferencia tecnológica: patentes, licencias y pilotos con su nivel TRL (1 a 9)
@Entity(tableName = "transferencias")
data class TransferenciaTecnologica(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val tipo: String,
    val linea: String,
    val nivelTrl: Int,
    val aliadoIndustrial: String,
    val estado: String,
    val impacto: String
)
