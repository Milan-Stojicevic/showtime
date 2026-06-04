package rs.edu.raf.rma.movies.domain

import kotlinx.coroutines.flow.Flow

interface MovieRepository {

    /** Room flow — UI observes this for list rendering */
    fun observeMovies(filters: FilterParams, sortOption: SortOption, sortOrder: SortOrder): Flow<List<Movie>>

    /** Room flow — UI observes this for detail rendering */
    fun observeMovieDetail(imdbId: String): Flow<MovieDetail?>

    /** One-time bootstrap: fetch 100 top movies, replace everything in Room. */
    suspend fun syncInitialMovies(): Result<Unit>

    /** Count of all movies in Room. */
    suspend fun count(): Int

    /** Fetch full movie detail + cast + images → upsert to Room */
    suspend fun syncMovieDetail(imdbId: String): Result<Unit>

    /** Fetch genres from API → upsert to Room */
    suspend fun syncGenres(): Result<List<Genre>>

    /** Local genre list (from Room) */
    suspend fun getCachedGenres(): List<Genre>

    /** Count of movies with at least one image in Room */
    suspend fun countMoviesWithImages(): Int
}
