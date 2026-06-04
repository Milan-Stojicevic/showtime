package rs.edu.raf.rma.movies.data

import io.github.aakira.napier.Napier
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import rs.edu.raf.rma.movies.db.MovieDao
import rs.edu.raf.rma.movies.domain.FilterParams
import rs.edu.raf.rma.movies.domain.Genre
import rs.edu.raf.rma.movies.domain.Movie
import rs.edu.raf.rma.movies.domain.MovieDetail
import rs.edu.raf.rma.movies.domain.MovieRepository
import rs.edu.raf.rma.movies.domain.SortOption
import rs.edu.raf.rma.movies.domain.SortOrder
import rs.edu.raf.rma.networking.ShowtimeApi

class MovieRepositoryImpl(
    private val api: ShowtimeApi,
    private val dao: MovieDao,
) : MovieRepository {

    override fun observeMovies(
        filters: FilterParams,
        sortOption: SortOption,
        sortOrder: SortOrder,
    ): Flow<List<Movie>> = dao.observeMovies(
        genreId = filters.genreId,
        query = filters.query?.takeIf { it.isNotBlank() },
        minYear = filters.minYear,
        maxYear = filters.maxYear,
        minRating = filters.minRating,
        sortBy = sortOption.apiValue,
        sortOrder = sortOrder.value,
    ).map { list -> list.map { it.toDomain() } }

    override fun observeMovieDetail(imdbId: String): Flow<MovieDetail?> =
        dao.observeMovieDetail(imdbId).map { it?.toDomain() }

    override suspend fun syncInitialMovies(): Result<Unit> = runCatching {
        val response = api.getMovies(
            page = 1,
            pageSize = 100,
            sortBy = SortOption.RATING.apiValue,
            sortOrder = SortOrder.DESC.value,
        )
        val movies = response.items
        val entities = movies.map { it.toEntity(page = 1) }
        val genreEntities = movies.flatMap { it.genres }.distinctBy { it.id }.map { it.toEntity() }
        val crossRefs = movies.flatMap { it.toCrossRefs() }
        dao.replaceAll(entities, genreEntities, crossRefs)
    }

    override suspend fun count(): Int = dao.count()

    override suspend fun syncMovieDetail(imdbId: String): Result<Unit> = runCatching {
        val detail = api.getMovieDetail(imdbId)

        val cast = try {
            api.getMovieCast(imdbId, pageSize = 10).items.take(10)
        } catch (e: Exception) {
            Napier.w("Failed to fetch cast for $imdbId", e)
            emptyList()
        }

        val images = try {
            api.getMovieImages(imdbId).backdrops.map { it.filePath }.take(6)
        } catch (e: Exception) {
            Napier.w("Failed to fetch images for $imdbId", e)
            emptyList()
        }

        val trailerKey = try {
            api.getMovieVideos(imdbId).firstOrNull { it.type == "Trailer" }?.key
        } catch (e: Exception) {
            null
        }

        val entity = detail.copy(trailerKey = trailerKey).toEntity(page = 0, images = images)
        val genreEntities = detail.genres.map { it.toEntity() }
        val crossRefs = detail.toCrossRefs()
        val actorEntities = cast.mapIndexed { idx, a -> a.toEntity(imdbId, idx) }

        dao.upsertMovies(listOf(entity))
        dao.upsertGenres(genreEntities)
        dao.insertMovieGenreCrossRefs(crossRefs)
        dao.deleteActorsForMovie(imdbId)
        dao.insertActors(actorEntities)
    }

    override suspend fun syncGenres(): Result<List<Genre>> = runCatching {
        val genres = api.getGenres()
        val entities = genres.map { it.toEntity() }
        dao.upsertGenres(entities)
        entities.map { it.toDomain() }
    }

    override suspend fun getCachedGenres(): List<Genre> {
        return try {
            api.getGenres().map { Genre(it.id, it.name) }
        } catch (e: Exception) {
            getFallbackGenres()
        }
    }

    override suspend fun countMoviesWithImages(): Int = dao.countMoviesWithImages()

    private fun getFallbackGenres(): List<Genre> = listOf(
        Genre(28, "Action"), Genre(12, "Adventure"), Genre(16, "Animation"),
        Genre(35, "Comedy"), Genre(80, "Crime"), Genre(18, "Drama"),
        Genre(10751, "Family"), Genre(14, "Fantasy"), Genre(36, "History"),
        Genre(27, "Horror"), Genre(10402, "Music"), Genre(9648, "Mystery"),
        Genre(10749, "Romance"), Genre(878, "Sci-Fi"),
        Genre(53, "Thriller"), Genre(10752, "War"), Genre(37, "Western"),
    )
}
