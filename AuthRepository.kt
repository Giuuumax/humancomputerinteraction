package com.example.humancomputerinteraction.ui.theme

//FIlepath does not exists,
import com.example.humancomputerinteraction.ui.theme.ApiClient
import com.example.humancomputerinteraction.ui.theme.AuthApiService

import com.example.humancomputerinteraction.ui.theme.SignUpRequest
import com.example.humancomputerinteraction.ui.theme.SignUpResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.net.UnknownHostException

// Sealed class for handling Success and Failure states in the UI
sealed class ResultWrapper<out T> {
    data class Success<out T>(val value: T) : ResultWrapper<T>()
    data class Error(val message: String, val code: Int? = null) : ResultWrapper<Nothing>()
}

open class AuthRepository(private val authService: AuthApiService = ApiClient.authService) {

    open suspend fun register(request: SignUpRequest): ResultWrapper<SignUpResponse> {
        return withContext(Dispatchers.IO) {
            try {
                // Network call
                val response = authService.registerUser(request)
                ResultWrapper.Success(response)

            } catch (e: HttpException) {
                // Handle HTTP errors (e.g., 400 Bad Request)
                val errorBody = e.response()?.errorBody()?.string()
                val errorMessage = if (!errorBody.isNullOrBlank()) {
                    // Use the error message from the server if available
                    errorBody
                } else {
                    "Server error. Code: ${e.code()}"
                }
                ResultWrapper.Error("Registration failed: $errorMessage", e.code())

            } catch (e: UnknownHostException) {
                // Handle network disconnection
                ResultWrapper.Error("Please check your internet connection.")

            } catch (e: Exception) {
                // Handle other exceptions
                ResultWrapper.Error("An unexpected error occurred: ${e.message}")
            }
        }
    }
}
