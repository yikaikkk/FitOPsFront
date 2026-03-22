package com.fitops.data.local.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val email: String,
    val gender: String? = null,
    val age: Int? = null,
    val height: Int? = null,
    val weight: Double? = null,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)
