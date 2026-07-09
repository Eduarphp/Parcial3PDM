package com.example.parcial3pdm.database

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "options")
data class OptionEntity(

    @PrimaryKey
    val id: Int,

    val questionId: Int,

    val value: String,

    val votes: Int = 0

)