package rs.edu.raf.rma.networking

import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.POST
import rs.edu.raf.rma.networking.model.auth.AuthResponse
import rs.edu.raf.rma.networking.model.auth.LoginRequest
import rs.edu.raf.rma.networking.model.auth.SignupRequest

interface ShowtimeApi {

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("auth/signup")
    suspend fun signup(@Body request: SignupRequest): AuthResponse
}
