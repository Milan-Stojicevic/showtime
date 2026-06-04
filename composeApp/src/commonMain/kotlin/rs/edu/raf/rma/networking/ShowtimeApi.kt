package rs.edu.raf.rma.networking

import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.POST
import de.jensklingenberg.ktorfit.http.Path
import de.jensklingenberg.ktorfit.http.Query
import rs.edu.raf.rma.networking.model.PaginatedResponse
import rs.edu.raf.rma.networking.model.auth.AuthResponse
import rs.edu.raf.rma.networking.model.auth.LoginRequest
import rs.edu.raf.rma.networking.model.auth.SignupRequest
import rs.edu.raf.rma.networking.model.movies.GenreApiModel
import rs.edu.raf.rma.networking.model.movies.MovieDetailApiModel
import rs.edu.raf.rma.networking.model.movies.MovieImagesResponseApiModel
import rs.edu.raf.rma.networking.model.movies.MovieListItemApiModel
import rs.edu.raf.rma.networking.model.movies.VideoEntryApiModel
import rs.edu.raf.rma.networking.model.movies.ActorApiModel

interface ShowtimeApi {

    // ── Auth ──────────────────────────────────────────────────────────────────

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("auth/signup")
    suspend fun signup(@Body request: SignupRequest): AuthResponse

    // ── Movies ────────────────────────────────────────────────────────────────

    @GET("movies")
    suspend fun getMovies(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
        @Query("sort_by") sortBy: String = "imdb_rating",
        @Query("sort_order") sortOrder: String? = "desc",
        @Query("genre_id") genreId: Int? = null,
        @Query("query") query: String? = null,
        @Query("min_year") minYear: Int? = null,
        @Query("max_year") maxYear: Int? = null,
        @Query("min_rating") minRating: Float? = null,
    ): PaginatedResponse<MovieListItemApiModel>

    @GET("movies/{id}")
    suspend fun getMovieDetail(@Path("id") id: String): MovieDetailApiModel

    @GET("movies/{id}/cast")
    suspend fun getMovieCast(
        @Path("id") id: String,
        @Query("page_size") pageSize: Int = 10,
    ): PaginatedResponse<ActorApiModel>

    @GET("movies/{id}/images")
    suspend fun getMovieImages(
        @Path("id") id: String,
        @Query("type") type: String = "backdrop",
    ): MovieImagesResponseApiModel

    @GET("movies/{id}/videos")
    suspend fun getMovieVideos(
        @Path("id") id: String,
        @Query("type") type: String = "Trailer",
    ): List<VideoEntryApiModel>

    // ── Genres ────────────────────────────────────────────────────────────────

    @GET("genres")
    suspend fun getGenres(): List<GenreApiModel>
}
