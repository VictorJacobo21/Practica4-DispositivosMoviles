package com.example.yahtzee.Activities

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.example.yahtzee.MainViewModel
import com.example.yahtzee.Screens.PossibleScoresScreen
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class PossibleScoreActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PossibleScoresScreen(viewModel = viewModel, onBack = { finish() })
        }
    }
}