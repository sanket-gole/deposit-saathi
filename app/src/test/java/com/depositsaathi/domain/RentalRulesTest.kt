package com.depositsaathi.domain

import com.depositsaathi.domain.model.IndianPhone
import com.depositsaathi.domain.model.RentalDraft
import com.depositsaathi.domain.model.RentalField
import com.depositsaathi.domain.model.formatRupees
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class RentalRulesTest {
    private val valid = RentalDraft(
        address = "Room 4, Kothrud",
        ownerName = "Asha",
        ownerPhone = "98765 43210",
        deposit = "50,000",
        moveInDate = LocalDate.of(2026, 1, 1),
        moveOutDate = LocalDate.of(2026, 12, 1),
    )

    @Test
    fun phoneFormatsBecomeOneFormat() {
        listOf("9876543210", "98765 43210", "09876543210", "+91 98765-43210", "919876543210").forEach {
            assertEquals(it, "+919876543210", IndianPhone.normalize(it))
        }
    }

    @Test
    fun otherPhonesAreRejected() {
        listOf("", "12345", "5876543210", "98765432101", "+1 9876543210", "98765abcde").forEach {
            assertNull(it, IndianPhone.normalize(it))
        }
    }

    @Test
    fun rupeesUseIndianGrouping() {
        assertEquals("₹0", formatRupees(0))
        assertEquals("₹999", formatRupees(999))
        assertEquals("₹50,000", formatRupees(50_000))
        assertEquals("₹1,20,000", formatRupees(120_000))
        assertEquals("₹1,00,00,000", formatRupees(10_000_000))
        assertEquals("-₹1,500", formatRupees(-1_500))
    }

    @Test
    fun validDraftHasNoErrors() = assertEquals(emptySet<RentalField>(), valid.invalidFields())

    @Test
    fun emptyDraftReportsEveryField() =
        assertEquals(RentalField.entries.toSet(), RentalDraft().invalidFields())

    @Test
    fun moveOutMustBeAfterMoveIn() =
        assertEquals(setOf(RentalField.MOVE_OUT), valid.copy(moveOutDate = valid.moveInDate).invalidFields())

    @Test
    fun depositLimits() {
        listOf("0", "-5", "12.50", "10000001", "abc").forEach {
            assertEquals(it, setOf(RentalField.DEPOSIT), valid.copy(deposit = it).invalidFields())
        }
        assertEquals(emptySet<RentalField>(), valid.copy(deposit = "1,00,00,000").invalidFields())
    }
}
