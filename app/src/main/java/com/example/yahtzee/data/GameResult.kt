package com.example.yahtzee.data


import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_results")
data class GameResult(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val playerName: String = "Jugador",
    val playerScore: Int,
    val computerScore: Int,
    val winner: String,
    val date: Long = System.currentTimeMillis()
)
