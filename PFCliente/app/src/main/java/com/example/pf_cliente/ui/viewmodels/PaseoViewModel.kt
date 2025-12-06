package com.example.pf_cliente.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pf_cliente.remote.modelo.walk.WalkPhoto
import com.example.pf_cliente.remote.modelo.walk.WalkResponse
import com.example.pf_cliente.remote.retrofit.PaseoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PaseoViewModel: ViewModel() {
    private val repositorio = PaseoRepository

    private val _walksActuales = MutableStateFlow<List<WalkResponse>>(emptyList())
    val walksActuales = _walksActuales.asStateFlow()

    private val _walksHistorial = MutableStateFlow<List<WalkResponse>>(emptyList())
    val walksHistorial = _walksHistorial.asStateFlow()

    private val _photos = MutableStateFlow<List<WalkPhoto>>(emptyList())
    val photos = _photos.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun cargarPaseos(){
        viewModelScope.launch {
            try {
                val lista = repositorio.getWalk().getOrThrow()
                _walksActuales.value = lista
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun cargarPaseos2() = viewModelScope.launch {
        val res = repositorio.getWalk()
        res.fold(
            onSuccess = { lista ->
                _walksActuales.value = lista.filter {
                    it.status.lowercase() in listOf("pending", "rejected")
                }
                _walksHistorial.value = lista.filter {
                    it.status.lowercase() in listOf("accepted", "in progress", "completed", "finished")
                }
            },
            onFailure = { e ->
                println("Error al cargar paseos: ${e.message}")
            }
        )
    }

    fun loadWalk(id: Int) {
        viewModelScope.launch {
            _walksActuales.value = listOf(repositorio.getWalkDetail(id).getOrNull()!!)
        }
    }

    fun loadPhotos(id: Int) {
        viewModelScope.launch {
            _photos.value = repositorio.getWalkPhotos(id).getOrNull() ?: emptyList()
        }
    }

}