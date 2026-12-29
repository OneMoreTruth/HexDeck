package com.example

import android.content.Context
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory

/**
 * Release Firebase App Check initializer using Google Play Integrity.
 */
object AppCheckInitializer {
    fun install(context: Context) {
        try {
            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                PlayIntegrityAppCheckProviderFactory.getInstance()
            )
        } catch (_: Exception) {
            // Avoid crashing startup if Play Services / FirebaseApp is unavailable in test environments.
        }
    }
}
