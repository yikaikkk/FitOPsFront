package com.fitops.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.fitops.data.local.db.entities.SetEntity

@Dao
interface SetDao {
    @Insert
    suspend fun insert(set: SetEntity): Long

    @Query("SELECT * FROM sets WHERE id = :id")
    suspend fun getSetById(id: Long): SetEntity?

    @Query("SELECT * FROM sets WHERE exerciseId = :exerciseId ORDER BY `order`")
    suspend fun getSetsByExerciseId(exerciseId: Long): List<SetEntity>
}
