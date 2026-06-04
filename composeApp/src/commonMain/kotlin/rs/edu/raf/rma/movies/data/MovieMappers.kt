package rs.edu.raf.rma.movies.data

import rs.edu.raf.rma.movies.db.ActorEntity
import rs.edu.raf.rma.movies.db.GenreEntity
import rs.edu.raf.rma.movies.db.MovieEntity
import rs.edu.raf.rma.movies.db.MovieGenreCrossRef
import rs.edu.raf.rma.movies.db.MovieWithDetails
import rs.edu.raf.rma.movies.db.MovieWithGenres
import rs.edu.raf.rma.movies.domain.Actor
import rs.edu.raf.rma.movies.domain.Genre
import rs.edu.raf.rma.movies.domain.Movie
import rs.edu.raf.rma.movies.domain.MovieDetail
import rs.edu.raf.rma.networking.model.movies.ActorApiModel
import rs.edu.raf.rma.networking.model.movies.GenreApiModel
import rs.edu.raf.rma.networking.model.movies.MovieDetailApiModel
import rs.edu.raf.rma.networking.model.movies.MovieListItemApiModel

fun MovieListItemApiModel.toEntity(page: Int) = MovieEntity(
    imdbId = imdbId,
    title = title,
    year = year,
    imdbRating = imdbRating,
    imdbVotes = imdbVotes,
    popularity = popularity,
    posterPath = posterPath,
    backdropPath = backdropPath,
    overview = overview,
    runtime = null,
    language = null,
    budget = null,
    revenue = null,
    trailerKey = null,
    imagesRaw = null,
    page = page,
)

fun MovieDetailApiModel.toEntity(page: Int = 0, images: List<String> = emptyList()) = MovieEntity(
    imdbId = imdbId,
    title = title,
    year = year,
    imdbRating = imdbRating,
    imdbVotes = imdbVotes,
    popularity = popularity,
    posterPath = posterPath,
    backdropPath = backdropPath,
    overview = overview,
    runtime = runtime,
    language = language,
    budget = budget,
    revenue = revenue,
    trailerKey = trailerKey,
    imagesRaw = images.joinToString("|").takeIf { images.isNotEmpty() },
    page = page,
)

fun GenreApiModel.toEntity() = GenreEntity(id = id, name = name)

fun MovieListItemApiModel.toCrossRefs() =
    genres.map { MovieGenreCrossRef(movieId = imdbId, genreId = it.id) }

fun MovieDetailApiModel.toCrossRefs() =
    genres.map { MovieGenreCrossRef(movieId = imdbId, genreId = it.id) }

fun ActorApiModel.toEntity(movieId: String, orderIndex: Int) = ActorEntity(
    movieId = movieId,
    name = name,
    profilePath = profilePath,
    orderIndex = orderIndex,
)

fun MovieWithGenres.toDomain() = Movie(
    imdbId = movie.imdbId,
    title = movie.title,
    year = movie.year,
    imdbRating = movie.imdbRating,
    imdbVotes = movie.imdbVotes,
    posterPath = movie.posterPath,
    backdropPath = movie.backdropPath,
    overview = movie.overview,
    genres = genres.map { Genre(id = it.id, name = it.name) },
)

fun MovieWithDetails.toDomain() = MovieDetail(
    imdbId = movie.imdbId,
    title = movie.title,
    year = movie.year,
    imdbRating = movie.imdbRating,
    imdbVotes = movie.imdbVotes,
    popularity = movie.popularity,
    posterPath = movie.posterPath,
    backdropPath = movie.backdropPath,
    overview = movie.overview,
    runtime = movie.runtime,
    language = movie.language,
    budget = movie.budget,
    revenue = movie.revenue,
    trailerKey = movie.trailerKey,
    genres = genres.map { Genre(id = it.id, name = it.name) },
    actors = actors.sortedBy { it.orderIndex }.map { Actor(name = it.name, profilePath = it.profilePath) },
    images = movie.imagesRaw?.split("|").orEmpty(),
)

fun GenreEntity.toDomain() = Genre(id = id, name = name)
