package com.aleprojects.memorama.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query


@Dao
interface PartidaDao {
    @Insert
    suspend fun insertar(partida: Partida)

    @Query("SELECT * FROM partidas ORDER BY id DESC")
    suspend fun obtenerTodas(): List<Partida>
}
