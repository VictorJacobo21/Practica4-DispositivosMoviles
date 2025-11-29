package com.example.yahtzee.domain

data class Jugador(
    val id: Int,
    val name: String,
    val isHuman: Boolean
) {
    val scorecard = mutableMapOf<Jugadas, Int?>()

    fun assignScore(category: Jugadas, value: Int) {
        if (!scorecard.containsKey(category)) scorecard[category] = value
    }

    val totalScore: Int
        get() = scorecard.values.filterNotNull().sum()
}
