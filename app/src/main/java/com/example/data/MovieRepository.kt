package com.example.data

import kotlinx.coroutines.flow.Flow

class MovieRepository(private val movieDao: MovieDao) {
    val allMovies: Flow<List<MovieEntity>> = movieDao.getAllMovies()
    val favoriteMovies: Flow<List<MovieEntity>> = movieDao.getFavoriteMovies()
    val continueWatching: Flow<List<MovieEntity>> = movieDao.getContinueWatching()

    fun getMoviesByPlatform(platform: String): Flow<List<MovieEntity>> =
        movieDao.getMoviesByPlatform(platform)

    fun getMoviesByLanguage(language: String): Flow<List<MovieEntity>> =
        movieDao.getMoviesByLanguage(language)

    fun getMovieById(id: Int): Flow<MovieEntity?> =
        movieDao.getMovieById(id)

    suspend fun getMovieByIdSync(id: Int): MovieEntity? =
        movieDao.getMovieByIdSync(id)

    suspend fun insertMovie(movie: MovieEntity): Long =
        movieDao.insertMovie(movie)

    suspend fun updateMovie(movie: MovieEntity) =
        movieDao.updateMovie(movie)

    suspend fun updateWatchProgress(id: Int, progress: Long, duration: Long) =
        movieDao.updateWatchProgress(id, progress, duration)

    suspend fun toggleFavorite(id: Int, isFavorite: Boolean) =
        movieDao.toggleFavorite(id, isFavorite)

    suspend fun deleteMovie(id: Int) =
        movieDao.deleteMovie(id)
}
