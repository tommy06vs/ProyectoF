package com.example.pf_paseador.remote.modelo.availability

import com.example.pf_paseador.remote.modelo.walk.WalkerWalk

data class AvailabilityResponse(
    val id: Int,
    val walker_id: Int,
    val is_available: Int,
    val current_latitude: String?,
    val current_longitude: String?,
    val walker: WalkerWalk?
)
