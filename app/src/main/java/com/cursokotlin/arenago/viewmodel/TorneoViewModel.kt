package com.cursokotlin.arenago.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.cursokotlin.arenago.data.AppDatabase
import com.cursokotlin.arenago.data.Torneo
import com.cursokotlin.arenago.data.TorneoRepository
import java.text.SimpleDateFormat
import java.util.Locale
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TorneoViewModel(application: Application) : AndroidViewModel(application) {

    private val repository =
        TorneoRepository(AppDatabase.obtener(application).torneoDao())

    val torneos = repository.torneos.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    fun validar(
        nombre: String,
        categoria: String,
        fecha: String,
        lugar: String,
        participantes: String
    ): Map<String, String> {
        val errores = mutableMapOf<String, String>()
        if (nombre.trim().length < 3 || nombre.none { it.isLetter() }) errores["nombre"] = "Mínimo 3 caracteres, con letras"
        if (categoria.isBlank()) errores["categoria"] = "Elige una categoría"
        if (!esFechaValida(fecha)) errores["fecha"] = "Usa una fecha real: dd/mm/aaaa"
        if (lugar.trim().length < 3 || lugar.none { it.isLetter() }) errores["lugar"] = "Mínimo 3 caracteres, con letras"
        val cantidad = participantes.toIntOrNull()
        if (cantidad == null || cantidad < 2) {
            errores["participantes"] = "Escribe un número de 2 o más"
        }
        return errores
    }

    private fun esFechaValida(fecha: String): Boolean {
        if (!Regex("""\d{2}/\d{2}/\d{4}""").matches(fecha)) return false
        val formato = SimpleDateFormat("dd/MM/yyyy", Locale.US)
        formato.isLenient = false
        return runCatching { formato.parse(fecha) }.isSuccess
    }

    fun guardar(torneo: Torneo, alTerminar: (Boolean) -> Unit) {
        viewModelScope.launch {
            val resultado = runCatching {
                if (torneo.id == 0) repository.insertar(torneo)
                else repository.actualizar(torneo)
            }
            alTerminar(resultado.isSuccess)
        }
    }

    fun eliminar(torneo: Torneo, alTerminar: (Boolean) -> Unit) {
        viewModelScope.launch {
            val resultado = runCatching { repository.eliminar(torneo) }
            alTerminar(resultado.isSuccess)
        }
    }
}