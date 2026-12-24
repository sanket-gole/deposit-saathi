package com.depositpact

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.depositpact.presentation.navigation.AppNavGraph
import com.depositpact.presentation.theme.DepositPactTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    /** The room to open because a reminder was tapped. */
    private var rentalToOpen by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // After a rotation the old intent is still here, but the room was already opened.
        if (savedInstanceState == null) rentalToOpen = intent.getStringExtra(EXTRA_RENTAL_ID)
        enableEdgeToEdge()
        setContent {
            DepositPactTheme {
                AppNavGraph(rentalToOpen, onRentalOpened = { rentalToOpen = null })
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intent.getStringExtra(EXTRA_RENTAL_ID)?.let { rentalToOpen = it }
    }

    companion object {
        const val EXTRA_RENTAL_ID = "rentalId"
    }
}
