package com.pdm0126.sondeouca.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PantallaEncuesta(
    viewModel: EncuestaViewModel,
    claveApi: String,
    alIrAResultados: () -> Unit
) {
    val preguntas by viewModel.preguntas.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    val opcionesSeleccionadas by viewModel.opcionesSeleccionadas.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    val primario = Color(0xFF00796B)
    val acento = Color(0xFFEF6C00)

    LaunchedEffect(Unit) {
        viewModel.sincronizar(claveApi)
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.limpiarError()
        }
    }

    LaunchedEffect(uiState.votoEnviado) {
        if (uiState.votoEnviado) {
            alIrAResultados()
            viewModel.reiniciarEstado()
        }
    }

    val preguntasVotables = preguntas.filter { it.opciones.isNotEmpty() }
    val progreso = if (preguntasVotables.isEmpty()) 0f
        else opcionesSeleccionadas.size.toFloat() / preguntasVotables.size.toFloat()

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Encuesta activa", color = Color.White, fontWeight = FontWeight.Bold) },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = primario)
                )
                LinearProgressIndicator(
                    progress = { progreso },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp),
                    color = acento,
                    trackColor = primario.copy(alpha = 0.3f)
                )
            }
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
            if (preguntas.isEmpty() && !uiState.cargando) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Todavía no hay preguntas. Deslizá hacia abajo para recargar.")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Text(
                            text = "${opcionesSeleccionadas.size}/${preguntasVotables.size} preguntas respondidas",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            color = primario,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tocá una opción por tarjeta para seleccionarla",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            color = Color.Gray,
                            style = MaterialTheme.typography.bodySmall
                        )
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
                                Spacer(modifier = Modifier.height(12.dp))

                                val seleccionActual = opcionesSeleccionadas[item.pregunta.id]

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    item.opciones.forEach { opcion ->
                                        val seleccionada = seleccionActual == opcion.id
                                        FilterChip(
                                            selected = seleccionada,
                                            onClick = { viewModel.seleccionarOpcion(item.pregunta.id, opcion.id) },
                                            label = { Text(opcion.texto) },
                                            leadingIcon = if (seleccionada) {
                                                { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                            } else null,
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = primario,
                                                selectedLabelColor = Color.White,
                                                selectedLeadingIconColor = Color.White
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = { viewModel.enviarVotos(claveApi) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = acento,
                                disabledContainerColor = Color.LightGray
                            ),
                            shape = RoundedCornerShape(14.dp),
                            enabled = opcionesSeleccionadas.size == preguntasVotables.size &&
                                preguntasVotables.isNotEmpty() && !uiState.cargando
                        ) {
                            Text("Enviar votos", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
