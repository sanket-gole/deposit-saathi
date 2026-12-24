package com.depositpact.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.depositpact.domain.model.Money
import com.depositpact.domain.model.Rental
import java.time.Instant
import java.time.LocalDate

@Entity(tableName = "rentals")
data class RentalEntity(
    @PrimaryKey val id: String,
    val countryCode: String,
    val address: String,
    val ownerName: String,
    val ownerPhone: String,
    val depositMinorUnits: Long,
    val currencyCode: String,
    val moveInEpochDay: Long,
    val moveOutEpochDay: Long,
    val createdAtMillis: Long,
    val returnedEpochDay: Long?,
)

fun RentalEntity.toDomain() = Rental(
    id = id,
    countryCode = countryCode,
    address = address,
    ownerName = ownerName,
    ownerPhone = ownerPhone,
    deposit = Money(depositMinorUnits, currencyCode),
    moveInDate = LocalDate.ofEpochDay(moveInEpochDay),
    moveOutDate = LocalDate.ofEpochDay(moveOutEpochDay),
    createdAt = Instant.ofEpochMilli(createdAtMillis),
    returnedOn = returnedEpochDay?.let(LocalDate::ofEpochDay),
)

fun Rental.toEntity() = RentalEntity(
    id = id,
    countryCode = countryCode,
    address = address,
    ownerName = ownerName,
    ownerPhone = ownerPhone,
    depositMinorUnits = deposit.minorUnits,
    currencyCode = deposit.currencyCode,
    moveInEpochDay = moveInDate.toEpochDay(),
    moveOutEpochDay = moveOutDate.toEpochDay(),
    createdAtMillis = createdAt.toEpochMilli(),
    returnedEpochDay = returnedOn?.toEpochDay(),
)
