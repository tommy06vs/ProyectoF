package com.example.pf_cliente.remote.modelo.walk

data class WalkPhoto(
    val id: Int,
    val walk_id: Int,
    val photo: String,
    val taken_at: String,
    val photoUrl: String
)
