package com.example.yahtzee.domain

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.random.Random

class Dado {
    var value: Int by mutableStateOf(1)

    var held: Boolean by mutableStateOf(false)

    fun roll() {
        if (!held) value = Random.nextInt(1, 7)
    }

    fun toggleHold() {
        held = !held
    }

    fun reset() {
        held = false
        value = 1
    }
}
