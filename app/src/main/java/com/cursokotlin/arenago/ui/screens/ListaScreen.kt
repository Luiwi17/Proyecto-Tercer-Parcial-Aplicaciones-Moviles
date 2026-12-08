package com.cursokotlin.arenago.ui.screens

import android.widget.Toast
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.cursokotlin.arenago.data.Torneo
import com.cursokotlin.arenago.viewmodel.TorneoViewModel

@Composable
fun ListaScreen(
    viewModel: TorneoViewModel,
    modoOscuro: Boolean,
    alCambiarTema: () -> Unit,
    alAgregar: () -> Unit,
    alEditar: (Int) -> Unit
) {
    val torneos by viewModel.torneos.collectAsState()
    var filtro by rememberSaveable { mutableStateOf("Todos") }
    var porEliminar by remember { mutableStateOf<Torneo?>(null) }
    val context = LocalContext.current
    val visibles = torneos.filter { filtro == "Todos" || it.categoria == filtro }

    Scaffold(
        topBar = {
            BarraSuperior("🏆 ArenaGo") {
                TextButton(onClick = alCambiarTema) {
                    Text(if (modoOscuro) "☀️ Claro" else "🌙 Oscuro", color = Color.White)
                }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = alAgregar,
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            ) { Text("+ Nuevo torneo") }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Todos", "Fútbol", "Básquet", "Videojuegos").forEach { opcion ->
                    FilterChip(
                        selected = filtro == opcion,
                        onClick = { filtro = opcion },
                        label = { Text(opcion) }
                    )
                }
            }
            Text("Torneos: ${visibles.size}", Modifier.padding(horizontal = 16.dp))

            if (visibles.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("🏟️ No hay torneos para mostrar")
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(visibles, key = { it.id }) { torneo ->
                        TarjetaTorneo(
                            torneo = torneo,
                            alEditar = { alEditar(torneo.id) },
                            alEliminar = { porEliminar = torneo }
                        )
                    }
                }
            }
        }
    }

    porEliminar?.let { torneo ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("Eliminar torneo") },
            text = { Text("¿Seguro que quieres eliminar \"${torneo.nombre}\"?") },
            confirmButton = {
                TextButton(onClick = {
                    porEliminar = null
                    viewModel.eliminar(torneo) { exito ->
                        val mensaje = if (exito) "Torneo eliminado" else "No se pudo eliminar"
                        Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
                    }
                }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { porEliminar = null }) { Text("Cancelar") }
            }
        )
    }
}