package com.pdm0126.sondeouca.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "opciones")
data class OpcionVoto(
    @PrimaryKey val id: Int,
    val preguntaId: Int,
    val texto: String,
    val votos: Int
)
