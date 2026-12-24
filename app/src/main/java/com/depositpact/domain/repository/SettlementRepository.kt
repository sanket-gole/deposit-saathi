package com.depositpact.domain.repository

import com.depositpact.domain.model.Cut
import com.depositpact.domain.model.Money
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface SettlementRepository {
    fun observeCuts(rentalId: String): Flow<List<Cut>>

    /**
     * Returns false, and saves nothing, if the cuts would be more than the deposit, the currency
     * differs, or the deposit is already marked as returned.
     */
    suspend fun addCut(rentalId: String, reason: String, amount: Money): Boolean

    /** Does nothing if the deposit is already marked as returned. */
    suspend fun removeCut(cut: Cut)

    /** Null means that the deposit has not been returned. */
    suspend fun setReturned(rentalId: String, date: LocalDate?)
}
