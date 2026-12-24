package com.depositsaathi.data.repository

import com.depositsaathi.data.local.PhotoFiles
import com.depositsaathi.data.local.RentalDao
import com.depositsaathi.data.local.toDomain
import com.depositsaathi.data.local.toEntity
import com.depositsaathi.domain.model.Rental
import com.depositsaathi.domain.repository.RentalRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class LocalRentalRepository @Inject constructor(
    private val dao: RentalDao,
    private val files: PhotoFiles,
) : RentalRepository {
    override fun observeAll(): Flow<List<Rental>> = dao.observeAll().map { list -> list.map { it.toDomain() } }
    override fun observe(id: String): Flow<Rental?> = dao.observe(id).map { it?.toDomain() }
    override suspend fun save(rental: Rental) = dao.upsert(rental.toEntity())
    override suspend fun delete(id: String) {
        dao.delete(id) // The database also removes the photo rows.
        files.deleteAll(id)
    }
}
