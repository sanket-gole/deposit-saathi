package com.depositpact.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.depositpact.domain.model.ReminderKind

/** Remembers which reminders were shown. The date is part of the key, so a new move-out date starts again. */
@Entity(
    tableName = "sent_reminders",
    primaryKeys = ["rentalId", "moveOutEpochDay", "kind"],
    foreignKeys = [
        ForeignKey(
            entity = RentalEntity::class,
            parentColumns = ["id"],
            childColumns = ["rentalId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class SentReminderEntity(val rentalId: String, val moveOutEpochDay: Long, val kind: ReminderKind)

@Dao
interface SentReminderDao {
    @Query(
        """SELECT EXISTS(SELECT 1 FROM sent_reminders
           WHERE rentalId = :rentalId AND moveOutEpochDay = :moveOutEpochDay AND kind = :kind)""",
    )
    suspend fun wasSent(rentalId: String, moveOutEpochDay: Long, kind: ReminderKind): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(reminder: SentReminderEntity)
}
