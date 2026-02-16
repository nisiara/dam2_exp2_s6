package com.help.app.presentation.screens.booking

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.help.app.data.model.Service
import com.help.app.data.repository.ServiceRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

data class BookingUiState(
  val service: Service? = null,
  val selectedDateMillis: Long? = null,
  val selectedHour: Int = 12,
  val selectedMinute: Int = 0,
  val basePrice: Double = 0.0,
  val extraCharge: Double = 0.0,
  val totalPrice: Double = 0.0,
  val isLoading: Boolean = false,
  val availabilityError: String? = null,
  val isAvailable: Boolean = false
)

class BookingViewModel : ViewModel() {
  private val _uiState = MutableStateFlow(BookingUiState())
  val uiState: StateFlow<BookingUiState> = _uiState.asStateFlow()

  companion object {
    private const val TAG = "BookingViewModel"
  }

  fun loadService(serviceId: String?) {
    Log.d(TAG, "Cargando servicio con ID: $serviceId")
    try {
      // Se agrega bloque try-catch para capturar cualquier error que pueda sucederal acceder al repositorio
      // o al actualizar el estado, asegurando que la app no se caiga si los datos vienen corruptos.
      val service = ServiceRepository.getServiceById(serviceId)
      if (service != null) {
        _uiState.update { currentState ->
          currentState.copy(
            service = service,
            basePrice = service.basePrice,
            totalPrice = service.basePrice
          )
        }
        calculateTotal()
        Log.d(TAG, "Servicio cargado exitosamente: ${service.name}")
      } else {
        Log.e(TAG, "Error: No se encontró el servicio con ID: $serviceId")
        _uiState.update { it.copy(availabilityError = "Servicio no encontrado.") }
      }
    } catch (e: Exception) {
      Log.e(TAG, "Excepción al cargar el servicio: ${e.message}", e)
      _uiState.update { it.copy(availabilityError = "Ocurrió un error inesperado al cargar el servicio.") }
    }
  }

  fun onDateSelected(millis: Long?) {
    Log.d(TAG, "Fecha seleccionada: $millis")
    _uiState.update { it.copy(selectedDateMillis = millis, availabilityError = null) }
  }

  fun onTimeSelected(hour: Int, minute: Int) {
    Log.d(TAG, "Hora seleccionada: $hour:$minute")
    _uiState.update { it.copy(selectedHour = hour, selectedMinute = minute, availabilityError = null) }
    calculateTotal()
  }


  fun checkAvailability(onSuccess: () -> Unit) {
    Log.d(TAG, "Iniciando verificación de disponibilidad...")
    viewModelScope.launch {
      try {
        _uiState.update { it.copy(isLoading = true, availabilityError = null) }

        // Uso de delay para simualr una llamada asíncrona a un servidor.
        delay(2000)

        // Simular resultado (80% éxito, 20% error)
        val isAvailable = Random.nextFloat() < 0.8f

        // Simular una posible excepción de red aleatoria para probar el catch
        if (Random.nextFloat() < 0.05f) { // 5% de probabilidad de error de "red"
            throw Exception("Fallo de conexión simulado")
        }

        if (isAvailable) {
          Log.d(TAG, "Técnico disponible. Procediendo a confirmar reserva.")
          _uiState.update { it.copy(isLoading = false, isAvailable = true) }
          onSuccess()
        } else {
          Log.w(TAG, "Técnico NO disponible para el horario seleccionado.")
          _uiState.update {
            it.copy(
              isLoading = false,
              isAvailable = false,
              availabilityError = "El técnico no está disponible en este horario. Por favor, elige otra fecha."
            )
          }
        }
      } catch (e: Exception) {
        // Se agrega try-catch en la Coroutine para manejar fallos de red o errores lógicos.
        // También se agrega Log para debugear de forma precisa el error.
        Log.e(TAG, "Error durante la verificación de disponibilidad: ${e.message}", e)
        _uiState.update {
          it.copy(
            isLoading = false,
            availabilityError = "Error de conexión al verificar disponibilidad. Intenta nuevamente."
          )
        }
      }
    }
  }
  /*
   fun checkAvailability(onSuccess: () -> Unit) {
     Log.d(TAG, "Iniciando verificación de disponibilidad...")
     viewModelScope.launch {
       // Se elimina el bloque try-catch para que la excepción no sea capturada.
       //Esto provocará que la aplicación se caiga.

       _uiState.update { it.copy(isLoading = true, availabilityError = null) }

       // Simulamos el tiempo de espera
       delay(2000)

       // Forzamos la caida lanzando una excepción no controlada.
       // Se registra en el log justo antes para poder identificar el punto de falla en el Logcat.
       Log.e(TAG, "FATAL ERROR: Se ha producido una falla crítica no recuperable durante la verificación.")

       throw RuntimeException("Crash inducido: Error fatal en la verificación de disponibilidad")


     }
   }
    */

  fun resetAvailabilityStatus() {
      _uiState.update { it.copy(isAvailable = false, availabilityError = null) }
  }

  private fun calculateTotal() {
    try {
      _uiState.update { currentState ->
        val hasExtraCharge = currentState.selectedHour >= 19
        val extra = if (hasExtraCharge) currentState.basePrice * 0.15 else 0.0
        val total = currentState.basePrice + extra
        Log.d(TAG, "Cálculo de total - Base: ${currentState.basePrice}, Extra: $extra, Total: $total")
        currentState.copy(
          extraCharge = extra,
          totalPrice = total
        )
      }
    } catch (e: Exception) {
      Log.e(TAG, "Error al calcular el total: ${e.message}")
    }
  }
}
