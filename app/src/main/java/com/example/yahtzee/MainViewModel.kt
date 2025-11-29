package com.example.yahtzee

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.yahtzee.data.AppDatabase
import com.example.yahtzee.data.GameRepository
import com.example.yahtzee.data.GameResult
import com.example.yahtzee.data.GameResultDao
import com.example.yahtzee.data.ScoresRepository
import kotlinx.coroutines.launch
import com.example.yahtzee.domain.Mano
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withContext
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

@HiltViewModel
class MainViewModel @Inject constructor(
    private val scoresRepository: ScoresRepository,
    private val gameRepository: GameRepository,
    application: Application
) : AndroidViewModel(application) {

    private var isComputerTurnActive = false

    // OBSERVA los StateFlows del repository
    val mano = gameRepository.mano
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Mano())

    val tiradasRestantes = gameRepository.tiradasRestantes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 3)

    val jugadorActual = gameRepository.jugadorActual
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Humano")

    val puntajeHumano = gameRepository.puntajeHumano
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), mutableMapOf())

    val puntajeComputadora = gameRepository.puntajeComputadora
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), mutableMapOf())

    val topScores = scoresRepository.getTopScores()
        .flowOn(Dispatchers.IO)
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val primeraTiradaRealizada = gameRepository.primeraTiradaRealizada
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
    fun tirarDados() {
        Log.d("YAHTZEE", "Antes tirarDados() -> tiradasRestantes=${tiradasRestantes.value}")
        if (tiradasRestantes.value > 0) {
            viewModelScope.launch {
                val nueva = Mano().apply {
                    for (i in dado.indices) {
                        this.dado[i].value = mano.value.dado[i].value  // ← COPIA LOS VALORES
                        this.dado[i].held = mano.value.dado[i].held
                    }
                    rollAll()
                }
                gameRepository.actualizarMano(nueva)
                gameRepository.marcarPrimeraTiradaRealizada()
                gameRepository.actualizarTiradas(tiradasRestantes.value - 1)
                Log.d("YAHTZEE", "Después tirarDados() -> tiradas=${tiradasRestantes.value}")
            }
        }
    }

    fun toggleDado(index: Int) {
        viewModelScope.launch {
            val nuevaMano = Mano().apply {
                // Copiar estado actual COMPLETO (valores + held)
                for (i in dado.indices) {
                    this.dado[i].value = mano.value.dado[i].value  // ← COPIA LOS VALORES
                    this.dado[i].held = mano.value.dado[i].held
                }
                this.dado[index].toggleHold()
            }
            gameRepository.actualizarMano(nuevaMano)
        }
    }

    fun reiniciarJuego() {
        viewModelScope.launch {
            gameRepository.reiniciarJuego()
        }
    }

    fun aplicarPuntaje(combinacion: String, puntaje: Int) {

        viewModelScope.launch {
            if (jugadorActual.value == "Humano") {
                Log.d("YAHTZEE", "Puntaje humano anterior: ${puntajeHumano.value.toMutableMap()}")
                gameRepository.agregarPuntajeHumano(combinacion, puntaje)
                gameRepository.actualizarJugador("Computadora")
                gameRepository.resetearPrimeraTirada()
                Log.d("YAHTZEE", "Puntaje humano actual: ${getPuntajeHumanoActual()}")
                turnoComputadora()

            } else {
                gameRepository.agregarPuntajeComputadora(combinacion, puntaje)
                Log.d("YAHTZEE", "Entro al else")
                gameRepository.actualizarJugador("Humano")
                gameRepository.actualizarTiradas(3)
                gameRepository.actualizarMano(Mano().apply { reset() })

            }
        }
    }

    fun getPuntajeHumanoActual(): Int {
        return gameRepository.getTotalHumano()
    }

    fun getPrimeraTirada(): Boolean{
        Log.d("YAHTZEE", "booleano: ${gameRepository.getFlagTirada()}")
        return gameRepository.getFlagTirada()
    }
    fun getPuntajeComputadora(): Int {
        return gameRepository.getTotalComputadora()
    }

    fun turnoComputadora() {
        if (isComputerTurnActive) {
            Log.d("YAHTZEE", "⚠️ turnoComputadora ya activo, ignorando...")
            return
        }

        Log.d("YAHTZEE", "🎯 INICIANDO turnoComputadora")
        isComputerTurnActive = true

        viewModelScope.launch {
            try {
                withContext(NonCancellable) {
                    Log.d("YAHTZEE", "🎯 Corrutina INICIADA (NonCancellable)")

                    val manoFinal = Mano().apply { rollAll() }
                    gameRepository.actualizarMano(manoFinal)
                    gameRepository.actualizarTiradas(0)

                    delay(1000L)

                    val dice = manoFinal.getValues()
                    val diceList = dice.toList()
                    val counts = dice.groupBy { it }.mapValues { it.value.size }


                    val todasCombinaciones = calcularTodasLasCombinaciones(diceList, counts)

                    // Elegir la MEJOR combinación disponible
                    val (combinacion, score) = elegirMejorCombinacion(
                        todasCombinaciones,
                        gameRepository.puntajeComputadora.value
                    )

                    Log.d("YAHTZEE", "🎯 Combinación elegida: $combinacion = $score")
                    Log.d("YAHTZEE", "🎯 Todas las opciones: $todasCombinaciones")

                    // Usar el Repository
                    val puntajeActual = gameRepository.puntajeComputadora.value.toMutableMap()
                    Log.d("YAHTZEE", "🎯 Puntaje computadora ACTUAL: $puntajeActual")

                    puntajeActual[combinacion] = score
                    gameRepository.agregarPuntajeComputadora(combinacion, score)
                    Log.d("YAHTZEE", "🎯 Puntaje FINAL computadora: $puntajeActual")

                    delay(500L)

                    gameRepository.actualizarMano(Mano().apply { reset() })
                    gameRepository.actualizarTiradas(3)
                    gameRepository.actualizarJugador("Humano")

                    Log.d("YAHTZEE", "🎯 turnoComputadora COMPLETADO")
                }

            } catch (e: Exception) {
                Log.e("YAHTZEE", "❌ ERROR: ${e.message}")
            } finally {
                isComputerTurnActive = false
                Log.d("YAHTZEE", "🎯 Estado reseteado")
            }
        }
    }

    // Función para calcular TODAS las combinaciones
    private fun calcularTodasLasCombinaciones(
        dice: List<Int>,
        counts: Map<Int, Int>
    ): Map<String, Int> {
        val possible = mutableMapOf<String, Int>()

        // Ones, Twos, ..., Sixes
        for (i in 1..6) {
            val count = counts[i] ?: 0
            possible["$i"] = count * i
        }

        // Three of a Kind
        if (counts.values.any { it >= 3 }) possible["Three of a Kind"] = dice.sum()

        // Four of a Kind
        if (counts.values.any { it >= 4 }) possible["Four of a Kind"] = dice.sum()

        // Full House
        if (counts.values.toSet() == setOf(2, 3) || counts.values.any { it == 5 }) {
            possible["Full House"] = 25
        }

        // Small Straight
        val sortedUnique = dice.distinct().sorted()
        val hasSmallStraight = (1..4).all { it in sortedUnique } ||
                (2..5).all { it in sortedUnique } ||
                (3..6).all { it in sortedUnique }
        if (hasSmallStraight) possible["Small Straight"] = 30

        // Large Straight
        val hasLargeStraight = sortedUnique == listOf(1, 2, 3, 4, 5) ||
                sortedUnique == listOf(2, 3, 4, 5, 6)
        if (hasLargeStraight) possible["Large Straight"] = 40

        // Yahtzee
        if (counts.values.any { it == 5 }) possible["Yahtzee"] = 50

        // Chance
        possible["Chance"] = dice.sum()

        return possible
    }

    // Función para elegir la MEJOR combinación disponible
    private fun elegirMejorCombinacion(
        todasCombinaciones: Map<String, Int>,
        puntajeActual: Map<String, Int?>
    ): Pair<String, Int> {

        // Combinaciones posibles del juego
        val combinacionesDelJuego = listOf(
            "1", "2", "3", "4", "5", "6",
            "Three of a Kind", "Four of a Kind", "Full House",
            "Small Straight", "Large Straight", "Yahtzee", "Chance"
        )

        // Filtrar combinaciones disponibles (no usadas) que tengan puntaje > 0
        val disponiblesConPuntaje = todasCombinaciones.filter {
            !puntajeActual.containsKey(it.key) && it.value > 0
        }

        // Si hay combinaciones con puntaje > 0, elegir la mejor
        if (disponiblesConPuntaje.isNotEmpty()) {
            return disponiblesConPuntaje.maxByOrNull { it.value }!!.toPair()
        }

        // Si no hay combinaciones con puntaje > 0, buscar cualquier combinación disponible y asignar 0
        val primeraDisponible = combinacionesDelJuego.firstOrNull {
            !puntajeActual.containsKey(it)
        }

        return (primeraDisponible ?: "Chance") to 0
    }

    fun determinarGanador(): String {
        val totalHumano = getPuntajeHumanoActual()
        val totalComputadora = getPuntajeComputadora()

        Log.d("YAHTZEE", "🏆 TOTAL HUMANO: $totalHumano")
        Log.d("YAHTZEE", "🏆 TOTAL COMPUTADORA: $totalComputadora")

        return when {
            totalHumano > totalComputadora -> "¡Ganaste! 🎉"
            totalComputadora > totalHumano -> "¡La computadora gana! 🤖"
            else -> "¡Empate! ⚖️"
        }
    }

    // Verificar si el juego ha terminado (todas las combinaciones usadas)
    fun juegoTerminado(): Boolean {
        val combinacionesTotales = listOf(
            "1", "2", "3", "4", "5", "6",
            "Three of a Kind", "Four of a Kind", "Full House",
            "Small Straight", "Large Straight", "Yahtzee", "Chance"
        )

        val humanoCompleto = combinacionesTotales.all { it in puntajeHumano.value }
        val computadoraCompleto = combinacionesTotales.all { it in puntajeComputadora.value }
        val terminado = humanoCompleto || computadoraCompleto

        if (terminado) {
            guardarResultado(getPuntajeHumanoActual(), getPuntajeComputadora())
            Log.d("YAHTZEE", "🎯 JUEGO TERMINADO - Humano: $humanoCompleto, Computadora: $computadoraCompleto")
            Log.d("YAHTZEE", "Puntaje Humano: ${puntajeHumano.value}")
            Log.d("YAHTZEE", "Puntaje Computadora: ${puntajeComputadora.value}")
        }

        return terminado
    }

    fun guardarResultado(playerScore: Int, computerScore: Int) {
        val winner = when {
            playerScore > computerScore -> "Jugador"
            computerScore > playerScore -> "Computadora"
            else -> "Empate"
        }

        val gameResult = GameResult(
            playerScore = playerScore,
            computerScore = computerScore,
            winner = winner,
            playerName = "Jugador"
        )

        // Guardar en la base de datos
        viewModelScope.launch {
            scoresRepository.saveResult(gameResult)
        }
    }
}

