package rs.edu.raf.rma.movies.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieDao {

    @Upsert
    suspend fun upsertMovies(movies: List<MovieEntity>)

    @Upsert
    suspend fun upsertGenres(genres: List<GenreEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovieGenreCrossRefs(crossRefs: List<MovieGenreCrossRef>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActors(actors: List<ActorEntity>)

    @Query("DELETE FROM movie_actors WHERE movieId = :movieId")
    suspend fun deleteActorsForMovie(movieId: String)

    @Query("DELETE FROM movies")
    suspend fun deleteAllMovies()

    @Query("DELETE FROM movie_genre_cross_ref")
    suspend fun deleteAllMovieGenreCrossRefs()

    @Transaction
    suspend fun replaceAll(movies: List<MovieEntity>, genres: List<GenreEntity>, crossRefs: List<MovieGenreCrossRef>) {
        deleteAllMovieGenreCrossRefs()
        deleteAllMovies()
        upsertMovies(movies)
        upsertGenres(genres)
        insertMovieGenreCrossRefs(crossRefs)
    }

    @Transaction
    @Query("""
        SELECT DISTINCT m.* FROM movies m
        LEFT JOIN movie_genre_cross_ref mgcr ON m.imdbId = mgcr.movieId
        WHERE (:genreId IS NULL OR mgcr.genreId = :genreId)
          AND (:query IS NULL OR m.title LIKE '%' || :query || '%')
          AND (:minYear IS NULL OR m.year >= :minYear)
          AND (:maxYear IS NULL OR m.year <= :maxYear)
          AND (:minRating IS NULL OR m.imdbRating >= :minRating)
        ORDER BY
            CASE WHEN :sortBy = 'imdb_rating' AND :sortOrder = 'desc' THEN m.imdbRating END DESC,
            CASE WHEN :sortBy = 'imdb_rating' AND :sortOrder = 'asc'  THEN m.imdbRating END ASC,
            CASE WHEN :sortBy = 'year'        AND :sortOrder = 'desc' THEN m.year        END DESC,
            CASE WHEN :sortBy = 'year'        AND :sortOrder = 'asc'  THEN m.year        END ASC,
            CASE WHEN :sortBy = 'title'       AND :sortOrder = 'desc' THEN m.title       END DESC,
            CASE WHEN :sortBy = 'title'       AND :sortOrder = 'asc'  THEN m.title       END ASC,
            m.imdbRating DESC
    """)
    fun observeMovies(
        genreId: Int?,
        query: String?,
        minYear: Int?,
        maxYear: Int?,
        minRating: Float?,
        sortBy: String,
        sortOrder: String,
    ): Flow<List<MovieWithGenres>>

    @Transaction
    @Query("SELECT * FROM movies WHERE imdbId = :imdbId")
    fun observeMovieDetail(imdbId: String): Flow<MovieWithDetails?>

    @Query("SELECT COUNT(*) FROM movies")
    suspend fun count(): Int

    @Query("SELECT COUNT(*) FROM movies WHERE backdropPath IS NOT NULL OR posterPath IS NOT NULL")
    suspend fun countMoviesWithImages(): Int
}
