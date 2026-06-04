package rs.edu.raf.rma.movies.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import rs.edu.raf.rma.movies.domain.FilterParams
import rs.edu.raf.rma.movies.domain.MovieRepository

class MoviesListViewModel(
    private val repository: MovieRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(MoviesListContract.UiState())
    val state: StateFlow<MoviesListContract.UiState> = _state.asStateFlow()

    private val _effects = Channel<MoviesListContract.SideEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    private var observerJob: Job = Job()

    init {
        startObserver()
        loadGenres()
        viewModelScope.launch {
            if (repository.count() == 0) {
                initialSync()
            } else {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }

    private fun startObserver() {
        observerJob.cancel()
        observerJob = repository.observeMovies(
            filters = _state.value.filters,
            sortOption = _state.value.sortOption,
            sortOrder = _state.value.sortOrder,
        ).onEach { movies ->
            _state.update { it.copy(movies = movies) }
        }.catch { e ->
            _state.update { it.copy(error = e.message ?: "Database error") }
        }.launchIn(viewModelScope)
    }

    // ── Event handler ─────────────────────────────────────────────────────────

    fun onEvent(event: MoviesListContract.UiEvent) {
        when (event) {
            MoviesListContract.UiEvent.Refresh -> {
                // Force re-sync from network
                viewModelScope.launch { initialSync() }
            }

            is MoviesListContract.UiEvent.SortChanged -> {
                _state.update {
                    it.copy(sortOption = event.option, sortOrder = event.option.defaultOrder)
                }
                startObserver() // local re-query only, no network call
            }

            is MoviesListContract.UiEvent.MovieClicked -> {
                viewModelScope.launch {
                    _effects.send(MoviesListContract.SideEffect.NavigateToDetail(event.imdbId))
                }
            }

            MoviesListContract.UiEvent.OpenFilterSheet -> {
                val f = _state.value.filters
                _state.update {
                    it.copy(
                        isFilterSheetOpen = true,
                        editQuery = f.query.orEmpty(),
                        editGenreId = f.genreId,
                        editMinYear = f.minYear?.toString().orEmpty(),
                        editMaxYear = f.maxYear?.toString().orEmpty(),
                        editMinRating = f.minRating ?: 0f,
                    )
                }
            }
            MoviesListContract.UiEvent.CloseFilterSheet -> {
                _state.update { it.copy(isFilterSheetOpen = false) }
            }
            MoviesListContract.UiEvent.ClearFilters -> {
                _state.update {
                    it.copy(editQuery = "", editGenreId = null, editMinYear = "", editMaxYear = "", editMinRating = 0f)
                }
            }
            MoviesListContract.UiEvent.ApplyFilters -> {
                val s = _state.value
                val newFilters = FilterParams(
                    query = s.editQuery.takeIf { it.isNotBlank() },
                    genreId = s.editGenreId,
                    minYear = s.editMinYear.toIntOrNull(),
                    maxYear = s.editMaxYear.toIntOrNull(),
                    minRating = s.editMinRating.takeIf { it > 0f },
                )
                _state.update { it.copy(filters = newFilters, isFilterSheetOpen = false) }
                startObserver() // local re-query only
            }

            is MoviesListContract.UiEvent.EditQueryChanged ->
                _state.update { it.copy(editQuery = event.value) }
            is MoviesListContract.UiEvent.EditGenreToggled ->
                _state.update { s -> s.copy(editGenreId = if (s.editGenreId == event.genreId) null else event.genreId) }
            is MoviesListContract.UiEvent.EditMinYearChanged ->
                _state.update { it.copy(editMinYear = event.value) }
            is MoviesListContract.UiEvent.EditMaxYearChanged ->
                _state.update { it.copy(editMaxYear = event.value) }
            is MoviesListContract.UiEvent.EditMinRatingChanged ->
                _state.update { it.copy(editMinRating = event.value) }
        }
    }

    // ── Sync ──────────────────────────────────────────────────────────────────

    private fun initialSync() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            repository.syncInitialMovies()
                .onSuccess { _state.update { it.copy(isLoading = false) } }
                .onFailure { e ->
                    _state.update { it.copy(isLoading = false, error = e.message ?: "Failed to load movies") }
                }
        }
    }

    private fun loadGenres() {
        viewModelScope.launch {
            val genres = repository.getCachedGenres()
            _state.update { it.copy(genres = genres) }
        }
    }
}
