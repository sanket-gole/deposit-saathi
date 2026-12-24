package com.depositsaathi.domain.usecase

import com.depositsaathi.domain.model.Agreement
import com.depositsaathi.domain.repository.AgreementRepository
import java.util.UUID
import javax.inject.Inject

class CreateAgreementUseCase @Inject constructor(
    private val repository: AgreementRepository,
) {
    suspend operator fun invoke(agreement: Agreement): String {
        val withToken = agreement.copy(token = UUID.randomUUID().toString())
        return repository.create(withToken)
    }
}
