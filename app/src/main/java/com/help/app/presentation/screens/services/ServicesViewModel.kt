package com.help.app.presentation.screens.services

import android.util.Log
import androidx.lifecycle.ViewModel
import com.help.app.data.model.Service
import com.help.app.data.repository.ServiceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ServicesUiState(
    val service: Service? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

class ServicesViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(ServicesUiState())
    val uiState: StateFlow<ServicesUiState> = _uiState.asStateFlow()

    companion object {
        private const val TAG = "ServicesViewModel"
    }

    fun loadService(serviceId: String?) {
        Log.d(TAG, "Iniciando carga de detalle para servicio: $serviceId")
        _uiState.update { it.copy(isLoading = true, error = null) }
        
        try {
            // Se usa try-catch para manejar posibles errores en el acceso a datos.
            // Aunque el repositorio es local, en un entorno real esto podría ser una base de datos o API.
            val service = ServiceRepository.getServiceById(serviceId)
            
            if (service != null) {
                _uiState.update { it.copy(service = service, isLoading = false) }
                Log.d(TAG, "Detalle de servicio cargado: ${service.name}")
            } else {
                Log.e(TAG, "Error: No se encontró el servicio con ID: $serviceId")
                _uiState.update { it.copy(isLoading = false, error = "Servicio no encontrado.") }
            }
        } catch (e: Exception) {
            // Registro de error técnico para diagnóstico (Log.e) sin interrumpir la ejecución.
            Log.e(TAG, "Excepción al intentar obtener el servicio $serviceId: ${e.message}", e)
            _uiState.update { 
                it.copy(
                    isLoading = false, 
                    error = "Ocurrió un error inesperado al cargar la información."
                ) 
            }
        }
    }
}
