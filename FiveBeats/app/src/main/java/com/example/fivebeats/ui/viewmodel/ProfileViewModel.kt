package com.example.fivebeats.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fivebeats.data.AppRepository
import com.example.fivebeats.data.local.entity.ExperienceEntity
import com.example.fivebeats.data.local.entity.UserEntity
import com.example.fivebeats.ui.ExperienceUiState
import com.example.fivebeats.ui.SignUpStore
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class ProfileUiState(
    val lastName: String = "",
    val firstName: String = "",
    val middleName: String = "",
    val nameExtension: String = "",
    val birthdate: String = "",
    val gmail: String = "",
    val contactNumber: String = "",
    val homeAddress: String = "",
    val affiliations: String = "",
    val experiences: List<ExperienceUiState> = emptyList(),
    val isSaving: Boolean = false
)

class ProfileViewModel(private val repository: AppRepository) : ViewModel() {

    init {
        // On first login after sign-up, seed the Room DB with the signup data
        // so the Profile screen is populated immediately.
        if (SignUpStore.hasAccount) {
            viewModelScope.launch {
                val existing = repository.userFlow.first()
                if (existing == null) {
                    repository.saveProfile(
                        UserEntity(
                            lastName      = SignUpStore.lastName,
                            firstName     = SignUpStore.firstName,
                            middleName    = SignUpStore.middleName,
                            nameExtension = SignUpStore.nameExtension,
                            birthdate     = SignUpStore.birthdate,
                            gmail         = SignUpStore.gmail,
                            contactNumber = SignUpStore.contactNumber,
                            homeAddress   = SignUpStore.homeAddress,
                            affiliations  = SignUpStore.affiliations
                        )
                    )
                    if (SignUpStore.experiences.isNotEmpty()) {
                        repository.saveExperiences(
                            SignUpStore.experiences.map { it.toEntity() }
                        )
                    }
                }
            }
        }
    }

    val uiState: StateFlow<ProfileUiState> = combine(
        repository.userFlow,
        repository.experiencesFlow
    ) { user, experiences ->
        ProfileUiState(
            lastName      = user?.lastName      ?: "",
            firstName     = user?.firstName     ?: "",
            middleName    = user?.middleName    ?: "",
            nameExtension = user?.nameExtension ?: "",
            birthdate     = user?.birthdate     ?: "",
            gmail         = user?.gmail         ?: "",
            contactNumber = user?.contactNumber ?: "",
            homeAddress   = user?.homeAddress   ?: "",
            affiliations  = user?.affiliations  ?: "",
            experiences   = experiences.map { it.toUiState() }
        )
    }.stateIn(
        scope         = viewModelScope,
        started       = SharingStarted.WhileSubscribed(5_000),
        initialValue  = ProfileUiState()
    )

    fun saveProfile(draft: ProfileUiState) {
        viewModelScope.launch {
            repository.saveProfile(
                UserEntity(
                    lastName      = draft.lastName,
                    firstName     = draft.firstName,
                    middleName    = draft.middleName,
                    nameExtension = draft.nameExtension,
                    birthdate     = draft.birthdate,
                    gmail         = draft.gmail,
                    contactNumber = draft.contactNumber,
                    homeAddress   = draft.homeAddress,
                    affiliations  = draft.affiliations
                )
            )
            repository.saveExperiences(
                draft.experiences.map { it.toEntity() }
            )
        }
    }

    // ── Factory ───────────────────────────────────────────────────────────────

    class Factory(private val repository: AppRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            ProfileViewModel(repository) as T
    }
}

// ── Extension helpers ─────────────────────────────────────────────────────────

fun ExperienceEntity.toUiState() = ExperienceUiState(
    id         = id,
    title      = title,
    date       = date,
    director   = director,
    production = production,
    role       = role
)

fun ExperienceUiState.toEntity() = ExperienceEntity(
    id         = id,
    userId     = 1,
    title      = title,
    date       = date,
    director   = director,
    production = production,
    role       = role
)