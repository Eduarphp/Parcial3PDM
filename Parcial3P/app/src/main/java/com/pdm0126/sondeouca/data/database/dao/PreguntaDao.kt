package com.pdm0126.sondeouca.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.pdm0126.sondeouca.data.model.Pregunta
import com.pdm0126.sondeouca.data.model.PreguntaConOpciones
import kotlinx.coroutines.flow.Flow

@Dao
interface PreguntaDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(preguntas: List<Pregunta>)

    @Transaction
    @Query("SELECT * FROM preguntas")
    fun observarPreguntasConOpciones(): Flow<List<PreguntaConOpciones>>

    @Query("DELETE FROM preguntas")
    suspend fun borrarTodas()
}
