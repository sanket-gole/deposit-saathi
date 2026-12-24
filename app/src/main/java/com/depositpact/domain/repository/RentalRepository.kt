package com.depositpact.domain.repository

import com.depositpact.domain.model.Rental
import kotlinx.coroutines.flow.Flow

interface RentalRepository {
    fun observeAll(): Flow<List<Rental>>
    fun observe(id: String): Flow<Rental?>
    suspend fun save(rental: Rental)
    suspend fun delete(id: String)
}
