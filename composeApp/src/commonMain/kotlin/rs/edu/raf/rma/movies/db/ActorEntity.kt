package rs.edu.raf.rma.movies.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "movie_actors",
    foreignKeys = [
        ForeignKey(
            entity = MovieEntity::class,
            parentColumns = ["imdbId"],
            childColumns = ["movieId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("movieId")],
)
data class ActorEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val movieId: String,
    val name: String,
    val profilePath: String?,
    val orderIndex: Int,
)
