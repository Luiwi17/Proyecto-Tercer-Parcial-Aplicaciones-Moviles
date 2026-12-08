package com.cursokotlin.arenago.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "torneos")
data class Torneo(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val categoria: String,
    val fecha: String,
    val lugar: String,
    val participantes: Int
)