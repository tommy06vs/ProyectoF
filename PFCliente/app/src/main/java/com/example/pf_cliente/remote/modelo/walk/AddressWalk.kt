package com.example.pf_cliente.remote.modelo.walk

data class AddressWalk(
    val id: Int,
    val owner_id: Int,
    val label: String,
    val address: String,
    val lat: String,
    val lng: String
)
