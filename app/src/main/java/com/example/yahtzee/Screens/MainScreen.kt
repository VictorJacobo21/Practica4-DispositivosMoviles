package com.example.yahtzee.Screens

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.graphics.Color
import kotlin.Exception

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel,
    onShowScores: () -> Unit,
    onComputerScores: () -> Unit,
    onPossibleScores: () -> Unit,
    onTopScores: () -> Unit,
    onGameOver: () -> Unit
) {
    val mano by viewModel.mano.collectAsState()
    val tiradasRestantes by viewModel.tiradasRestantes.collectAsState()
    val jugadorActual by viewModel.jugadorActual.collectAsState()
    val juegoTerminado by remember { derivedStateOf { viewModel.juegoTerminado() } }
    //val primeraTiradaRealizada by viewModel.primeraTiradaRealizada.collectAsState()


    var showSnackbar by remember { mutableStateOf(false) }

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
            Text(
                text = "🎲 YAHTZEE",
                style = MaterialTheme.typography.headlineLarge
            )

            Spacer(modifier = Modifier.height(8.dp))
            Text("Jugador actual: $jugadorActual")
            Text("Tiradas restantes: ${tiradasRestantes}")

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth()
            ) {
                mano.dado.forEachIndexed { index, dado ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painter = painterResource(id = getDiceImage(dado.value)),
                            contentDescription = "Dado ${dado.value}",
                            modifier = Modifier.size(64.dp)
                        )
                        Checkbox(
                            checked = dado.held,
                            onCheckedChange = { viewModel.toggleDado(index) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row {
                Button(
                    onClick = { viewModel.tirarDados() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2196F3) // Azul
                    )
                ) {
                    Text("Tirar dados")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { viewModel.reiniciarJuego() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF44336) // Rojo
                    )
                ) {
                    Text("Reiniciar")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = onShowScores, colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2FEAAA)
                )) { Text("Current Score") }
                Button(onClick = {
                    if (viewModel.getPrimeraTirada()) {
                        onPossibleScores()
                    } else {
                        showSnackbar = true
                    }
                }, colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF2196F3)
                )) { Text("Possible Scores") }
                Button(onClick = {
                    try {
                        onTopScores()
                    } catch(e: Exception){
                        Log.e("YAHTZEE", "❌ ERROR: ${e.message}")
                    }
                }, colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFF9800))) { Text("Top Scores") }
                Button(onClick = onComputerScores, colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF9C27B0))) { Text("Computer Score") }
            }
            Text("Combinaciones usadas: ${viewModel.puntajeHumano.collectAsState().value.size}/13")

            if (juegoTerminado) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onGameOver,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50)
                    )
                ) {
                    Text("🎯 Ver Resultado Final", color = Color.White)
                }
            }
        }

        if (showSnackbar) {
            Snackbar(
                action = {
                    Button(onClick = { showSnackbar = false }) {
                        Text("OK")
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            ) {
                Text("Primero debes tirar los dados")
            }
        }
    }
}

fun getDiceImage(value: Int): Int {
    return when (value) {
        1 -> R.drawable.dado1
        2 -> R.drawable.dado2
        3 -> R.drawable.dado3
        4 -> R.drawable.dado4
        5 -> R.drawable.dado5
        6 -> R.drawable.dado6
        else -> R.drawable.dado1
    }
}
