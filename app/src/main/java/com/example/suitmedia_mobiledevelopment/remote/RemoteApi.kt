package com.example.suitmedia_mobiledevelopment.remote

import com.example.suitmedia_mobiledevelopment.model.UserResponse
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface ReqresApi {
    @GET("api/users")
    suspend fun getUsers(
        @Header("x-api-key") apiKey: String? = null,
        @Query("page") page: Int,
        @Query("per_page") perPage: Int = 10
    ): UserResponse
}

object ApiClient {
    private const val BASE_URL = "https://reqres.in/"

    val reqresApi: ReqresApi by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ReqresApi::class.java)
    }
}
