//Ang error mo kanina is hindi katulad ang package mo sa color.kt
package com.example.humancomputerinteraction.ui.theme

import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

//Same here sa last part, dalawa ang data class SignupRequest mo and nasa AuthApiService.kt rin
data class SignUpRequest(
    val name: String,
    val email: String,
    val password: String
)

//Same here sa last part, dalawa ang data class SignUpResponse mo and nasa AuthApiService.kt rin
data class SignUpResponse(
    val authToken: String,
    val userId: String,
    val message: String
)

interface AuthApiService {
    @POST("/api/register")
    suspend fun registerUser(@Body request: SignUpRequest): SignUpResponse
}

//Dalawa ang ApiClient object, pili ka kung ano ang gagamitin mo
//Either ang authAPI.kt object ApiClient or ApiClient.kt object ApiClient
//Depende ito kung ano ang napagusapan ninyo ni chatgpt
object ApiClient {
    private const val BASE_URL = "https://your-insync-backend.com/"

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val authService: AuthApiService by lazy {
        retrofit.create(AuthApiService::class.java)
    }
}