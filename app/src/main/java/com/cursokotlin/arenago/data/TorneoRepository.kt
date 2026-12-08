package com.cursokotlin.arenago.data

class TorneoRepository(private val dao: TorneoDao) {
    val torneos = dao.obtenerTodos()

    suspend fun insertar(torneo: Torneo) = dao.insertar(torneo)
    suspend fun actualizar(torneo: Torneo) = dao.actualizar(torneo)
    suspend fun eliminar(torneo: Torneo) = dao.eliminar(torneo)
}