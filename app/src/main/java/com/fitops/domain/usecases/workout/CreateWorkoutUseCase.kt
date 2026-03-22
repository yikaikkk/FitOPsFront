package com.fitops.domain.usecases.workout

import com.fitops.domain.entities.Workout
import com.fitops.domain.repositories.WorkoutRepository

class CreateWorkoutUseCase(private val workoutRepository: WorkoutRepository) {
    suspend operator fun invoke(workout: Workout): Long {
        return workoutRepository.createWorkout(workout)
    }
}
