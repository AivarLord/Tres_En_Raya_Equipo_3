package org.alvaro.tresenraya.juego

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import es.maestre.tresenrayanavidad.juego.PosicionEnum
import es.maestre.tresenrayanavidad.juego.TurnoEnum
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import es.maestre.tresenrayanavidad.juego.ResultadoEnum
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList

class GestorJuego {


    var tablero = mutableStateListOf(PosicionEnum.VACIO,PosicionEnum.VACIO,PosicionEnum.VACIO,
                                    PosicionEnum.VACIO,PosicionEnum.VACIO,PosicionEnum.VACIO,
                                    PosicionEnum.VACIO,PosicionEnum.VACIO,PosicionEnum.VACIO,)

    var turno by mutableStateOf(TurnoEnum.NOEL)


    var resultado by mutableStateOf(ResultadoEnum.INICIO)

    var numVictoriasNoel by mutableIntStateOf(0)
        private set

    var numVictoriasRobot by mutableIntStateOf(0)
        private set

    var numEmpates by mutableIntStateOf(0)
        private set
    var lineaGanadora by mutableStateOf<List<Int>>(emptyList())
        private set

    // Dentro de GestorJuego
    // SUSTITUYE COMPLETA la función jugar() en GestorJuego
    fun jugar(posicion: Int): ResultadoEnum {
        if (posicion < 0 || posicion > 8) return ResultadoEnum.INICIO
        // if (resultado != 0 || tablero[posicion] != 0) return 0
        if (resultado != ResultadoEnum.INICIO || tablero[posicion] !=
            PosicionEnum.VACIO) return ResultadoEnum.INICIO
        //fijar jugada
        if (turno == TurnoEnum.NOEL) {
            tablero[posicion] = PosicionEnum.NOEL
        } else {
            tablero[posicion] = PosicionEnum.ROBOT
        }

        //comprobar si hay ganador
        val linea = buscarLineaGanadora(tablero)
        if (linea.isNotEmpty()) {
            lineaGanadora = linea
            if (turno == TurnoEnum.NOEL) {
                numVictoriasNoel++
                resultado = ResultadoEnum.GANA_NOEL
            } else {
                numVictoriasRobot++
                resultado = ResultadoEnum.GANA_ROBOT
            }
            return resultado
        }
        else {
            //rotar turno, si era el de noel pasa a la nieve y viceversa
            if (turno == TurnoEnum.NOEL) {
                turno = TurnoEnum.NIEVE
            } else {
                turno = TurnoEnum.NOEL
            }
        }
        //comprobar si terminó la partida
        var lleno = true
        for (casilla in tablero) {
            if (casilla == PosicionEnum.VACIO) {
                lleno = false
            }
        }
        if (lleno) {
            resultado = ResultadoEnum.EMPATE
            numEmpates++
            return resultado
        }
        return ResultadoEnum.INICIO
    }

    fun jugarMaquina() {
        if (resultado != ResultadoEnum.INICIO) return

        val fichaMaquina = if (turno == TurnoEnum.NOEL) PosicionEnum.NOEL else PosicionEnum.ROBOT
        val fichaJugador = if (turno == TurnoEnum.NOEL) PosicionEnum.ROBOT else PosicionEnum.NOEL

        val ganadora = buscarJugadaGanadora(fichaMaquina)
        if (ganadora != -1) {
            jugar(ganadora)
            return
        }

        val bloqueo = buscarJugadaGanadora(fichaJugador)
        if (bloqueo != -1) {
            jugar(bloqueo)
            return
        }

        if (tablero[4] == PosicionEnum.VACIO) {
            jugar(4)
            return
        }

        if (jugarEsquinaAleatoria()) return

        jugarCasillaLibre()
    }

    private fun buscarJugadaGanadora(ficha: PosicionEnum): Int {
        for (posicion in 0..8) {
            if (tablero[posicion] == PosicionEnum.VACIO) {
                tablero[posicion] = ficha
                val gana = buscarLineaGanadora(tablero).isNotEmpty()
                tablero[posicion] = PosicionEnum.VACIO
                if (gana) return posicion
            }
        }
        return -1
    }

    private fun jugarEsquinaAleatoria(): Boolean {
        if (tablero[0] != PosicionEnum.VACIO && tablero[2] != PosicionEnum.VACIO &&
            tablero[6] != PosicionEnum.VACIO && tablero[8] != PosicionEnum.VACIO) {
            return false
        }

        var esquina = -1
        while (esquina == -1) {
            val candidata = when ((0..3).random()) {
                0 -> 0
                1 -> 2
                2 -> 6
                else -> 8
            }
            if (tablero[candidata] == PosicionEnum.VACIO) {
                esquina = candidata
            }
        }
        jugar(esquina)
        return true
    }


    private fun jugarCasillaLibre() {
        var posicion = generarRandom()
        while (tablero[posicion] != PosicionEnum.VACIO) {
            posicion = generarRandom()
        }
        jugar(posicion)
    }


    fun generarRandom():Int{
        val random = (0..8).random()

        return random
    }



    // Dentro de GestorJuego
    private fun buscarLineaGanadora(tablero: SnapshotStateList<PosicionEnum>): List<Int> {
        val lineas = listOf(
            listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
            listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
            listOf(0, 4, 8), listOf(2, 4, 6)
        )
        for (linea in lineas) {
            val primero = tablero[linea[0]]
            if (primero != PosicionEnum.VACIO &&
                primero == tablero[linea[1]] &&
                primero == tablero[linea[2]]) {
                return linea
            }
        }
        return emptyList()
    }

    fun comprobarEsquinas() : Boolean{
        var comprobar : Boolean = false
        if(tablero[0] == PosicionEnum.VACIO || tablero[2] == PosicionEnum.VACIO || tablero[6] == PosicionEnum.VACIO || tablero[8] == PosicionEnum.VACIO){
            comprobar = true
        }

        return comprobar
    }

    fun comprobarEsquina(casilla : PosicionEnum): Boolean{
        var comprobar = false

        if(casilla == PosicionEnum.VACIO){
            comprobar = true
        }
        return comprobar
    }

    fun darEsquina() : Int{
        var posicion : Int  = 0
        var comprobar : Boolean = false;


        return posicion
    }

    fun nuevaPartida() {
        for (i in 0..8) {
            tablero[i] = PosicionEnum.VACIO
        }
        //se inicia la partida con un turno aleatorio
        turno = TurnoEnum.NOEL
        resultado = ResultadoEnum.INICIO
        lineaGanadora = emptyList()
    }

    fun reiniciarTodo() {
        nuevaPartida()
        numVictoriasNoel = 0
        numVictoriasRobot = 0
        numEmpates = 0
    }

    fun numeroRandomEsquina(): Int{
        val numeroEnRango = (0..8).random()

        return numeroEnRango
    }

    fun numeroRandom(): Int{
        val numeroEnRango = (0..3).random()

        return numeroEnRango
    }
}