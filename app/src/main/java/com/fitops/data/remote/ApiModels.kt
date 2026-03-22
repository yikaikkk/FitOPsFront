package com.fitops.data.remote

data class ApiResponse<T>(
    val code: Int,
    val message: String,
    val data: T?
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String
)

data class LoginResponse(
    val userId: Long,
    val name: String,
    val email: String,
    val token: String
)

data class UserDTO(
    val id: Long,
    val name: String,
    val email: String?,
    val gender: String?,
    val age: Int?,
    val height: Int?,
    val weight: Double?
)

data class SetDTO(
    val id: Long?,
    val exerciseId: Long?,
    val weight: Double,
    val reps: Int,
    val order: Int
)

data class ExerciseDTO(
    val id: Long?,
    val workoutId: Long?,
    val name: String,
    val order: Int,
    val sets: List<SetDTO> = emptyList()
)

data class WorkoutDTO(
    val id: Long?,
    val userId: Long,
    val name: String,
    val date: String,
    val durationMinutes: Int,
    val notes: String?,
    val exercises: List<ExerciseDTO> = emptyList()
)

data class WorkoutCreateRequest(
    val userId: Long,
    val name: String,
    val date: String,
    val durationMinutes: Int?,
    val notes: String?,
    val exercises: List<ExerciseCreateRequest>
)

data class ExerciseCreateRequest(
    val name: String,
    val order: Int,
    val sets: List<SetCreateRequest>
)

data class SetCreateRequest(
    val weight: Double,
    val reps: Int,
    val order: Int
)
