package com.example.fivebeats.data.local.dao

import androidx.room.*
import com.example.fivebeats.data.local.entity.LogisticsItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LogisticsItemDao {

    /** Live list of all logistics items for a given project, ordered by insertion. */
    @Query("SELECT * FROM logistics_item WHERE projectId = :projectId ORDER BY id ASC")
    fun observeForProject(projectId: Long): Flow<List<LogisticsItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: LogisticsItemEntity): Long

    @Update
    suspend fun update(item: LogisticsItemEntity)

    @Delete
    suspend fun delete(item: LogisticsItemEntity)

    @Query("DELETE FROM logistics_item WHERE projectId = :projectId")
    suspend fun deleteAllForProject(projectId: Long)
}
