package com.example.parcial3pdm.database

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "questions")
data class QuestionEntity(

    @PrimaryKey
    val id: Int,

    val text: String

)