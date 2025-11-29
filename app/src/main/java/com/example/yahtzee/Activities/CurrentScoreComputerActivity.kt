package com.example.yahtzee.Activities

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.example.yahtzee.MainViewModel
import com.example.yahtzee.Screens.CurrentScoreComputerScreen
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class CurrentScoreComputerActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CurrentScoreComputerScreen(
                viewModel = viewModel,
                onBack = { finish() }
            )
        }
    }
}
