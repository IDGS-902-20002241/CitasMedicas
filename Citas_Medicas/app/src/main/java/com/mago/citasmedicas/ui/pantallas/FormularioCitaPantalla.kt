package com.mago.citasmedicas.ui.pantallas


import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mago.citasmedicas.data.model.Cita
import com.mago.citasmedicas.data.model.CitaRequest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun FormularioCitaScreen(
    cita: Cita?,
    cargando: Boolean,
    errorServidor: String?,
    onGuardar: (CitaRequest) -> Unit,
    onVolver: () -> Unit
) {
    var pacienteNombre by rememberSaveable(cita?.id) {
        mutableStateOf(cita?.pacienteNombre.orEmpty())
    }
    var telefono by rememberSaveable(cita?.id) {
        mutableStateOf(cita?.pacienteTelefono.orEmpty())
    }
    var correo by rememberSaveable(cita?.id) {
        mutableStateOf(cita?.pacienteCorreo.orEmpty())
    }
    var medico by rememberSaveable(cita?.id) {
        mutableStateOf(cita?.medico.orEmpty())
    }
    var especialidad by rememberSaveable(cita?.id) {
        mutableStateOf(cita?.especialidad.orEmpty())
    }
    var fecha by rememberSaveable(cita?.id) {
        mutableStateOf(cita?.fecha.orEmpty())
    }
    var hora by rememberSaveable(cita?.id) {
        mutableStateOf(cita?.hora.orEmpty())
    }
    var motivo by rememberSaveable(cita?.id) {
        mutableStateOf(cita?.motivo.orEmpty())
    }
    var estado by rememberSaveable(cita?.id) {
        mutableStateOf(cita?.estado ?: "PENDIENTE")
    }

    var errores by remember {
        mutableStateOf<Map<String, String>>(emptyMap())
    }

    var menuEstadoAbierto by remember {
        mutableStateOf(false)
    }

    val estados = listOf(
        "PENDIENTE",
        "CONFIRMADA",
        "ATENDIDA",
        "CANCELADA"
    )

    Scaffold(
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.primary
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onVolver) {
                        Text(
                            text = "Volver",
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }

                    Text(
                        text = if (cita == null) {
                            "Nueva cita"
                        } else {
                            "Editar cita"
                        },
                        color = MaterialTheme.colorScheme.onPrimary,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { paddingValues ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .imePadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CampoFormulario(
                    valor = pacienteNombre,
                    onCambio = { pacienteNombre = it },
                    etiqueta = "Nombre del paciente",
                    error = errores["paciente_nombre"]
                )

                CampoFormulario(
                    valor = telefono,
                    onCambio = { telefono = it.filter(Char::isDigit) },
                    etiqueta = "Teléfono",
                    error = errores["telefono"],
                    keyboardType = KeyboardType.Phone
                )

                CampoFormulario(
                    valor = correo,
                    onCambio = { correo = it },
                    etiqueta = "Correo electrónico (opcional)",
                    error = errores["correo"],
                    keyboardType = KeyboardType.Email
                )

                CampoFormulario(
                    valor = medico,
                    onCambio = { medico = it },
                    etiqueta = "Nombre del médico",
                    error = errores["medico"]
                )

                CampoFormulario(
                    valor = especialidad,
                    onCambio = { especialidad = it },
                    etiqueta = "Especialidad",
                    error = errores["especialidad"]
                )

                CampoFormulario(
                    valor = fecha,
                    onCambio = { fecha = it },
                    etiqueta = "Fecha (YYYY-MM-DD)",
                    error = errores["fecha"],
                    keyboardType = KeyboardType.Number
                )

                CampoFormulario(
                    valor = hora,
                    onCambio = { hora = it },
                    etiqueta = "Hora (HH:MM)",
                    error = errores["hora"],
                    keyboardType = KeyboardType.Text
                )

                CampoFormulario(
                    valor = motivo,
                    onCambio = { motivo = it },
                    etiqueta = "Motivo de la consulta",
                    error = errores["motivo"],
                    maxLines = 3
                )

                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedButton(
                        onClick = {
                            menuEstadoAbierto = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Estado: $estado")
                    }

                    DropdownMenu(
                        expanded = menuEstadoAbierto,
                        onDismissRequest = {
                            menuEstadoAbierto = false
                        }
                    ) {
                        estados.forEach { opcion ->
                            DropdownMenuItem(
                                text = {
                                    Text(opcion)
                                },
                                onClick = {
                                    estado = opcion
                                    menuEstadoAbierto = false
                                }
                            )
                        }
                    }
                }

                if (errorServidor != null) {
                    Text(
                        text = errorServidor,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Button(
                    onClick = {
                        errores = validarFormulario(
                            pacienteNombre = pacienteNombre,
                            telefono = telefono,
                            correo = correo,
                            medico = medico,
                            especialidad = especialidad,
                            fecha = fecha,
                            hora = hora,
                            motivo = motivo
                        )

                        if (errores.isEmpty()) {
                            onGuardar(
                                CitaRequest(
                                    pacienteNombre = pacienteNombre.trim(),
                                    pacienteTelefono = telefono.trim(),
                                    pacienteCorreo = correo.trim().ifBlank { null },
                                    medico = medico.trim(),
                                    especialidad = especialidad.trim(),
                                    fecha = fecha.trim(),
                                    hora = hora.trim(),
                                    motivo = motivo.trim(),
                                    estado = estado
                                )
                            )
                        }
                    },
                    enabled = !cargando,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (cita == null) {
                            "Registrar cita"
                        } else {
                            "Guardar cambios"
                        }
                    )
                }
            }

            if (cargando) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.90f)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CampoFormulario(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    error: String?,
    keyboardType: KeyboardType = KeyboardType.Text,
    maxLines: Int = 1
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = {
            Text(etiqueta)
        },
        isError = error != null,
        supportingText = {
            if (error != null) {
                Text(error)
            }
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType
        ),
        singleLine = maxLines == 1,
        maxLines = maxLines,
        modifier = Modifier.fillMaxWidth()
    )
}

private fun validarFormulario(
    pacienteNombre: String,
    telefono: String,
    correo: String,
    medico: String,
    especialidad: String,
    fecha: String,
    hora: String,
    motivo: String
): Map<String, String> {
    val errores = mutableMapOf<String, String>()

    if (pacienteNombre.trim().length < 3) {
        errores["paciente_nombre"] =
            "Ingresa un nombre de al menos 3 caracteres"
    }

    if (telefono.length !in 7..15 || !telefono.all(Char::isDigit)) {
        errores["telefono"] =
            "Ingresa un teléfono numérico válido"
    }

    if (
        correo.isNotBlank() &&
        !Patterns.EMAIL_ADDRESS.matcher(correo).matches()
    ) {
        errores["correo"] =
            "Ingresa un correo electrónico válido"
    }

    if (medico.trim().length < 3) {
        errores["medico"] =
            "Ingresa el nombre del médico"
    }

    if (especialidad.trim().length < 3) {
        errores["especialidad"] =
            "Ingresa una especialidad"
    }

    val formatoFecha = SimpleDateFormat(
        "yyyy-MM-dd",
        Locale.getDefault()
    ).apply {
        isLenient = false
    }

    val formatoHora = SimpleDateFormat(
        "HH:mm",
        Locale.getDefault()
    ).apply {
        isLenient = false
    }

    val fechaValida = try {
        formatoFecha.parse(fecha)
        fecha.matches(Regex("\\d{4}-\\d{2}-\\d{2}"))
    } catch (_: Exception) {
        false
    }

    val horaValida = try {
        formatoHora.parse(hora)
        hora.matches(Regex("\\d{2}:\\d{2}"))
    } catch (_: Exception) {
        false
    }

    if (!fechaValida) {
        errores["fecha"] =
            "Usa una fecha válida en formato YYYY-MM-DD"
    }

    if (!horaValida) {
        errores["hora"] =
            "Usa una hora válida en formato HH:MM"
    }

    if (fechaValida && horaValida) {
        val formatoCompleto = SimpleDateFormat(
            "yyyy-MM-dd HH:mm",
            Locale.getDefault()
        ).apply {
            isLenient = false
        }

        val fechaCita = formatoCompleto.parse("$fecha $hora")

        if (fechaCita != null && fechaCita.before(Date())) {
            errores["fecha"] =
                "La cita no puede registrarse en el pasado"
        }
    }

    if (motivo.trim().length < 5) {
        errores["motivo"] =
            "Describe brevemente el motivo de la consulta"
    }

    return errores
}