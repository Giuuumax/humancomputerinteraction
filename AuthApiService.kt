package com.example.humancomputerinteraction.ui.theme

import retrofit2.http.Body
import retrofit2.http.POST

data class SignUpRequest(val email: String, val username: String, val pasword: String)

data class SignUpResponse(val message: String)

interface AuthApiService {
    @POST("api/register")
    suspend fun registerUser(@Body request: SignUpRequest): SignUpResponse
}
