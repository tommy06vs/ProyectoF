package com.example.pf_cliente.remote.retrofit

import com.example.pf_cliente.remote.modelo.duenio.Address
import com.example.pf_cliente.remote.modelo.duenio.AddressRequest
import com.example.pf_cliente.remote.modelo.duenio.Cliente
import com.example.pf_cliente.remote.modelo.duenio.LoginRequest
import com.example.pf_cliente.remote.modelo.duenio.LoginResponse
import com.example.pf_cliente.remote.modelo.duenio.RegisterRequest
import okhttp3.MultipartBody

object ClienteRepository {
    /*suspend fun createCliente(cliente: RegisterRequest): Result<RegisterRequest> {
        return try {
            val res = RetrofitRepository.api.createClient(cliente)
            Result.success(cliente)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginCliente(cliente: LoginRequest): Result<LoginResponse>{
        return try {
            val res = RetrofitRepository.api.login(cliente)
            Result.success(res)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }*/
    suspend fun loginCliente(request: LoginRequest): Result<LoginResponse> {
        return try {
            val res = RetrofitRepository.api.login(request)
            Result.success(res)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun registerCliente(request: RegisterRequest): Result<Cliente> {
        return try {
            val res = RetrofitRepository.api.createClient(request)
            Result.success(res)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getClienteAuth(): Result<Cliente> {
        return try {
            val res = RetrofitRepository.api.getClientAuth()
            Result.success(res)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun uploadPhoto(photo: MultipartBody.Part): Result<Cliente> {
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

    suspend fun cargarPerfil(): Cliente? {
        val response = RetrofitRepository.api.getClientProfile()
        return if (response.isSuccessful) response.body() else null
    }

    suspend fun createAddress(request: AddressRequest): Result<Address> {
        return try {
            val res = RetrofitRepository.api.createAddress(request)
            Result.success(res)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun obtenerDirecciones(): Result<List<Address>> {
        return try {
            val res = RetrofitRepository.api.getDirecciones()
            if (res.isSuccessful) {
                Result.success(res.body() ?: emptyList())
            } else {
                Result.failure(Exception("Error ${res.code()} al obtener direcciones"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun obtenerDireccion(id: Int): Result<Address> {
        return try {
            val res = RetrofitRepository.api.getDireccion(id)
            if (res.isSuccessful && res.body() != null) {
                Result.success(res.body()!!)
            } else {
                Result.failure(Exception("No existe la dirección con ID $id"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun eliminarDireccion(id: Int): Result<Unit> {
        return try {
            val res = RetrofitRepository.api.deleteDireccion(id)
            if (res.isSuccessful) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("No se pudo eliminar la dirección"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}