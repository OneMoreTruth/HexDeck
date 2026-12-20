package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.audio.HexDeckAudioManager
import com.example.notifications.FreePackNotificationHelper
import com.example.service.FirestoreGameService
import com.example.service.signOutUser
import com.example.ui.CryptDeckApp
import com.example.ui.CryptDeckViewModel
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.CryptDeckTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.parseColor("#101010")),
            navigationBarStyle = SystemBarStyle.dark(Color.parseColor("#181818"))
        )
        FreePackNotificationHelper.ensureChannels(this)
        HexDeckAudioManager.init(this)
        setContent {
            CryptDeckTheme {
                AppContent()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        HexDeckAudioManager.onForeground()
    }

    override fun onPause() {
        HexDeckAudioManager.onBackground()
        super.onPause()
    }

    override fun onDestroy() {
        if (isFinishing) {
            HexDeckAudioManager.release()
        }
        super.onDestroy()
    }
}

@Composable
private fun AppContent() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var showSplash by remember { mutableStateOf(true) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    Crossfade(
        targetState = showSplash,
        animationSpec = tween(durationMillis = 420),
        label = "launch_splash"
    ) { isSplashVisible ->
        if (isSplashVisible) {
            SplashScreen(onFinished = { showSplash = false })
        } else {
            val user = currentUser
            if (user == null) {
                // Strict auth gate: users CANNOT access app screens or Firestore while unauthenticated.
                AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
            } else {
                val uid = user.uid
                // Key both composition and ViewModel by uid so sign-out/account-switch cleanly resets state.
                key(uid) {
                    val vm: CryptDeckViewModel = viewModel(
                        key = uid,
                        factory = viewModelFactory {
                            initializer {
                                val app = checkNotNull(this[APPLICATION_KEY]) {
                                    "APPLICATION_KEY missing from CreationExtras"
                                }
                                val databaseId = app.getString(R.string.firestore_database_id)
                                val db = FirebaseFirestore.getInstance(databaseId)
                                CryptDeckViewModel(
                                    gameService = FirestoreGameService(db = db, currentUserId = uid),
                                    currentUserId = uid
                                )
                            }
                        }
                    )
                    CryptDeckApp(
                        viewModel = vm,
                        onSignOut = {
                            FreePackNotificationHelper.cancelAll(context)
                            signOutUser(
                                credentialManager = credentialManager,
                                scope = scope,
                                onSignOutComplete = { currentUser = null }
                            )
                        }
                    )
                }
            }
        }
    }
}
