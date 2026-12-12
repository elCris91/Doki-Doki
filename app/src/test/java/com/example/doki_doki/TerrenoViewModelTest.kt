package com.example.doki_doki

import com.example.doki_doki.repository.CenamadRepository
import com.example.doki_doki.viewmodel.TerrenoViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TerrenoViewModelTest {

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
    fun `guardarRegistro valida campos vacios y guarda cuando los datos son validos`() {
        val repository = CenamadRepository(FakeCenamadDao(), FakeXanoApiService())
        val viewModel = TerrenoViewModel(repository)

        viewModel.guardarRegistro()
        assertNotNull(viewModel.estado.value.errorTitulo)
        assertEquals(0, viewModel.estado.value.registros.size)

        viewModel.alCambiarTitulo("Ensayo humedad CLT")
        viewModel.alCambiarUbicacion("Laboratorio San Joaquín")
        viewModel.alCambiarObservacion("Humedad medida en 11.4% sin fisuras en uniones.")
        viewModel.guardarRegistro("demo@cenamad.cl")

        assertEquals(1, viewModel.estado.value.registros.size)
        assertEquals("Ensayo humedad CLT", viewModel.estado.value.registros[0].titulo)
    }

    @Test
    fun `alCambiarMetros recalcula las toneladas de CO2 capturadas y evitadas`() {
        val repository = CenamadRepository(FakeCenamadDao(), FakeXanoApiService())
        val viewModel = TerrenoViewModel(repository)

        viewModel.alCambiarMetros("200")

        assertEquals(36.0, viewModel.estado.value.co2CapturadoTon, 0.1)
        assertEquals(48.0, viewModel.estado.value.co2EvitadoTon, 0.1)
        assertTrue(viewModel.estado.value.errorMetros == null)
    }
}
