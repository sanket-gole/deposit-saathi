package com.depositsaathi.domain.repository

import com.depositsaathi.domain.model.Agreement
import kotlinx.coroutines.flow.Flow

interface AgreementRepository {
    fun observeAll(tenantUid: String): Flow<List<Agreement>>
    suspend fun getById(id: String): Agreement?
    suspend fun create(agreement: Agreement): String
    suspend fun update(agreement: Agreement)
    suspend fun delete(id: String)
    suspend fun getByToken(token: String): Agreement?
    suspend fun markOwnerAgreed(token: String)
}
