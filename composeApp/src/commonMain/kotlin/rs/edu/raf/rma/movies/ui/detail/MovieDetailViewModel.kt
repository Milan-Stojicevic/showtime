package rs.edu.raf.rma.movies.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import rs.edu.raf.rma.movies.domain.MovieRepository

class MovieDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: MovieRepository,
) : ViewModel() {

    private val imdbId: String = checkNotNull(savedStateHandle[MOVIE_ID_ARG])

    private val _state = MutableStateFlow(MovieDetailContract.UiState())
    val state: StateFlow<MovieDetailContract.UiState> = _state.asStateFlow()

    private val _effects = Channel<MovieDetailContract.SideEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        observeDetail()
        syncDetail()
    }

    private fun observeDetail() {
        repository.observeMovieDetail(imdbId)
            .onEach { detail ->
                if (detail != null) {
                    _state.update { it.copy(movie = detail, isLoading = false) }
                }
            }
            .catch { e ->
                _state.update { it.copy(isLoading = false, error = e.message ?: "Database error") }
            }
            .launchIn(viewModelScope)
    }

    private fun syncDetail() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            repository.syncMovieDetail(imdbId)
                .onFailure { e ->
                    // Only show error if we have nothing cached
                    if (_state.value.movie == null) {
                        _state.update {
                            it.copy(isLoading = false, error = e.message ?: "Failed to load movie")
                        }
                    } else {
                        _state.update { it.copy(isLoading = false) }
                    }
                }
                .onSuccess {
                    _state.update { it.copy(isLoading = false) }
                }
        }
    }

    fun onEvent(event: MovieDetailContract.UiEvent) {
        when (event) {
            MovieDetailContract.UiEvent.NavigateBack -> {
                viewModelScope.launch { _effects.send(MovieDetailContract.SideEffect.NavigateBack) }
            }
            MovieDetailContract.UiEvent.PlayTrailer -> {
                val key = _state.value.movie?.trailerKey
                val url = if (key != null) {
                    "https://www.youtube.com/watch?v=$key"
                } else {
                    val title = _state.value.movie?.title ?: ""
                    "https://www.youtube.com/results?search_query=${title.replace(" ", "+")}+official+trailer"
                }
                viewModelScope.launch { _effects.send(MovieDetailContract.SideEffect.OpenTrailer(url)) }
            }
        }
    }

    companion object {
        const val MOVIE_ID_ARG = "imdbId"
    }
}
