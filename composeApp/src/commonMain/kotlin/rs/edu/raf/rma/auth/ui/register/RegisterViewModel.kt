package rs.edu.raf.rma.auth.ui.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import rs.edu.raf.rma.auth.data.NetworkException
import rs.edu.raf.rma.auth.data.UsernameAlreadyTakenException
import rs.edu.raf.rma.auth.domain.AuthRepository
import rs.edu.raf.rma.auth.domain.validateFullName
import rs.edu.raf.rma.auth.domain.validatePassword
import rs.edu.raf.rma.auth.domain.validateUsername

class RegisterViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterContract.UiState())
    val uiState: StateFlow<RegisterContract.UiState> = _uiState.asStateFlow()

    private val _effects = Channel<RegisterContract.SideEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun onEvent(event: RegisterContract.UiEvent) {
        when (event) {
            is RegisterContract.UiEvent.FullNameChanged ->
                _uiState.update { it.copy(fullName = event.value, error = null) }
            is RegisterContract.UiEvent.UsernameChanged ->
                _uiState.update { it.copy(username = event.value, error = null) }
            is RegisterContract.UiEvent.PasswordChanged ->
                _uiState.update { it.copy(password = event.value, error = null) }
            RegisterContract.UiEvent.Submit -> submit()
        }
    }

    private fun submit() {
        val state = _uiState.value
        val firstError = validateFullName(state.fullName)
            ?: validateUsername(state.username)
            ?: validatePassword(state.password)
        if (firstError != null) {
            _uiState.update { it.copy(error = firstError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            authRepository.signup(state.username, state.password, state.fullName)
                .onSuccess {
                    _effects.send(RegisterContract.SideEffect.NavigateToHome)
                }
                .onFailure { e ->
                    val message = when (e) {
                        is UsernameAlreadyTakenException -> "Username is already taken"
                        is NetworkException -> "Network error. Please try again."
                        else -> "Something went wrong. Please try again."
                    }
                    _uiState.update { it.copy(error = message) }
                }
            _uiState.update { it.copy(isLoading = false) }
        }
    }
}
