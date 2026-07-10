package com.pdm0126.sondeouca.data.repository

import com.pdm0126.sondeouca.data.api.ApiClient
import com.pdm0126.sondeouca.data.api.dto.PreguntaDto
import com.pdm0126.sondeouca.data.api.dto.VotoItemDto
import com.pdm0126.sondeouca.data.api.dto.VotoRequestDto
import com.pdm0126.sondeouca.data.api.dto.VotoResponseDto
import com.pdm0126.sondeouca.data.database.dao.OpcionVotoDao
import com.pdm0126.sondeouca.data.database.dao.PreguntaDao
import com.pdm0126.sondeouca.data.model.OpcionVoto
import com.pdm0126.sondeouca.data.model.Pregunta
import com.pdm0126.sondeouca.data.model.PreguntaConOpciones
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.flow.Flow

class KtorEncuestaRepositoryImpl(
    private val preguntaDao: PreguntaDao,
    private val opcionVotoDao: OpcionVotoDao
) : EncuestaRepository {


    private val baseUrl = "https://qjcxdvfzyseuvezacxsd.supabase.co/functions/v1/rankeuca/parcialtres"

    override fun observarPreguntas(): Flow<List<PreguntaConOpciones>> {
        return preguntaDao.observarPreguntasConOpciones()
    }

    override suspend fun sincronizarPreguntas(claveApi: String) {
        val respuesta: List<PreguntaDto> = ApiClient.client.get("$baseUrl/questions") {
            header("Authorization", "Bearer $claveApi")
        }.body()

        val preguntas = respuesta.map { Pregunta(it.id, it.texto) }
        val opciones = respuesta.flatMap { p ->
            p.opciones.map { o ->
                OpcionVoto(id = o.id, preguntaId = p.id, texto = o.texto, votos = o.votos)
            }
        }

        preguntaDao.borrarTodas()
        opcionVotoDao.borrarTodas()

        preguntaDao.insertarTodas(preguntas)
        opcionVotoDao.insertarTodas(opciones)
    }

    override suspend fun enviarVotos(claveApi: String, votos: Map<Int, Int>) {
        val items = votos.map { VotoItemDto(preguntaId = it.key, opcionId = it.value) }
        val requestDto = VotoRequestDto(votos = items)

        val respuesta: HttpResponse = ApiClient.client.post("$baseUrl/votes") {
            header("Authorization", "Bearer $claveApi")
            contentType(ContentType.Application.Json)
            setBody(requestDto)
        }

        val textoRespuesta = respuesta.bodyAsText()
        if (!respuesta.status.isSuccess() || textoRespuesta.contains("\"ok\":false")) {
            throw Exception(textoRespuesta)
        }

        val json = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }
        val votoResponse = json.decodeFromString<VotoResponseDto>(textoRespuesta)

        votoResponse.actualizados.forEach { opcionActualizada ->
            opcionVotoDao.actualizarVotos(
                opcionId = opcionActualizada.id,
                preguntaId = opcionActualizada.preguntaId,
                votos = opcionActualizada.votos
            )
        }
    }
}
