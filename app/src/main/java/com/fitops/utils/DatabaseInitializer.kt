package com.fitops.utils

import android.content.Context
import androidx.room.Room
import com.fitops.data.local.db.AppDatabase
import com.fitops.data.local.db.entities.UserEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDateTime

object DatabaseInitializer {
    @Volatile
    private var db: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
        return db ?: synchronized(this) {
            db ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "fitops.db"
            )
            .addMigrations(
                AppDatabase.MIGRATION_2_3,
                AppDatabase.MIGRATION_3_4
            )
            .fallbackToDestructiveMigration()
            .build()
            .also { database ->
                db = database
                ensureDefaultUserExists(database)
            }
        }
    }

    private fun ensureDefaultUserExists(database: AppDatabase) {
        CoroutineScope(Dispatchers.IO).launch {
            val existingUser = database.userDao().getFirstUser()
            if (existingUser == null) {
                val defaultUser = UserEntity(
                    id = 1,
                    name = "默认用户",
                    email = "user@fitops.com",
                    gender = null,
                    age = null,
                    height = null,
                    weight = null,
                    createdAt = LocalDateTime.now(),
                    updatedAt = LocalDateTime.now()
                )
                database.userDao().insert(defaultUser)
            }
        }
    }
}
