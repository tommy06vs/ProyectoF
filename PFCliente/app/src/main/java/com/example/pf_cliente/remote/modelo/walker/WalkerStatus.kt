package com.example.pf_cliente.remote.modelo.walker

data class WalkerStatus(
    val id: Int,
    val walker_id: Int,
    val is_available: Int,
    val current_latitude: String?,
    val current_longitude: String?
)
