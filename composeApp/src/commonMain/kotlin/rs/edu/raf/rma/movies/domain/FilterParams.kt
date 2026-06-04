package rs.edu.raf.rma.movies.domain

data class FilterParams(
    val query: String? = null,
    val genreId: Int? = null,
    val minYear: Int? = null,
    val maxYear: Int? = null,
    val minRating: Float? = null,
) {
    val activeCount: Int
        get() = listOfNotNull(
            query?.takeIf { it.isNotBlank() },
            genreId,
            minYear?.takeIf { it > 1920 },
            maxYear?.takeIf { it < 2025 },
            minRating?.takeIf { it > 0f },
        ).size
}

enum class SortOption(val apiValue: String, val label: String, val defaultOrder: SortOrder) {
    RATING("imdb_rating", "Rating", SortOrder.DESC),
    YEAR("year", "Year", SortOrder.DESC),
    TITLE("title", "Title", SortOrder.ASC),
}

enum class SortOrder(val value: String) {
    ASC("asc"),
    DESC("desc"),
}
