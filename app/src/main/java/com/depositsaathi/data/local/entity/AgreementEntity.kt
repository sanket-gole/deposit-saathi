package com.depositsaathi.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "agreements")
data class AgreementEntity(
    @PrimaryKey val id: String,
    val tenantUid: String,
    val ownerPhone: String,
    val propertyAddress: String,
    val depositAmount: Long,
    val moveInDateEpoch: Long,
    val moveOutDateEpoch: Long,
    val moveInPhotoUrls: String,   // JSON array stored as string
    val moveOutPhotoUrls: String,
    val ownerAgreed: Boolean,
    val ownerAgreedAt: Long?,
    val status: String,
    val pdfUrl: String?,
    val token: String,
)
