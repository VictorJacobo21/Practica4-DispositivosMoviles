package com.example.yahtzee.Activities

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.example.yahtzee.MainActivity
import com.example.yahtzee.MainViewModel
import com.example.yahtzee.Screens.GameOverScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class GameOverActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GameOverScreen(
                viewModel = viewModel,
                onRestart = {
                    // Reiniciar juego y volver al main
                    viewModel.reiniciarJuego()
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                },
                onExit = {
                    // Salir de la app
                    finishAffinity()
                }
            )
        }
    }
}