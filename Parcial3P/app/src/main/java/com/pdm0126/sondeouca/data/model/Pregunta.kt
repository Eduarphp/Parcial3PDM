package com.pdm0126.sondeouca.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "preguntas")
data class Pregunta(
    @PrimaryKey val id: Int,
    val texto: String
)
