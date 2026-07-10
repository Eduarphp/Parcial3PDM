package com.pdm0126.sondeouca.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pdm0126.sondeouca.data.model.PreguntaConOpciones
import com.pdm0126.sondeouca.data.repository.EncuestaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class EncuestaUiState(
    val cargando: Boolean = false,
    val error: String? = null,
    val votoEnviado: Boolean = false,
    val votosEnviados: Map<Int, Int> = emptyMap()
)

class EncuestaViewModel(
    private val repository: EncuestaRepository
) : ViewModel() {

    val preguntas: StateFlow<List<PreguntaConOpciones>> = repository.observarPreguntas()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _uiState = MutableStateFlow(EncuestaUiState())
    val uiState: StateFlow<EncuestaUiState> = _uiState.asStateFlow()

    private val _opcionesSeleccionadas = MutableStateFlow<Map<Int, Int>>(emptyMap())
    val opcionesSeleccionadas: StateFlow<Map<Int, Int>> = _opcionesSeleccionadas.asStateFlow()

    fun seleccionarOpcion(preguntaId: Int, opcionId: Int) {
        _opcionesSeleccionadas.value = _opcionesSeleccionadas.value.toMutableMap().apply {
            put(preguntaId, opcionId)
        }
    }

    fun sincronizar(claveApi: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(cargando = true, error = null)
            try {
                repository.sincronizarPreguntas(claveApi)
                _uiState.value = _uiState.value.copy(cargando = false)
            } catch (e: Exception) {
                val mensaje = if (e.message?.contains("401") == true) {
                    "Error 401: clave de API inválida o no autorizada"
                } else {
                    "Error de red: no se pudo sincronizar. Mostrando datos locales."
                }
                _uiState.value = _uiState.value.copy(cargando = false, error = mensaje)
            }
        }
    }

    fun enviarVotos(claveApi: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(cargando = true, error = null)
            try {
                val votosActuales = _opcionesSeleccionadas.value
                repository.enviarVotos(claveApi, votosActuales)

                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    votoEnviado = true,
                    votosEnviados = votosActuales
                )
            } catch (e: Exception) {
                val mensaje = if (e.message?.contains("401") == true) {
                    "Error 401: clave de API inválida o no autorizada"
                } else if (e.message?.contains("400") == true) {
                    "Error 400: datos inválidos. Verificá que elegiste una opción por pregunta."
                } else {
                    "Error de red al enviar el voto: ${e.message}"
                }
                _uiState.value = _uiState.value.copy(cargando = false, error = mensaje)
            }
        }
    }

    fun limpiarError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun reiniciarEstado() {
        _uiState.value = _uiState.value.copy(votoEnviado = false)
        _opcionesSeleccionadas.value = emptyMap()
    }
}
