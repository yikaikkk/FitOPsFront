package com.fitops.domain.entities

import java.time.LocalDateTime

data class User(
    val id: Long = 0,
    val name: String,
    val email: String,
    val gender: String? = null,
    val age: Int? = null,
    val height: Int? = null,
    val weight: Double? = null,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val updatedAt: LocalDateTime = LocalDateTime.now()
)
