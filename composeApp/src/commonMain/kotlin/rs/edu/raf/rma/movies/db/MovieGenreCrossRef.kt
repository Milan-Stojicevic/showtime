package rs.edu.raf.rma.movies.db

import androidx.room.Entity

@Entity(
    tableName = "movie_genre_cross_ref",
    primaryKeys = ["movieId", "genreId"],
)
data class MovieGenreCrossRef(
    val movieId: String,
    val genreId: Int,
)
