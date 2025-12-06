package com.example.pf_paseador.remote.modelo.walk

data class AddressWalk(
    val id: Int,
    val owner_id: Int,
    val label: String,
    val address: String,
    val lat: String,
    val lng: String
)
