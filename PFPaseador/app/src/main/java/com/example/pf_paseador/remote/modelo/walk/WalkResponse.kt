package com.example.pf_paseador.remote.modelo.walk

data class WalkResponse(
    val id: Int,
    val owner_id: Int,
    val walker_id: Int,
    val pet_id: Int,
    val user_address_id: Int,
    val status: String,
    val scheduled_at: String,
    val duration_minutes: Int,
    val notes: String?,
    val pet: PetWalk?,
    val owner: OwnerWalk?,
    val walker: WalkerWalk?,
    val address: AddressWalk?
)
