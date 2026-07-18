package com.mago.citasmedicas.data.network

import com.mago.citasmedicas.data.model.Cita
import com.mago.citasmedicas.data.model.CitaRequest
import com.mago.citasmedicas.data.model.CitaResponse
import com.mago.citasmedicas.data.model.MensajeResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface CitasApi {

    @GET("api/citas")
    suspend fun listarCitas(): List<Cita>

    @GET("api/citas/{id}")
    suspend fun obtenerCita(
        @Path("id") id: Int
    ): Cita

    @POST("api/citas")
    suspend fun crearCita(
        @Body cita: CitaRequest
    ): CitaResponse

    @PUT("api/citas/{id}")
    suspend fun actualizarCita(
        @Path("id") id: Int,
        @Body cita: CitaRequest
    ): CitaResponse

    @DELETE("api/citas/{id}")
    suspend fun eliminarCita(
        @Path("id") id: Int
    ): MensajeResponse
}