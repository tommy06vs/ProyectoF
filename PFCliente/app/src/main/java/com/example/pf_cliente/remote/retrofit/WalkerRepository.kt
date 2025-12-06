package com.example.pf_cliente.remote.retrofit

import com.example.pf_cliente.remote.modelo.walk.WalkResponse
import com.example.pf_cliente.remote.modelo.walker.WalkerNearby

object WalkerRepository {

    suspend fun getWalkersNearby(lat: String, lng: String): List<WalkerNearby>? {
        return try {
            RetrofitRepository.api.getWalkersNearby(
                mapOf(
                    "latitude" to lat,
                    "longitude" to lng
                )
            )
        } catch (e: Exception) {
            null
        }
    }

    suspend fun crearPaseo(
        walkerId: Int,
        petId: Int,
        fecha: String,
        duracion: Int,
        direccionId: Int,
        notes: String
    ): WalkResponse? {
        return try {
            RetrofitRepository.api.createWalk(
                mapOf(
                    "walker_id" to walkerId.toString(),
                    "pet_id" to petId.toString(),
                    "scheduled_at" to fecha,
                    "duration_minutes" to duracion.toString(),
                    "user_address_id" to direccionId.toString(),
                    "notes" to notes
                )
            )
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getWalkerDetail(id: Int): WalkerNearby? =
        try {
            RetrofitRepository.api.getWalkerDetail(
                id,
                mapOf(
                    "latitude" to "-17.7683908",
                    "longitude" to "-63.1855858"
                )
            )
        } catch (e: Exception) {
            null
        }
}
