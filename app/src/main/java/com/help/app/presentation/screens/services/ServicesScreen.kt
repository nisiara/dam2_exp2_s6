package com.help.app.presentation.screens.services

import HelpTopBar
import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServicesScreen(
    serviceId: String?,
    onBackClick: () -> Unit = {},
    onNavigateToBooking: (String) -> Unit = {},
    viewModel: ServicesViewModel = viewModel()
) {
  val uiState by viewModel.uiState.collectAsState()

  // Se utiliza LaunchedEffect para disparar la carga de datos solo cuando cambia el serviceId.
  // Es una buena práctica para evitar recargas innecesarias durante recomposiciones.
  LaunchedEffect(serviceId) {
    Log.d("ServicesScreen", "LaunchedEffect: Solicitando carga para ID $serviceId")
    viewModel.loadService(serviceId)
  }

  Scaffold(
    topBar = { HelpTopBar(title = "Detalle de Servicio", onBackClick = onBackClick) },
    bottomBar = {
      uiState.service?.let { service ->
        Box(modifier = Modifier.padding(bottom = 32.dp)) {
          Button(
            onClick = { 
              Log.d("ServicesScreen", "Click en Elegir Servicio: ${service.id}")
              onNavigateToBooking(service.id) 
            },
            modifier = Modifier
              .fillMaxWidth()
              .height(86.dp)
              .padding(16.dp)
          ) {
            Text("Elegir ${service.name}")
          }
        }
      }
    }
  ) { innerPadding ->
    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      when {
        uiState.isLoading -> {
          // Estado de carga visual para mejorar la UX
          CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
        uiState.error != null -> {
          // Manejo de errores visuales centralizado desde el ViewModel
          Text(
            text = uiState.error ?: "Error desconocido",
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(16.dp).align(Alignment.Center)
          )
        }
        uiState.service != null -> {
          val service = uiState.service!!
          Column(
            modifier = Modifier
              .fillMaxSize()
              .verticalScroll(rememberScrollState())
          ) {
            AsyncImage(
              model = ImageRequest.Builder(LocalContext.current)
                .data(service.imageResId)
                .crossfade(true)
                .build(),
              contentDescription = service.name,
              modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.5f),
              contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.padding(16.dp)) {
              Text(
                text = service.name,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = service.formattedPrice,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Black
              )
              Spacer(modifier = Modifier.height(24.dp))
              Text(
                text = service.description,
                style = MaterialTheme.typography.bodyLarge,
                lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.2
              )
            }
          }
        }
      }
    }
  }
}
