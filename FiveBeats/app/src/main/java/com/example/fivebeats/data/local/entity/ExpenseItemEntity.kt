package com.example.fivebeats.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * A single expense row scoped to a project.
 *
 * [batchCost] is auto-computed by the UI (costPerUnit × quantity) and stored
 * as a string for display consistency.
 *
 * No Kotlin-level default values on non-PK fields so Room does not emit
 * SQL DEFAULT clauses — keeping Expected and Found schemas in sync.
 */
@Entity(
    tableName = "expense_item",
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
data class ExpenseItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val projectId:   Long,
    val name:        String,   // Item name
    val unit:        String,   // e.g. "pcs", "kg"
    val costPerUnit: String,   // Numeric string
    val quantity:    String,   // Numeric string
    val batchCost:   String,   // Auto-computed: costPerUnit × quantity
    val dateBought:  String    // Free-text date, e.g. "MM/DD/YYYY"
)
