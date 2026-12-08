package com.cursokotlin.arenago

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cursokotlin.arenago.ui.screens.ColoresClaros
import com.cursokotlin.arenago.ui.screens.ColoresOscuros
import com.cursokotlin.arenago.ui.screens.FormularioScreen
import com.cursokotlin.arenago.ui.screens.ListaScreen
import com.cursokotlin.arenago.viewmodel.TorneoViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            val preferencias = getSharedPreferences("ajustes", MODE_PRIVATE)
            var modoOscuro by remember { mutableStateOf(preferencias.getBoolean("oscuro", false)) }

            MaterialTheme(colorScheme = if (modoOscuro) ColoresOscuros else ColoresClaros) {
                val navController = rememberNavController()
                val torneoViewModel: TorneoViewModel = viewModel()

                NavHost(navController, startDestination = "lista") {
                    composable("lista") {
                        ListaScreen(
                            viewModel = torneoViewModel,
                            modoOscuro = modoOscuro,
                            alCambiarTema = {
                                modoOscuro = !modoOscuro
                                preferencias.edit().putBoolean("oscuro", modoOscuro).apply()
                            },
                            alAgregar = { navController.navigate("formulario/0") },
                            alEditar = { id -> navController.navigate("formulario/$id") }
                        )
                    }
                    composable("formulario/{id}") { entrada ->
                        val id = entrada.arguments?.getString("id")?.toInt() ?: 0
                        FormularioScreen(
                            viewModel = torneoViewModel,
                            torneoId = id,
                            alRegresar = { navController.popBackStack("lista", false) }
                        )
                    }
                }
            }
        }
    }
}