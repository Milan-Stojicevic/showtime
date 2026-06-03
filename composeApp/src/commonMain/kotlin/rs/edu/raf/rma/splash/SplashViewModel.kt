package rs.edu.raf.rma.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import rs.edu.raf.rma.core.auth.AuthStore
import rs.edu.raf.rma.core.auth.model.AuthState
import kotlin.time.Duration.Companion.seconds

sealed class BootState {
    data object Loading : BootState()
    data object Success : BootState()
    data class Failed(val error: Throwable) : BootState()
}

class SplashViewModel(
    private val authStore: AuthStore,
) : ViewModel() {

    private val _bootState = MutableStateFlow<BootState>(BootState.Loading)
    val bootState: StateFlow<BootState> = _bootState.asStateFlow()

    private val _initialAuthState = MutableStateFlow<AuthState>(AuthState.Loading)
    val initialAuthState: StateFlow<AuthState> = _initialAuthState.asStateFlow()

    init {
        boot()
    }

    private fun boot() = viewModelScope.launch {
        try {
            val authState = authStore.awaitInitialAuthState()
            _initialAuthState.value = authState
            delay(1.seconds)
            _bootState.value = BootState.Success
        } catch (e: Exception) {
            _bootState.value = BootState.Failed(e)
        }
    }
}
