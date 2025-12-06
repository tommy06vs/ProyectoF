package com.example.pf_paseador.remote.retrofit

import com.example.pf_paseador.remote.api.JSONPlaceHolderApi
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitRepository {

    var token: String? = null

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val original = chain.request()
            val builder = original.newBuilder()

            token?.let {
                builder.addHeader("Authorization", "Bearer $it")
            }

            chain.proceed(builder.build())
        }
        .build()

    private const val BaseURL = "https://apimascotas.jmacboy.com/api/"

    val api: JSONPlaceHolderApi by lazy {
        Retrofit.Builder()
            .baseUrl(BaseURL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(JSONPlaceHolderApi::class.java)
    }
}