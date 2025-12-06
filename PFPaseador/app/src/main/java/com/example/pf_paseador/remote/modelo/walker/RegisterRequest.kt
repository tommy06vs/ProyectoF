package com.example.pf_paseador.remote.modelo.walker

data class RegisterRequest (
    val name: String,
    val email: String,
    val password: String,
    val price_hour: String
)