package com.fitops.ui.screens.history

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
import kotlinx.coroutines.launch

class WorkoutDetailViewModel(
    private val repository: WorkoutRepository,
    private val sessionManager: UserSessionManager,
    private val workoutId: Long
) : ViewModel() {

    private val _workout = MutableStateFlow<Workout?>(null)
    val workout: StateFlow<Workout?> = _workout.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _isDeleting = MutableStateFlow(false)
    val isDeleting: StateFlow<Boolean> = _isDeleting.asStateFlow()

    private val _deleteSuccess = MutableStateFlow(false)
    val deleteSuccess: StateFlow<Boolean> = _deleteSuccess.asStateFlow()

    init {
        loadWorkout()
    }

    private fun loadWorkout() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                val userId = sessionManager.getUserId() ?: 1L
                val workouts = repository.getWorkoutsByUserId(userId)
                val targetWorkout = workouts.find { it.id == workoutId }

                if (targetWorkout != null) {
                    _workout.value = targetWorkout
                } else {
                    _error.value = "未找到该训练记录"
                }
            } catch (e: Exception) {
                _error.value = "加载失败: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteWorkout() {
        viewModelScope.launch {
            _isDeleting.value = true

            try {
                repository.deleteWorkout(workoutId)
                _deleteSuccess.value = true
            } catch (e: Exception) {
                _error.value = "删除失败: ${e.message}"
            } finally {
                _isDeleting.value = false
            }
        }
    }

    class Factory(
        private val context: Context,
        private val workoutId: Long
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val sessionManager = UserSessionManager(context)
            val db = DatabaseInitializer.getDatabase(context)
            val apiService = RetrofitClient.apiService
            val remoteDataSource = WorkoutRemoteDataSource(apiService, sessionManager)
            val repository = WorkoutRepositoryImpl(db, remoteDataSource)
            return WorkoutDetailViewModel(repository, sessionManager, workoutId) as T
        }
    }
}
