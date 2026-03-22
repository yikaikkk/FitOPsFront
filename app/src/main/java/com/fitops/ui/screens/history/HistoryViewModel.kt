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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class HistoryViewModel(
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

    private val _syncStatus = MutableStateFlow<SyncStatus>(SyncStatus.Idle)
    val syncStatus: StateFlow<SyncStatus> = _syncStatus.asStateFlow()

    sealed class SyncStatus {
        object Idle : SyncStatus()
        object Syncing : SyncStatus()
        data class Success(val count: Int) : SyncStatus()
        data class Error(val message: String) : SyncStatus()
    }

    val workoutsByDate = workouts.map {
        it.groupBy { workout -> workout.date }
    }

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
                _error.value = "加载历史记录失败: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun syncFromServer() {
        viewModelScope.launch {
            _syncStatus.value = SyncStatus.Syncing
            try {
                val userId = sessionManager.getUserId() ?: 1L
                val result = repository.syncFromServer(userId)
                if (result.isSuccess) {
                    val count = result.getOrNull() ?: 0
                    _syncStatus.value = SyncStatus.Success(count)
                    loadWorkouts()
                } else {
                    _syncStatus.value = SyncStatus.Error(result.exceptionOrNull()?.message ?: "同步失败")
                }
            } catch (e: Exception) {
                _syncStatus.value = SyncStatus.Error(e.message ?: "同步失败")
            }
        }
    }

    fun resetSyncStatus() {
        _syncStatus.value = SyncStatus.Idle
    }

    fun getTotalSets(workout: Workout): Int {
        return workout.exercises.sumOf { it.sets.size }
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val sessionManager = UserSessionManager(context)
            val db = DatabaseInitializer.getDatabase(context)
            val apiService = RetrofitClient.apiService
            val remoteDataSource = WorkoutRemoteDataSource(apiService, sessionManager)
            val repository = WorkoutRepositoryImpl(db, remoteDataSource)
            return HistoryViewModel(repository, sessionManager) as T
        }
    }
}
