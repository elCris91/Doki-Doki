package com.example.doki_doki

import com.example.doki_doki.model.Proyecto
import com.example.doki_doki.model.Publicacion
import com.example.doki_doki.model.TransferenciaTecnologica
import com.example.doki_doki.repository.CenamadRepository
import com.example.doki_doki.viewmodel.InvestigacionViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class InvestigacionViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun configurarDispatcher() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun limpiarDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun `carga proyectos publicaciones y transferencias y filtra por linea`() {
        val proyectos = listOf(
            Proyecto(1, "Edificios CLT", "Sismos", "Construcción en madera", 2025, "En curso", 75, "ANID-1"),
            Proyecto(2, "Adhesivos Lignina", "Tableros", "Biomateriales", 2023, "Finalizado", 100, "ANID-2")
        )
        val publicaciones = listOf(
            Publicacion(1, "Paper CLT", "Camila Rojas", "Eng Struct", "WoS Q1", 2025, "Construcción en madera", "doi1", "res"),
            Publicacion(2, "Paper Nanocelulosa", "Fernanda Silva", "Carb Pol", "WoS Q1", 2024, "Biomateriales", "doi2", "res")
        )
        val transferencias = listOf(
            TransferenciaTecnologica(1, "Vivienda DS49", "Licencia", "Construcción en madera", 9, "MINVU", "Transferida", "Impacto")
        )

        val repository = CenamadRepository(
            cenamadDao = FakeCenamadDao(proyectos, publicaciones, transferencias),
            apiService = FakeXanoApiService(proyectos = proyectos)
        )
        val viewModel = InvestigacionViewModel(repository)

        assertEquals(2, viewModel.estado.value.proyectosFiltrados.size)
        assertEquals(2, viewModel.estado.value.publicacionesFiltradas.size)
        assertEquals(1, viewModel.estado.value.transferenciasFiltradas.size)

        viewModel.alSeleccionarLinea("Biomateriales")
        assertEquals(1, viewModel.estado.value.proyectosFiltrados.size)
        assertEquals(1, viewModel.estado.value.publicacionesFiltradas.size)
        assertEquals(0, viewModel.estado.value.transferenciasFiltradas.size)
    }

    @Test
    fun `obtenerProyectos usa respaldo local de Room cuando falla internet`() {
        val proyectosLocales = listOf(
            Proyecto(1, "Proyecto Offline Room", "Desc", "Biomateriales", 2024, "En curso")
        )
        val repository = CenamadRepository(
            cenamadDao = FakeCenamadDao(proyectosLocales = proyectosLocales),
            apiService = FakeXanoApiService(simularSinInternet = true)
        )
        val viewModel = InvestigacionViewModel(repository)

        assertEquals(1, viewModel.estado.value.proyectos.size)
        assertEquals("Proyecto Offline Room", viewModel.estado.value.proyectos[0].titulo)
    }
}
