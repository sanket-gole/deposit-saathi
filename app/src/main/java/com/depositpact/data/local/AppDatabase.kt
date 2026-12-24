package com.depositpact.data.local

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [RentalEntity::class, PhotoEntity::class, CutEntity::class],
    version = 2,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun rentalDao(): RentalDao
    abstract fun settlementDao(): SettlementDao
    abstract fun photoDao(): PhotoDao
}
