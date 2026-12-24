package com.depositpact.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.depositpact.data.local.AppDatabase
import com.depositpact.data.local.PhotoFiles
import com.depositpact.data.repository.LocalRentalRepository
import com.depositpact.data.repository.LocalSettlementRepository
import com.depositpact.domain.model.Money
import com.depositpact.domain.model.Rental
import com.depositpact.domain.model.Settlement
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Instant
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class LocalSettlementRepositoryTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
    private val rentals = LocalRentalRepository(database.rentalDao(), PhotoFiles(context))
    private val settlements = LocalSettlementRepository(database.settlementDao())
    private val rental = Rental(
        "a", "KW", "Flat 7", "Omar", "+96550012345", Money(100_000, "KWD"),
        LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 1), Instant.ofEpochMilli(1_000),
    )

    @After
    fun close() = database.close()

    private fun kwd(units: Long) = Money(units, "KWD")

    @Test
    fun cutsAreSubtractedAndCannotPassTheDeposit() = runTest {
        rentals.save(rental)
        assertTrue(settlements.addCut("a", "Window", kwd(30_250)))
        assertFalse(settlements.addCut("a", "Door", kwd(69_751)))
        assertTrue(settlements.addCut("a", "Door", kwd(69_750)))

        val settlement = Settlement(rental.deposit, settlements.observeCuts("a").first())
        assertEquals(listOf("Window", "Door"), settlement.cuts.map { it.reason })
        assertEquals(kwd(100_000), settlement.totalCuts)
        assertEquals(kwd(0), settlement.toReturn)
    }

    @Test
    fun invalidCutsAreRefused() = runTest {
        rentals.save(rental)
        assertFalse(settlements.addCut("a", "Zero", kwd(0)))
        assertFalse(settlements.addCut("a", "Negative", kwd(-5)))
        assertFalse(settlements.addCut("a", "Other currency", Money(5, "USD")))
        assertFalse(settlements.addCut("missing", "No room", kwd(5)))
        assertTrue(settlements.observeCuts("a").first().isEmpty())
    }

    @Test
    fun returnedDepositLocksCutsUntilUndone() = runTest {
        rentals.save(rental)
        settlements.addCut("a", "Window", kwd(5))
        val cut = settlements.observeCuts("a").first().single()
        val date = LocalDate.of(2026, 12, 3)

        settlements.setReturned("a", date)
        assertEquals(date, rentals.observe("a").first()?.returnedOn)
        settlements.removeCut(cut)
        assertFalse(settlements.addCut("a", "Late", kwd(5)))
        assertEquals(listOf(cut), settlements.observeCuts("a").first())

        settlements.setReturned("a", null)
        settlements.removeCut(cut)
        assertTrue(settlements.observeCuts("a").first().isEmpty())
    }
}
