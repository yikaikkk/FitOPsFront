package com.fitops.domain.entities

import java.time.LocalDateTime

data class Exercise(
    val id: Long = 0,
    val workoutId: Long,
    val name: String,
    val order: Int,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now(),
    val sets: List<Set> = emptyList()
)
