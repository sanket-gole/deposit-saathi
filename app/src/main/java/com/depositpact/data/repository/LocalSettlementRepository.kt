package com.depositpact.data.repository

import com.depositpact.data.local.CutEntity
import com.depositpact.data.local.SettlementDao
import com.depositpact.domain.model.Cut
import com.depositpact.domain.model.Money
import com.depositpact.domain.repository.SettlementRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject

class LocalSettlementRepository @Inject constructor(private val dao: SettlementDao) : SettlementRepository {
    override fun observeCuts(rentalId: String): Flow<List<Cut>> = dao.observeCuts(rentalId).map { list ->
        list.map { Cut(it.id, it.rentalId, it.reason, Money(it.amountMinorUnits, it.currencyCode)) }
    }

    override suspend fun addCut(rentalId: String, reason: String, amount: Money): Boolean = dao.insertIfAllowed(
        CutEntity(UUID.randomUUID().toString(), rentalId, reason, amount.minorUnits, Instant.now().toEpochMilli()),
        amount.currencyCode,
    )

    override suspend fun removeCut(cut: Cut) = dao.deleteIfNotReturned(cut.id)

    override suspend fun setReturned(rentalId: String, date: LocalDate?) = dao.setReturned(rentalId, date?.toEpochDay())
}
