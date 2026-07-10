package com.pdm0126.sondeouca.data.repository

import com.pdm0126.sondeouca.data.model.PreguntaConOpciones
import kotlinx.coroutines.flow.Flow

interface EncuestaRepository {
    fun observarPreguntas(): Flow<List<PreguntaConOpciones>>
    suspend fun sincronizarPreguntas(claveApi: String)
    suspend fun enviarVotos(claveApi: String, votos: Map<Int, Int>)
}
