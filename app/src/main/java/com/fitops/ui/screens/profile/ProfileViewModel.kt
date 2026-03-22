package com.fitops.ui.screens.profile

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fitops.data.local.UserSessionManager
import com.fitops.data.local.db.dao.WorkoutDao
import com.fitops.data.repositories.UserRepositoryImpl
import com.fitops.domain.entities.Workout
import com.fitops.domain.repositories.WorkoutRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class ProfileUiState(
    val userId: Long = 1,
    val userName: String = "健身达人",
    val gender: String? = null,
    val age: Int? = null,
    val trainingDays: Int = 0,
    val weight: Double? = null,
    val height: Int? = null,
    val bmi: Double? = null,
    val totalWorkouts: Int = 0,
    val totalCalories: Int = 0,
    val totalDuration: Int = 0,
    val isLoading: Boolean = true,
    val error: String? = null
)

class ProfileViewModel(
    private val workoutRepository: WorkoutRepository,
    private val workoutDao: WorkoutDao,
    private val userRepository: UserRepositoryImpl,
    private val sessionManager: UserSessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    val isLoggedIn = sessionManager.isLoggedIn
    val loggedInUserName = sessionManager.userName

    init {
        loadProfileData()
    }

    private fun loadProfileData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)

            try {
                val user = userRepository.getFirstUser()
                
                val workouts = workoutRepository.getWorkoutsByUserId(1)
                
                val totalWorkouts = workouts.size
                val totalSets = workouts.sumOf { workout: Workout -> 
                    workout.exercises.sumOf { exercise -> exercise.sets.size } 
                }
                val totalCalories = totalSets * 50
                
                val totalDurationMinutes = workouts.sumOf { workout: Workout ->
                    workout.exercises.sumOf { exercise ->
                        exercise.sets.size * 3
                    }
                }
                val totalDurationHours = totalDurationMinutes / 60

                val trainingDays = if (workouts.isNotEmpty()) {
                    val firstWorkoutDate = workouts.minByOrNull { it.date }?.date ?: LocalDate.now()
                    ChronoUnit.DAYS.between(firstWorkoutDate, LocalDate.now()).toInt() + 1
                } else {
                    0
                }

                val weight = user?.weight
                val height = user?.height
                val bmi = if (weight != null && height != null && height > 0) {
                    calculateBmi(weight, height)
                } else {
                    null
                }

                _uiState.value = _uiState.value.copy(
                    userId = user?.id ?: 1,
                    userName = user?.name ?: "健身达人",
                    gender = user?.gender,
                    age = user?.age,
                    weight = weight,
                    height = height,
                    bmi = bmi,
                    totalWorkouts = totalWorkouts,
                    totalCalories = totalCalories,
                    totalDuration = totalDurationHours,
                    trainingDays = trainingDays,
                    isLoading = false,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "加载失败"
                )
            }
        }
    }

    fun updateWeight(weight: Double) {
        val height = _uiState.value.height
        val bmi = if (height != null && height > 0) {
            calculateBmi(weight, height)
        } else {
            null
        }
        _uiState.value = _uiState.value.copy(
            weight = weight,
            bmi = bmi
        )
    }

    fun updateHeight(height: Int) {
        val weight = _uiState.value.weight
        val bmi = if (weight != null && height > 0) {
            calculateBmi(weight, height)
        } else {
            null
        }
        _uiState.value = _uiState.value.copy(
            height = height,
            bmi = bmi
        )
    }

    fun updateUserName(name: String) {
        _uiState.value = _uiState.value.copy(userName = name)
    }

    private fun calculateBmi(weight: Double, heightCm: Int): Double {
        val heightM = heightCm / 100.0
        return weight / (heightM * heightM)
    }

    fun refresh() {
        loadProfileData()
    }

    fun logout() {
        viewModelScope.launch {
            sessionManager.clearUserSession()
        }
    }
}
