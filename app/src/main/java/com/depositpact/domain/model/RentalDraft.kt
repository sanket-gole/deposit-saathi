package com.depositpact.domain.model

import java.time.LocalDate

enum class RentalField { ADDRESS, OWNER_NAME, OWNER_PHONE, DEPOSIT, MOVE_IN, MOVE_OUT }

/** What the user has typed so far, before it is known to be valid. */
data class RentalDraft(
    val countryCode: String,
    val currencyCode: String = Currencies.ofCountry(countryCode),
    val address: String = "",
    val ownerName: String = "",
    val ownerPhone: String = "",
    val deposit: String = "",
    val moveInDate: LocalDate? = null,
    val moveOutDate: LocalDate? = null,
) {
    val depositMoney: Money? get() = Money.parse(deposit, currencyCode)
    val ownerPhoneE164: String? get() = PhoneNumbers.normalize(ownerPhone, countryCode)

    /** Also changes the currency, unless the user has picked one that is not the country's own. */
    fun withCountry(newCountry: String) = copy(
        countryCode = newCountry,
        currencyCode = if (currencyCode == Currencies.ofCountry(countryCode)) Currencies.ofCountry(newCountry) else currencyCode,
    )

    fun invalidFields(): Set<RentalField> = buildSet {
        if (address.isBlank()) add(RentalField.ADDRESS)
        if (ownerName.isBlank()) add(RentalField.OWNER_NAME)
        if (ownerPhoneE164 == null) add(RentalField.OWNER_PHONE)
        if ((depositMoney?.minorUnits ?: 0) <= 0) add(RentalField.DEPOSIT)
        if (moveInDate == null) add(RentalField.MOVE_IN)
        if (moveOutDate == null || (moveInDate != null && moveOutDate <= moveInDate)) add(RentalField.MOVE_OUT)
    }
}
