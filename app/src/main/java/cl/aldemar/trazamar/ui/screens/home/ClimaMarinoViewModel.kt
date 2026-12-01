package cl.aldemar.trazamar.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.aldemar.trazamar.data.repository.ClimaMarino
import cl.aldemar.trazamar.data.repository.ClimaMarinoRepository
import cl.aldemar.trazamar.data.repository.ResultadoApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ClimaMarinoUiState(
    val cargando: Boolean = true,
    val clima: ClimaMarino? = null,
    val error: String? = null,
)

class ClimaMarinoViewModel(
    private val repo: ClimaMarinoRepository = ClimaMarinoRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(ClimaMarinoUiState())
    val uiState: StateFlow<ClimaMarinoUiState> = _uiState.asStateFlow()

    init { cargar() }

    fun cargar() {
        _uiState.value = ClimaMarinoUiState(cargando = true)
        viewModelScope.launch {
            _uiState.value = when (val r = repo.obtenerCondiciones()) {
                is ResultadoApi.Exito -> ClimaMarinoUiState(cargando = false, clima = r.datos)
                is ResultadoApi.Error -> ClimaMarinoUiState(cargando = false, error = r.mensaje)
            }
        }
    }
}
