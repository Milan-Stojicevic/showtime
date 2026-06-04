package rs.edu.raf.rma.movies.ui.list

import rs.edu.raf.rma.movies.domain.FilterParams
import rs.edu.raf.rma.movies.domain.Genre
import rs.edu.raf.rma.movies.domain.Movie
import rs.edu.raf.rma.movies.domain.SortOption
import rs.edu.raf.rma.movies.domain.SortOrder

object MoviesListContract {

    data class UiState(
        val movies: List<Movie> = emptyList(),
        val genres: List<Genre> = emptyList(),
        val isLoading: Boolean = true,
        val error: String? = null,
        val sortOption: SortOption = SortOption.RATING,
        val sortOrder: SortOrder = SortOrder.DESC,
        val filters: FilterParams = FilterParams(),
        val isFilterSheetOpen: Boolean = false,
        // Filter sheet editing state (temporary, not yet applied)
        val editQuery: String = "",
        val editGenreId: Int? = null,
        val editMinYear: String = "",
        val editMaxYear: String = "",
        val editMinRating: Float = 0f,
    ) {
        val isEmpty: Boolean get() = !isLoading && movies.isEmpty() && error == null
    }

    sealed class UiEvent {
        data object Refresh : UiEvent()
        data class SortChanged(val option: SortOption) : UiEvent()
        data class MovieClicked(val imdbId: String) : UiEvent()
        data object OpenFilterSheet : UiEvent()
        data object CloseFilterSheet : UiEvent()
        data object ClearFilters : UiEvent()
        data object ApplyFilters : UiEvent()
        // Filter sheet edits
        data class EditQueryChanged(val value: String) : UiEvent()
        data class EditGenreToggled(val genreId: Int) : UiEvent()
        data class EditMinYearChanged(val value: String) : UiEvent()
        data class EditMaxYearChanged(val value: String) : UiEvent()
        data class EditMinRatingChanged(val value: Float) : UiEvent()
    }

    sealed class SideEffect {
        data class NavigateToDetail(val imdbId: String) : SideEffect()
    }
}
