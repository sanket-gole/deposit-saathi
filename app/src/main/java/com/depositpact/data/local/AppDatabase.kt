package com.depositpact.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [RentalEntity::class, PhotoEntity::class],
    version = 1,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun rentalDao(): RentalDao
    abstract fun photoDao(): PhotoDao
}
