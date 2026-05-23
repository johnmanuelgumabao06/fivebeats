package com.example.fivebeats.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "project")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val filmTitle: String = "",
    val genre: String = "",
    val description: String = "",
    val director: String = "",
    val production: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
