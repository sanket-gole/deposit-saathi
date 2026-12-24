package com.depositsaathi.domain.model

import java.time.LocalDate

data class Agreement(
    val id: String = "",
    val tenantUid: String = "",
    val ownerPhone: String = "",
    val propertyAddress: String = "",
    val depositAmount: Long = 0,
    val moveInDate: LocalDate = LocalDate.now(),
    val moveOutDate: LocalDate = LocalDate.now(),
    val moveInPhotoUrls: List<String> = emptyList(),
    val moveOutPhotoUrls: List<String> = emptyList(),
    val ownerAgreed: Boolean = false,
    val ownerAgreedAt: Long? = null,
    val status: AgreementStatus = AgreementStatus.PENDING_OWNER,
    val pdfUrl: String? = null,
    val token: String = "",
)

enum class AgreementStatus {
    PENDING_OWNER,  // waiting for owner to tap "I agree"
    ACTIVE,         // owner agreed, deposit running
    PENDING_MOVEOUT,// move-out photos in progress
    PDF_GENERATED,  // PDF ready, awaiting payment
    CLOSED,         // deposit returned, both sides confirmed
}
