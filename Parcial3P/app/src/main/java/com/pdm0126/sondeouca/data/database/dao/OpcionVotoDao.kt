package com.pdm0126.sondeouca.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.pdm0126.sondeouca.data.model.OpcionVoto

@Dao
interface OpcionVotoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodas(opciones: List<OpcionVoto>)

    @Query("UPDATE opciones SET votos = :votos WHERE id = :opcionId AND preguntaId = :preguntaId")
    suspend fun actualizarVotos(opcionId: Int, preguntaId: Int, votos: Int)

    @Query("DELETE FROM opciones")
    suspend fun borrarTodas()
}
