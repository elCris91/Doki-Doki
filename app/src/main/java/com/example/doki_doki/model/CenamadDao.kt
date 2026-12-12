package com.example.doki_doki.model

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface CenamadDao {

    // lista los proyectos guardados localmente en Room
    @Query("SELECT * FROM proyectos ORDER BY anio DESC")
    suspend fun obtenerProyectos(): List<Proyecto>

    // lista las publicaciones científicas ordenadas por año
    @Query("SELECT * FROM publicaciones ORDER BY anio DESC")
    suspend fun obtenerPublicaciones(): List<Publicacion>

    // lista las tecnologías de transferencia ordenadas por nivel TRL
    @Query("SELECT * FROM transferencias ORDER BY nivelTrl DESC")
    suspend fun obtenerTransferencias(): List<TransferenciaTecnologica>

    // registros guardados sin conexión desde la bitácora en terreno
    @Query("SELECT * FROM registros_terreno ORDER BY id DESC")
    suspend fun obtenerRegistrosTerreno(): List<RegistroTerreno>

    @Insert
    suspend fun insertarRegistroTerreno(registro: RegistroTerreno)
}
