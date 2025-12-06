package com.example.pf_cliente.ui.viewmodels

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pf_cliente.remote.modelo.duenio.Address
import com.example.pf_cliente.remote.modelo.duenio.AddressRequest
import com.example.pf_cliente.remote.modelo.duenio.Cliente
import com.example.pf_cliente.remote.modelo.duenio.LoginRequest
import com.example.pf_cliente.remote.modelo.duenio.RegisterRequest
import com.example.pf_cliente.remote.retrofit.ClienteRepository
import com.example.pf_cliente.remote.retrofit.RetrofitRepository
import com.example.pf_cliente.remote.retrofit.TokenDataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MultipartBody

class ClienteViewModel : ViewModel() {

    private val repositorio = ClienteRepository

    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()
    var message by mutableStateOf("")

    private val _error = MutableStateFlow<String?>(null)
    var error = _error.asStateFlow()

    private val _token = MutableStateFlow<String?>(null)
    val token = _token.asStateFlow()

    private val _clienteCreado = MutableStateFlow<Cliente?>(null)
    val clienteCreado = _clienteCreado.asStateFlow()

    private val _addressCreated = MutableStateFlow<Address?>(null)
    val addressCreated = _addressCreated.asStateFlow()
    private val _lista = MutableStateFlow<List<Address>>(emptyList())
    val lista = _lista.asStateFlow()

    fun login(email: String, password: String, context: Context, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val response = repositorio.loginCliente(LoginRequest(email, password)).getOrThrow()
                _token.value = response.access_token
                _error.value = null

                TokenDataStore.saveToken(context, response.access_token)
                RetrofitRepository.token = response.access_token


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
            _clienteCreado.value = null
            _token.value = null
        }
    }
    // -----------------------------
    // REGISTRO
    // -----------------------------
    fun register(name: String, email: String, password: String, photoUrl: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _loading.value = true
            try {
                val res = repositorio.registerCliente(RegisterRequest(name, email, password, photoUrl = photoUrl)).getOrThrow()
                _clienteCreado.value = res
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
                val cliente = repositorio.getClienteAuth().getOrThrow()
                _clienteCreado.value = cliente
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }
    fun cargarPerfil2() {
        viewModelScope.launch {
            val perfil = repositorio.cargarPerfil()
            _clienteCreado.value = perfil
        }
    }

    fun uploadPhoto(part: MultipartBody.Part, onFinish: (() -> Unit)? = null) {
        viewModelScope.launch {
            try {
                _loading.value = true

                val result = repositorio.uploadPhoto(part)

                result.onSuccess { clienteActualizado ->
                    _clienteCreado.value = clienteActualizado   // ←🔥 ACTUALIZA FOTO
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




    fun createAddress(label: String, address: String, lat: String, lng: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                _loading.value = true
                val req = AddressRequest(label, address, lat, lng)
                val res = ClienteRepository.createAddress(req).getOrThrow()

                _addressCreated.value = res
                onSuccess()
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _loading.value = false
            }
        }
    }

    fun cargarDirecciones() {
        viewModelScope.launch {
            _loading.value = true

            val result = repositorio.obtenerDirecciones()

            result.onSuccess {
                _lista.value = it
                _error.value = null
            }.onFailure {
                _error.value = "Error al cargar direcciones: ${it.message}"
            }

            _loading.value = false
        }
    }

    // ===========================
    // OBTENER UNA DIRECCIÓN
    // ===========================
    fun cargarDireccionEspecifica(id: Int) {
        viewModelScope.launch {
            _loading.value = true

            val result = repositorio.obtenerDireccion(id)

            result.onSuccess {
                _addressCreated.value = it
                _error.value = null
            }.onFailure {
                _error.value = "No se encontró la dirección"
            }

            _loading.value = false
        }
    }

    // ===========================
    // ELIMINAR
    // ===========================
    fun eliminarDireccion(id: Int, onDeleted: () -> Unit) {
        viewModelScope.launch {
            _loading.value = true

            val result = repositorio.eliminarDireccion(id)

            result.onSuccess {
                _lista.value = _lista.value.filter { it.id != id } // refresca lista localmente
                onDeleted()
            }.onFailure {
                _error.value = "No se pudo eliminar: ${it.message}"
            }

            _loading.value = false
        }
    }


}
