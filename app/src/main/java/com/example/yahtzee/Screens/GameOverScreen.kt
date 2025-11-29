package com.example.yahtzee.Screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.FlowRow
import com.example.yahtzee.MainViewModel
import com.example.yahtzee.R
import com.example.yahtzee.domain.Mano

@Composable
fun GameOverScreen(
    viewModel: MainViewModel,
    onRestart: () -> Unit,
    onExit: () -> Unit
) {
    val ganador = viewModel.determinarGanador()
    val totalHumano = viewModel.getPuntajeHumanoActual()
    val totalComputadora = viewModel.getPuntajeComputadora()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("🎯 JUEGO TERMINADO", style = MaterialTheme.typography.headlineLarge)

        Spacer(modifier = Modifier.height(32.dp))

        Text(ganador, style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(24.dp))

        // Mostrar puntajes finales
        Card(modifier = Modifier.fillMaxWidth(0.8f)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Puntajes Finales:", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Humano:")
                    Text("$totalHumano puntos")
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Computadora:")
                    Text("$totalComputadora puntos")
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Botones de acción
        Column(
            modifier = Modifier.fillMaxWidth(0.8f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = onRestart,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Jugar Otra Vez")
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onExit,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Salir")
            }
        }
    }
}