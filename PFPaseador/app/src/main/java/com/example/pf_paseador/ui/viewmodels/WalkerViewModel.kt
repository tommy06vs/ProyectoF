package com.example.pf_paseador.ui.viewmodels

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pf_paseador.remote.modelo.location.Location
import com.example.pf_paseador.remote.modelo.location.LocationRequest
import com.example.pf_paseador.remote.modelo.walker.LoginRequest
import com.example.pf_paseador.remote.modelo.walker.RegisterRequest
import com.example.pf_paseador.remote.modelo.walker.Walker
import com.example.pf_paseador.remote.retrofit.RetrofitRepository
import com.example.pf_paseador.remote.retrofit.TokenDataStore
import com.example.pf_paseador.remote.retrofit.WalkerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MultipartBody

class WalkerViewModel: ViewModel() {
    private val repositorio = WalkerRepository
    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()
    var message by mutableStateOf("")
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()
    private val _token = MutableStateFlow<String?>(null)
    val token = _token.asStateFlow()
    private val _walker = MutableStateFlow<Walker?>(null)
    val walker = _walker.asStateFlow()

    private val _addressCreated = MutableStateFlow<Location?>(null)
    val addressCreated = _addressCreated.asStateFlow()

    private val _isAvailable = MutableStateFlow<Boolean?>(null)
    val isAvailable = _isAvailable.asStateFlow()

    fun cargarToken(context: Context, onFinish: () -> Unit = {}) {
        viewModelScope.launch {
            val savedToken = TokenDataStore.readToken(context)
            if (savedToken != null) {
                RetrofitRepository.token = savedToken
                _token.value = savedToken
                cargarPerfil()
            }
            onFinish()
        }
    }

    fun login(email: String, password: String, context: Context, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = repositorio.login(LoginRequest(email, password)).getOrThrow()
                _token.value = response.token
                _error.value = null

                TokenDataStore.saveToken(context, response.token)
                RetrofitRepository.token = response.token


                cargarPerfil()

                onSuccess()
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }

    fun logout(context: Context) {
        viewModelScope.launch {
            TokenDataStore.clearToken(context)
            _walker.value = null
            _token.value = null
        }
    }

    fun register(name: String, email: String, password: String, price_hour: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val res = repositorio.register(
                    RegisterRequest(
                        name,
                        email,
                        password,
                        price_hour
                    )
                ).getOrThrow()
                _walker.value = res
                _error.value = null
                onSuccess()
            } catch (e: Exception) {
                _error.value = e.message
            }
            _loading.value = false
        }
    }

    fun cargarPerfil() {
        viewModelScope.launch {
            try {
                val cliente = repositorio.getWalkerAuth().getOrThrow()
                _walker.value = cliente
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun uploadPhoto(part: MultipartBody.Part, onFinish: (() -> Unit)? = null) {
        viewModelScope.launch {
            try {
                _loading.value = true

                val result = repositorio.uploadPhoto(part)

                result.onSuccess { walkerActualizado ->
                    _walker.value = walkerActualizado   // ←🔥 ACTUALIZA FOTO
                }.onFailure {
                    message = "Error al subir la foto"
                }

                onFinish?.invoke()

            } catch (e: Exception) {
                message = "Error interno"
            } finally {
                _loading.value = false
            }
        }
    }

    fun createAddress(latitude: Double, longitude: Double, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                _loading.value = true
                val req = LocationRequest(latitude, longitude)
                val res = WalkerRepository.createAddress(req).getOrThrow()

                _addressCreated.value = res
                onSuccess()
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }


    fun loadAvailability() {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                repositorio.getAvailability()
                    .onSuccess { resp ->
                        // servidor devuelve 0/1
                        _isAvailable.value = (resp.is_available == 1)
                    }
                    .onFailure { ex ->
                        _error.value = ex.message ?: "Error"
                    }
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }

    fun setAvailability(isOn: Boolean) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                repositorio.setAvailability(isOn)
                    .onSuccess { resp ->
                        _isAvailable.value = (resp.is_available == 1)
                    }
                    .onFailure { ex ->
                        _error.value = ex.message ?: "Error al actualizar"
                    }
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }
}