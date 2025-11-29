package com.example.yahtzee.data

import android.util.Log
import com.example.yahtzee.domain.Mano
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GameRepository @Inject constructor() {
    private val _mano = MutableStateFlow(Mano())

    private var _total: Int = 0

    private var _totalCompu: Int = 0
    val mano: StateFlow<Mano> = _mano

    private val _primeraTiradaRealizada = MutableStateFlow(false)

    val primeraTiradaRealizada: StateFlow<Boolean> = _primeraTiradaRealizada
    private val _tiradasRestantes = MutableStateFlow(3)
    val tiradasRestantes: StateFlow<Int> = _tiradasRestantes

    private val _jugadorActual = MutableStateFlow("Humano")
    val jugadorActual: StateFlow<String> = _jugadorActual

    private val _puntajeHumano = MutableStateFlow(mutableMapOf<String, Int?>())
    //private val _puntajeHumano = MutableStateFlow(mutableMapOf<String, Int?>())
    val puntajeHumano: StateFlow<MutableMap<String, Int?>> = _puntajeHumano

    private val _puntajeComputadora = MutableStateFlow(mutableMapOf<String, Int?>())
    val puntajeComputadora: StateFlow<MutableMap<String, Int?>> = _puntajeComputadora

    // Funciones para actualizar

    fun marcarPrimeraTiradaRealizada() {
        _primeraTiradaRealizada.value = true
    }

    fun getFlagTirada(): Boolean{
        return _primeraTiradaRealizada.value
    }
    fun resetearPrimeraTirada() {
        _primeraTiradaRealizada.value = false
    }

    fun actualizarMano(nuevaMano: Mano) {
        _mano.value = nuevaMano
    }

    fun getTotalHumano(): Int {
       return _total
    }

    fun getTotalComputadora(): Int{
        return _totalCompu
    }
    fun actualizarTiradas(nuevasTiradas: Int) {
        _tiradasRestantes.value = nuevasTiradas
    }

    fun actualizarJugador(nuevoJugador: String) {
        _jugadorActual.value = nuevoJugador
    }
    fun getPuntajeHumano(): Int{
        return _total
    }


    fun agregarPuntajeHumano(combinacion: String, puntaje: Int) {
        val current = _puntajeHumano.value.toMutableMap()
        current[combinacion] = puntaje
        _puntajeHumano.value = current
        _total = _puntajeHumano.value.values.filterNotNull().sum()
        Log.d("YAHTZEE_REPO", "Puntaje humano AGREGADO: $current")
    }

    fun agregarPuntajeComputadora(combinacion: String, puntaje: Int) {
        val current = _puntajeComputadora.value.toMutableMap()
        current[combinacion] = puntaje
        _puntajeComputadora.value = current
        _totalCompu = _puntajeComputadora.value.values.filterNotNull().sum()
        Log.d("YAHTZEE_REPO", "Puntaje Computadora AGREGADO: $current")
    }

    fun actualizarPuntajeHumano(nuevoPuntaje: MutableMap<String, Int?>) {
        _puntajeHumano.value = nuevoPuntaje
        Log.d("YAHTZEE", "Puntaje humano seteado: ${puntajeHumano.value}")

    }

    fun actualizarPuntajeComputadora(nuevoPuntaje: MutableMap<String, Int?>) {
        _puntajeComputadora.value = nuevoPuntaje
    }

    fun reiniciarJuego() {
        _mano.value = Mano().apply { reset() }
        _tiradasRestantes.value = 3
        _jugadorActual.value = "Humano"
        _primeraTiradaRealizada.value = false
        _puntajeHumano.value = mutableMapOf()
        _puntajeComputadora.value = mutableMapOf()
    }
}
