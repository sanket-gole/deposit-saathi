package com.depositsaathi.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.depositsaathi.data.local.db.dao.AgreementDao
import com.depositsaathi.data.local.entity.AgreementEntity

@Database(
    entities = [AgreementEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun agreementDao(): AgreementDao
}
