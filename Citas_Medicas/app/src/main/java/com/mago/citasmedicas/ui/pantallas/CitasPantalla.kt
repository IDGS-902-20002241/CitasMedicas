package com.mago.citasmedicas.ui.pantallas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mago.citasmedicas.data.model.Cita
import com.mago.citasmedicas.ui.viewmodel.CitasUiState

@Composable
fun CitasScreen(
    uiState: CitasUiState,
    onNuevaCita: () -> Unit,
    onEditarCita: (Int) -> Unit,
    onEliminarCita: (Int) -> Unit,
    onRecargar: () -> Unit,
    onLimpiarMensajes: () -> Unit
) {
    val snackbarHostState = remember {
        SnackbarHostState()
    }

    var citaAEliminar by remember {
        mutableStateOf<Int?>(null)
    }

    LaunchedEffect(uiState.mensaje) {
        val mensajeExito = uiState.mensaje

        if (mensajeExito != null) {
            snackbarHostState.showSnackbar(
                message = mensajeExito,
                duration = SnackbarDuration.Long
            )

            onLimpiarMensajes()
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState
            )
        },
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.primary
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(
                            horizontal = 16.dp,
                            vertical = 10.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Citas médicas",
                        color = MaterialTheme.colorScheme.onPrimary,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )

                    TextButton(
                        onClick = {
                            onRecargar()
                        }
                    ) {
                        Text(
                            text = "Actualizar",
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    onNuevaCita()
                }
            ) {
                Text(
                    text = "+",
                    fontSize = 28.sp
                )
            }
        }
    ) { paddingValues ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (
                uiState.citas.isEmpty() &&
                !uiState.cargando
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "No hay citas registradas",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(
                        modifier = Modifier.size(16.dp)
                    )

                    Button(
                        onClick = {
                            onRecargar()
                        }
                    ) {
                        Text("Volver a consultar")
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = uiState.citas,
                        key = { cita ->
                            cita.id
                        }
                    ) { cita ->
                        CitaCard(
                            cita = cita,
                            onEditar = {
                                onEditarCita(cita.id)
                            },
                            onEliminar = {
                                citaAEliminar = cita.id
                            }
                        )
                    }
                }
            }

            if (uiState.cargando) {
                Box(
                    modifier = Modifier
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = Color.White.copy(
                            alpha = 0.90f
                        ),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
            }
        }
    }

    if (citaAEliminar != null) {
        AlertDialog(
            onDismissRequest = {
                citaAEliminar = null
            },
            title = {
                Text("Eliminar cita")
            },
            text = {
                Text(
                    "¿Estás seguro de que deseas eliminar esta cita?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val id = citaAEliminar
                        citaAEliminar = null

                        if (id != null) {
                            onEliminarCita(id)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor =
                            MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        citaAEliminar = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun CitaCard(
    cita: Cita,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    val colorEstado = when (cita.estado) {
        "CONFIRMADA" ->
            MaterialTheme.colorScheme.primaryContainer

        "ATENDIDA" ->
            MaterialTheme.colorScheme.tertiaryContainer

        "CANCELADA" ->
            MaterialTheme.colorScheme.errorContainer

        else ->
            MaterialTheme.colorScheme.secondaryContainer
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = cita.pacienteNombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    color = colorEstado,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = cita.estado,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 5.dp
                        )
                    )
                }
            }

            Text(
                text = "Médico: ${cita.medico}"
            )

            Text(
                text = "Especialidad: ${cita.especialidad}"
            )

            Text(
                text = "Fecha: ${cita.fecha}"
            )

            Text(
                text = "Hora: ${cita.hora}"
            )

            Text(
                text = "Teléfono: ${cita.pacienteTelefono}"
            )

            if (!cita.pacienteCorreo.isNullOrBlank()) {
                Text(
                    text = "Correo: ${cita.pacienteCorreo}"
                )
            }

            Text(
                text = "Motivo: ${cita.motivo}"
            )

            HorizontalDivider(
                modifier = Modifier.padding(
                    vertical = 6.dp
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onEditar()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Editar")
                }

                Button(
                    onClick = {
                        onEliminar()
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor =
                            MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Eliminar")
                }
            }
        }
    }
}