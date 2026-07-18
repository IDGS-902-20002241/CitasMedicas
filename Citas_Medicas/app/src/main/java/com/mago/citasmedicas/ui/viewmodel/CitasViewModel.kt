package com.mago.citasmedicas.ui.viewmodel

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.JsonParseException
import com.google.gson.stream.MalformedJsonException
import com.mago.citasmedicas.data.model.Cita
import com.mago.citasmedicas.data.model.CitaRequest
import com.mago.citasmedicas.data.repository.CitasRepository
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class CitasUiState(
    val citas: List<Cita> = emptyList(),
    val cargando: Boolean = false,
    val mensaje: String? = null,
    val error: String? = null
)

class CitasViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository = CitasRepository()

    private val _uiState = MutableStateFlow(
        CitasUiState()
    )

    val uiState: StateFlow<CitasUiState> =
        _uiState.asStateFlow()

    init {
        cargarCitas()
    }

    fun cargarCitas() {
        viewModelScope.launch {
            iniciarCarga()

            if (!comprobarConexion()) {
                return@launch
            }

            try {
                val citas = repository.listarCitas()

                Log.i(
                    TAG,
                    "GET exitoso. Citas recibidas: ${citas.size}"
                )

                _uiState.value = CitasUiState(
                    citas = citas,
                    cargando = false
                )
            } catch (excepcion: Exception) {
                mostrarError(excepcion)
            }
        }
    }

    fun crearCita(
        cita: CitaRequest,
        alCompletar: () -> Unit
    ) {
        viewModelScope.launch {
            iniciarCarga()

            if (!comprobarConexion()) {
                return@launch
            }

            try {
                val respuesta =
                    repository.crearCita(cita)

                val citasActualizadas =
                    repository.listarCitas()

                Log.i(
                    TAG,
                    "POST exitoso. Cita creada con ID: ${respuesta.cita.id}"
                )

                _uiState.value = CitasUiState(
                    citas = citasActualizadas,
                    cargando = false,
                    mensaje = respuesta.mensaje
                )

                alCompletar()
            } catch (excepcion: Exception) {
                mostrarError(excepcion)
            }
        }
    }

    fun actualizarCita(
        id: Int,
        cita: CitaRequest,
        alCompletar: () -> Unit
    ) {
        viewModelScope.launch {
            iniciarCarga()

            if (!comprobarConexion()) {
                return@launch
            }

            try {
                val respuesta =
                    repository.actualizarCita(
                        id = id,
                        cita = cita
                    )

                val citasActualizadas =
                    repository.listarCitas()

                Log.i(
                    TAG,
                    "PUT exitoso. Cita actualizada: $id"
                )

                _uiState.value = CitasUiState(
                    citas = citasActualizadas,
                    cargando = false,
                    mensaje = respuesta.mensaje
                )

                alCompletar()
            } catch (excepcion: Exception) {
                mostrarError(excepcion)
            }
        }
    }

    fun eliminarCita(id: Int) {
        viewModelScope.launch {
            iniciarCarga()

            if (!comprobarConexion()) {
                return@launch
            }

            try {
                val respuesta =
                    repository.eliminarCita(id)

                val citasActualizadas =
                    repository.listarCitas()

                Log.i(
                    TAG,
                    "DELETE exitoso. Cita eliminada: $id"
                )

                _uiState.value = CitasUiState(
                    citas = citasActualizadas,
                    cargando = false,
                    mensaje = respuesta.mensaje
                )
            } catch (excepcion: Exception) {
                mostrarError(excepcion)
            }
        }
    }

    fun buscarCita(id: Int): Cita? {
        return _uiState.value.citas.find { cita ->
            cita.id == id
        }
    }

    fun limpiarMensajes() {
        _uiState.update { estadoActual ->
            estadoActual.copy(
                mensaje = null,
                error = null
            )
        }
    }

    private fun iniciarCarga() {
        _uiState.update { estadoActual ->
            estadoActual.copy(
                cargando = true,
                mensaje = null,
                error = null
            )
        }
    }

    private fun comprobarConexion(): Boolean {
        if (hayConexionDisponible()) {
            return true
        }

        val mensaje =
            "No existe conexión a Internet. Verifica el Wi-Fi o los datos móviles."

        Log.e(
            TAG,
            "SIN_INTERNET: $mensaje"
        )

        _uiState.update { estadoActual ->
            estadoActual.copy(
                cargando = false,
                error = mensaje
            )
        }

        return false
    }

    private fun hayConexionDisponible(): Boolean {
        val connectivityManager =
            getApplication<Application>()
                .getSystemService(
                    Context.CONNECTIVITY_SERVICE
                ) as ConnectivityManager

        val redActiva =
            connectivityManager.activeNetwork
                ?: return false

        val capacidades =
            connectivityManager.getNetworkCapabilities(
                redActiva
            ) ?: return false

        return capacidades.hasCapability(
            NetworkCapabilities.NET_CAPABILITY_INTERNET
        )
    }

    private fun mostrarError(excepcion: Exception) {
        val mensaje = when (excepcion) {
            is UnknownHostException ->
                "No existe conexión a Internet o la dirección del servidor es incorrecta."

            is ConnectException ->
                "El servidor Flask no responde. Verifica que se encuentre encendido."

            is SocketTimeoutException ->
                "El servidor Flask tardó demasiado tiempo en responder."

            is JsonParseException,
            is MalformedJsonException ->
                "Error al convertir los datos JSON recibidos del servidor."

            is IllegalStateException -> {
                val detalle = excepcion.message.orEmpty()

                if (
                    detalle.contains("Expected BEGIN_ARRAY") ||
                    detalle.contains("Expected BEGIN_OBJECT") ||
                    detalle.contains("Expected a string")
                ) {
                    "Error al convertir los datos JSON recibidos del servidor."
                } else {
                    "Ocurrió un error inesperado: ${
                        excepcion.localizedMessage ?: "sin detalles"
                    }"
                }
            }

            is HttpException -> {
                when (excepcion.code()) {
                    400 ->
                        "Los datos enviados no son válidos."

                    404 ->
                        "La cita solicitada no fue encontrada."

                    in 500..599 ->
                        "Ocurrió un error interno del servidor."

                    else ->
                        "Ocurrió un error HTTP ${excepcion.code()}."
                }
            }

            else ->
                "Ocurrió un error inesperado: ${
                    excepcion.localizedMessage
                        ?: "sin detalles"
                }"
        }

        Log.e(
            TAG,
            """
            ERROR DE COMUNICACIÓN
            Tipo: ${excepcion.javaClass.simpleName}
            Mensaje mostrado: $mensaje
            Detalle técnico: ${excepcion.message}
            """.trimIndent(),
            excepcion
        )

        _uiState.update { estadoActual ->
            estadoActual.copy(
                cargando = false,
                error = mensaje
            )
        }
    }

    companion object {
        private const val TAG = "CitasMedicas"
    }
}