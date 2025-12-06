package com.example.pf_paseador.remote.modelo.walk

data class PetWalk(
    val id: Int,
    val owner_id: Int,
    val name: String,
    val species: String,
    val notes: String?,
    val photoUrl: String?
)
