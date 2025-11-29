package com.example.yahtzee.Activities

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.example.yahtzee.MainViewModel
import com.example.yahtzee.Screens.TopScoresScreen
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class TopScoresActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TopScoresScreen(
                viewModel = viewModel,
                onBack = { finish() }
            )
        }
    }
}
