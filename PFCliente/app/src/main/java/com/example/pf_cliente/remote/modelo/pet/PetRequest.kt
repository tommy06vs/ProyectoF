package com.example.pf_cliente.remote.modelo.pet

data class PetRequest(
    val name: String,
    val type: String,
    val notes: String
)