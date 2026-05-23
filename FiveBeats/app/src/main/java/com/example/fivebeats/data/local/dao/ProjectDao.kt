package com.example.fivebeats.data.local.dao

import androidx.room.*
import com.example.fivebeats.data.local.entity.ProjectEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {

    @Query("SELECT * FROM project ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM project ORDER BY createdAt DESC")
    suspend fun getAll(): List<ProjectEntity>

    @Query("""
        SELECT * FROM project
        WHERE filmTitle   LIKE '%' || :q || '%'
           OR genre       LIKE '%' || :q || '%'
           OR director    LIKE '%' || :q || '%'
           OR production  LIKE '%' || :q || '%'
        ORDER BY createdAt DESC
    """)
    fun search(q: String): Flow<List<ProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(project: ProjectEntity): Long

    @Update
    suspend fun update(project: ProjectEntity)

    @Delete
    suspend fun delete(project: ProjectEntity)

    @Query("DELETE FROM project WHERE id = :id")
    suspend fun deleteById(id: Long)
}
