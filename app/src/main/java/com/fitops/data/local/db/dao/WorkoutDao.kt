package com.fitops.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.fitops.data.local.db.entities.WorkoutEntity
import java.time.LocalDate

@Dao
interface WorkoutDao {
    @Insert
    suspend fun insert(workout: WorkoutEntity): Long

    @Query("SELECT * FROM workouts WHERE id = :id")
    suspend fun getWorkoutById(id: Long): WorkoutEntity?

    @Query("SELECT * FROM workouts WHERE userId = :userId ORDER BY date DESC")
    suspend fun getWorkoutsByUserId(userId: Long): List<WorkoutEntity>

    @Query("SELECT * FROM workouts WHERE userId = :userId AND date = :date")
    suspend fun getWorkoutsByDate(userId: Long, date: LocalDate): List<WorkoutEntity>

    @Query("DELETE FROM workouts WHERE id = :id")
    suspend fun deleteWorkoutById(id: Long)
}
