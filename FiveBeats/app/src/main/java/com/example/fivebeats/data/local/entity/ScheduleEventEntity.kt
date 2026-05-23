package com.example.fivebeats.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Persisted schedule event.
 *
 * No Kotlin-level default values on non-primary-key fields so Room does not
 * emit SQL DEFAULT clauses in its schema metadata. The migration SQL must
 * therefore also have no DEFAULT clauses on these columns, keeping Expected
 * and Found in sync.
 *
 * Callers must always supply every field explicitly:
 *   - description  → "" when absent
 *   - endHour      → -1 when absent
 *   - endMinute    → -1 when absent
 *   - accentColorHex → e.g. "#FF5722"
 */
@Entity(tableName = "schedule_event")
data class ScheduleEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val description: String,
    val year: Int,
    val month: Int,           // 0-based, matches Calendar.MONTH
    val dayOfMonth: Int,
    val startHour: Int,
    val startMinute: Int,
    val endHour: Int,         // -1 = not set
    val endMinute: Int,       // -1 = not set
    val accentColorHex: String
)