package com.cursokotlin.arenago.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cursokotlin.arenago.data.Torneo

private val AzulArena = Color(0xFF0D1B2A)
private val NaranjaArena = Color(0xFFFF6B00)

val ColoresClaros = lightColorScheme(
    primary = AzulArena,
    onPrimary = Color.White,
    secondary = NaranjaArena,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDCC2),
    onSecondaryContainer = AzulArena,
    background = Color(0xFFF1F4F9),
    surface = Color.White
)

val ColoresOscuros = darkColorScheme(
    primary = Color(0xFFFF8A3D),
    onPrimary = AzulArena,
    secondary = NaranjaArena,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF8A3B00),
    onSecondaryContainer = Color.White,
    background = Color(0xFF0B121C),
    surface = Color(0xFF172436)
)

fun iconoCategoria(categoria: String) = when (categoria) {
    "Fútbol" -> "⚽"
    "Básquet" -> "🏀"
    "Videojuegos" -> "🎮"
    else -> "🏆"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BarraSuperior(
    titulo: String,
    alRegresar: (() -> Unit)? = null,
    acciones: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = { Text(titulo, fontWeight = FontWeight.Bold) },
        navigationIcon = {
            if (alRegresar != null) {
                TextButton(onClick = alRegresar) {
                    Text("←", color = Color.White, fontSize = 24.sp)
                }
            }
        },
        actions = acciones,
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = AzulArena,
            titleContentColor = Color.White
        )
    )
}

@Composable
fun TarjetaTorneo(torneo: Torneo, alEditar: () -> Unit, alEliminar: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) { Text(iconoCategoria(torneo.categoria), fontSize = 28.sp) }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(torneo.nombre, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(torneo.categoria, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(12.dp))
            Text("📅  ${torneo.fecha}")
            Text("📍  ${torneo.lugar}")
            Text("👥  ${torneo.participantes} participantes")
            Row(Modifier.align(Alignment.End)) {
                TextButton(onClick = alEditar) { Text("Editar") }
                TextButton(onClick = alEliminar) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}