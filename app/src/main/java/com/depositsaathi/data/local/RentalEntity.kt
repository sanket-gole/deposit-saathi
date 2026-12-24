package com.depositsaathi.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.depositsaathi.domain.model.Rental
import java.time.Instant
import java.time.LocalDate

@Entity(tableName = "rentals")
data class RentalEntity(
    @PrimaryKey val id: String,
    val address: String,
    val ownerName: String,
    val ownerPhone: String,
    val depositRupees: Long,
    val moveInEpochDay: Long,
    val moveOutEpochDay: Long,
    val createdAtMillis: Long,
)

fun RentalEntity.toDomain() = Rental(
    id = id,
    address = address,
    ownerName = ownerName,
    ownerPhone = ownerPhone,
    depositRupees = depositRupees,
    moveInDate = LocalDate.ofEpochDay(moveInEpochDay),
    moveOutDate = LocalDate.ofEpochDay(moveOutEpochDay),
    createdAt = Instant.ofEpochMilli(createdAtMillis),
)

fun Rental.toEntity() = RentalEntity(
    id = id,
    address = address,
    ownerName = ownerName,
    ownerPhone = ownerPhone,
    depositRupees = depositRupees,
    moveInEpochDay = moveInDate.toEpochDay(),
    moveOutEpochDay = moveOutDate.toEpochDay(),
    createdAtMillis = createdAt.toEpochMilli(),
)
