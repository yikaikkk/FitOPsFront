package com.fitops.data.local.mappers

import com.fitops.data.local.db.entities.ExerciseEntity
import com.fitops.data.local.db.entities.SetEntity
import com.fitops.data.local.db.entities.WorkoutEntity
import com.fitops.domain.entities.Exercise
import com.fitops.domain.entities.Set
import com.fitops.domain.entities.Workout

object WorkoutMapper {
    fun toEntity(workout: Workout): WorkoutEntity {
        return WorkoutEntity(
            id = workout.id,
            userId = workout.userId,
            name = workout.name,
            date = workout.date,
            durationMinutes = workout.durationMinutes,
            notes = workout.notes,
            createdAt = workout.createdAt,
            updatedAt = workout.updatedAt
        )
    }

    fun toDomain(entity: WorkoutEntity, exercises: List<Exercise> = emptyList()): Workout {
        return Workout(
            id = entity.id,
            userId = entity.userId,
            name = entity.name,
            date = entity.date,
            durationMinutes = entity.durationMinutes,
            notes = entity.notes,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt,
            exercises = exercises
        )
    }
}

object ExerciseMapper {
    fun toEntity(exercise: Exercise): ExerciseEntity {
        return ExerciseEntity(
            id = exercise.id,
            workoutId = exercise.workoutId,
            name = exercise.name,
            order = exercise.order,
            createdAt = exercise.createdAt,
            updatedAt = exercise.updatedAt
        )
    }

    fun toDomain(entity: ExerciseEntity, sets: List<Set> = emptyList()): Exercise {
        return Exercise(
            id = entity.id,
            workoutId = entity.workoutId,
            name = entity.name,
            order = entity.order,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt,
            sets = sets
        )
    }
}

object SetMapper {
    fun toEntity(set: Set): SetEntity {
        return SetEntity(
            id = set.id,
            exerciseId = set.exerciseId,
            weight = set.weight,
            reps = set.reps,
            order = set.order,
            createdAt = set.createdAt,
            updatedAt = set.updatedAt
        )
    }

    fun toDomain(entity: SetEntity): Set {
        return Set(
            id = entity.id,
            exerciseId = entity.exerciseId,
            weight = entity.weight,
            reps = entity.reps,
            order = entity.order,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt
        )
    }
}
