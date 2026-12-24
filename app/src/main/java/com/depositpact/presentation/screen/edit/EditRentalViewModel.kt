package com.depositpact.presentation.screen.edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.depositpact.domain.model.Rental
import com.depositpact.domain.model.RentalDraft
import com.depositpact.domain.model.RentalField
import com.depositpact.domain.repository.DeviceCountry
import com.depositpact.domain.repository.RentalRepository
import com.depositpact.presentation.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.util.UUID
import javax.inject.Inject

data class EditRentalState(
    val isNew: Boolean,
    val draft: RentalDraft,
    val errors: Set<RentalField> = emptySet(),
    val saving: Boolean = false,
    val saved: Boolean = false,
)

@HiltViewModel
class EditRentalViewModel @Inject constructor(
    savedState: SavedStateHandle,
    private val repository: RentalRepository,
    deviceCountry: DeviceCountry,
) : ViewModel() {
    private val rentalId: String? = savedState[Routes.RENTAL_ID]
    private var original: Rental? = null

    private val _state = MutableStateFlow(EditRentalState(rentalId == null, RentalDraft(deviceCountry.get())))
    val state: StateFlow<EditRentalState> = _state.asStateFlow()

    init {
        if (rentalId != null) {
            viewModelScope.launch {
                val rental = repository.observe(rentalId).first() ?: return@launch
                original = rental
                _state.update {
                    it.copy(
                        draft = RentalDraft(
                            countryCode = rental.countryCode,
                            currencyCode = rental.deposit.currencyCode,
                            address = rental.address,
                            ownerName = rental.ownerName,
                            ownerPhone = rental.ownerPhone,
                            deposit = rental.deposit.toInput(),
                            moveInDate = rental.moveInDate,
                            moveOutDate = rental.moveOutDate,
                        ),
                    )
                }
            }
        }
    }

    /** Errors appear on save, and then disappear as the user fixes them. */
    fun change(draft: RentalDraft) =
        _state.update { it.copy(draft = draft, errors = it.errors intersect draft.invalidFields()) }

    fun save() {
        val current = _state.value
        if (current.saving) return
        val draft = current.draft
        val errors = draft.invalidFields()
        if (errors.isNotEmpty()) {
            _state.update { it.copy(errors = errors) }
            return
        }
        // An edit must not turn into a new record if the original has not loaded.
        if (rentalId != null && original == null) return
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            repository.save(
                Rental(
                    id = original?.id ?: UUID.randomUUID().toString(),
                    countryCode = draft.countryCode,
                    address = draft.address.trim(),
                    ownerName = draft.ownerName.trim(),
                    ownerPhone = checkNotNull(draft.ownerPhoneE164),
                    deposit = checkNotNull(draft.depositMoney),
                    moveInDate = checkNotNull(draft.moveInDate),
                    moveOutDate = checkNotNull(draft.moveOutDate),
                    createdAt = original?.createdAt ?: Instant.now(),
                ),
            )
            _state.update { it.copy(saved = true) }
        }
    }
}
