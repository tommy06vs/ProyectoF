package com.example.pf_paseador.remote.retrofit

import com.example.pf_paseador.remote.modelo.availability.AvailabilityRequest
import com.example.pf_paseador.remote.modelo.availability.AvailabilityResponse
import com.example.pf_paseador.remote.modelo.walk.WalkResponse
import com.example.pf_paseador.remote.modelo.walker.Walker
import com.example.pf_paseador.remote.retrofit.RetrofitRepository.api

object PaseoRepository {

    suspend fun getPendientes(): Result<List<WalkResponse>> {
        return try {
            val response = RetrofitRepository.api.getPendientes()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAceptados(): Result<List<WalkResponse>> {
        return try {
            val response = RetrofitRepository.api.getAceptados()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getFinalizados(): Result<List<WalkResponse>> {
        return try {
            val response = RetrofitRepository.api.getFinalizados()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getRechazados(): Result<List<WalkResponse>> {
        return try {
            val response = RetrofitRepository.api.getRechazados()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun acceptWalk(id: Int): Result<WalkResponse> {
        return try {
            Result.success(RetrofitRepository.api.acceptWalk(id))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun rejectWalk(id: Int): Result<WalkResponse> {
        return try {
            Result.success(RetrofitRepository.api.rejectWalk(id))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun startWalk(id: Int): Result<WalkResponse> {
        return try {
            Result.success(RetrofitRepository.api.startWalk(id))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    suspend fun getAcceptedWalks(): List<WalkResponse> {
        return RetrofitRepository.api.getAcceptedWalks()
    }
}