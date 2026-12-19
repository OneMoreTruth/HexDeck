package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.config.AppConfig
import com.example.service.attemptAutoSignIn
import com.example.service.createAccountWithEmail
import com.example.service.onGoogleSignInClicked
import com.example.service.sendPasswordReset
import com.example.service.signInWithEmail
import com.example.ui.theme.AshGray
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CryptSurface
import com.example.ui.theme.DeepCrimson
import com.example.ui.theme.Obsidian
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.ZincBorder

/**
 * Mandatory authentication gate for HexDeck.
 * Supports both Email/Password (sign in, sign up, password reset) and Google Sign-In.
 */
@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isSignUpMode by remember { mutableStateOf(false) }
    var displayName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    var isLoading by remember { mutableStateOf(false) }
    var isGoogleLoading by remember { mutableStateOf(false) }
    var isCheckingSession by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val busy = isLoading || isGoogleLoading || isCheckingSession

    val submitEmailAuth: () -> Unit = {
        focusManager.clearFocus()
        errorMessage = null
        statusMessage = null
        isLoading = true
        if (isSignUpMode) {
            createAccountWithEmail(
                displayName = displayName,
                email = email,
                password = password,
                onAuthSuccess = {
                    isLoading = false
                    onAuthSuccess()
                },
                onAuthError = { msg ->
                    isLoading = false
                    errorMessage = msg
                },
                scope = scope
            )
        } else {
            signInWithEmail(
                email = email,
                password = password,
                onAuthSuccess = {
                    isLoading = false
                    onAuthSuccess()
                },
                onAuthError = { msg ->
                    isLoading = false
                    errorMessage = msg
                },
                scope = scope
            )
        }
    }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isCheckingSession = false
                onAuthSuccess()
            },
            onUnauthenticated = {
                isCheckingSession = false
            },
            scope = scope
        )
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CrimsonPrimary,
        unfocusedBorderColor = ZincBorder,
        focusedLabelColor = CrimsonPrimary,
        unfocusedLabelColor = AshGray,
        focusedTextColor = BoneWhite,
        unfocusedTextColor = BoneWhite,
        cursorColor = CrimsonPrimary,
        focusedContainerColor = Obsidian.copy(alpha = 0.72f),
        unfocusedContainerColor = Obsidian.copy(alpha = 0.55f),
        focusedLeadingIconColor = CrimsonPrimary,
        unfocusedLeadingIconColor = AshGray
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1A090C), Obsidian, Obsidian)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(CryptSurface)
                .border(1.dp, DeepCrimson.copy(alpha = 0.65f), RoundedCornerShape(24.dp))
                .padding(horizontal = 22.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(BoneWhite)
                    .border(2.dp, CrimsonPrimary.copy(alpha = 0.85f), CircleShape)
                    .padding(5.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.hexdeck_logo),
                    contentDescription = "HexDeck Logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = AppConfig.APP_TITLE,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = CinzelFontFamily,
                        fontSize = 30.sp,
                        letterSpacing = 2.5.sp
                    ),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "ENTER THE VAULT",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = CrimsonPrimary,
                        letterSpacing = 2.sp
                    )
                )
            }

            // Sign In / Create Account mode switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Obsidian)
                    .border(1.dp, ZincBorder, RoundedCornerShape(12.dp))
                    .padding(4.dp)
            ) {
                AuthModeTab(
                    label = "SIGN IN",
                    selected = !isSignUpMode,
                    enabled = !busy,
                    onClick = {
                        isSignUpMode = false
                        errorMessage = null
                        statusMessage = null
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("auth_mode_sign_in")
                )
                AuthModeTab(
                    label = "CREATE ACCOUNT",
                    selected = isSignUpMode,
                    enabled = !busy,
                    onClick = {
                        isSignUpMode = true
                        errorMessage = null
                        statusMessage = null
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("auth_mode_sign_up")
                )
            }

            if (errorMessage != null) {
                AuthBanner(
                    text = errorMessage.orEmpty(),
                    tint = CrimsonPrimary
                )
            }

            if (statusMessage != null) {
                AuthBanner(
                    text = statusMessage.orEmpty(),
                    tint = SuccessEmerald
                )
            }

            // Optional display name for new email accounts
            AnimatedVisibility(visible = isSignUpMode) {
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("Hunter Name (optional)") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    singleLine = true,
                    enabled = !busy,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    shape = RoundedCornerShape(12.dp),
                    colors = fieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_display_name_input")
                )
            }

            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    errorMessage = null
                },
                label = { Text("Email Address") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                singleLine = true,
                enabled = !busy,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auth_email_input")
            )

            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    errorMessage = null
                },
                label = { Text(if (isSignUpMode) "Password (6+ characters)" else "Password") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                trailingIcon = {
                    IconButton(
                        onClick = { passwordVisible = !passwordVisible },
                        modifier = Modifier.testTag("auth_toggle_password_visibility")
                    ) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = if (passwordVisible) "Hide password" else "Show password",
                            tint = AshGray
                        )
                    }
                },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                enabled = !busy,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { if (!busy) submitEmailAuth() }),
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("auth_password_input")
            )

            if (!isSignUpMode) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    TextButton(
                        onClick = {
                            focusManager.clearFocus()
                            errorMessage = null
                            statusMessage = null
                            isLoading = true
                            sendPasswordReset(
                                email = email,
                                onSuccess = { msg ->
                                    isLoading = false
                                    statusMessage = msg
                                },
                                onError = { msg ->
                                    isLoading = false
                                    errorMessage = msg
                                },
                                scope = scope
                            )
                        },
                        enabled = !busy,
                        modifier = Modifier.testTag("auth_forgot_password_button")
                    ) {
                        Text(
                            text = "Forgot password?",
                            style = MaterialTheme.typography.labelMedium.copy(color = AshGray)
                        )
                    }
                }
            }

            // Primary Email Auth CTA
            Button(
                onClick = submitEmailAuth,
                enabled = !busy,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = CrimsonPrimary,
                    contentColor = BoneWhite,
                    disabledContainerColor = ZincBorder,
                    disabledContentColor = AshGray
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("email_sign_in_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = BoneWhite,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isSignUpMode) "CREATING ACCOUNT..." else "SIGNING IN...",
                        style = MaterialTheme.typography.labelLarge.copy(color = BoneWhite)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = null,
                        tint = BoneWhite,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isSignUpMode) "CREATE ACCOUNT" else "SIGN IN WITH EMAIL",
                        style = MaterialTheme.typography.labelLarge.copy(color = BoneWhite)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = ZincBorder)
                Text(
                    text = "OR",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = AshGray,
                        letterSpacing = 1.6.sp
                    )
                )
                HorizontalDivider(modifier = Modifier.weight(1f), color = ZincBorder)
            }

            // Google Sign-In CTA
            Button(
                onClick = {
                    focusManager.clearFocus()
                    errorMessage = null
                    statusMessage = null
                    isGoogleLoading = true
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isGoogleLoading = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isGoogleLoading = false
                            errorMessage = msg
                        },
                        scope = scope,
                        onAuthCancelled = {
                            isGoogleLoading = false
                        }
                    )
                },
                enabled = !busy,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BoneWhite,
                    contentColor = Obsidian,
                    disabledContainerColor = ZincBorder,
                    disabledContentColor = AshGray
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("google_sign_in_button")
            ) {
                if (isGoogleLoading || isCheckingSession) {
                    CircularProgressIndicator(
                        color = Obsidian,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (isCheckingSession) "CHECKING SESSION..." else "SIGNING IN...",
                        style = MaterialTheme.typography.labelLarge.copy(color = Obsidian)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Login,
                        contentDescription = null,
                        tint = Obsidian,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "SIGN IN WITH GOOGLE",
                        style = MaterialTheme.typography.labelLarge.copy(color = Obsidian)
                    )
                }
            }

            Text(
                text = "New accounts receive ${AppConfig.STARTING_FREE_PACKS} free Standard Crypt Packs and ${AppConfig.STARTING_COINS} Coins.",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = AshGray,
                    fontSize = 11.sp
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun AuthModeTab(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) CrimsonPrimary.copy(alpha = 0.24f) else Color.Transparent)
            .border(
                width = if (selected) 1.dp else 0.dp,
                color = if (selected) CrimsonPrimary else Color.Transparent,
                shape = RoundedCornerShape(9.dp)
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = if (selected) BoneWhite else AshGray,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                letterSpacing = 0.8.sp,
                fontSize = 10.sp
            ),
            maxLines = 1
        )
    }
}

@Composable
private fun AuthBanner(text: String, tint: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(tint.copy(alpha = 0.14f))
            .border(1.dp, tint.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(
                color = BoneWhite,
                fontWeight = FontWeight.Medium
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
