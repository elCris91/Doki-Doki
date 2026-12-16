package com.example.doki_doki.model

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        Usuario::class,
        Investigador::class,
        Proyecto::class,
        InvestigadorProyecto::class,
        Publicacion::class,
        TransferenciaTecnologica::class,
        RegistroTerreno::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun investigadorDao(): InvestigadorDao
    abstract fun cenamadDao(): CenamadDao
}

// base de datos de la app, aca se registraran todas las tablas
