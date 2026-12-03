package org.alvaro.tresenraya

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import es.maestre.tresenrayanavidad.juego.PosicionEnum
import org.alvaro.tresenraya.juego.GestorJuego
import org.jetbrains.compose.resources.painterResource
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.graphics.Color
import es.maestre.tresenrayanavidad.juego.ResultadoEnum
import es.maestre.tresenrayanavidad.juego.TurnoEnum
import org.alvaro.tresenraya.juego.ModoJuego
import tresenraya.shared.generated.resources.Res
import tresenraya.shared.generated.resources.cabecera_navidad
import tresenraya.shared.generated.resources.compose_multiplatform

@Composable
@Preview
fun App() {
    MaterialTheme {
        PantallaPrincipal()
    }
}
@Composable
fun PantallaPrincipal() {

    val juego = remember { GestorJuego() }
    var mensajeAviso by remember { mutableStateOf("") }
    var modoJuego = remember { ModoJuego.JUGADOR }
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues = innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Tres en raya de Navidad",
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "🎅 ${juego.numVictoriasNoel} ⛄ ${juego.numVictoriasNieve} Empates: ${juego.numEmpates}"
            )
            Image(
                painter = painterResource(Res.drawable.cabecera_navidad),
                contentDescription = "Calabazas y fantasmas jugando al tres en raya",
                        modifier = Modifier
                        .fillMaxWidth().height(100.dp),
                contentScale = ContentScale.Crop
            )
            Text(
                text = textoEstado(juego.resultado, juego.turno),
                fontWeight = FontWeight.Bold
            )
            if(modoJuego == ModoJuego.JUGADOR){
                Text("Modo: Jugador")

            }else{
                Text("Modo: Máquina")
            }


            for (fila in 0..2) {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    for (columna in 0..2) {
                        val posicion = fila * 3 + columna
                        Casilla(
                            valor = juego.tablero[posicion],
                            esGanadora = juego.lineaGanadora.contains(posicion),
                            habilitada = juego.resultado == ResultadoEnum.INICIO &&
                                    juego.tablero[posicion] == PosicionEnum.VACIO,
                            onPulsar = {
                                val fin = juego.jugar(posicion)

                                if (fin == ResultadoEnum.INICIO && modoJuego == ModoJuego.MAQUINA) {
                                    mensajeAviso = ""
                                    juego.jugarMaquina()
                                }
                                else {
                                    mensajeAviso = textoEstado(fin, juego.turno)
                                }
                            }
                        )
                    }
                }
            }


            
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    juego.nuevaPartida()
                    mensajeAviso = ""
                } ) {
                    Text("Nueva partida")
                }
                Button(onClick = { juego.reiniciarTodo()
                    mensajeAviso = ""
                }) {
                    Text("Reiniciar todo")
                }

            }

            Button(onClick = {
                modoJuego=juego.cambiarModo(modoJuego)
                juego.nuevaPartida()
                mensajeAviso = ""
            }) {
                Text("Cambiar modo")
            }

            Button(onClick = {
                juego.cambiarSimbolo()
                mensajeAviso = ""
            }) {
                Text("Cambiar Simbolo")
            }

            Spacer(modifier = Modifier.height(8.dp))


            // Campo de texto al pie del tablero para mostrar el aviso final
            if (mensajeAviso.isNotEmpty()) {
                Text(
                    text = mensajeAviso,
                    fontWeight = FontWeight.Bold
                )
            }



        } //fin column



    }//fin scaffold



} //fin pantallaprincipal






fun simbolo(valor: PosicionEnum): String {
    return when (valor) {
        PosicionEnum.NOEL -> "🎅"
        PosicionEnum.NIEVE -> "⛄"
        PosicionEnum.VACIO -> " "
    }
}



fun textoEstado(resultado: ResultadoEnum, turno: TurnoEnum): String {
    if (resultado == ResultadoEnum.GANA_NIEVE) return "¡Han ganado los muñecos de nieve!"
    if (resultado == ResultadoEnum.GANA_NOEL) return "¡Han ganado los papa noel!"
    if (resultado == ResultadoEnum.EMPATE) return "¡Empate!"
    if (turno == TurnoEnum.NOEL) return "Turno de 🎅"
    return "Turno de ⛄"
}


//En App.kt crea la siguiente funcion para representar una casilla
@Composable
fun Casilla(
    valor: PosicionEnum,
    esGanadora: Boolean,
    habilitada: Boolean,
    onPulsar: () -> Unit
) {
    val fondo = if (esGanadora) Color(0xFFFFD180) else Color(0xFFF4EFFA)
    OutlinedButton(
        onClick = onPulsar,
        enabled = habilitada,
        modifier = Modifier.size(82.dp),
        contentPadding = PaddingValues(0.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = fondo,
            disabledContainerColor = fondo,
            contentColor = Color(0xFF40264B),
            disabledContentColor = Color(0xFF40264B)
        )
    ) {
        Text(text = simbolo(valor), fontSize = 30.sp)
    }
}

