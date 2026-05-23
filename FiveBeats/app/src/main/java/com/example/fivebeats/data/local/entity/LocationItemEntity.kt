package com.example.fivebeats.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * A single location entry scoped to a project.
 *
 * Philippine address is split into dissected fields:
 *   houseStreet, barangay, cityMunicipality, province, region, zipCode
 *
 * [accentColor] stores the chosen highlight color as an ARGB hex string e.g. "#FFFF5722".
 * [imageUris]   stores a comma-separated list of content URI strings (may be empty).
 *
 * No Kotlin-level default values on non-PK fields — keeps Room Expected/Found schemas in sync.
 */
@Entity(
    tableName = "location_item",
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
data class LocationItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val projectId:        Long,

    // ── Address fields (Philippines) ──────────────────────────────────────────
    val houseStreet:      String,   // House No. / Street
    val barangay:         String,
    val cityMunicipality: String,
    val province:         String,
    val region:           String,
    val zipCode:          String,

    // ── Contact ───────────────────────────────────────────────────────────────
    val contactPerson:    String,
    val contactNumber:    String,

    // ── Extra info ────────────────────────────────────────────────────────────
    val description:      String,

    // ── Images ────────────────────────────────────────────────────────────────
    /** Comma-separated content URIs; empty string when no images are attached. */
    val imageUris:        String,

    // ── UI ────────────────────────────────────────────────────────────────────
    /** ARGB hex string e.g. "#FFFF5722" used as the panel accent/highlight color. */
    val accentColor:      String
)
