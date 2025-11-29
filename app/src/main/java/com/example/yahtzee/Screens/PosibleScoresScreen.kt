package com.example.yahtzee.Screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
fun PossibleScoresScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val mano by viewModel.mano.collectAsState()
    val puntajeHumano by viewModel.puntajeHumano.collectAsState()

    val allPossibleScores = calculatePossibleScores(mano)

    val usedCombinations = puntajeHumano.keys

    val availableCombinations = listOf(
        "1", "2", "3", "4", "5", "6",
        "Three of a Kind", "Four of a Kind", "Full House",
        "Small Straight", "Large Straight", "Yahtzee", "Chance"
    ).filter { it !in usedCombinations }

    // Verificar si hay al menos una combinación disponible con puntaje > 0
    val hasValidMoves = availableCombinations.any { combination ->
        (allPossibleScores[combination] ?: 0) > 0
    }

    // Determinar qué mostrar
    val scoresToShow = if (hasValidMoves) {
        // Mostrar solo combinaciones con puntaje > 0
        allPossibleScores.filter { (combination, score) ->
            combination in availableCombinations && score > 0
        }
    } else {
        // Mostrar TODAS las combinaciones disponibles con 0
        availableCombinations.associateWith { 0 }
    }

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
                        "Combinaciones Disponibles",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFF2E7D32)
                    )

                    when {
                        scoresToShow.isEmpty() -> {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Todas las combinaciones han sido usadas",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        !hasValidMoves -> {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Puedes asignar 0 a una combinación:",
                                color = Color(0xFF666666),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        else -> {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "Selecciona una combinación para aplicar",
                                color = Color(0xFF666666),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(scoresToShow.toList()) { (combination, score) ->
                    ScoreCard(
                        combination = combination,
                        score = score,
                        onSelect = {
                            viewModel.aplicarPuntaje(combination, score)
                            onBack()
                        }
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
fun ScoreCard(
    combination: String,
    score: Int,
    onSelect: () -> Unit
) {
    val (icon, categoryName, backgroundColor) = when (combination) {
        "1", "2", "3", "4", "5", "6" -> Triple(
            "#",
            "Números $combination",
            Color(0xFFE3F2FD) // Azul claro
        )
        "Three of a Kind" -> Triple(
            "-",
            "Three of a Kind",
            Color(0xFFE8F5E8) // Verde claro
        )
        "Four of a Kind" -> Triple(
            "-",
            "Four of a Kind",
            Color(0xFFE8F5E8) // Verde claro
        )
        "Full House" -> Triple(
            "-",
            "Full House",
            Color(0xFFFFF3E0) // Naranja claro
        )
        "Small Straight" -> Triple(
            "-",
            "Small Straight",
            Color(0xFFF3E5F5) // Morado claro
        )
        "Large Straight" -> Triple(
            "-",
            "Large Straight",
            Color(0xFFF3E5F5) // Morado claro
        )
        "Yahtzee" -> Triple(
            "-",
            "YAHTZEE!",
            Color(0xFFFFEB3B) // Amarillo
        )
        "Chance" -> Triple(
            "-",
            "Chance",
            Color(0xFFE0E0E0) // Gris
        )
        else -> Triple("?", combination, Color.White)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "$icon $categoryName",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = Color(0xFF333333)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Puntos: $score",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (score == 0) Color(0xFF999999) else Color(0xFF2E7D32)
                )
            }

            Button(
                onClick = onSelect,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (score == 0) Color(0xFF757575) else Color(0xFF4CAF50)
                ),
                modifier = Modifier.width(100.dp)
            ) {
                Text(
                    text = if (score == 0) "Usar (0)" else "Aplicar",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
    }
}

fun calculatePossibleScores(mano: com.example.yahtzee.domain.Mano): Map<String, Int> {
    val dice = mano.dado.map { it.value }
    val counts = dice.groupingBy { it }.eachCount()
    val possible = mutableMapOf<String, Int>()

    // Ones, Twos, ..., Sixes
    for (i in 1..6) {
        possible["$i"] = counts[i]?.times(i) ?: 0
    }

    // Three of a kind
    if (counts.values.any { it >= 3 }) possible["Three of a Kind"] = dice.sum()
    // Four of a kind
    if (counts.values.any { it >= 4 }) possible["Four of a Kind"] = dice.sum()
    // Full House (3 + 2)
    if (counts.values.contains(3) && counts.values.contains(2)) possible["Full House"] = 25
    // Small Straight
    val sortedDice = dice.distinct().sorted()
    val hasSmallStraight = (1..4).all { it in sortedDice } ||
            (2..5).all { it in sortedDice } ||
            (3..6).all { it in sortedDice }
    if (hasSmallStraight) possible["Small Straight"] = 30
    // Large Straight
    val hasLargeStraight = (1..5).all { it in sortedDice } ||
            (2..6).all { it in sortedDice }
    if (hasLargeStraight) possible["Large Straight"] = 40
    // Yahtzee
    if (counts.values.any { it == 5 }) possible["Yahtzee"] = 50
    // Chance
    possible["Chance"] = dice.sum()

    return possible
}