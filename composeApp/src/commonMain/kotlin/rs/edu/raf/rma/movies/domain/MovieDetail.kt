package rs.edu.raf.rma.movies.domain

data class MovieDetail(
    val imdbId: String,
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
    val genres: List<Genre>,
    val actors: List<Actor>,
    val images: List<String>,
)