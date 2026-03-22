package com.fitops.domain.repositories

import com.fitops.domain.entities.Workout
import java.time.LocalDate

interface WorkoutRepository {
    suspend fun createWorkout(workout: Workout): Long
    suspend fun getWorkoutById(id: Long): Workout?
    suspend fun getWorkoutsByUserId(userId: Long): List<Workout>
    suspend fun getWorkoutsByDate(userId: Long, date: LocalDate): List<Workout>
    suspend fun deleteWorkout(id: Long)
    suspend fun syncFromServer(userId: Long): Result<Int>
    suspend fun syncToServer(workoutId: Long): Result<Workout>
}
