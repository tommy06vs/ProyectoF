package com.example.pf_paseador.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pf_paseador.remote.modelo.availability.AvailabilityRequest
import com.example.pf_paseador.remote.modelo.walk.WalkResponse
import com.example.pf_paseador.remote.retrofit.PaseoRepository
import com.example.pf_paseador.remote.retrofit.RetrofitRepository.api
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PaseoViewModel: ViewModel() {
    private val repositorio = PaseoRepository

    private val _walksPendiente = MutableStateFlow<List<WalkResponse>>(emptyList())
    val walksPendiente = _walksPendiente.asStateFlow()

    private val _walksAceptados = MutableStateFlow<List<WalkResponse>>(emptyList())
    val walksAceptados = _walksAceptados.asStateFlow()

    private val _walksRechazado = MutableStateFlow<List<WalkResponse>>(emptyList())
    val walksRechazado = _walksRechazado.asStateFlow()

    private val _walksFinalizado = MutableStateFlow<List<WalkResponse>>(emptyList())
    val walksFinalizado = _walksFinalizado.asStateFlow()

    private val _isAvailable = MutableStateFlow<Boolean?>(null)
    val isAvailable = _isAvailable.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun cargarPendientes() = viewModelScope.launch {
        repositorio.getPendientes().onSuccess { _walksPendiente.value = it }
    }

    fun cargarAceptados() = viewModelScope.launch {
        repositorio.getAceptados().onSuccess { _walksAceptados.value = it }
    }

    fun cargarFinalizados() = viewModelScope.launch {
        repositorio.getFinalizados().onSuccess { _walksFinalizado.value = it }
    }

    fun cargarRechazados() = viewModelScope.launch {
        repositorio.getRechazados().onSuccess { _walksRechazado.value = it }
    }

    fun updateStatus(id: Int, status: String) {
        viewModelScope.launch {
            try {
                _loading.value = true

                when (status) {
                    "accept" -> repositorio.acceptWalk(id)
                    "reject" -> repositorio.rejectWalk(id)
                }

                // recargar lista de pendientes
                cargarPendientes()

            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }

    fun loadAceptados() {
        viewModelScope.launch {
            try {
                _loading.value = true
                val data = repositorio.getAcceptedWalks()   // <--- AQUÍ SE LLAMA A RETROFIT
                _walksAceptados.value = data
            } catch (e: Exception) {
                _error.value = "Error al cargar paseos aceptados"
            } finally {
                _loading.value = false
            }
        }
    }
    fun startWalk(id: Int, onSuccess: () -> Unit, onError: () -> Unit) {
        viewModelScope.launch {
            try {
                val response = repositorio.startWalk(id)
                // Actualiza lista local
                loadAceptados()
                onSuccess()
            } catch (e: Exception) {
                onError()
            }
        }
    }


}