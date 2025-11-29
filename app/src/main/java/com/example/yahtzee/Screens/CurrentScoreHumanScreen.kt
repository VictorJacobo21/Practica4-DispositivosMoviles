package com.example.yahtzee.Screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.yahtzee.MainViewModel

@Composable
fun CurrentScoreHumanScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val puntajeHumano by viewModel.puntajeHumano.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF4CAF50))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Puntuaciones - Jugador",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFF2E7D32)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Combinaciones usadas: ${puntajeHumano.size}/13",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF666666)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Lista de puntuaciones
            if (puntajeHumano.isNotEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(puntajeHumano.keys.toList().sorted()) { key ->
                            val value = puntajeHumano[key] ?: 0
                            ScoreItem(
                                combination = key,
                                score = value
                            )
                        }
                    }
                }
            } else {
                // Mensaje cuando no hay puntuaciones
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Aún no hay puntuaciones registradas",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color(0xFF666666)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E8)),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "PUNTUACIÓN TOTAL:",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color(0xFF2E7D32)
                    )
                    Text(
                        "${viewModel.getPuntajeHumanoActual()}",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color(0xFF2E7D32)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2196F3)
                )
            ) {
                Text("← Regresar al Juego")
            }
        }
    }
}

@Composable
fun ScoreItem(
    combination: String,
    score: Int
) {
    val (icon, categoryName) = when (combination) {
        "1" -> Pair("#", "Unos")
        "2" -> Pair("#", "Dos")
        "3" -> Pair("#", "Tres")
        "4" -> Pair("#", "Cuatros")
        "5" -> Pair("#", "Cincos")
        "6" -> Pair("#", "Seis")
        "Three of a Kind" -> Pair("-", "Three of a Kind")
        "Four of a Kind" -> Pair("-", "Four of a Kind")
        "Full House" -> Pair("-", "Full House")
        "Small Straight" -> Pair("-", "Small Straight")
        "Large Straight" -> Pair("-", "Large Straight")
        "Yahtzee" -> Pair("-", "YAHTZEE!")
        "Chance" -> Pair("-", "Chance")
        else -> Pair("-", combination)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = icon,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.width(32.dp)
            )
            Text(
                text = categoryName,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF333333),
                modifier = Modifier.padding(start = 8.dp)
            )
        }
        Text(
            text = "$score",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold
            ),
            color = if (score == 0) Color(0xFF999999) else Color(0xFF2E7D32)
        )
    }
}
