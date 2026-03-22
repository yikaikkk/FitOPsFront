package com.fitops.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.fitops.data.local.db.converters.DateConverters
import com.fitops.data.local.db.dao.ExerciseDao
import com.fitops.data.local.db.dao.SetDao
import com.fitops.data.local.db.dao.UserDao
import com.fitops.data.local.db.dao.WorkoutDao
import com.fitops.data.local.db.entities.ExerciseEntity
import com.fitops.data.local.db.entities.ExerciseStatsView
import com.fitops.data.local.db.entities.SetEntity
import com.fitops.data.local.db.entities.UserEntity
import com.fitops.data.local.db.entities.WorkoutEntity

@TypeConverters(DateConverters::class)
@Database(
    entities = [
        UserEntity::class,
        WorkoutEntity::class,
        ExerciseEntity::class,
        SetEntity::class
    ],
    views = [ExerciseStatsView::class],
    version = 4
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun workoutDao(): WorkoutDao
    abstract fun exerciseDao(): ExerciseDao
    abstract fun setDao(): SetDao

    companion object {
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE users ADD COLUMN gender TEXT")
                db.execSQL("ALTER TABLE users ADD COLUMN age INTEGER")
                db.execSQL("ALTER TABLE users ADD COLUMN height INTEGER")
                db.execSQL("ALTER TABLE users ADD COLUMN weight REAL")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE workouts ADD COLUMN durationMinutes INTEGER NOT NULL DEFAULT 0")
            }
        }
    }
}
