package com.example.fivebeats.data.local.dao

import androidx.room.*
import com.example.fivebeats.data.local.entity.LocationItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LocationItemDao {

    @Query("SELECT * FROM location_item WHERE projectId = :projectId ORDER BY id ASC")
    fun observeForProject(projectId: Long): Flow<List<LocationItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: LocationItemEntity): Long

    @Update
    suspend fun update(item: LocationItemEntity)

    @Delete
    suspend fun delete(item: LocationItemEntity)

    @Query("DELETE FROM location_item WHERE projectId = :projectId")
    suspend fun deleteAllForProject(projectId: Long)
}
