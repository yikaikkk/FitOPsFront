package com.fitops.domain.repositories

import com.fitops.domain.entities.Set

interface SetRepository {
    suspend fun createSet(set: Set): Long
    suspend fun getSetById(id: Long): Set?
    suspend fun getSetsByExerciseId(exerciseId: Long): List<Set>
}
