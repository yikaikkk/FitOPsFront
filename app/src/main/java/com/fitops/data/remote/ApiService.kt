package com.fitops.data.remote

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @POST("api/users/login")
    suspend fun login(@Body request: LoginRequest): ApiResponse<LoginResponse>

    @POST("api/users/register")
    suspend fun register(@Body request: RegisterRequest): ApiResponse<LoginResponse>

    @GET("api/users/{id}")
    suspend fun getUserById(@Path("id") id: Long): ApiResponse<UserDTO>

    @GET("api/workouts/{id}")
    suspend fun getWorkoutById(@Path("id") id: Long): ApiResponse<WorkoutDTO>

    @GET("api/workouts/user/{userId}")
    suspend fun getWorkoutsByUserId(@Path("userId") userId: Long): ApiResponse<List<WorkoutDTO>>

    @GET("api/workouts/user/{userId}/count")
    suspend fun getWorkoutCount(@Path("userId") userId: Long): ApiResponse<Int>

    @POST("api/workouts")
    suspend fun createWorkout(@Body request: WorkoutCreateRequest): ApiResponse<WorkoutDTO>

    @PUT("api/workouts/{id}")
    suspend fun updateWorkout(@Path("id") id: Long, @Body request: WorkoutCreateRequest): ApiResponse<WorkoutDTO>

    @DELETE("api/workouts/{id}")
    suspend fun deleteWorkout(@Path("id") id: Long): ApiResponse<Unit>
}
