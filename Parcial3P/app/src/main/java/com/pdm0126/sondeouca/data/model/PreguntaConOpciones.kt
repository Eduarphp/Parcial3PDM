package com.pdm0126.sondeouca.data.model

import androidx.room.Embedded
import androidx.room.Relation

data class PreguntaConOpciones(
    @Embedded val pregunta: Pregunta,
    @Relation(
        parentColumn = "id",
        entityColumn = "preguntaId"
    )
    val opciones: List<OpcionVoto>
)
