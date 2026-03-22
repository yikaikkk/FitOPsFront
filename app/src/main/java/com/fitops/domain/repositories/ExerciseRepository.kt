package com.fitops.domain.repositories

import com.fitops.domain.entities.Exercise

interface ExerciseRepository {
    suspend fun createExercise(exercise: Exercise): Long
    suspend fun getExerciseById(id: Long): Exercise?
    suspend fun getExercisesByWorkoutId(workoutId: Long): List<Exercise>
}
