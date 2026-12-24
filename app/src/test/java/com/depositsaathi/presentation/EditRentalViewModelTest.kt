package com.depositsaathi.presentation

import androidx.lifecycle.SavedStateHandle
import com.depositsaathi.domain.model.Rental
import com.depositsaathi.domain.model.RentalDraft
import com.depositsaathi.domain.model.RentalField
import com.depositsaathi.domain.repository.RentalRepository
import com.depositsaathi.presentation.navigation.Routes
import com.depositsaathi.presentation.screen.edit.EditRentalViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class EditRentalViewModelTest {
    private class FakeRepository : RentalRepository {
        val rentals = MutableStateFlow<Map<String, Rental>>(emptyMap())
        override fun observeAll() = rentals.map { it.values.toList() }
        override fun observe(id: String) = rentals.map { it[id] }
        override suspend fun save(rental: Rental) = rentals.update { it + (rental.id to rental) }
        override suspend fun delete(id: String) = rentals.update { it - id }
    }

    private val repository = FakeRepository()
    private val draft = RentalDraft(
        " Room 4 ", "Asha", "09876543210", "50,000", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 1),
    )

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun invalidFormIsNotSavedAndErrorsClearWhenFixed() {
        val viewModel = EditRentalViewModel(SavedStateHandle(), repository)
        viewModel.save()
        assertTrue(repository.rentals.value.isEmpty())
        assertFalse(viewModel.state.value.saved)

        viewModel.change(RentalDraft(address = "Room 4"))
        assertFalse(RentalField.ADDRESS in viewModel.state.value.errors)
        assertTrue(RentalField.DEPOSIT in viewModel.state.value.errors)
    }

    @Test
    fun newRoomIsSavedInCleanForm() {
        val viewModel = EditRentalViewModel(SavedStateHandle(), repository)
        viewModel.change(draft)
        viewModel.save()
        val saved = repository.rentals.value.values.single()
        assertEquals("Room 4", saved.address)
        assertEquals("+919876543210", saved.ownerPhone)
        assertEquals(50_000L, saved.depositRupees)
        assertTrue(viewModel.state.value.saved)
    }

    @Test
    fun editKeepsIdAndCreationTime() {
        val original = Rental(
            "a", "Room 4", "Asha", "+919876543210", 50_000,
            LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 1), Instant.ofEpochMilli(1_000),
        )
        repository.rentals.value = mapOf("a" to original)
        val viewModel = EditRentalViewModel(SavedStateHandle(mapOf(Routes.RENTAL_ID to "a")), repository)
        viewModel.change(viewModel.state.value.draft.copy(deposit = "60000"))
        viewModel.save()
        assertEquals(mapOf("a" to original.copy(depositRupees = 60_000)), repository.rentals.value)
    }
}
