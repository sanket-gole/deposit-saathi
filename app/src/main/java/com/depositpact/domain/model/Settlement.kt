package com.depositpact.domain.model

/** Money the owner keeps from the deposit, and why. */
data class Cut(val id: String, val rentalId: String, val reason: String, val amount: Money)

/** What is owed at the end. All amounts are in the deposit's currency. */
data class Settlement(val deposit: Money, val cuts: List<Cut>) {
    init {
        require(cuts.all { it.amount.currencyCode == deposit.currencyCode }) { "Cuts must use the deposit's currency" }
    }

    val totalCuts = deposit.copy(minorUnits = cuts.sumOf { it.amount.minorUnits })
    val toReturn = deposit.copy(minorUnits = deposit.minorUnits - totalCuts.minorUnits)
}
