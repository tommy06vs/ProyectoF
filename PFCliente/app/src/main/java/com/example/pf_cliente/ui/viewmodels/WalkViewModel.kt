package com.example.pf_cliente.ui.viewmodels

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pf_cliente.remote.modelo.duenio.Address
import com.example.pf_cliente.remote.modelo.pet.Pet
import com.example.pf_cliente.remote.modelo.walk.WalkResponse
import com.example.pf_cliente.remote.retrofit.ClienteRepository
import com.example.pf_cliente.remote.retrofit.MascotaRepository
import com.example.pf_cliente.remote.retrofit.WalkerRepository
import kotlinx.coroutines.launch

class WalkViewModel(
    private val petRepo: MascotaRepository,
    private val clientRepo: ClienteRepository,
    private val walkerRepo: WalkerRepository
) : ViewModel() {

    var pets by mutableStateOf<List<Pet>>(emptyList())
    var direcciones by mutableStateOf<List<Address>>(emptyList())

    var isDialogOpen by mutableStateOf(false)

    fun abrirDialog() {
        isDialogOpen = true
        cargarDatos()
    }

    fun cerrarDialog() { isDialogOpen = false }

    private fun cargarDatos() {
        viewModelScope.launch {
            pets = petRepo.getMascotas().getOrThrow()
            direcciones = clientRepo.obtenerDirecciones().getOrThrow()
        }
    }

    suspend fun crearPaseo(
        walkerId: Int,
        petId: Int,
        direccionId: Int,
        fecha: String,
        duracion: Int,
        notes: String
    ): WalkResponse? {
        return walkerRepo.crearPaseo(
            walkerId,
            petId,
            fecha,
            duracion,
            direccionId,
            notes
        )
    }
}
