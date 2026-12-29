package com.example

import android.content.Context
import android.util.Log
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory

/**
 * Debug-only Firebase App Check initializer.
 * This source set is excluded from release builds so DebugAppCheckProviderFactory is never shipped.
 */
object AppCheckInitializer {
    fun install(context: Context) {
        try {
            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
        } catch (e: Exception) {
            Log.w("AppCheck", "Unable to initialize Debug App Check provider: ${e.message}")
        }
    }
}
