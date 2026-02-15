package com.help.app.presentation.screens.booking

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

  fun loadService(serviceId: String?) {
    val service = ServiceRepository.getServiceById(serviceId)
    service?.let {
      _uiState.update { currentState ->
        currentState.copy(
          service = it,
          basePrice = it.basePrice,
          totalPrice = it.basePrice
        )
      }
      calculateTotal()
    }
  }

  fun onDateSelected(millis: Long?) {
    _uiState.update { it.copy(selectedDateMillis = millis, availabilityError = null) }
  }

  fun onTimeSelected(hour: Int, minute: Int) {
    _uiState.update { it.copy(selectedHour = hour, selectedMinute = minute, availabilityError = null) }
    calculateTotal()
  }

  fun checkAvailability(onSuccess: () -> Unit) {
    viewModelScope.launch {
      _uiState.update { it.copy(isLoading = true, availabilityError = null) }
      
      // Simular retraso de red
      delay(5000)
      
      // Simular resultado (80% éxito, 20% error)
      val isAvailable = Random.nextFloat() < 0.8f
      
      if (isAvailable) {
        _uiState.update { it.copy(isLoading = false, isAvailable = true) }
        onSuccess()
      } else {
        _uiState.update { 
          it.copy(
            isLoading = false, 
            isAvailable = false, 
            availabilityError = "El técnico no está disponible en este horario. Por favor, elige otro horario."
          ) 
        }
      }
    }
  }

  fun resetAvailabilityStatus() {
      _uiState.update { it.copy(isAvailable = false, availabilityError = null) }
  }

  private fun calculateTotal() {
    _uiState.update { currentState ->
      val hasExtraCharge = currentState.selectedHour >= 19
      val extra = if (hasExtraCharge) currentState.basePrice * 0.15 else 0.0
      currentState.copy(
        extraCharge = extra,
        totalPrice = currentState.basePrice + extra
      )
    }
  }
}
