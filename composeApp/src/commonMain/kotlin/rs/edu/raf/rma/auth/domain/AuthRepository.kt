package rs.edu.raf.rma.auth.domain

interface AuthRepository {
    suspend fun login(username: String, password: String): Result<Unit>
    suspend fun signup(username: String, password: String, fullName: String): Result<Unit>
}
