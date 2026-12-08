package com.cursokotlin.arenago.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TorneoDao {
    @Insert
    suspend fun insertar(torneo: Torneo)

    @Query("SELECT * FROM torneos ORDER BY id DESC")
    fun obtenerTodos(): Flow<List<Torneo>>

    @Update
    suspend fun actualizar(torneo: Torneo)

    @Delete
    suspend fun eliminar(torneo: Torneo)
}