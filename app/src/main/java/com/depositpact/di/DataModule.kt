package com.depositpact.di

import android.content.Context
import androidx.room.Room
import com.depositpact.data.local.AppDatabase
import com.depositpact.data.local.PhoneDeviceCountry
import com.depositpact.data.local.PhotoDao
import com.depositpact.data.local.RentalDao
import com.depositpact.data.local.SentReminderDao
import com.depositpact.data.local.SettlementDao
import com.depositpact.data.report.PdfReportCreator
import com.depositpact.data.repository.LocalPhotoRepository
import com.depositpact.data.repository.LocalRentalRepository
import com.depositpact.data.repository.LocalSettlementRepository
import com.depositpact.domain.repository.DeviceCountry
import com.depositpact.domain.repository.PhotoRepository
import com.depositpact.domain.repository.RentalRepository
import com.depositpact.domain.repository.ReportCreator
import com.depositpact.domain.repository.SettlementRepository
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

    @Binds
    abstract fun photoRepository(impl: LocalPhotoRepository): PhotoRepository

    @Binds
    abstract fun settlementRepository(impl: LocalSettlementRepository): SettlementRepository

    @Binds
    abstract fun reportCreator(impl: PdfReportCreator): ReportCreator

    @Binds
    abstract fun deviceCountry(impl: PhoneDeviceCountry): DeviceCountry

    companion object {
        @Provides
        @Singleton
        fun database(@ApplicationContext context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "depositpact.db").build()

        @Provides
        fun rentalDao(database: AppDatabase): RentalDao = database.rentalDao()

        @Provides
        fun photoDao(database: AppDatabase): PhotoDao = database.photoDao()

        @Provides
        fun sentReminderDao(database: AppDatabase): SentReminderDao = database.sentReminderDao()

        @Provides
        fun settlementDao(database: AppDatabase): SettlementDao = database.settlementDao()
    }
}
