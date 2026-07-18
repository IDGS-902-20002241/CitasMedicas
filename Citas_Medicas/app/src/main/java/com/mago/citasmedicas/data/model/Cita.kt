package com.mago.citasmedicas.data.model

import com.google.gson.annotations.SerializedName

data class Cita(
    val id: Int,

    @SerializedName("paciente_nombre")
    val pacienteNombre: String,

    @SerializedName("paciente_telefono")
    val pacienteTelefono: String,

    @SerializedName("paciente_correo")
    val pacienteCorreo: String?,

    val medico: String,
    val especialidad: String,
    val fecha: String,
    val hora: String,
    val motivo: String,
    val estado: String,

    @SerializedName("creado_en")
    val creadoEn: String?,

    @SerializedName("actualizado_en")
    val actualizadoEn: String?
)

data class CitaRequest(
    @SerializedName("paciente_nombre")
    val pacienteNombre: String,

    @SerializedName("paciente_telefono")
    val pacienteTelefono: String,

    @SerializedName("paciente_correo")
    val pacienteCorreo: String?,

    val medico: String,
    val especialidad: String,
    val fecha: String,
    val hora: String,
    val motivo: String,
    val estado: String
)

data class CitaResponse(
    val mensaje: String,
    val cita: Cita
)

data class MensajeResponse(
    val mensaje: String
)