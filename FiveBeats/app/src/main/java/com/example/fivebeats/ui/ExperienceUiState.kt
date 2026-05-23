package com.example.fivebeats.ui

/**
 * UI-layer representation of a work-experience entry.
 * Mirrors [com.example.fivebeats.data.local.entity.ExperienceEntity] but lives
 * in the UI package so Compose screens never import Room types directly.
 *
 * id == 0L means the entry has not been persisted yet (new/unsaved).
 */
data class ExperienceUiState(
    val id: Long = 0L,
    val title: String = "",
    val date: String = "",
    val director: String = "",
    val production: String = "",
    val role: String = ""
)
