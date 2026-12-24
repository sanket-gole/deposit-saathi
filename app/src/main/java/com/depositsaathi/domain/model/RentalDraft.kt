package com.depositsaathi.domain.model

import java.time.LocalDate

enum class RentalField { ADDRESS, OWNER_NAME, OWNER_PHONE, DEPOSIT, MOVE_IN, MOVE_OUT }

/** What the user has typed so far, before it is known to be valid. */
data class RentalDraft(
    val address: String = "",
    val ownerName: String = "",
    val ownerPhone: String = "",
    val deposit: String = "",
    val moveInDate: LocalDate? = null,
    val moveOutDate: LocalDate? = null,
) {
    val depositRupees: Long? get() = deposit.filterNot { it == ',' || it.isWhitespace() }.toLongOrNull()

    fun invalidFields(): Set<RentalField> = buildSet {
        if (address.isBlank()) add(RentalField.ADDRESS)
        if (ownerName.isBlank()) add(RentalField.OWNER_NAME)
        if (IndianPhone.normalize(ownerPhone) == null) add(RentalField.OWNER_PHONE)
        if ((depositRupees ?: 0) !in 1..MAX_DEPOSIT) add(RentalField.DEPOSIT)
        if (moveInDate == null) add(RentalField.MOVE_IN)
        if (moveOutDate == null || (moveInDate != null && moveOutDate <= moveInDate)) add(RentalField.MOVE_OUT)
    }

    companion object {
        /** One crore; anything above is almost surely a typing mistake. */
        const val MAX_DEPOSIT = 1_00_00_000L
    }
}
