package com.cursokotlin.arenago.ui.screens

import android.widget.Toast
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.cursokotlin.arenago.data.Torneo
import com.cursokotlin.arenago.viewmodel.TorneoViewModel
import androidx.compose.foundation.clickable

@Composable
fun FormularioScreen(viewModel: TorneoViewModel, torneoId: Int, alRegresar: () -> Unit) {
    val torneos by viewModel.torneos.collectAsState()
    val actual = torneos.find { it.id == torneoId }
    val context = LocalContext.current

    var nombre by rememberSaveable(actual?.id) { mutableStateOf(actual?.nombre ?: "") }
    var categoria by rememberSaveable(actual?.id) { mutableStateOf(actual?.categoria ?: "") }
    var fecha by rememberSaveable(actual?.id) { mutableStateOf(actual?.fecha ?: "") }
    var lugar by rememberSaveable(actual?.id) { mutableStateOf(actual?.lugar ?: "") }
    var participantes by rememberSaveable(actual?.id) {
        mutableStateOf(actual?.participantes?.toString() ?: "")
    }
    var errores by remember { mutableStateOf(emptyMap<String, String>()) }
    var guardando by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            BarraSuperior(if (torneoId == 0) "Nuevo torneo" else "Editar torneo", alRegresar)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CampoTexto("Nombre del torneo", nombre, errores["nombre"]) { nombre = it }

            Text("Categoría")
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Fútbol", "Básquet", "Videojuegos").forEach { opcion ->
                    FilterChip(
                        selected = categoria == opcion,
                        onClick = { categoria = opcion },
                        label = { Text(opcion) }
                    )
                }
            }
            errores["categoria"]?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            CampoFecha(fecha, errores["fecha"]) { fecha = it }
            CampoTexto("Lugar o plataforma", lugar, errores["lugar"]) { lugar = it }
            CampoTexto(
                "Número de participantes", participantes, errores["participantes"],
                KeyboardType.Number
            ) { texto -> participantes = texto.filter { it.isDigit() }.take(3) }

            Button(
                onClick = {
                    errores = viewModel.validar(nombre, categoria, fecha, lugar, participantes)
                    if (errores.isNotEmpty()) {
                        Toast.makeText(context, "Revisa los campos", Toast.LENGTH_SHORT).show()
                    } else {
                        guardando = true
                        val torneo = Torneo(
                            torneoId, nombre.trim(), categoria, fecha,
                            lugar.trim(), participantes.toInt()
                        )
                        viewModel.guardar(torneo) { exito ->
                            val mensaje = if (exito) "Torneo guardado" else "No se pudo guardar"
                            Toast.makeText(context, mensaje, Toast.LENGTH_SHORT).show()
                            if (exito) alRegresar() else guardando = false
                        }
                    }
                },
                enabled = !guardando,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Guardar") }
        }
    }
}

@Composable
private fun CampoTexto(
    etiqueta: String,
    valor: String,
    error: String?,
    teclado: KeyboardType = KeyboardType.Text,
    alCambiar: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = alCambiar,
        label = { Text(etiqueta) },
        isError = error != null,
        supportingText = { if (error != null) Text(error) },
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CampoFecha(fecha: String, error: String?, alElegir: (String) -> Unit) {
    var mostrar by remember { mutableStateOf(false) }
    val formato = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.US)
    formato.timeZone = java.util.TimeZone.getTimeZone("UTC")

    Box {
        OutlinedTextField(
            value = fecha,
            onValueChange = {},
            readOnly = true,
            label = { Text("Fecha (toca para elegir)") },
            trailingIcon = { Text("📅") },
            isError = error != null,
            supportingText = { if (error != null) Text(error) },
            modifier = Modifier.fillMaxWidth()
        )
        Box(Modifier.matchParentSize().clickable { mostrar = true })
    }

    if (mostrar) {
        val estado = rememberDatePickerState(
            initialSelectedDateMillis = runCatching { formato.parse(fecha)?.time }.getOrNull()
        )
        DatePickerDialog(
            onDismissRequest = { mostrar = false },
            confirmButton = {
                TextButton(onClick = {
                    estado.selectedDateMillis?.let { alElegir(formato.format(java.util.Date(it))) }
                    mostrar = false
                }) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrar = false }) { Text("Cancelar") }
            }
        ) { DatePicker(state = estado) }
    }
}