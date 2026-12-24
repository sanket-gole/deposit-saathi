package com.depositsaathi.di

import android.content.Context
import androidx.room.Room
import com.depositsaathi.data.local.db.AppDatabase
import com.depositsaathi.data.local.db.dao.AgreementDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "deposit_saathi.db")
            .build()

    @Provides
    fun provideAgreementDao(db: AppDatabase): AgreementDao = db.agreementDao()
}
