package com.example.pf_cliente.remote.retrofit

import com.example.pf_cliente.remote.modelo.pet.Pet
import com.example.pf_cliente.remote.modelo.pet.PetRequest
import okhttp3.MultipartBody
import retrofit2.Response

object MascotaRepository {
    suspend fun getMascotas(): Result<List<Pet>> {
        return try {
            val res = RetrofitRepository.api.getPets()
            Result.success(res)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPet(id: Int) = RetrofitRepository.api.getPet(id)

    suspend fun updatePet(id: Int, request: PetRequest) = RetrofitRepository.api.editPet(id, request)
    suspend fun createPet(request: PetRequest): Result<PetRequest> {
        return try {
            val res = RetrofitRepository.api.addPet(request)
            Result.success(res)
        } catch (e: Exception) {
        Result.failure(e)
        }
    }

    suspend fun deletePet(id: Int) =
        RetrofitRepository.api.deletePet(id)

    suspend fun uploadPhoto(id: Int, body: MultipartBody.Part) =
        RetrofitRepository.api.uploadPetPhoto(id, body)
}