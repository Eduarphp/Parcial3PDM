package com.pdm0126.sondeouca.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaInicio(
    alIrAVotar: (String) -> Unit
) {
    val claveApi = "f61af755-ad31-4b08-96c6-c17ee00b3e34"
    val primario = Color(0xFF00796B)
    val fondoSuave = Color(0xFFE0F2F1)
    val acento = Color(0xFFEF6C00)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Encuesta",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = primario
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(padding)
                .padding(20.dp)
        ) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = primario),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {

                    Text(
                        text = "Encuestas de la comunidad",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )

                    Text(
                        text = "Respondé todas las preguntas disponibles y mirá los resultados en tiempo real.",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                TarjetaEstado(
                    modifier = Modifier.weight(1f),
                    titulo = "Encuestas",
                    subtitulo = "disponibles ahora",
                    color = primario,
                    fondo = fondoSuave
                )

                TarjetaEstado(
                    modifier = Modifier.weight(1f),
                    titulo = "Modo offline",
                    subtitulo = "datos en caché local",
                    color = acento,
                    fondo = Color(0xFFFFF3E0)
                )
            }

            Button(
                onClick = { alIrAVotar(claveApi) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = acento),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = "Comenzar encuesta",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun TarjetaEstado(
    modifier: Modifier = Modifier,
    titulo: String,
    subtitulo: String,
    color: Color,
    fondo: Color
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = fondo),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {

            Text(
                text = titulo,
                fontWeight = FontWeight.Bold,
                color = color,
                fontSize = 14.sp
            )

            Text(
                text = subtitulo,
                color = color.copy(alpha = 0.8f),
                fontSize = 11.sp
            )
        }
    }
}