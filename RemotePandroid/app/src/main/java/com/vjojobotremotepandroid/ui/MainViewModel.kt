package com.vjojobotremotepandroid.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.vjojobotremotepandroid.model.DeviceRequest
import com.vjojobotremotepandroid.model.VolumeRequest
import com.vjojobotremotepandroid.network.RemotePcApi
import com.vjojobotremotepandroid.network.RetrofitClient
import com.vjojobotremotepandroid.network.ServerResolver
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.Response

data class HomeUiState(
    val isSearching: Boolean = false,
    val connectedTo: String? = null,
    val devices: List<String> = emptyList(),
    val selectedDevice: String? = null,
    val isLoadingDevices: Boolean = false,
    val errorMessage: String? = null
)

class MainViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var api: RemotePcApi? = RetrofitClient.apiOrNull
    private val gson = Gson()

    init {
        if (RetrofitClient.apiOrNull != null) {
            loadDevices()
        }
    }

    fun searchServer() {
        if (_uiState.value.isSearching) return
        _uiState.update { it.copy(isSearching = true, errorMessage = null) }
        viewModelScope.launch {
            val baseUrl = ServerResolver.resolveBaseUrl()
            _uiState.update { it.copy(isSearching = false) }
            if (baseUrl != null) {
                api = RetrofitClient.configure(baseUrl)
                _uiState.update { it.copy(connectedTo = baseUrl) }
                loadDevices()
            } else {
                _uiState.update {
                    it.copy(errorMessage = "No se encontró ningún servidor. Verifica que la PC esté encendida y en la misma red.")
                }
            }
        }
    }

    fun loadDevices() {
        val currentApi = requireApi() ?: return
        _uiState.update { it.copy(isLoadingDevices = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val devices = currentApi.getDevices()
                _uiState.update { state ->
                    state.copy(
                        devices = devices,
                        isLoadingDevices = false,
                        selectedDevice = state.selectedDevice?.takeIf { it in devices } ?: devices.firstOrNull()
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingDevices = false,
                        errorMessage = "No se pudieron cargar los dispositivos de audio. Verifica la conexión con el servidor."
                    )
                }
            }
        }
    }

    fun setVolume(level: Float) {
        val currentApi = requireApi() ?: return
        val request = VolumeRequest(level.toDouble())
        launchCommand("No se pudo cambiar el volumen.", request) {
            currentApi.setVolume(request)
        }
    }

    fun selectDevice(deviceName: String) {
        val currentApi = requireApi() ?: return
        _uiState.update { it.copy(selectedDevice = deviceName) }
        val request = DeviceRequest(deviceName)
        launchCommand("No se pudo cambiar el dispositivo de salida.", request) {
            currentApi.setDevice(request)
        }
    }

    fun playPause() {
        val currentApi = requireApi() ?: return
        launchCommand("No se pudo enviar la orden de play/pausa.") {
            currentApi.playPause()
        }
    }

    fun next() {
        val currentApi = requireApi() ?: return
        launchCommand("No se pudo enviar la orden de siguiente.") {
            currentApi.next()
        }
    }

    fun previous() {
        val currentApi = requireApi() ?: return
        launchCommand("No se pudo enviar la orden de anterior.") {
            currentApi.previous()
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun requireApi(): RemotePcApi? {
        val currentApi = api
        if (currentApi == null) {
            _uiState.update { it.copy(errorMessage = "Conecta primero con un servidor (Buscar servidor).") }
        }
        return currentApi
    }

    private fun launchCommand(
        errorMessage: String,
        requestBody: Any? = null,
        action: suspend () -> Response<Unit>
    ) {
        viewModelScope.launch {
            try {
                val response = action()
                if (!response.isSuccessful) {
                    val detail = response.errorBody()?.string()
                    _uiState.update { it.copy(errorMessage = buildError(errorMessage, requestBody, detail)) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = buildError(errorMessage, requestBody, e.message)) }
            }
        }
    }

    private fun buildError(errorMessage: String, requestBody: Any?, detail: String?): String =
        buildString {
            append(errorMessage)
            if (requestBody != null) {
                append("\nJSON enviado: ")
                append(gson.toJson(requestBody))
            }
            if (!detail.isNullOrBlank()) {
                append("\nDetalle: ")
                append(detail)
            }
        }
}