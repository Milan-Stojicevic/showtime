package rs.edu.raf.rma.auth.ui.register

object RegisterContract {

    data class UiState(
        val fullName: String = "",
        val username: String = "",
        val password: String = "",
        val isLoading: Boolean = false,
        val error: String? = null,
    )

    sealed class UiEvent {
        data class FullNameChanged(val value: String) : UiEvent()
        data class UsernameChanged(val value: String) : UiEvent()
        data class PasswordChanged(val value: String) : UiEvent()
        data object Submit : UiEvent()
    }

    sealed class SideEffect {
        data object NavigateToHome : SideEffect()
    }
}
