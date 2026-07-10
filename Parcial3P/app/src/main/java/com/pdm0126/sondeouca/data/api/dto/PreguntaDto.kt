package com.pdm0126.sondeouca.data.api.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PreguntaDto(
    val id: Int,
    @SerialName("text") val texto: String,
    @SerialName("options") val opciones: List<OpcionDto>
)

@Serializable
data class OpcionDto(
    val id: Int,
    @SerialName("value") val texto: String,
    @SerialName("votes") val votos: Int
)
