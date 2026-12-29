package com.example

import android.app.Application
import com.google.firebase.FirebaseApp

/**
 * Application entry point for HexDeck.
 * Ensures Firebase and variant-appropriate Firebase App Check providers are initialized once.
 */
class HexDeckApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        AppCheckInitializer.install(this)
    }
}
