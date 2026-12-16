package com.example.doki_doki.repository

import com.example.doki_doki.model.CenamadDao
import com.example.doki_doki.model.Proyecto
import com.example.doki_doki.model.Publicacion
import com.example.doki_doki.model.RegistroTerreno
import com.example.doki_doki.model.TransferenciaTecnologica
import com.example.doki_doki.network.RetrofitClient
import com.example.doki_doki.network.XanoApiService
import kotlin.math.roundToInt

// intermediario para proyectos (Xano + respaldo Room), publicaciones, transferencia y terreno
class CenamadRepository(
    private val cenamadDao: CenamadDao,
    private val apiService: XanoApiService = RetrofitClient.apiService
) {

    // consulta proyectos en Xano y usa Room como respaldo si no hay internet
    suspend fun obtenerProyectos(): List<Proyecto> {
        return try {
            val remotos = apiService.getProyectos().map { proyecto ->
                val avanceSeguro = when {
                    proyecto.estado.equals("Finalizado", ignoreCase = true) ||
                        proyecto.estado.equals("Terminado", ignoreCase = true) -> 100
                    proyecto.avance in 1..100 -> proyecto.avance
                    else -> 65
                }
                proyecto.copy(
                    avance = avanceSeguro,
                    codigoAnid = if (proyecto.codigoAnid.isNullOrBlank()) "ANID-P${proyecto.id}" else proyecto.codigoAnid
                )
            }
            remotos.ifEmpty { cenamadDao.obtenerProyectos() }
        } catch (e: Exception) {
            cenamadDao.obtenerProyectos()
        }
    }

    suspend fun obtenerPublicaciones(): List<Publicacion> = cenamadDao.obtenerPublicaciones()

    suspend fun obtenerTransferencias(): List<TransferenciaTecnologica> = cenamadDao.obtenerTransferencias()

    suspend fun obtenerRegistrosTerreno(): List<RegistroTerreno> = cenamadDao.obtenerRegistrosTerreno()

    suspend fun guardarRegistroTerreno(registro: RegistroTerreno) {
        cenamadDao.insertarRegistroTerreno(registro)
    }

    // estima toneladas de CO2 capturadas en la madera y evitadas frente al hormigón por m2
    fun calcularCarbono(metrosCuadrados: Double): Pair<Double, Double> {
        val capturado = ((metrosCuadrados * 0.18) * 10.0).roundToInt() / 10.0
        val evitado = ((metrosCuadrados * 0.24) * 10.0).roundToInt() / 10.0
        return Pair(capturado, evitado)
    }
}
