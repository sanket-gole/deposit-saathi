package com.depositsaathi

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class DepositSaathiApp : Application() {
    override fun onCreate() {
        FirebaseSetup.initialize(this)
        super.onCreate()
    }
}
