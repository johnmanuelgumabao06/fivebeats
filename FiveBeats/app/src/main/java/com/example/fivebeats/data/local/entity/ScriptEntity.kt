package com.example.fivebeats.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "script",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("projectId")]
)
data class ScriptEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val projectId: Long,
    val fileName: String,       // Original display name, e.g. "Scene1.pdf"
    val filePath: String,       // Absolute path inside app's files dir
    val fileSizeBytes: Long = 0,
    val uploadedAt: Long = System.currentTimeMillis()
)
