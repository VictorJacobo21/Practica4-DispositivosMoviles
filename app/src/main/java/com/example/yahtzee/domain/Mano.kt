package com.example.yahtzee.domain

import androidx.compose.runtime.mutableStateListOf

class Mano {
    val dado = mutableStateListOf<Dado>().apply {
        repeat(5) { add(Dado()) }
    }
    fun rollAll() {
        dado.forEach { it.roll() }
    }

    fun toggleHold(index: Int) {
        if (index in dado.indices) dado[index].toggleHold()
    }

    fun getValues(): IntArray = dado.map { it.value }.toIntArray()

    fun reset() {
        dado.forEach { it.reset() }
    }

    fun getHolds(): BooleanArray = dado.map { it.held }.toBooleanArray()
}

