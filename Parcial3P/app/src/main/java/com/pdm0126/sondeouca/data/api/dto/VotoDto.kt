package com.pdm0126.sondeouca.data.api.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VotoRequestDto(
    @SerialName("votes") val votos: List<VotoItemDto>
)

@Serializable
data class VotoItemDto(
    @SerialName("questionId") val preguntaId: Int,
    @SerialName("optionId") val opcionId: Int
)

@Serializable
data class VotoResponseDto(
    @SerialName("updated") val actualizados: List<OpcionActualizadaDto>
)

@Serializable
data class OpcionActualizadaDto(
    val id: Int,
    @SerialName("questionId") val preguntaId: Int,
    @SerialName("votes") val votos: Int
)
