package rs.edu.raf.rma.movies.ui.detail

import rs.edu.raf.rma.movies.domain.MovieDetail

object MovieDetailContract {

    data class UiState(
        val movie: MovieDetail? = null,
        val isLoading: Boolean = true,
        val error: String? = null,
    )

    sealed class UiEvent {
        data object NavigateBack : UiEvent()
        data object PlayTrailer : UiEvent()
    }

    sealed class SideEffect {
        data object NavigateBack : SideEffect()
        data class OpenTrailer(val url: String) : SideEffect()
    }
}
