package com.example.pf_cliente.remote.modelo.walker

data class WalkerNearby(
    val id: Int,
    val name: String,
    val email: String,
    val role: String,
    val photoUrl: String?,
    val extras: WalkerExtras,
    val walker_status: WalkerStatus?
)
