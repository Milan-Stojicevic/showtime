package rs.edu.raf.rma.core.auth

import androidx.datastore.core.DataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.IO
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.transformLatest
import rs.edu.raf.rma.core.auth.model.AuthData
import rs.edu.raf.rma.core.auth.model.AuthState
import rs.edu.raf.rma.core.auth.model.asAuthenticationState

class AuthStore(
    private val persistence: DataStore<AuthData>,
) {

    private val scope = CoroutineScope(Dispatchers.IO)

    suspend fun setAuthSession(
        accessToken: String,
        expiresInSeconds: Long,
        userId: Long,
        username: String,
        fullName: String,
    ) = persistence.updateData {
        it.copy(
            accessToken = accessToken,
            expiresAtEpochSeconds = currentEpochSeconds() + expiresInSeconds,
            userId = userId,
            username = username,
            fullName = fullName,
        )
    }

    suspend fun clearAuthData() =
        persistence.updateData { AuthData.empty() }

    @OptIn(ExperimentalCoroutinesApi::class)
    val authState: StateFlow<AuthState> = persistence.data
        .map { it.asAuthenticationState() }
        .distinctUntilChanged()
        .transformLatest { state ->
            emit(state)
            if (state is AuthState.Authenticated) {
                val expiresAt = state.data.expiresAtEpochSeconds
                if (expiresAt != null) {
                    val delayMs = (expiresAt - currentEpochSeconds()) * 1000L
                    if (delayMs > 0) delay(delayMs)
                    clearAuthData()
                }
            }
        }
        .stateIn(
            scope = scope,
            started = SharingStarted.Eagerly,
            initialValue = AuthState.Loading,
        )

    suspend fun awaitInitialAuthState(): AuthState {
        return persistence.data
            .map { it.asAuthenticationState() }
            .first()
    }
}

expect fun currentEpochSeconds(): Long
