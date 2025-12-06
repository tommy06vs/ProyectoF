package com.example.pf_cliente.remote.api

import com.example.pf_cliente.remote.modelo.duenio.Address
import com.example.pf_cliente.remote.modelo.duenio.AddressRequest
import com.example.pf_cliente.remote.modelo.duenio.Cliente
import com.example.pf_cliente.remote.modelo.duenio.LoginRequest
import com.example.pf_cliente.remote.modelo.duenio.LoginResponse
import com.example.pf_cliente.remote.modelo.pet.Pet
import com.example.pf_cliente.remote.modelo.pet.PetRequest
import com.example.pf_cliente.remote.modelo.duenio.RegisterRequest
import com.example.pf_cliente.remote.modelo.walk.WalkPhoto
import com.example.pf_cliente.remote.modelo.walk.WalkResponse
import com.example.pf_cliente.remote.modelo.walker.WalkerNearby
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path

interface JSONPlaceHolderApi {

    // LOGIN
    @POST("auth/clientlogin")
    suspend fun login(
        @Body loginRequest: LoginRequest
    ): LoginResponse

    // REGISTRO
    @POST("auth/clientregister")
    suspend fun createClient(
        @Body registerRequest: RegisterRequest
    ): Cliente

    // 🔥 NUEVO: traer perfil autenticado
    @GET("me")
    suspend fun getClientAuth(): Cliente

    @POST("owners/photo")
    @Multipart
    suspend fun uploadImage(
        @Part photo: MultipartBody.Part
    ): Response<Cliente>

    @GET("owners/me")
    suspend fun getClientProfile(): Response<Cliente>

    @POST("addresses")
    suspend fun createAddress(
        @Body request: AddressRequest
    ): Address

    @GET("addresses")
    suspend fun getDirecciones(): Response<List<Address>>

    @GET("addresses/{id}")
    suspend fun getDireccion(
        @Path("id") id: Int
    ): Response<Address>

    @DELETE("addresses/{id}")
    suspend fun deleteDireccion(
        @Path("id") id: Int
    ): Response<Unit>





    // LISTAR MASCOTAS **********************************************************************************
    @GET("pets")
    suspend fun getPets(): List<Pet>

    // Obtener una mascota
    @GET("pets/{id}")
    suspend fun getPet(@Path("id") id: Int): Response<Pet>

    // AGREGAR MASCOTA
    @POST("pets")
    suspend fun addPet(@Body pet: PetRequest): PetRequest

    // EDITAR MASCOTA
    @PUT("pets/{id}")
    suspend fun editPet(@Path("id") id: Int, @Body pet: PetRequest): Response<Pet>

    // Subir foto
    @Multipart
    @POST("pets/{id}/photo")
    suspend fun uploadPetPhoto(
        @Path("id") id: Int,
        @Part photo: MultipartBody.Part
    ): Response<Pet>


    // ELIMINAR MASCOTA
    @DELETE("pets/{id}")
    suspend fun deletePet(@Path("id") id: Int): Response<Unit>


    // LISTAR Paseos ************************************************************************************
    @GET("walks")
    suspend fun getWalks(): List<WalkResponse>

    @POST("walkers/nearby")
    suspend fun getWalkersNearby(
        @Body body: Map<String, String>
    ): List<WalkerNearby>

    @POST("walkers/{id}")
    suspend fun getWalkerDetail(
        @Path("id") id: Int,
        @Body body: Map<String, String>
    ): WalkerNearby

    @POST("walks")
    suspend fun createWalk(
        @Body body: Map<String, String>
    ): WalkResponse

    @GET("walks/{id}")
    suspend fun getWalkDetail(
        @Path("id") id: Int
    ): WalkResponse

    // Listar fotos del paseo
    @GET("walks/{id}/photos")
    suspend fun getWalkPhotos(
        @Path("id") id: Int
    ): List<WalkPhoto>
}