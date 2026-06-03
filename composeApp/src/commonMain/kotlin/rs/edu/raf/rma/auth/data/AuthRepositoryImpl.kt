package rs.edu.raf.rma.auth.data

import io.ktor.client.plugins.ResponseException
import io.ktor.http.HttpStatusCode
import rs.edu.raf.rma.auth.domain.AuthRepository
import rs.edu.raf.rma.core.auth.AuthStore
import rs.edu.raf.rma.networking.ShowtimeApi
import rs.edu.raf.rma.networking.model.auth.LoginRequest
import rs.edu.raf.rma.networking.model.auth.SignupRequest

class AuthRepositoryImpl(
    private val api: ShowtimeApi,
    private val authStore: AuthStore,
) : AuthRepository {

    override suspend fun login(username: String, password: String): Result<Unit> {
        return runCatching {
            val response = api.login(LoginRequest(username = username, password = password))
            authStore.setAuthSession(
                accessToken = response.accessToken,
                expiresInSeconds = response.expiresIn,
                userId = response.user.id,
                username = response.user.username,
                fullName = response.user.fullName,
            )
            Unit
        }.mapError()
    }

    override suspend fun signup(username: String, password: String, fullName: String): Result<Unit> {
        return runCatching {
            val response = api.signup(
                SignupRequest(
                    username = username,
                    password = password,
                    fullName = fullName,
                )
            )
            authStore.setAuthSession(
                accessToken = response.accessToken,
                expiresInSeconds = response.expiresIn,
                userId = response.user.id,
                username = response.user.username,
                fullName = response.user.fullName,
            )
            Unit
        }.mapError()
    }
}

private fun <T> Result<T>.mapError(): Result<T> = this.recoverCatching { throwable ->
    when {
        throwable is ResponseException && throwable.response.status == HttpStatusCode.Unauthorized ->
            throw InvalidCredentialsException()
        throwable is ResponseException && throwable.response.status == HttpStatusCode.Conflict ->
            throw UsernameAlreadyTakenException()
        throwable is ResponseException ->
            throw NetworkException("HTTP ${throwable.response.status.value}")
        else -> throw throwable
    }
}

class InvalidCredentialsException : Exception("Invalid username or password")
class UsernameAlreadyTakenException : Exception("Username is already taken")
class NetworkException(message: String) : Exception(message)
