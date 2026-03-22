package com.fitops.domain.repositories

import com.fitops.domain.entities.User

interface UserRepository {
    suspend fun getUserById(id: Long): User?
    suspend fun getFirstUser(): User?
    suspend fun createOrUpdateUser(user: User): Long
}
