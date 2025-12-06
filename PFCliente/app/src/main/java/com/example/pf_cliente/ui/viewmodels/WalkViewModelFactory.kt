package com.example.pf_cliente.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.pf_cliente.remote.retrofit.ClienteRepository
import com.example.pf_cliente.remote.retrofit.MascotaRepository
import com.example.pf_cliente.remote.retrofit.WalkerRepository

class WalkViewModelFactory(
    private val petRepo: MascotaRepository,
    private val clientRepo: ClienteRepository,
    private val walkerRepo: WalkerRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WalkViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return WalkViewModel(petRepo, clientRepo, walkerRepo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}