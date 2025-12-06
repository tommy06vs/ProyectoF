package com.example.pf_cliente.remote.modelo.duenio

data class Cliente(
    val id: Int,
    val name: String,
    val email: String,
    val role: String,
    val photoUrl: String?
)