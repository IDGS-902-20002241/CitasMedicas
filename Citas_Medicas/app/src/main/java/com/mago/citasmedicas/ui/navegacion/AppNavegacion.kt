package com.mago.citasmedicas.ui.navegacion

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mago.citasmedicas.ui.pantallas.CitasScreen
import com.mago.citasmedicas.ui.pantallas.FormularioCitaScreen
import com.mago.citasmedicas.ui.viewmodel.CitasViewModel
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val viewModel: CitasViewModel = viewModel()

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = "lista"
    ) {
        composable("lista") {
            CitasScreen(
                uiState = uiState,
                onNuevaCita = {
                    navController.navigate("nueva")
                },
                onEditarCita = { id ->
                    navController.navigate("editar/$id")
                },
                onEliminarCita = { id ->
                    viewModel.eliminarCita(id)
                },
                onRecargar = {
                    viewModel.cargarCitas()
                },
                onLimpiarMensajes = {
                    viewModel.limpiarMensajes()
                }
            )
        }

        composable("nueva") {
            FormularioCitaScreen(
                cita = null,
                cargando = uiState.cargando,
                errorServidor = uiState.error,
                onGuardar = { nuevaCita ->
                    viewModel.crearCita(nuevaCita) {
                        navController.popBackStack()
                    }
                },
                onVolver = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = "editar/{citaId}",
            arguments = listOf(
                navArgument("citaId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val citaId = backStackEntry.arguments
                ?.getInt("citaId")
                ?: -1

            val cita = viewModel.buscarCita(citaId)

            if (cita != null) {
                FormularioCitaScreen(
                    cita = cita,
                    cargando = uiState.cargando,
                    errorServidor = uiState.error,
                    onGuardar = { citaEditada ->
                        viewModel.actualizarCita(
                            id = citaId,
                            cita = citaEditada
                        ) {
                            navController.popBackStack()
                        }
                    },
                    onVolver = {
                        navController.popBackStack()
                    }
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    if (uiState.cargando) {
                        CircularProgressIndicator()
                    } else {
                        Text("No se encontró la cita")
                    }
                }
            }
        }
    }

    val mensajeError = uiState.error

    if (mensajeError != null) {
        AlertDialog(
            onDismissRequest = {
                viewModel.limpiarMensajes()
            },
            title = {
                Text("Error de comunicación")
            },
            text = {
                Text(mensajeError)
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.limpiarMensajes()
                    }
                ) {
                    Text("Aceptar")
                }
            }
        )
    }
}