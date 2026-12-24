package com.depositpact.presentation.screen.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.depositpact.domain.model.Cut
import com.depositpact.domain.model.Money
import com.depositpact.domain.model.Photo
import com.depositpact.domain.model.Rental
import com.depositpact.domain.repository.PhotoRepository
import com.depositpact.domain.repository.RentalRepository
import com.depositpact.domain.repository.SettlementRepository
import com.depositpact.presentation.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class RentalDetailViewModel @Inject constructor(
    savedState: SavedStateHandle,
    private val repository: RentalRepository,
    photoRepository: PhotoRepository,
    private val settlementRepository: SettlementRepository,
) : ViewModel() {
    private val rentalId: String = checkNotNull(savedState[Routes.RENTAL_ID])

    val rental: StateFlow<Rental?> =
        repository.observe(rentalId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val photos: StateFlow<List<Photo>> =
        photoRepository.observe(rentalId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val cuts: StateFlow<List<Cut>> =
        settlementRepository.observeCuts(rentalId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addCut(reason: String, amount: Money) {
        viewModelScope.launch { settlementRepository.addCut(rentalId, reason, amount) }
    }

    fun removeCut(cut: Cut) {
        viewModelScope.launch { settlementRepository.removeCut(cut) }
    }

    fun setReturned(date: LocalDate?) {
        viewModelScope.launch { settlementRepository.setReturned(rentalId, date) }
    }

    fun delete(onDeleted: () -> Unit) {
        viewModelScope.launch {
            repository.delete(rentalId)
            onDeleted()
        }
    }
}
