package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieDao {
    @Query("SELECT * FROM movies ORDER BY lastWatchedTimestamp DESC")
    fun getAllMovies(): Flow<List<MovieEntity>>

    @Query("SELECT * FROM movies WHERE platform = :platform ORDER BY id DESC")
    fun getMoviesByPlatform(platform: String): Flow<List<MovieEntity>>

    @Query("SELECT * FROM movies WHERE language LIKE '%' || :language || '%' ORDER BY id DESC")
    fun getMoviesByLanguage(language: String): Flow<List<MovieEntity>>

    @Query("SELECT * FROM movies WHERE isFavorite = 1 ORDER BY lastWatchedTimestamp DESC")
    fun getFavoriteMovies(): Flow<List<MovieEntity>>

    @Query("SELECT * FROM movies WHERE watchProgressSeconds > 0 ORDER BY lastWatchedTimestamp DESC")
    fun getContinueWatching(): Flow<List<MovieEntity>>

    @Query("SELECT * FROM movies WHERE id = :id")
    fun getMovieById(id: Int): Flow<MovieEntity?>

    @Query("SELECT * FROM movies WHERE id = :id")
    suspend fun getMovieByIdSync(id: Int): MovieEntity?

    @Query("SELECT COUNT(*) FROM movies")
    suspend fun getMovieCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMovie(movie: MovieEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(movies: List<MovieEntity>)

    @Update
    suspend fun updateMovie(movie: MovieEntity)

    @Query("UPDATE movies SET watchProgressSeconds = :progress, totalDurationSeconds = :duration, lastWatchedTimestamp = :timestamp WHERE id = :id")
    suspend fun updateWatchProgress(id: Int, progress: Long, duration: Long, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE movies SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun toggleFavorite(id: Int, isFavorite: Boolean)

    @Query("DELETE FROM movies WHERE id = :id")
    suspend fun deleteMovie(id: Int)
}
