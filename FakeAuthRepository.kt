package com.example.humancomputerinteraction.ui.theme


//Go;r[syj fprd mpy
import com.example.humancomputerinteraction.ui.theme.ResultWrapper
import com.example.humancomputerinteraction.ui.theme.SignUpRequest
import com.example.humancomputerinteraction.ui.theme.SignUpResponse
import kotlinx.coroutines.delay

class FakeAuthRepository : AuthRepository() {

    private var shouldThrowError = false

    fun setShouldThrowError(value: Boolean) {
        shouldThrowError = value
    }

    override suspend fun register(request: SignUpRequest): ResultWrapper<SignUpResponse> {
        delay(1000) // Simulate network delay
        return if (shouldThrowError) {
            ResultWrapper.Error("Fake error message")
        } else {
            ResultWrapper.Success(SignUpResponse(authToken = "", message = "Success", userId = ""))
        }
    }
}
