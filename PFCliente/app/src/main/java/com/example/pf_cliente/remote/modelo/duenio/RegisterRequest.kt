package com.example.pf_cliente.remote.modelo.duenio

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val photoUrl: String?
)