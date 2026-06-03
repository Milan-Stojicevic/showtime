package rs.edu.raf.rma.auth.ui.login

object LoginContract {

    data class UiState(
        val username: String = "",
        val password: String = "",
        val isLoading: Boolean = false,
        val error: String? = null,
    )

    sealed class UiEvent {
        data class UsernameChanged(val value: String) : UiEvent()
        data class PasswordChanged(val value: String) : UiEvent()
        data object Submit : UiEvent()
    }

    sealed class SideEffect {
        data object NavigateToHome : SideEffect()
    }
}
