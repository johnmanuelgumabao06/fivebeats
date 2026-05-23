package com.example.fivebeats.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Persisted logistics item, scoped to a project.
 *
 * [originType] is one of: "NOT_YET_FOUND", "BORROWED_FROM", "BROUGHT_FROM"
 * [originSource] holds the free-text source name for Borrowed/Brought rows,
 *   and is stored as an empty string for NOT_YET_FOUND (never null, to keep
 *   the Room schema simple and migration-safe).
 *
 * No Kotlin-level default values on non-PK fields so Room does not emit
 * SQL DEFAULT clauses — keeping Expected and Found schemas in sync.
 */
@Entity(
    tableName = "logistics_item",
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
data class LogisticsItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val projectId:    Long,
    val quantity:     String,
    val unit:         String,
    val name:         String,
    val category:     String,   // "Technical" | "Set Design" | "Outfit" | "Make-up"
    val originType:   String,   // "NOT_YET_FOUND" | "BORROWED_FROM" | "BROUGHT_FROM"
    val originSource: String    // free text; "" when originType == NOT_YET_FOUND
)
