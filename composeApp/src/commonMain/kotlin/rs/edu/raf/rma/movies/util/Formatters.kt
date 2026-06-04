package rs.edu.raf.rma.movies.util

const val TMDB_IMAGE_BASE_W500 = "https://image.tmdb.org/t/p/w500"
const val TMDB_IMAGE_BASE_ORIGINAL = "https://image.tmdb.org/t/p/original"
const val TMDB_IMAGE_BASE_W200 = "https://image.tmdb.org/t/p/w200"

fun posterUrl(path: String?) = path?.let { "$TMDB_IMAGE_BASE_W500$it" }
fun backdropUrl(path: String?) = path?.let { "$TMDB_IMAGE_BASE_ORIGINAL$it" }
fun profileUrl(path: String?) = path?.let { "$TMDB_IMAGE_BASE_W200$it" }
fun imageUrl(path: String?) = path?.let { "$TMDB_IMAGE_BASE_W500$it" }

fun formatVoteCount(votes: Int?): String {
    if (votes == null || votes == 0) return "0 votes"
    return if (votes >= 1_000_000) {
        val m = votes / 1_000_000
        val d = (votes % 1_000_000) / 100_000
        if (d > 0) "${m}.${d}M votes" else "${m}M votes"
    } else if (votes >= 1_000) {
        val k = votes / 1_000
        val d = (votes % 1_000) / 100
        if (d > 0) "${k}.${d}K votes" else "${k}K votes"
    } else "$votes votes"
}

fun formatMoney(amount: Long?): String {
    if (amount == null || amount == 0L) return "N/A"
    return when {
        amount >= 1_000_000 -> "\$${amount / 1_000_000}M"
        amount >= 1_000 -> "\$${amount / 1_000}K"
        else -> "\$$amount"
    }
}
