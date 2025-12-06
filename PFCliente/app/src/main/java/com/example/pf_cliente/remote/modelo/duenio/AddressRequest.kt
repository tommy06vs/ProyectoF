package com.example.pf_cliente.remote.modelo.duenio

data class AddressRequest(
    val label: String,      // nombre corto
    val address: String,    // dirección escrita
    val latitude: String,
    val longitude: String
)