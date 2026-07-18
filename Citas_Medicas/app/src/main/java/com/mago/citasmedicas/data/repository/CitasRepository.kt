package com.mago.citasmedicas.data.repository

import com.mago.citasmedicas.data.model.Cita
import com.mago.citasmedicas.data.model.CitaRequest
import com.mago.citasmedicas.data.model.CitaResponse
import com.mago.citasmedicas.data.model.MensajeResponse
import com.mago.citasmedicas.data.network.CitasApi
import com.mago.citasmedicas.data.network.RetrofitClient

class CitasRepository(
    private val api: CitasApi = RetrofitClient.citasApi
) {

    suspend fun listarCitas(): List<Cita> {
        return api.listarCitas()
    }

    suspend fun obtenerCita(id: Int): Cita {
        return api.obtenerCita(id)
    }

    suspend fun crearCita(cita: CitaRequest): CitaResponse {
        return api.crearCita(cita)
    }

    suspend fun actualizarCita(
        id: Int,
        cita: CitaRequest
    ): CitaResponse {
        return api.actualizarCita(id, cita)
    }

    suspend fun eliminarCita(id: Int): MensajeResponse {
        return api.eliminarCita(id)
    }
}