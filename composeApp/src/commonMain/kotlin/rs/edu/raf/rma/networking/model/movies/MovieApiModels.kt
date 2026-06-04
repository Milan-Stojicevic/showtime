package rs.edu.raf.rma.networking.model.movies

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import rs.edu.raf.rma.networking.model.PaginatedResponse

@Serializable
data class MovieListItemApiModel(
    val imdbId: String,
    val title: String,
    val year: Int? = null,
    val imdbRating: Float? = null,
    val imdbVotes: Int? = null,
    val popularity: Float? = null,
    val posterPath: String? = null,
    val backdropPath: String? = null,
    val genres: List<GenreApiModel> = emptyList(),
    val overview: String? = null,
)

@Serializable
data class MovieDetailApiModel(
    val imdbId: String,
    val title: String,
    val year: Int? = null,
    val imdbRating: Float? = null,
    val imdbVotes: Int? = null,
    val popularity: Float? = null,
    val posterPath: String? = null,
    val backdropPath: String? = null,
    val releaseDate: String? = null,
    val genres: List<GenreApiModel> = emptyList(),
    val overview: String? = null,
    val runtime: Int? = null,
    val budget: Long? = null,
    val revenue: Long? = null,
    val language: String? = null,
    val actors: List<ActorApiModel> = emptyList(),
    val images: List<String> = emptyList(),
    val trailerKey: String? = null,
)

@Serializable
data class ActorApiModel(
    val name: String,
    @SerialName("profilePath") val profilePath: String? = null,
)

@Serializable
data class GenreApiModel(
    val id: Int,
    val name: String,
)

@Serializable
data class MovieImagesResponseApiModel(
    val backdrops: List<ImageEntryApiModel> = emptyList(),
)

@Serializable
data class ImageEntryApiModel(
    @SerialName("filePath") val filePath: String,
)

@Serializable
data class VideoEntryApiModel(
    val key: String,
    val site: String,
    val type: String,
)
