package rs.edu.raf.rma.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import rs.edu.raf.rma.core.auth.AuthStore
import rs.edu.raf.rma.core.auth.model.AuthState

class ProfileViewModel(
    private val authStore: AuthStore,
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileContract.UiState())
    val state: StateFlow<ProfileContract.UiState> = _state.asStateFlow()

    private val _effects = Channel<ProfileContract.SideEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        authStore.authState
            .onEach { authState ->
                if (authState is AuthState.Authenticated) {
                    _state.update {
                        it.copy(
                            fullName = authState.data.fullName.orEmpty(),
                            username = authState.data.username.orEmpty(),
                        )
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: ProfileContract.UiEvent) {
        when (event) {
            ProfileContract.UiEvent.Logout -> {
                viewModelScope.launch {
                    authStore.clearAuthData()
                    _effects.send(ProfileContract.SideEffect.LoggedOut)
                }
            }
        }
    }
}
