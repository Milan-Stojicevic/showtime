package rs.edu.raf.rma.networking.model.auth

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val username: String,
    val password: String,
)

@Serializable
data class SignupRequest(
    val username: String,
    val password: String,
    @SerialName("full_name") val fullName: String,
)

@Serializable
data class AuthResponse(
    @SerialName("access_token") val accessToken: String,
    @SerialName("expires_in") val expiresIn: Long,
    val user: UserResponse,
)

@Serializable
data class UserResponse(
    val id: Long,
    val username: String,
    @SerialName("full_name") val fullName: String,
)
