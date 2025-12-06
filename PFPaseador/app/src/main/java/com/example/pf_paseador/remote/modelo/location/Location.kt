package com.example.pf_paseador.remote.modelo.location

import com.example.pf_paseador.remote.modelo.walker.Walker

data class Location(
    val id: Int,
    val walker_id: Int,
    val is_available: Int,
    val current_latitude: String,
    val current_longitude: String,
    val walker: Walker
    //val walker: Walker
)
