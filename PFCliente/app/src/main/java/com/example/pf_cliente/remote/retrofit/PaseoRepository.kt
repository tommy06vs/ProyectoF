package com.example.pf_cliente.remote.retrofit

import com.example.pf_cliente.remote.modelo.walk.WalkPhoto
import com.example.pf_cliente.remote.modelo.walk.WalkResponse
import retrofit2.Response

object PaseoRepository {
    suspend fun getWalk(): Result<List<WalkResponse>> {
        return try {
            val res = RetrofitRepository.api.getWalks()
            Result.success(res)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getWalkDetail(id: Int): Result<WalkResponse> {
        return try {
            Result.success(RetrofitRepository.api.getWalkDetail(id))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getWalkPhotos(id: Int): Result<List<WalkPhoto>> {
        return try {
            Result.success(RetrofitRepository.api.getWalkPhotos(id))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
