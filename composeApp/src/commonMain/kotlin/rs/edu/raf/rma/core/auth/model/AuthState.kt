package rs.edu.raf.rma.core.auth.model

sealed class AuthState {
    data object Loading : AuthState()
    data object Unauthenticated : AuthState()
    data class Authenticated(val data: AuthData) : AuthState()
}

fun AuthData.asAuthenticationState(): AuthState {
    // Require both a non-blank token AND a non-null expiry timestamp.
    // Sessions created before expiry tracking existed (expiresAtEpochSeconds == null)
    // are treated as invalid → forces re-login.
    return when {
        accessToken.isNullOrBlank() -> AuthState.Unauthenticated
        expiresAtEpochSeconds == null -> AuthState.Unauthenticated
        else -> AuthState.Authenticated(data = this)
    }
}
