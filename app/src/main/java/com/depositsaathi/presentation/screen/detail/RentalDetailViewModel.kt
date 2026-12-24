package com.depositsaathi.presentation.screen.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.depositsaathi.domain.model.Photo
import com.depositsaathi.domain.model.Rental
import com.depositsaathi.domain.repository.PhotoRepository
import com.depositsaathi.domain.repository.RentalRepository
import com.depositsaathi.presentation.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RentalDetailViewModel @Inject constructor(
    savedState: SavedStateHandle,
    private val repository: RentalRepository,
    photoRepository: PhotoRepository,
) : ViewModel() {
    private val rentalId: String = checkNotNull(savedState[Routes.RENTAL_ID])

    val rental: StateFlow<Rental?> =
        repository.observe(rentalId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val photos: StateFlow<List<Photo>> =
        photoRepository.observe(rentalId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun delete(onDeleted: () -> Unit) {
        viewModelScope.launch {
            repository.delete(rentalId)
            onDeleted()
        }
    }
}
