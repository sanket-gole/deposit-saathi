package com.depositpact.domain

import com.depositpact.domain.model.PhoneNumbers
import com.depositpact.domain.model.RentalDraft
import com.depositpact.domain.model.RentalField
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class RentalRulesTest {
    private val valid = RentalDraft(
        countryCode = "GB",
        address = "Flat 4, Leeds",
        ownerName = "Asha",
        ownerPhone = "07400 123456",
        deposit = "1,200.50",
        moveInDate = LocalDate.of(2026, 1, 1),
        moveOutDate = LocalDate.of(2026, 12, 1),
    )

    @Test
    fun phonesOfManyCountriesBecomeInternational() {
        assertEquals("+919876543210", PhoneNumbers.normalize("098765 43210", "IN"))
        assertEquals("+447400123456", PhoneNumbers.normalize("07400 123456", "GB"))
        assertEquals("+12015550123", PhoneNumbers.normalize("(201) 555-0123", "US"))
        assertEquals("+819012345678", PhoneNumbers.normalize("090-1234-5678", "JP"))
        assertEquals("A country code in the number wins", "+447400123456", PhoneNumbers.normalize("+44 7400 123456", "IN"))
        assertEquals("+44 7400 123456", PhoneNumbers.display("+447400123456"))
    }

    @Test
    fun invalidPhonesAreRejected() {
        listOf("", "12345", "0000000000", "abc").forEach { assertNull(it, PhoneNumbers.normalize(it, "IN")) }
    }

    @Test
    fun countryBringsItsCurrencyUnlessUserPickedAnother() {
        assertEquals("GBP", valid.currencyCode)
        assertEquals("JPY", valid.withCountry("JP").currencyCode)
        assertEquals("USD", valid.copy(currencyCode = "USD").withCountry("KH").currencyCode)
        assertEquals("A place without a currency still works", "USD", RentalDraft("AQ").currencyCode)
    }

    @Test
    fun validDraftHasNoErrors() = assertEquals(emptySet<RentalField>(), valid.invalidFields())

    @Test
    fun emptyDraftReportsEveryField() =
        assertEquals(RentalField.entries.toSet(), RentalDraft("GB").invalidFields())

    @Test
    fun moveOutMustBeAfterMoveIn() =
        assertEquals(setOf(RentalField.MOVE_OUT), valid.copy(moveOutDate = valid.moveInDate).invalidFields())

    @Test
    fun depositMustBeAboveZero() {
        listOf("0", "0.00", "-5", "abc", "").forEach {
            assertEquals(it, setOf(RentalField.DEPOSIT), valid.copy(deposit = it).invalidFields())
        }
    }
}
