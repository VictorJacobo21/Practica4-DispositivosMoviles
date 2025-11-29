package com.example.yahtzee

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.yahtzee.Activities.CurrentScoreComputerActivity
import com.example.yahtzee.Activities.CurrentScoreHumanActivity
import com.example.yahtzee.Activities.GameOverActivity
import com.example.yahtzee.Activities.PossibleScoreActivity
import com.example.yahtzee.Activities.TopScoresActivity
import com.example.yahtzee.Screens.CurrentScoreComputerScreen
import com.example.yahtzee.Screens.MainScreen
import com.example.yahtzee.ui.theme.YahtzeeTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch


@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Observar si el juego terminó
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.puntajeHumano.collect { puntajes ->
                    // Verificar si se completaron todas las combinaciones
                    if (viewModel.juegoTerminado()) {
                        startActivity(Intent(this@MainActivity, GameOverActivity::class.java))
                        finish()
                    }
                }
            }
        }
        setContent {
            MainScreen(
                viewModel = viewModel,
                onShowScores = { startActivity(Intent(this, CurrentScoreHumanActivity::class.java)) },
                onComputerScores = {startActivity(Intent(this, CurrentScoreComputerActivity::class.java))},
                onPossibleScores = { startActivity(Intent(this, PossibleScoreActivity::class.java)) },
                onTopScores = { startActivity(Intent(this, TopScoresActivity::class.java)) },
                onGameOver = { startActivity(Intent(this, GameOverActivity::class.java)) }  // Nuevo
           )
        }
    }
}
