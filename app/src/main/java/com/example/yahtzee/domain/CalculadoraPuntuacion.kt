package com.example.yahtzee.domain

class CalculadoraPuntuacion {
    fun compute(category: Jugadas, mano: IntArray): Int {
        val counts = mano.toList().groupingBy { it }.eachCount()
        return when (category) {
            Jugadas.ONES -> mano.filter { it == 1 }.sum()
            Jugadas.TWOS -> mano.filter { it == 2 }.sum()
            Jugadas.THREES -> mano.filter { it == 3 }.sum()
            Jugadas.FOURS -> mano.filter { it == 4 }.sum()
            Jugadas.FIVES -> mano.filter { it == 5 }.sum()
            Jugadas.SIXES -> mano.filter { it == 6 }.sum()
            Jugadas.THREE_OF_A_KIND ->
                if (counts.values.any { it >= 3 }) mano.sum() else 0
            Jugadas.FOUR_OF_A_KIND ->
                if (counts.values.any { it >= 4 }) mano.sum() else 0
            Jugadas.FULL_HOUSE ->
                if (counts.values.contains(3) && counts.values.contains(2)) 25 else 0
            Jugadas.SMALL_STRAIGHT ->
                if (hasStraight(mano, 4)) 30 else 0
            Jugadas.LARGE_STRAIGHT ->
                if (hasStraight(mano, 5)) 40 else 0
            Jugadas.YAHTZEE ->
                if (counts.values.any { it == 5 }) 50 else 0
            Jugadas.CHANCE -> mano.sum()
        }
    }

    private fun hasStraight(mano: IntArray, length: Int): Boolean {
        val sorted = mano.distinct().sorted()
        var streak = 1
        for (i in 1 until sorted.size) {
            if (sorted[i] == sorted[i - 1] + 1) {
                streak++
                if (streak >= length) return true
            } else streak = 1
        }
        return false
    }

    fun computeAll(mano: IntArray): Map<Jugadas, Int> =
        Jugadas.values().associateWith { compute(it, mano) }
}