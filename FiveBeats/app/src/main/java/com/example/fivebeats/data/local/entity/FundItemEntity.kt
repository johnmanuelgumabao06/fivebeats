package com.example.fivebeats.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * A single "fund received" row scoped to a project.
 *
 * No Kotlin-level default values on non-PK fields so Room does not emit
 * SQL DEFAULT clauses — keeping Expected and Found schemas in sync.
 */
@Entity(
    tableName = "fund_item",
    foreignKeys = [
        ForeignKey(
            entity        = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns  = ["projectId"],
            onDelete      = ForeignKey.CASCADE
        )
    ],
    indices = [Index("projectId")]
)
data class FundItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val projectId:    Long,
    val amountFrom:   String,   // Source / donor name
    val amount:       String,   // Numeric string (keeps raw user input)
    val dateReceived: String    // Free-text date, e.g. "MM/DD/YYYY"
)
