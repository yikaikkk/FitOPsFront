package com.fitops.ui.screens.workout

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fitops.data.local.UserSessionManager
import com.fitops.data.local.db.AppDatabase
import com.fitops.data.remote.RetrofitClient
import com.fitops.data.repositories.WorkoutRemoteDataSource
import com.fitops.data.repositories.WorkoutRepositoryImpl
import com.fitops.domain.entities.Exercise
import com.fitops.domain.entities.Set
import com.fitops.domain.entities.Workout
import com.fitops.domain.repositories.WorkoutRepository
import com.fitops.utils.DatabaseInitializer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime

class TrainingViewModel(
    private val repository: WorkoutRepository,
    private val sessionManager: UserSessionManager
) : ViewModel() {

    private val _workoutName = MutableStateFlow("")
    val workoutName: StateFlow<String> = _workoutName.asStateFlow()

    private val _exercises = MutableStateFlow<List<Exercise>>(emptyList())
    val exercises: StateFlow<List<Exercise>> = _exercises.asStateFlow()

    private val _saveState = MutableStateFlow<SaveState>(SaveState.Idle)
    val saveState: StateFlow<SaveState> = _saveState.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    init {
        viewModelScope.launch {
            _isLoggedIn.value = sessionManager.isLoggedIn()
        }
    }

    sealed class SaveState {
        object Idle : SaveState()
        object Saving : SaveState()
        object Success : SaveState()
        data class Error(val message: String) : SaveState()
    }

    fun updateWorkoutName(name: String) {
        _workoutName.value = name
    }

    fun addExercise(name: String) {
        val exercises = _exercises.value.toMutableList()
        val newExercise = Exercise(
            id = 0,
            workoutId = 0,
            name = name,
            order = exercises.size,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now(),
            sets = emptyList()
        )
        exercises.add(newExercise)
        _exercises.value = exercises
    }

    fun addExerciseWithSets(name: String, sets: List<Pair<Double, Int>>) {
        val exercises = _exercises.value.toMutableList()
        val setEntities = sets.mapIndexed { index, (weight, reps) ->
            Set(
                id = 0,
                exerciseId = 0,
                weight = weight,
                reps = reps,
                order = index,
                createdAt = LocalDateTime.now(),
                updatedAt = LocalDateTime.now()
            )
        }
        val newExercise = Exercise(
            id = 0,
            workoutId = 0,
            name = name,
            order = exercises.size,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now(),
            sets = setEntities
        )
        exercises.add(newExercise)
        _exercises.value = exercises
    }

    fun removeExercise(exerciseId: Int) {
        val exercises = _exercises.value.toMutableList()
        if (exerciseId in exercises.indices) {
            exercises.removeAt(exerciseId)
            _exercises.value = exercises
        }
    }

    fun addSet(exerciseId: Int, weight: Double, reps: Int) {
        val exercises = _exercises.value.toMutableList()
        if (exerciseId !in exercises.indices) return

        val exercise = exercises[exerciseId]
        val sets = exercise.sets.toMutableList()
        val newSet = Set(
            id = 0,
            exerciseId = exercise.id,
            weight = weight,
            reps = reps,
            order = sets.size,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
        sets.add(newSet)
        val updatedExercise = exercise.copy(sets = sets)
        exercises[exerciseId] = updatedExercise
        _exercises.value = exercises
    }

    fun removeSet(exerciseId: Int, setId: Int) {
        val exercises = _exercises.value.toMutableList()
        if (exerciseId !in exercises.indices) return

        val exercise = exercises[exerciseId]
        val sets = exercise.sets.toMutableList()
        if (setId in sets.indices) {
            sets.removeAt(setId)
            val updatedExercise = exercise.copy(sets = sets)
            exercises[exerciseId] = updatedExercise
            _exercises.value = exercises
        }
    }

    fun saveWorkout(durationMinutes: Int = 0) {
        if (_workoutName.value.isBlank()) {
            _saveState.value = SaveState.Error("请输入训练名称")
            return
        }
        if (_exercises.value.isEmpty()) {
            _saveState.value = SaveState.Error("请添加至少一个动作")
            return
        }

        viewModelScope.launch {
            _saveState.value = SaveState.Saving
            try {
                val userId = sessionManager.getUserId() ?: 1L
                val workout = Workout(
                    id = 0,
                    userId = userId,
                    name = _workoutName.value,
                    date = LocalDate.now(),
                    durationMinutes = durationMinutes,
                    notes = null,
                    createdAt = LocalDateTime.now(),
                    updatedAt = LocalDateTime.now(),
                    exercises = _exercises.value
                )
                repository.createWorkout(workout)
                _saveState.value = SaveState.Success
                _workoutName.value = ""
                _exercises.value = emptyList()
            } catch (e: Exception) {
                _saveState.value = SaveState.Error("保存失败: ${e.message}")
            }
        }
    }

    fun resetSaveState() {
        _saveState.value = SaveState.Idle
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val sessionManager = UserSessionManager(context)
            val db = DatabaseInitializer.getDatabase(context)
            val apiService = RetrofitClient.apiService
            val remoteDataSource = WorkoutRemoteDataSource(apiService, sessionManager)
            val repository = WorkoutRepositoryImpl(db, remoteDataSource)
            return TrainingViewModel(repository, sessionManager) as T
        }
    }
}
