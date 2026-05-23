package com.example.fivebeats.data.local.dao

import androidx.room.*
import com.example.fivebeats.data.local.entity.ScriptEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScriptDao {

    @Query("SELECT * FROM script WHERE projectId = :projectId ORDER BY uploadedAt DESC")
    fun observeByProject(projectId: Long): Flow<List<ScriptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(script: ScriptEntity): Long

    @Delete
    suspend fun delete(script: ScriptEntity)

    @Query("DELETE FROM script WHERE id = :id")
    suspend fun deleteById(id: Long)
}
