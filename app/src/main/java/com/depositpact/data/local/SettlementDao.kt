package com.depositpact.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface SettlementDao {
    @Query(
        """SELECT cuts.id, cuts.rentalId, cuts.reason, cuts.amountMinorUnits, rentals.currencyCode
           FROM cuts JOIN rentals ON rentals.id = cuts.rentalId
           WHERE cuts.rentalId = :rentalId ORDER BY cuts.createdAtMillis""",
    )
    fun observeCuts(rentalId: String): Flow<List<CutWithCurrency>>

    @Query("SELECT * FROM rentals WHERE id = :id")
    suspend fun rental(id: String): RentalEntity?

    @Query("SELECT COALESCE(SUM(amountMinorUnits), 0) FROM cuts WHERE rentalId = :rentalId")
    suspend fun totalCuts(rentalId: String): Long

    @Insert
    suspend fun insert(cut: CutEntity)

    /** Checks and saves in one step, so two quick taps cannot go over the deposit. */
    @Transaction
    suspend fun insertIfAllowed(cut: CutEntity, currencyCode: String): Boolean {
        val rental = rental(cut.rentalId) ?: return false
        val left = rental.depositMinorUnits - totalCuts(cut.rentalId)
        val allowed = rental.returnedEpochDay == null && rental.currencyCode == currencyCode &&
            cut.amountMinorUnits in 1..left
        if (allowed) insert(cut)
        return allowed
    }

    @Query(
        """DELETE FROM cuts WHERE id = :id
           AND rentalId IN (SELECT id FROM rentals WHERE returnedEpochDay IS NULL)""",
    )
    suspend fun deleteIfNotReturned(id: String)

    @Query("UPDATE rentals SET returnedEpochDay = :epochDay WHERE id = :rentalId")
    suspend fun setReturned(rentalId: String, epochDay: Long?)
}
