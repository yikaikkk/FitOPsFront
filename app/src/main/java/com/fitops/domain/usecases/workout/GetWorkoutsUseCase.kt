package com.fitops.domain.usecases.workout

import com.fitops.domain.entities.Workout
import com.fitops.domain.repositories.WorkoutRepository

class GetWorkoutsUseCase(private val workoutRepository: WorkoutRepository) {
    suspend operator fun invoke(userId: Long): List<Workout> {
        return workoutRepository.getWorkoutsByUserId(userId)
    }
}
