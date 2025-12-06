package com.example.pf_paseador.remote.modelo.walker

data class Walker(
    val id: Int,
    val name: String,
    val email: String,
    val role: String,
    val photoUrl: String?,
    val extras: WalkeerExtras // extras
)

//data class extras(
//    val price_hour: String,
//    val rating_summary: Int
//)
