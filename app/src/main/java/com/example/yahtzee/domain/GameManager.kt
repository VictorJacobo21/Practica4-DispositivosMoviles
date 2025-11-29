package com.example.yahtzee.domain

class GameManager {

    private val Jugadors = listOf(
        Jugador(0, "Human", true),
        Jugador(1, "Computer", false)
    )

    private var currentJugadorIndex = 0
    var rollsLeft = 3
        private set

    val Mano = Mano()

    fun getCurrentJugador() = Jugadors[currentJugadorIndex]

    fun startNewGame() {
        Mano.reset()
        rollsLeft = 3
        currentJugadorIndex = 0
        Jugadors.forEach { it.scorecard.clear() }
    }

    fun rollMano() {
        if (rollsLeft > 0) {
            Mano.rollAll()
            rollsLeft--
        }
    }

    fun endTurn(category: Jugadas?, score: Int?) {
        if (category != null && score != null) {
            getCurrentJugador().assignScore(category, score)
        }
        nextJugador()
        rollsLeft = 3
        Mano.reset()
    }

    private fun nextJugador() {
        currentJugadorIndex = (currentJugadorIndex + 1) % Jugadors.size
    }

    fun isGameOver(): Boolean =
        Jugadors.all { it.scorecard.size == Jugadas.values().size }

    fun getWinner(): Jugador? =
        Jugadors.maxByOrNull { it.totalScore }
}
