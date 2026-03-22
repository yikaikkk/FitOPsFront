package com.fitops.domain.entities

import java.time.LocalDate
import java.time.LocalDateTime

data class Workout(
    val id: Long = 0,
    val userId: Long,
    val name: String,
    val date: LocalDate,
    val durationMinutes: Int = 0,
    val notes: String? = null,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now(),
    val exercises: List<Exercise> = emptyList()
)
