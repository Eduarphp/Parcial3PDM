package com.pdm0126.sondeouca.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.pdm0126.sondeouca.data.database.dao.OpcionVotoDao
import com.pdm0126.sondeouca.data.database.dao.PreguntaDao
import com.pdm0126.sondeouca.data.model.OpcionVoto
import com.pdm0126.sondeouca.data.model.Pregunta

@Database(entities = [Pregunta::class, OpcionVoto::class], version = 1, exportSchema = false)
abstract class SondeoDatabase : RoomDatabase() {
    abstract fun preguntaDao(): PreguntaDao
    abstract fun opcionVotoDao(): OpcionVotoDao
}
