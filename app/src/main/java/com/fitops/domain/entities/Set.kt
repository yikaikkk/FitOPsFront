package com.fitops.domain.entities

import java.time.LocalDateTime

data class `Set`(
    val id: Long = 0,
    val exerciseId: Long,
    val weight: Double,
    val reps: Int,
    val order: Int,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
)
