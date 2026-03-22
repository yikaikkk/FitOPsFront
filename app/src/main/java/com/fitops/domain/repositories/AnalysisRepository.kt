package com.fitops.domain.repositories

import com.fitops.data.local.db.entities.ExerciseStatsView

interface AnalysisRepository {
    suspend fun getExerciseStats(): List<ExerciseStatsView>
    suspend fun getExerciseStatsByExerciseName(exerciseName: String): List<ExerciseStatsView>
}
