package com.depositpact.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "cuts",
    foreignKeys = [
        ForeignKey(
            entity = RentalEntity::class,
            parentColumns = ["id"],
            childColumns = ["rentalId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("rentalId")],
)
data class CutEntity(
    @PrimaryKey val id: String,
    val rentalId: String,
    val reason: String,
    /** In the currency of the rental's deposit. */
    val amountMinorUnits: Long,
    val createdAtMillis: Long,
)

/** A cut together with the currency from its rental. */
data class CutWithCurrency(
    val id: String,
    val rentalId: String,
    val reason: String,
    val amountMinorUnits: Long,
    val currencyCode: String,
)
