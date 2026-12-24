package com.depositsaathi.domain.model

import java.time.Instant
import java.time.LocalDate

/** One rented flat or PG room, with the deposit paid for it. */
data class Rental(
    val id: String,
    val address: String,
    val ownerName: String,
    /** Always in the form +91XXXXXXXXXX; see [IndianPhone]. */
    val ownerPhone: String,
    val depositRupees: Long,
    val moveInDate: LocalDate,
    val moveOutDate: LocalDate,
    val createdAt: Instant,
)
