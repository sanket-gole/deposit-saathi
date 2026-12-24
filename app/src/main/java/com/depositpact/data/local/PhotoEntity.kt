package com.depositpact.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.depositpact.domain.model.PhotoArea
import com.depositpact.domain.model.PhotoPhase

@Entity(
    tableName = "photos",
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
data class PhotoEntity(
    @PrimaryKey val id: String,
    val rentalId: String,
    val phase: PhotoPhase,
    val area: PhotoArea,
    /** Name only; the folder is known from the rental. */
    val fileName: String,
    val takenAtMillis: Long,
    val sha256: String,
)
