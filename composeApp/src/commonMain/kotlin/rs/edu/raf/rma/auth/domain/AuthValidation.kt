package rs.edu.raf.rma.auth.domain

private val usernameRegex = Regex("^[a-zA-Z0-9_]{3,}$")

fun validateUsername(username: String): String? {
    return when {
        username.isBlank() -> "Username is required"
        !usernameRegex.matches(username) -> "Username must be at least 3 characters and contain only letters, digits, or _"
        else -> null
    }
}

fun validatePassword(password: String): String? {
    return when {
        password.isBlank() -> "Password is required"
        password.length < 8 -> "Password must be at least 8 characters"
        else -> null
    }
}

fun validateFullName(fullName: String): String? {
    return when {
        fullName.isBlank() -> "Full name is required"
        else -> null
    }
}
