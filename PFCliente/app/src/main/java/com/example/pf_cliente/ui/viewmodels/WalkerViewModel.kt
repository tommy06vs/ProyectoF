package com.example.pf_cliente.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pf_cliente.remote.modelo.walker.WalkerNearby
import com.example.pf_cliente.remote.retrofit.WalkerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class WalkerViewModel: ViewModel() {
    private val _walkers = MutableStateFlow<List<WalkerNearby>>(emptyList())
    val walkers = _walkers.asStateFlow()

    private val _walkerDetail = MutableStateFlow<WalkerNearby?>(null)
    val walkerDetail = _walkerDetail.asStateFlow()

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun loadWalkersNearby(lat: String, lng: String) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null

            val result = WalkerRepository.getWalkersNearby(lat, lng)

            if (result == null) {
                _error.value = "Error al cargar paseadores"
            } else {
                _walkers.value = result
            }

            _loading.value = false
        }
    }

    fun loadWalkerDetail(id: Int) {
        viewModelScope.launch {
            _walkerDetail.value = WalkerRepository.getWalkerDetail(id)
        }
    }
}
