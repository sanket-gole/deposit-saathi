package com.depositsaathi.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [RentalEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun rentalDao(): RentalDao
}
