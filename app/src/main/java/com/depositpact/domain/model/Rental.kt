package com.depositpact.domain.model

import java.time.Instant
import java.time.LocalDate

/** One rented room or home, with the deposit paid for it. */
data class Rental(
    val id: String,
    /** Two-letter ISO code of the country the room is in. */
    val countryCode: String,
    val address: String,
    val ownerName: String,
    /** Always in the international E.164 form; see [PhoneNumbers]. */
    val ownerPhone: String,
    val deposit: Money,
    val moveInDate: LocalDate,
    val moveOutDate: LocalDate,
    val createdAt: Instant,
    /** The day the deposit was paid back, or null if it has not been. */
    val returnedOn: LocalDate? = null,
)
