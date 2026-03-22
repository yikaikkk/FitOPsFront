package com.fitops.data.repositories

import com.fitops.data.local.db.AppDatabase
import com.fitops.data.local.db.entities.UserEntity
import com.fitops.domain.entities.User
import com.fitops.domain.repositories.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDateTime
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val db: AppDatabase
) : UserRepository {

    override suspend fun getUserById(id: Long): User? {
        return withContext(Dispatchers.IO) {
            val userEntity = db.userDao().getUserById(id) ?: return@withContext null
            userEntity.toDomain()
        }
    }

    override suspend fun getFirstUser(): User? {
        return withContext(Dispatchers.IO) {
            val userEntity = db.userDao().getFirstUser() ?: return@withContext null
            userEntity.toDomain()
        }
    }

    override suspend fun createOrUpdateUser(user: User): Long {
        return withContext(Dispatchers.IO) {
            val existingUser = db.userDao().getUserById(user.id)
            
            if (existingUser != null) {
                val updatedEntity = UserEntity(
                    id = user.id,
                    name = user.name,
                    email = user.email,
                    gender = user.gender,
                    age = user.age,
                    height = user.height,
                    weight = user.weight,
                    createdAt = existingUser.createdAt,
                    updatedAt = LocalDateTime.now()
                )
                db.userDao().update(updatedEntity)
                user.id
            } else {
                val newEntity = UserEntity(
                    name = user.name,
                    email = user.email,
                    gender = user.gender,
                    age = user.age,
                    height = user.height,
                    weight = user.weight,
                    createdAt = LocalDateTime.now(),
                    updatedAt = LocalDateTime.now()
                )
                db.userDao().insert(newEntity)
            }
        }
    }

    private fun UserEntity.toDomain(): User {
        return User(
            id = id,
            name = name,
            email = email,
            gender = gender,
            age = age,
            height = height,
            weight = weight,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }
}
