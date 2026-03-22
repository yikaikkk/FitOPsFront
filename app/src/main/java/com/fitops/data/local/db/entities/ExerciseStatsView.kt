package com.fitops.data.local.db.entities

import androidx.room.DatabaseView
import java.time.LocalDate

@DatabaseView(
    """
    SELECT 
        e.name as exerciseName,
        w.date,
        AVG(s.weight) as avgWeight,
        AVG(s.reps) as avgReps,
        COUNT(s.id) as totalSets
    FROM sets s
    JOIN exercises e ON s.exerciseId = e.id
    JOIN workouts w ON e.workoutId = w.id
    GROUP BY e.name, w.date
    ORDER BY w.date DESC
    """
)
data class ExerciseStatsView(
    val exerciseName: String,
    val date: LocalDate,
    val avgWeight: Double,
    val avgReps: Double,
    val totalSets: Int
)
