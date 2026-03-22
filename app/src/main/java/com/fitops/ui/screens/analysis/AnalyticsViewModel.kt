package com.fitops.ui.screens.analysis

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fitops.data.local.UserSessionManager
import com.fitops.data.local.db.AppDatabase
import com.fitops.data.remote.RetrofitClient
import com.fitops.data.repositories.WorkoutRemoteDataSource
import com.fitops.data.repositories.WorkoutRepositoryImpl
import com.fitops.domain.entities.Workout
import com.fitops.domain.repositories.WorkoutRepository
import com.fitops.utils.DatabaseInitializer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class AnalyticsViewModel(
    private val repository: WorkoutRepository,
    private val sessionManager: UserSessionManager
) : ViewModel() {

    private val _workouts = MutableStateFlow<List<Workout>>(emptyList())
    val workouts: StateFlow<List<Workout>> = _workouts.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    val stats = workouts
        .map {
            calculateStats(it)
        }
        .distinctUntilChanged()
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), AnalyticsStats(0, 0, "无", emptyMap(), emptyMap(), emptyMap()))

    init {
        viewModelScope.launch {
            _isLoggedIn.value = sessionManager.isLoggedIn()
        }
    }

    fun loadWorkouts() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val userId = sessionManager.getUserId() ?: 1L
                val loadedWorkouts = repository.getWorkoutsByUserId(userId)
                _workouts.value = loadedWorkouts
            } catch (e: Exception) {
                _error.value = "加载数据失败: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun calculateStats(workouts: List<Workout>): AnalyticsStats {
        val totalWorkouts = workouts.size
        val totalSets = workouts.sumOf { workout ->
            workout.exercises.sumOf { exercise -> exercise.sets.size }
        }

        val exerciseCounts = mutableMapOf<String, Int>()
        workouts.forEach { workout ->
            workout.exercises.forEach { exercise ->
                exerciseCounts[exercise.name] = exerciseCounts.getOrDefault(exercise.name, 0) + 1
            }
        }
        val mostFrequentExercise = exerciseCounts.maxByOrNull { it.value }?.key ?: "无"

        val weeklyFrequency = calculateWeeklyFrequency(workouts)
        val strengthTrend = calculateStrengthTrend(workouts)
        val strengthTrendDetails = calculateStrengthTrendDetails(workouts)

        return AnalyticsStats(
            totalWorkouts = totalWorkouts,
            totalSets = totalSets,
            mostFrequentExercise = mostFrequentExercise,
            weeklyFrequency = weeklyFrequency,
            strengthTrend = strengthTrend,
            strengthTrendDetails = strengthTrendDetails
        )
    }

    private fun calculateWeeklyFrequency(workouts: List<Workout>): Map<String, Int> {
        val weeklyCounts = mutableMapOf<String, Int>()

        workouts.forEach { workout ->
            val dateStr = workout.date.toString()
            val yearMonth = dateStr.substring(0, 7)
            val day = dateStr.substring(8).toInt()
            val weekOfMonth = (day - 1) / 7 + 1
            val key = "$yearMonth-W$weekOfMonth"
            weeklyCounts[key] = weeklyCounts.getOrDefault(key, 0) + 1
        }

        return weeklyCounts
    }

    private fun calculateStrengthTrend(workouts: List<Workout>): Map<String, Double> {
        val maxWeights = mutableMapOf<String, MutableList<Pair<LocalDate, Double>>>()

        workouts.forEach { workout ->
            workout.exercises.forEach { exercise ->
                val maxWeight = exercise.sets.maxOfOrNull { it.weight } ?: 0.0
                if (maxWeight > 0) {
                    if (!maxWeights.containsKey(exercise.name)) {
                        maxWeights[exercise.name] = mutableListOf()
                    }
                    maxWeights[exercise.name]?.add(Pair(workout.date, maxWeight))
                }
            }
        }

        val strengthTrend = mutableMapOf<String, Double>()
        maxWeights.forEach { (exercise, weights) ->
            val sortedWeights = weights.sortedBy { it.first }
            if (sortedWeights.isNotEmpty()) {
                strengthTrend[exercise] = sortedWeights.last().second
            }
        }

        return strengthTrend
    }

    private fun calculateStrengthTrendDetails(workouts: List<Workout>): Map<String, List<Pair<String, Double>>> {
        val maxWeights = mutableMapOf<String, MutableList<Pair<LocalDate, Double>>>()

        workouts.forEach { workout ->
            workout.exercises.forEach { exercise ->
                val maxWeight = exercise.sets.maxOfOrNull { it.weight } ?: 0.0
                if (maxWeight > 0) {
                    if (!maxWeights.containsKey(exercise.name)) {
                        maxWeights[exercise.name] = mutableListOf()
                    }
                    maxWeights[exercise.name]?.add(Pair(workout.date, maxWeight))
                }
            }
        }

        val strengthTrendDetails = mutableMapOf<String, List<Pair<String, Double>>>()
        maxWeights.forEach { (exercise, weights) ->
            val sortedWeights = weights.sortedBy { it.first }
            val formattedData = sortedWeights.map {
                val dateStr = it.first.toString()
                val monthDay = dateStr.substring(5)
                Pair(monthDay, it.second)
            }
            strengthTrendDetails[exercise] = formattedData
        }

        return strengthTrendDetails
    }

    data class AnalyticsStats(
        val totalWorkouts: Int,
        val totalSets: Int,
        val mostFrequentExercise: String,
        val weeklyFrequency: Map<String, Int>,
        val strengthTrend: Map<String, Double>,
        val strengthTrendDetails: Map<String, List<Pair<String, Double>>>
    )

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val sessionManager = UserSessionManager(context)
            val db = DatabaseInitializer.getDatabase(context)
            val apiService = RetrofitClient.apiService
            val remoteDataSource = WorkoutRemoteDataSource(apiService, sessionManager)
            val repository = WorkoutRepositoryImpl(db, remoteDataSource)
            return AnalyticsViewModel(repository, sessionManager) as T
        }
    }
}
