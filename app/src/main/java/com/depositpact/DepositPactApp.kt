package com.depositpact

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class DepositPactApp : Application() {
    override fun onCreate() {
        FirebaseSetup.initialize(this)
        super.onCreate()
    }
}
