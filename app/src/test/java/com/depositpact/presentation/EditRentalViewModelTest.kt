package com.depositpact.presentation

import androidx.lifecycle.SavedStateHandle
import com.depositpact.domain.model.Cut
import com.depositpact.domain.model.Money
import com.depositpact.domain.model.Rental
import com.depositpact.domain.model.RentalDraft
import com.depositpact.domain.model.RentalField
import com.depositpact.domain.repository.RentalRepository
import com.depositpact.domain.repository.SettlementRepository
import com.depositpact.presentation.navigation.Routes
import com.depositpact.presentation.screen.edit.EditRentalViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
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

    private class FakeSettlements(vararg cuts: Cut) : SettlementRepository {
        private val list = cuts.toList()
        override fun observeCuts(rentalId: String) = flowOf(list)
        override suspend fun addCut(rentalId: String, reason: String, amount: Money) = false
        override suspend fun removeCut(cut: Cut) = Unit
        override suspend fun setReturned(rentalId: String, date: LocalDate?) = Unit
    }

    private val repository = FakeRepository()
    private val draft = RentalDraft(
        "IN", "INR", " Room 4 ", "Asha", "09876543210", "50,000", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 1),
    )

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun invalidFormIsNotSavedAndErrorsClearWhenFixed() {
        val viewModel = EditRentalViewModel(SavedStateHandle(), repository, FakeSettlements(), { "IN" })
        viewModel.save()
        assertTrue(repository.rentals.value.isEmpty())
        assertFalse(viewModel.state.value.saved)

        viewModel.change(RentalDraft("IN", address = "Room 4"))
        assertFalse(RentalField.ADDRESS in viewModel.state.value.errors)
        assertTrue(RentalField.DEPOSIT in viewModel.state.value.errors)
    }

    @Test
    fun newRoomIsSavedInCleanForm() {
        val viewModel = EditRentalViewModel(SavedStateHandle(), repository, FakeSettlements(), { "IN" })
        viewModel.change(draft)
        viewModel.save()
        val saved = repository.rentals.value.values.single()
        assertEquals("Room 4", saved.address)
        assertEquals("+919876543210", saved.ownerPhone)
        assertEquals(Money(5_000_000, "INR"), saved.deposit)
        assertTrue(viewModel.state.value.saved)
    }

    @Test
    fun editKeepsIdAndCreationTime() {
        val original = Rental(
            "a", "IN", "Room 4", "Asha", "+919876543210", Money(5_000_000, "INR"),
            LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 1), Instant.ofEpochMilli(1_000),
        )
        repository.rentals.value = mapOf("a" to original)
        val viewModel = EditRentalViewModel(SavedStateHandle(mapOf(Routes.RENTAL_ID to "a")), repository, FakeSettlements(), { "US" })
        viewModel.change(viewModel.state.value.draft.copy(deposit = "60000"))
        viewModel.save()
        assertEquals(mapOf("a" to original.copy(deposit = Money(6_000_000, "INR"))), repository.rentals.value)
    }

    @Test
    fun recordedCutsLimitTheDepositAndFixTheCurrency() {
        val original = Rental(
            "a", "IN", "Room 4", "Asha", "+919876543210", Money(5_000_000, "INR"),
            LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 1), Instant.ofEpochMilli(1_000),
        )
        repository.rentals.value = mapOf("a" to original)
        val cut = Cut("c", "a", "Window", Money(100_000, "INR"))
        val viewModel = EditRentalViewModel(
            SavedStateHandle(mapOf(Routes.RENTAL_ID to "a")), repository, FakeSettlements(cut), { "US" },
        )
        viewModel.change(viewModel.state.value.draft.withCountry("GB").copy(deposit = "999"))
        assertEquals("INR", viewModel.state.value.draft.currencyCode)

        viewModel.save()
        assertEquals(setOf(RentalField.DEPOSIT), viewModel.state.value.errors)
        assertEquals(original, repository.rentals.value["a"])
    }
}
