package com.example.yahtzee.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameResultDao {
    @Insert
    suspend fun insert(result: GameResult)

    @Query("SELECT * FROM game_results ORDER BY playerScore DESC, date DESC LIMIT 10")
    fun getTopScores(): Flow<List<GameResult>>

    @Query("SELECT * FROM game_results ORDER BY date DESC")
    fun getAllGameHistory(): Flow<List<GameResult>>
}