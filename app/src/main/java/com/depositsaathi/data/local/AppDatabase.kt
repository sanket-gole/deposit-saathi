package com.depositsaathi.data.local

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [RentalEntity::class, PhotoEntity::class],
    version = 2,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun rentalDao(): RentalDao
    abstract fun photoDao(): PhotoDao
}
