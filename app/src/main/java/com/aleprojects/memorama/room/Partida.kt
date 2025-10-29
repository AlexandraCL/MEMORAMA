package com.aleprojects.memorama.room

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "partidas")
data class Partida(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombreJugador: String,
    val movimientos: Int,
    val tiempo: String,
    val fueGanada: Boolean
)
