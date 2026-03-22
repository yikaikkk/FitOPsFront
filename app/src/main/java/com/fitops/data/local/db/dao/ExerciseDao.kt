package com.fitops.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.fitops.data.local.db.entities.ExerciseEntity

@Dao
interface ExerciseDao {
    @Insert
    suspend fun insert(exercise: ExerciseEntity): Long

    @Query("SELECT * FROM exercises WHERE id = :id")
    suspend fun getExerciseById(id: Long): ExerciseEntity?

    @Query("SELECT * FROM exercises WHERE workoutId = :workoutId ORDER BY `order`")
    suspend fun getExercisesByWorkoutId(workoutId: Long): List<ExerciseEntity>
}
