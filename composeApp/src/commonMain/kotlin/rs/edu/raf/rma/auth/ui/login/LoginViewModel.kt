package rs.edu.raf.rma.auth.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import rs.edu.raf.rma.auth.data.InvalidCredentialsException
import rs.edu.raf.rma.auth.data.NetworkException
import rs.edu.raf.rma.auth.domain.AuthRepository
import rs.edu.raf.rma.auth.domain.validatePassword
import rs.edu.raf.rma.auth.domain.validateUsername

class LoginViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginContract.UiState())
    val uiState: StateFlow<LoginContract.UiState> = _uiState.asStateFlow()

    private val _effects = Channel<LoginContract.SideEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun onEvent(event: LoginContract.UiEvent) {
        when (event) {
            is LoginContract.UiEvent.UsernameChanged ->
                _uiState.update { it.copy(username = event.value, error = null) }
            is LoginContract.UiEvent.PasswordChanged ->
                _uiState.update { it.copy(password = event.value, error = null) }
            LoginContract.UiEvent.Submit -> submit()
        }
    }

    private fun submit() {
        val state = _uiState.value
        val usernameError = validateUsername(state.username)
        val passwordError = validatePassword(state.password)
        val firstError = usernameError ?: passwordError
        if (firstError != null) {
            _uiState.update { it.copy(error = firstError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            authRepository.login(state.username, state.password)
                .onSuccess {
                    _effects.send(LoginContract.SideEffect.NavigateToHome)
                }
                .onFailure { e ->
                    val message = when (e) {
                        is InvalidCredentialsException -> "Invalid username or password"
                        is NetworkException -> "Network error. Please try again."
                        else -> "Something went wrong. Please try again."
                    }
                    _uiState.update { it.copy(error = message) }
                }
            _uiState.update { it.copy(isLoading = false) }
        }
    }
}
