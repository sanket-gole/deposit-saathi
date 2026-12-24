package com.depositsaathi.di

import android.content.Context
import androidx.room.Room
import com.depositsaathi.data.local.AppDatabase
import com.depositsaathi.data.local.RentalDao
import com.depositsaathi.data.repository.LocalRentalRepository
import com.depositsaathi.domain.repository.RentalRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {
    @Binds
    abstract fun rentalRepository(impl: LocalRentalRepository): RentalRepository

    companion object {
        @Provides
        @Singleton
        fun database(@ApplicationContext context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "deposit-saathi.db").build()

        @Provides
        fun rentalDao(database: AppDatabase): RentalDao = database.rentalDao()
    }
}
