package com.example.pf_paseador.remote.api

import com.example.pf_paseador.remote.modelo.availability.AvailabilityRequest
import com.example.pf_paseador.remote.modelo.availability.AvailabilityResponse
import com.example.pf_paseador.remote.modelo.walk.WalkResponse
import com.example.pf_paseador.remote.modelo.location.Location
import com.example.pf_paseador.remote.modelo.location.LocationRequest
import com.example.pf_paseador.remote.modelo.walker.LoginRequest
import com.example.pf_paseador.remote.modelo.walker.LoginResponse
import com.example.pf_paseador.remote.modelo.walker.RegisterRequest
import com.example.pf_paseador.remote.modelo.walker.Walker
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface JSONPlaceHolderApi {

    @POST("auth/walkerlogin")
    suspend fun login(
        @Body loginRequest: LoginRequest
    ): LoginResponse

    @POST("auth/walkerregister")
    suspend fun register(
        @Body registerRequest: RegisterRequest
    ): Walker

    @GET("me")
    suspend fun getWalkerAuth(): Walker

    @POST("walkers/photo")
    @Multipart
    suspend fun uploadImage(
        @Part photo: MultipartBody.Part
    ): Response<Walker>

    @POST("walkers/location")
    suspend fun createLocation(
        @Body locationRequest: LocationRequest
    ): Location

    //************************************************************************************************
    @POST("walkers/availability")
    suspend fun setAvailability(@Body body: AvailabilityRequest): AvailabilityResponse

    @GET("walkers/availability")
    suspend fun getAvailability(): AvailabilityResponse


    @GET("walks")
    suspend fun getPaseos(): List<WalkResponse>

    @GET("walks/pending")
    suspend fun getPendientes(): List<WalkResponse>

    @GET("walks/accepted")
    suspend fun getAceptados(): List<WalkResponse>

    @GET("walks/reject")
    suspend fun getRechazados(): List<WalkResponse>

    @GET("walks/end")
    suspend fun getFinalizados(): List<WalkResponse>

    @POST("walks/{id}/accept")
    suspend fun acceptWalk(@Path("id") id: Int): WalkResponse

    @POST("walks/{id}/reject")
    suspend fun rejectWalk(@Path("id") id: Int): WalkResponse

    @POST("walks/{id}/start")
    suspend fun startWalk(
        @Path("id") id: Int
    ): WalkResponse

    @GET("walks/accepted")
    suspend fun getAcceptedWalks(): List<WalkResponse>
}
