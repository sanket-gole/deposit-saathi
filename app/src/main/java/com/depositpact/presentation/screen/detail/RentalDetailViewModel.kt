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
import com.depositpact.domain.repository.ReportCreator
import com.depositpact.domain.repository.SettlementRepository
import com.depositpact.presentation.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate
import javax.inject.Inject

sealed interface ReportState {
    data object Idle : ReportState
    data object Creating : ReportState
    data object Failed : ReportState
    data class Ready(val file: File) : ReportState
}

@HiltViewModel
class RentalDetailViewModel @Inject constructor(
    savedState: SavedStateHandle,
    private val repository: RentalRepository,
    photoRepository: PhotoRepository,
    private val settlementRepository: SettlementRepository,
    private val reportCreator: ReportCreator,
) : ViewModel() {
    private val rentalId: String = checkNotNull(savedState[Routes.RENTAL_ID])

    val rental: StateFlow<Rental?> =
        repository.observe(rentalId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val photos: StateFlow<List<Photo>> =
        photoRepository.observe(rentalId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val cuts: StateFlow<List<Cut>> =
        settlementRepository.observeCuts(rentalId).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _report = MutableStateFlow<ReportState>(ReportState.Idle)
    val report: StateFlow<ReportState> = _report.asStateFlow()

    fun createReport() {
        if (_report.value == ReportState.Creating) return
        _report.value = ReportState.Creating
        viewModelScope.launch {
            _report.value = try {
                ReportState.Ready(reportCreator.create(rentalId))
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                ReportState.Failed
            }
        }
    }

    fun reportShared() {
        _report.value = ReportState.Idle
    }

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
