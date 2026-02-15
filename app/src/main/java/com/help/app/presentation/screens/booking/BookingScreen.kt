package com.help.app.presentation.screens.booking

import HelpTopBar
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.help.app.presentation.composables.CalendarBooking
import com.help.app.presentation.composables.TimeBooking

@ExperimentalMaterial3Api
@Composable
fun BookingScreen(
  serviceId: String?,
  onBackClick: () -> Unit = {},
  onConfirmBooking: (String, Long, Int, Int) -> Unit = { _, _, _, _ -> },
  viewModel: BookingViewModel = viewModel()
) {
  val uiState by viewModel.uiState.collectAsState()
  var showSheet by remember { mutableStateOf(false) }
  val sheetState = rememberModalBottomSheetState()

  LaunchedEffect(serviceId) {
    viewModel.loadService(serviceId)
  }

  Scaffold(
    topBar = { HelpTopBar(title = "Detalle agenda", onBackClick = onBackClick) },
    bottomBar = {
      Box(modifier = Modifier.padding(bottom = 32.dp)) {
        Button(
          onClick = {
            serviceId?.let { id ->
              uiState.selectedDateMillis?.let { date ->
                viewModel.checkAvailability {
                  onConfirmBooking(id, date, uiState.selectedHour, uiState.selectedMinute)
                }
              }
            }
          },
          enabled = uiState.selectedDateMillis != null && !uiState.isLoading,
          modifier = Modifier
            .fillMaxWidth()
            .height(86.dp)
            .padding(16.dp)
        ) {
          Text("Confirmar Reserva")
        }
      }
    }
  ) { innerPadding ->
    Box(modifier = Modifier.fillMaxSize()) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        uiState.service?.let { service ->
          Text(
            text = service.name,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
          )
          Text(
            text = service.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )

          HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

          CalendarBooking(
            selectedDateMillis = uiState.selectedDateMillis,
            onDateSelected = { viewModel.onDateSelected(it) }
          )

          TimeBooking(
            hour = uiState.selectedHour,
            minute = uiState.selectedMinute,
            onTimeSelected = { h, m -> viewModel.onTimeSelected(h, m) }
          )

          uiState.availabilityError?.let { error ->
            Text(
              text = error,
              color = MaterialTheme.colorScheme.error,
              style = MaterialTheme.typography.bodySmall,
              modifier = Modifier.padding(top = 8.dp)
            )
          }

          Spacer(modifier = Modifier.weight(1f))

          // Resumen de precios
          Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("Precio base:")
              Text("$${uiState.basePrice.toInt()}")
            }

            if (uiState.extraCharge > 0) {
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable { showSheet = true },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text("Recargo horario (15%):", color = MaterialTheme.colorScheme.error)
                  Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                  Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Info",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.height(16.dp)
                  )
                }
                Text("+$${uiState.extraCharge.toInt()}", color = MaterialTheme.colorScheme.error)
              }
            }

            HorizontalDivider()

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text("Total a pagar:", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
              Text("$${uiState.totalPrice.toInt()}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
            }
          }
        }
      }

      if (uiState.isLoading) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .clickable(enabled = false) {},
          contentAlignment = Alignment.Center
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
          ) {
            CircularProgressIndicator(
              modifier = Modifier.size(50.dp),
              color = Color.White,
              strokeWidth = 4.dp
            )
            Text(
              text = "Verificando disponibilidad",
              style = MaterialTheme.typography.titleMedium,
              color = Color.White,
              fontWeight = FontWeight.Bold
            )
          }
        }
      }
    }

    if (showSheet) {
      ModalBottomSheet(
        onDismissRequest = { showSheet = false },
        sheetState = sheetState
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 64.dp, start = 24.dp, end = 24.dp, top = 8.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
          Text(
            text = "Detalle del recargo",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
          )
          Text(
            text = "Se ha aplicado un recargo adicional del 15% sobre el valor base debido a que el servicio ha sido programado para después de las 19:00 hrs.",
            style = MaterialTheme.typography.bodyLarge
          )
          Text(
            text = "Este cargo extra se utiliza para cubrir los costos operativos de servicios fuera del horario laboral estándar.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Button(
            onClick = { showSheet = false },
            modifier = Modifier.fillMaxWidth()
          ) {
            Text("Entendido")
          }
        }
      }
    }
  }
}
