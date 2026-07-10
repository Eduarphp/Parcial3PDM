package com.pdm0126.sondeouca.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pdm0126.sondeouca.ui.viewmodel.EncuestaViewModel
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaResultados(
    viewModel: EncuestaViewModel,
    claveApi: String,
    alVolver: () -> Unit
) {
    val preguntas by viewModel.preguntas.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    val primario = Color(0xFF00796B)
    val acento = Color(0xFFEF6C00)
    val pistaSuave = Color(0xFFE0F2F1)

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.limpiarError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Resultados en vivo", color = Color.White, fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = primario)
            )
        },
        containerColor = Color.White,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = uiState.cargando,
            onRefresh = { viewModel.sincronizar(claveApi) },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text(
                        text = "Deslizá hacia abajo para actualizar",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        color = Color.LightGray,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }

                items(preguntas, key = { it.pregunta.id }) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        border = BorderStroke(1.dp, Color(0xFFB2DFDB)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = item.pregunta.texto,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF004D40)
                            )
                            Spacer(modifier = Modifier.height(14.dp))

                            val totalVotos = item.opciones.sumOf { it.votos }.coerceAtLeast(1)
                            val opcionesOrdenadas = item.opciones.sortedByDescending { it.votos }
                            val miVoto = uiState.votosEnviados[item.pregunta.id]
                            val opcionGanadora = opcionesOrdenadas.firstOrNull()?.id

                            opcionesOrdenadas.forEachIndexed { index, opcion ->
                                val esMiVoto = opcion.id == miVoto
                                val esGanadora = opcion.id == opcionGanadora && opcion.votos > 0
                                val porcentaje = (opcion.votos.toFloat() / totalVotos.toFloat() * 100f)

                                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (esGanadora) {
                                                Text("")
                                            }
                                            Text(
                                                text = opcion.texto,
                                                fontWeight = if (esMiVoto) FontWeight.Bold else FontWeight.Normal,
                                                color = if (esMiVoto) primario else Color.DarkGray,
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                            if (esMiVoto) {
                                                Text(
                                                    text = "  Tu voto",
                                                    color = acento,
                                                    fontWeight = FontWeight.Bold,
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            }
                                        }
                                        Text(
                                            text = "${porcentaje.roundToInt()}%  (${opcion.votos})",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.Gray
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    LinearProgressIndicator(
                                        progress = { (opcion.votos.toFloat() / totalVotos.toFloat()).coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(10.dp)
                                            .padding(end = 0.dp),
                                        color = if (esMiVoto) acento else primario,
                                        trackColor = pistaSuave,
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Button(
                        onClick = alVolver,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, primario),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Volver a votar", color = primario, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
