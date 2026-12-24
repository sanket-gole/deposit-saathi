package com.depositsaathi

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions

object FirebaseSetup {
    /** Address of the developer's computer as seen from the Android emulator. */
    const val EMULATOR_HOST = "10.0.2.2"

    /** "demo-" projects can never reach real Firebase services. */
    private const val DEMO_PROJECT = "demo-deposit-saathi"

    fun initialize(context: Context) {
        if (FirebaseApp.getApps(context).isNotEmpty()) return
        if (!BuildConfig.USE_FIREBASE_EMULATOR) {
            FirebaseApp.initializeApp(context)
            return
        }
        FirebaseApp.initializeApp(
            context,
            FirebaseOptions.Builder()
                .setProjectId(DEMO_PROJECT)
                .setApplicationId("1:1234567890:android:0123456789abcdef")
                .setApiKey("demo-key")
                .setStorageBucket("$DEMO_PROJECT.appspot.com")
                .build(),
        )
    }
}
