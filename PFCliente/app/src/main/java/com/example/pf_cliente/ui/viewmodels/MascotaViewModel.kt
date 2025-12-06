package com.example.pf_cliente.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pf_cliente.remote.modelo.pet.Pet
import com.example.pf_cliente.remote.modelo.pet.PetRequest
import com.example.pf_cliente.remote.retrofit.MascotaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MultipartBody

class MascotaViewModel : ViewModel() {

    private val repositorio = MascotaRepository

    private val _mascota = MutableStateFlow<List<Pet>>(emptyList())
    val mascota = _mascota.asStateFlow()

    private val _selectMascota = MutableStateFlow<Pet?>(null)
    val selectMascota = _selectMascota.asStateFlow()
    var loading by mutableStateOf(false)
    var message by mutableStateOf("")

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun fetchMascotas(){
        viewModelScope.launch {
            try {
                val lista = repositorio.getMascotas().getOrThrow()
                _mascota.value = lista
                _error.value = null
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }

    fun loadPet(id: Int) = viewModelScope.launch {
        loading = true
        val res = repositorio.getPet(id)
        if (res.isSuccessful) _selectMascota.value = res.body()
        loading = false
    }

    fun updatePet(id: Int, name: String, type: String, notes: String) = viewModelScope.launch {
        loading = true
        val req = PetRequest(name, type, notes)
        val res = repositorio.updatePet(id, req)
        if (res.isSuccessful) { // 🚀 Recargar la mascota actualizada
             loadPet(id)
            message = "Mascota actualizada"
        } else {
            message = "Error al actualizar"
        }
        loading = false }

    fun createPet(m: PetRequest) = viewModelScope.launch {
        try {
            repositorio.createPet(m)
            fetchMascotas()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun deletePet(id: Int) = viewModelScope.launch {
        loading = true
        val res = repositorio.deletePet(id)
        fetchMascotas()
        if (res.isSuccessful) {
            message = "Mascota eliminada"
        } else message = "Error al eliminar"

        loading = false
    }

    fun uploadPhoto(id: Int, part: MultipartBody.Part, onFinish: (() -> Unit)? = null) {
        viewModelScope.launch {
            try {
                loading = true
                repositorio.uploadPhoto(id, part)
                onFinish?.invoke()     // 🔥 Notificamos para recargar la mascota
            } catch (e: Exception) {
                message = "Error al subir foto"
            } finally {
                loading = false
            }
        }
    }

}