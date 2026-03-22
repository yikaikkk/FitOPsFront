package com.fitops.data.repositories

import com.fitops.data.local.db.AppDatabase
import com.fitops.data.local.db.entities.UserEntity
import com.fitops.data.local.mappers.ExerciseMapper
import com.fitops.data.local.mappers.SetMapper
import com.fitops.data.local.mappers.WorkoutMapper
import com.fitops.data.remote.RetrofitClient
import com.fitops.domain.entities.Workout
import com.fitops.domain.repositories.WorkoutRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalDateTime
import javax.inject.Inject

class WorkoutRepositoryImpl @Inject constructor(
    private val db: AppDatabase,
    private val remoteDataSource: WorkoutRemoteDataSource? = null
) : WorkoutRepository {

    private suspend fun ensureUserExists(userId: Long): Long {
        return withContext(Dispatchers.IO) {
            var user = db.userDao().getUserById(userId)
            if (user == null) {
                val defaultUser = UserEntity(
                    id = userId,
                    name = "默认用户",
                    email = "user@fitops.com",
                    gender = null,
                    age = null,
                    height = null,
                    weight = null,
                    createdAt = LocalDateTime.now(),
                    updatedAt = LocalDateTime.now()
                )
                db.userDao().insert(defaultUser)
            }
            userId
        }
    }

    override suspend fun createWorkout(workout: Workout): Long {
        return withContext(Dispatchers.IO) {
            ensureUserExists(workout.userId)

            val workoutEntity = WorkoutMapper.toEntity(workout)
            val workoutId = db.workoutDao().insert(workoutEntity)

            workout.exercises.forEach { exercise ->
                val exerciseEntity = ExerciseMapper.toEntity(exercise)
                val exerciseId = db.exerciseDao().insert(exerciseEntity.copy(workoutId = workoutId))

                exercise.sets.forEach { set ->
                    val setEntity = SetMapper.toEntity(set)
                    db.setDao().insert(setEntity.copy(exerciseId = exerciseId))
                }
            }

            remoteDataSource?.let { remote ->
                val savedWorkout = getWorkoutById(workoutId)
                if (savedWorkout != null) {
                    remote.syncWorkoutToServer(savedWorkout)
                }
            }

            workoutId
        }
    }

    override suspend fun getWorkoutById(id: Long): Workout? {
        return withContext(Dispatchers.IO) {
            val workoutEntity = db.workoutDao().getWorkoutById(id) ?: return@withContext null
            val exerciseEntities = db.exerciseDao().getExercisesByWorkoutId(id)

            val exercises = exerciseEntities.map { exerciseEntity ->
                val setEntities = db.setDao().getSetsByExerciseId(exerciseEntity.id)
                val sets = setEntities.map { SetMapper.toDomain(it) }
                ExerciseMapper.toDomain(exerciseEntity, sets)
            }

            WorkoutMapper.toDomain(workoutEntity, exercises)
        }
    }

    override suspend fun getWorkoutsByUserId(userId: Long): List<Workout> {
        return withContext(Dispatchers.IO) {
            val workoutEntities = db.workoutDao().getWorkoutsByUserId(userId)

            workoutEntities.map { workoutEntity ->
                val exerciseEntities = db.exerciseDao().getExercisesByWorkoutId(workoutEntity.id)
                val exercises = exerciseEntities.map { exerciseEntity ->
                    val setEntities = db.setDao().getSetsByExerciseId(exerciseEntity.id)
                    val sets = setEntities.map { SetMapper.toDomain(it) }
                    ExerciseMapper.toDomain(exerciseEntity, sets)
                }
                WorkoutMapper.toDomain(workoutEntity, exercises)
            }
        }
    }

    override suspend fun getWorkoutsByDate(userId: Long, date: LocalDate): List<Workout> {
        return withContext(Dispatchers.IO) {
            val workoutEntities = db.workoutDao().getWorkoutsByDate(userId, date)

            workoutEntities.map { workoutEntity ->
                val exerciseEntities = db.exerciseDao().getExercisesByWorkoutId(workoutEntity.id)
                val exercises = exerciseEntities.map { exerciseEntity ->
                    val setEntities = db.setDao().getSetsByExerciseId(exerciseEntity.id)
                    val sets = setEntities.map { SetMapper.toDomain(it) }
                    ExerciseMapper.toDomain(exerciseEntity, sets)
                }
                WorkoutMapper.toDomain(workoutEntity, exercises)
            }
        }
    }

    override suspend fun deleteWorkout(id: Long) {
        return withContext(Dispatchers.IO) {
            remoteDataSource?.deleteWorkoutFromServer(id)
            db.workoutDao().deleteWorkoutById(id)
        }
    }

    override suspend fun syncFromServer(userId: Long): Result<Int> {
        return withContext(Dispatchers.IO) {
            try {
                val remote = remoteDataSource ?: return@withContext Result.success(0)
                val result = remote.fetchWorkoutsFromServer()

                if (result.isSuccess) {
                    val remoteWorkouts = result.getOrNull() ?: emptyList()
                    var syncCount = 0

                    remoteWorkouts.forEach { workout ->
                        val existing = db.workoutDao().getWorkoutById(workout.id)
                        if (existing == null) {
                            val workoutEntity = WorkoutMapper.toEntity(workout)
                            db.workoutDao().insert(workoutEntity)

                            workout.exercises.forEach { exercise ->
                                val exerciseEntity = ExerciseMapper.toEntity(exercise)
                                val exerciseId = db.exerciseDao().insert(exerciseEntity)

                                exercise.sets.forEach { set ->
                                    val setEntity = SetMapper.toEntity(set)
                                    db.setDao().insert(setEntity.copy(exerciseId = exerciseId))
                                }
                            }
                            syncCount++
                        }
                    }

                    Result.success(syncCount)
                } else {
                    Result.failure(result.exceptionOrNull() ?: Exception("同步失败"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun syncToServer(workoutId: Long): Result<Workout> {
        return withContext(Dispatchers.IO) {
            try {
                val remote = remoteDataSource ?: return@withContext Result.failure(Exception("未配置远程数据源"))
                val workout = getWorkoutById(workoutId) ?: return@withContext Result.failure(Exception("训练记录不存在"))
                remote.syncWorkoutToServer(workout)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}
