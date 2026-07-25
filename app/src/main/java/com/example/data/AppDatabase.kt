package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [MovieEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun movieDao(): MovieDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "cinestream_database"
                )
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        // Seed default initial movies
                        INSTANCE?.let { database ->
                            CoroutineScope(Dispatchers.IO).launch {
                                database.movieDao().insertAll(DefaultMovies.list)
                            }
                        }
                    }
                })
                .fallbackToDestructiveMigration()
                .build()

                // Check if empty on subsequent launches to ensure catalog is populated
                CoroutineScope(Dispatchers.IO).launch {
                    if (instance.movieDao().getMovieCount() == 0) {
                        instance.movieDao().insertAll(DefaultMovies.list)
                    }
                }

                INSTANCE = instance
                instance
            }
        }
    }
}
