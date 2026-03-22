package com.fitops.data.repositories

import com.fitops.data.local.UserSessionManager
import com.fitops.data.remote.ApiService
import com.fitops.data.remote.ExerciseCreateRequest
import com.fitops.data.remote.SetCreateRequest
import com.fitops.data.remote.WorkoutCreateRequest
import com.fitops.data.remote.WorkoutDTO
import com.fitops.domain.entities.Exercise
import com.fitops.domain.entities.Set
import com.fitops.domain.entities.Workout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate

class WorkoutRemoteDataSource(
    private val apiService: ApiService,
    private val sessionManager: UserSessionManager
) {
    suspend fun isUserLoggedIn(): Boolean {
        return sessionManager.isLoggedIn()
    }

    suspend fun getCurrentUserId(): Long? {
        return sessionManager.getUserId()
    }

    suspend fun syncWorkoutToServer(workout: Workout): Result<Workout> {
        return withContext(Dispatchers.IO) {
            try {
                val userId = sessionManager.getUserId()
                    ?: return@withContext Result.failure(Exception("用户未登录"))

                val request = mapToCreateRequest(workout, userId)
                val response = if (workout.id > 0) {
                    apiService.updateWorkout(workout.id, request)
                } else {
                    apiService.createWorkout(request)
                }

                if (response.code == 200 && response.data != null) {
                    val syncedWorkout = mapDtoToDomain(response.data)
                    Result.success(syncedWorkout)
                } else {
                    Result.failure(Exception(response.message))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun fetchWorkoutsFromServer(): Result<List<Workout>> {
        return withContext(Dispatchers.IO) {
            try {
                val userId = sessionManager.getUserId()
                    ?: return@withContext Result.failure(Exception("用户未登录"))

                val response = apiService.getWorkoutsByUserId(userId)
                if (response.code == 200 && response.data != null) {
                    val workouts = response.data.map { mapDtoToDomain(it) }
                    Result.success(workouts)
                } else {
                    Result.failure(Exception(response.message))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun deleteWorkoutFromServer(workoutId: Long): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.deleteWorkout(workoutId)
                if (response.code == 200) {
                    Result.success(Unit)
                } else {
                    Result.failure(Exception(response.message))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    private fun mapToCreateRequest(workout: Workout, userId: Long): WorkoutCreateRequest {
        return WorkoutCreateRequest(
            userId = userId,
            name = workout.name,
            date = workout.date.toString(),
            durationMinutes = workout.durationMinutes,
            notes = workout.notes,
            exercises = workout.exercises.mapIndexed { index, exercise ->
                ExerciseCreateRequest(
                    name = exercise.name,
                    order = index,
                    sets = exercise.sets.mapIndexed { setIndex, set ->
                        SetCreateRequest(
                            weight = set.weight,
                            reps = set.reps,
                            order = setIndex
                        )
                    }
                )
            }
        )
    }

    private fun mapDtoToDomain(dto: WorkoutDTO): Workout {
        return Workout(
            id = dto.id ?: 0,
            userId = dto.userId,
            name = dto.name,
            date = LocalDate.parse(dto.date),
            durationMinutes = dto.durationMinutes,
            notes = dto.notes,
            exercises = dto.exercises.map { exerciseDto ->
                Exercise(
                    id = exerciseDto.id ?: 0,
                    workoutId = dto.id ?: 0,
                    name = exerciseDto.name,
                    order = exerciseDto.order,
                    sets = exerciseDto.sets.map { setDto ->
                        Set(
                            id = setDto.id ?: 0,
                            exerciseId = exerciseDto.id ?: 0,
                            weight = setDto.weight,
                            reps = setDto.reps,
                            order = setDto.order
                        )
                    }
                )
            }
        )
    }
}
