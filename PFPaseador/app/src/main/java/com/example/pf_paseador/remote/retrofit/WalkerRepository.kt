package com.example.pf_paseador.remote.retrofit

import com.example.pf_paseador.remote.modelo.availability.AvailabilityRequest
import com.example.pf_paseador.remote.modelo.availability.AvailabilityResponse
import com.example.pf_paseador.remote.modelo.location.Location
import com.example.pf_paseador.remote.modelo.location.LocationRequest
import com.example.pf_paseador.remote.modelo.walker.LoginRequest
import com.example.pf_paseador.remote.modelo.walker.LoginResponse
import com.example.pf_paseador.remote.modelo.walker.RegisterRequest
import com.example.pf_paseador.remote.modelo.walker.Walker
import okhttp3.MultipartBody

object WalkerRepository {

    suspend fun login(request: LoginRequest): Result<LoginResponse> {
        return try {
            val response = RetrofitRepository.api.login(request)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun register(request: RegisterRequest): Result<Walker> {
        return try {
            val response = RetrofitRepository.api.register(request)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getWalkerAuth(): Result<Walker> {
        return try {
            val response = RetrofitRepository.api.getWalkerAuth()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun uploadPhoto(photo: MultipartBody.Part): Result<Walker> {
        return try {
            val response = RetrofitRepository.api.uploadImage(photo)
            if (response.isSuccessful) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createAddress(request: LocationRequest): Result<Location> {
        return try {
            val res = RetrofitRepository.api.createLocation(request)
            Result.success(res)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAvailability(): Result<AvailabilityResponse> {
        return try {
            val res = RetrofitRepository.api.getAvailability()
            Result.success(res)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun setAvailability(isAvailable: Boolean): Result<AvailabilityResponse> {
        return try {
            val res = RetrofitRepository.api.setAvailability(AvailabilityRequest(is_available = isAvailable))
            Result.success(res)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

}