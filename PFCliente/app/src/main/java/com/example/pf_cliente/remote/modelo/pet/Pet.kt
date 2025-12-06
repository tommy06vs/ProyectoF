package com.example.pf_cliente.remote.modelo.pet

data class Pet(
    val id: Int? = null,
    val name: String,
    val species: String,
    val notes: String,
    val photoUrl: String?
)