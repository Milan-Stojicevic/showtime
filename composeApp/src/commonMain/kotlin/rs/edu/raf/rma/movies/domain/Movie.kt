package rs.edu.raf.rma.movies.domain
data class Movie(
    val imdbId: String,
    val title: String,
    val year: Int?,
    val imdbRating: Float?,
    val imdbVotes: Int?,
    val posterPath: String?,
    val backdropPath: String?,
    val overview: String?,
    val genres: List<Genre>,
)

