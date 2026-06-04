package rs.edu.raf.rma.movies.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movies")
data class MovieEntity(
    @PrimaryKey val imdbId: String,
    val title: String,
    val year: Int?,
    val imdbRating: Float?,
    val imdbVotes: Int?,
    val popularity: Float?,
    val posterPath: String?,
    val backdropPath: String?,
    val overview: String?,
    val runtime: Int?,
    val language: String?,
    val budget: Long?,
    val revenue: Long?,
    val trailerKey: String?,
    // Pipe-separated image paths (backdrop) fetched on detail load
    val imagesRaw: String?,
    // Saved page number so we know which page this movie was fetched on
    val page: Int,
)
