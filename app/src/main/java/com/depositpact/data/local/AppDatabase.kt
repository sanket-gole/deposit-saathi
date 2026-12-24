package com.depositpact.data.local

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [RentalEntity::class, PhotoEntity::class, CutEntity::class, SentReminderEntity::class],
    version = 3,
    autoMigrations = [AutoMigration(from = 1, to = 2), AutoMigration(from = 2, to = 3)],
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun rentalDao(): RentalDao
    abstract fun settlementDao(): SettlementDao
    abstract fun sentReminderDao(): SentReminderDao
    abstract fun photoDao(): PhotoDao
}
