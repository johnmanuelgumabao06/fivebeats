package com.example.fivebeats.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.fivebeats.data.local.dao.LocationItemDao
import com.example.fivebeats.data.local.entity.LocationItemEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LocationViewModel(
    private val dao: LocationItemDao,
    private val projectId: Long
) : ViewModel() {

    val items: StateFlow<List<LocationItemEntity>> =
        dao.observeForProject(projectId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addItem(
        houseStreet:      String,
        barangay:         String,
        cityMunicipality: String,
        province:         String,
        region:           String,
        zipCode:          String,
        contactPerson:    String,
        contactNumber:    String,
        description:      String,
        imageUris:        String,
        accentColor:      String
    ) {
        viewModelScope.launch {
            dao.insert(
                LocationItemEntity(
                    projectId        = projectId,
                    houseStreet      = houseStreet,
                    barangay         = barangay,
                    cityMunicipality = cityMunicipality,
                    province         = province,
                    region           = region,
                    zipCode          = zipCode,
                    contactPerson    = contactPerson,
                    contactNumber    = contactNumber,
                    description      = description,
                    imageUris        = imageUris,
                    accentColor      = accentColor
                )
            )
        }
    }

    fun updateItem(entity: LocationItemEntity) {
        viewModelScope.launch { dao.update(entity) }
    }

    fun deleteItem(entity: LocationItemEntity) {
        viewModelScope.launch { dao.delete(entity) }
    }

    class Factory(
        private val dao: LocationItemDao,
        private val projectId: Long
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            LocationViewModel(dao, projectId) as T
    }
}
