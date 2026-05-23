package com.example.fivebeats.data.local.dao

import androidx.room.*
import com.example.fivebeats.data.local.entity.ScheduleEventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduleEventDao {

    /** Live list of events for a specific calendar day. */
    @Query(
        """
        SELECT * FROM schedule_event
        WHERE year = :year AND month = :month AND dayOfMonth = :day
        ORDER BY startHour ASC, startMinute ASC
        """
    )
    fun observeForDay(year: Int, month: Int, day: Int): Flow<List<ScheduleEventEntity>>

    /**
     * Live list of all events whose date falls within a range, expressed as
     * a flat integer YYYYMMDD so a single column comparison works across
     * year/month/day triples stored in separate columns.
     *
     * Callers convert Calendar dates to this int via:
     *   year * 10_000 + (month + 1) * 100 + dayOfMonth
     * Note: month here is 0-based (Calendar.MONTH), so +1 converts to 1-based.
     */
    @Query(
        """
        SELECT * FROM schedule_event
        WHERE (year * 10000 + (month + 1) * 100 + dayOfMonth) BETWEEN :fromYmd AND :toYmd
        ORDER BY year ASC, month ASC, dayOfMonth ASC, startHour ASC, startMinute ASC
        """
    )
    fun observeUpcoming(fromYmd: Int, toYmd: Int): Flow<List<ScheduleEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: ScheduleEventEntity): Long

    @Update
    suspend fun update(event: ScheduleEventEntity)

    @Delete
    suspend fun delete(event: ScheduleEventEntity)
}