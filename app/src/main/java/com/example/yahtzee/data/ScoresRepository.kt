package com.example.yahtzee.data

class ScoresRepository(private val dao: GameResultDao) {
    fun getTopScores() = dao.getTopScores()
    fun getAllGameHistory() = dao.getAllGameHistory()
    suspend fun saveResult(result: GameResult) = dao.insert(result)
}