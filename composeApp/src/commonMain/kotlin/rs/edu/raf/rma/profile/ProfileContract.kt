package rs.edu.raf.rma.profile

object ProfileContract {

    data class UiState(
        val fullName: String = "",
        val username: String = "",
    )

    sealed class UiEvent {
        data object Logout : UiEvent()
    }

    sealed class SideEffect {
        data object LoggedOut : SideEffect()
    }
}
