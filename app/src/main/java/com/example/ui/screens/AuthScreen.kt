package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import com.example.ui.components.FastDrawableImage
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.config.AppConfig
import com.example.model.formatCount
import com.example.service.attemptAutoSignIn
import com.example.service.createAccountWithEmail
import com.example.service.onGoogleSignInClicked
import com.example.service.sendPasswordReset
import com.example.service.signInWithEmail
import com.example.ui.components.FitButtonText
import com.example.ui.theme.AntiqueBorder
import com.example.ui.theme.BloodRed
import com.example.ui.theme.BrightCrimson
import com.example.ui.theme.HeroGradientMid
import com.example.ui.theme.HeroGradientStart
import com.example.ui.theme.HexBackground
import com.example.ui.theme.HexSurface
import com.example.ui.theme.InstrumentSansFontFamily
import com.example.ui.theme.PirataOneFontFamily
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TarnishedGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

// Dark Gothic Bloody palette aligned with HexDeck's unified theme
private val AuthBgBase = HexBackground
private val AuthBgTop = HeroGradientMid
private val AuthBgFacetDark = Color(0xFF14090B)
private val AuthFieldBg = HexSurface
private val AuthGoldBorder = TarnishedGold
private val AuthGoldBorderSoft = AntiqueBorder
private val AuthParchment = TextPrimary
private val AuthParchmentMuted = TextSecondary
private val AuthCreamTop = Color(0xFFEDE3D5)
private val AuthCreamBottom = Color(0xFFD8CBB8)
private val AuthCrimsonBtnTop = BloodRed
private val AuthCrimsonBtnBottom = Color(0xFF56070E)
private val AuthDarkInk = HexBackground

/**
 * Mandatory authentication gate for HexDeck.
 * Preserves Email/Password (sign in, sign up, password reset) and Google Sign-In via Credential Manager.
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AuthBgBase)
    ) {
        // Seamless diagonal gothic crimson backdrop facet matching the hero art geometry
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(AuthBgTop, Color(0xFF1A070A), AuthBgBase)
                )
            )
            val facetPath = Path().apply {
                moveTo(0f, size.height * 0.72f)
                lineTo(size.width, size.height * 0.49f)
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            drawPath(path = facetPath, color = AuthBgFacetDark.copy(alpha = 0.78f))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .windowInsetsPadding(WindowInsets.navigationBars),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Full-bleed Gothic Hero Artwork with HexDeck pack & monsters
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AuthBgTop),
                contentAlignment = Alignment.TopCenter
            ) {
                FastDrawableImage(
                    resId = R.drawable.auth_hero_art,
                    contentDescription = "HexDeck gothic characters reaching for a booster pack",
                    maxWidthPx = 900,
                    preferRgb565 = true,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                        .aspectRatio(1055f / 776f)
                )
                // Soft feather along the very bottom edge for a seamless blend on every screen size
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(18.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, AuthBgBase.copy(alpha = 0.65f))
                            )
                        )
                )
            }

            // Interactive Form Controls directly on the diagonal crimson canvas
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 400.dp)
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // SIGN IN / CREATE ACCOUNT Segmented Switcher
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(AuthFieldBg)
                        .border(1.dp, AuthGoldBorderSoft, RoundedCornerShape(10.dp))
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
                        tint = Color(0xFFB33840)
                    )
                }

                if (statusMessage != null) {
                    AuthBanner(
                        text = statusMessage.orEmpty(),
                        tint = SuccessEmerald
                    )
                }

                // Optional display name for Create Account mode
                AnimatedVisibility(visible = isSignUpMode) {
                    GothicAuthField(
                        value = displayName,
                        onValueChange = { displayName = it },
                        placeholder = "Hunter Name (optional)",
                        leadingIcon = Icons.Default.Person,
                        enabled = !busy,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.testTag("auth_display_name_input")
                    )
                }

                GothicAuthField(
                    value = email,
                    onValueChange = {
                        email = it
                        errorMessage = null
                    },
                    placeholder = "Email Address",
                    leadingIcon = Icons.Default.Email,
                    enabled = !busy,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    modifier = Modifier.testTag("auth_email_input")
                )

                GothicAuthField(
                    value = password,
                    onValueChange = {
                        password = it
                        errorMessage = null
                    },
                    placeholder = if (isSignUpMode) "Password (6+ characters)" else "Password",
                    leadingIcon = Icons.Default.Lock,
                    enabled = !busy,
                    isPassword = true,
                    passwordVisible = passwordVisible,
                    onTogglePasswordVisibility = { passwordVisible = !passwordVisible },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { if (!busy) submitEmailAuth() }),
                    modifier = Modifier.testTag("auth_password_input")
                )

                if (!isSignUpMode) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(6.dp))
                                .clickable(enabled = !busy) {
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
                                }
                                .padding(horizontal = 6.dp, vertical = 6.dp)
                                .testTag("auth_forgot_password_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Forgot password?",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = AuthParchment,
                                    textDecoration = TextDecoration.Underline,
                                    fontFamily = InstrumentSansFontFamily,
                                    fontSize = 13.sp
                                )
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.height(4.dp))
                }

                // Primary Blood-Red Email CTA (6dp button corners)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .shadow(8.dp, RoundedCornerShape(6.dp), ambientColor = Color.Black, spotColor = BrightCrimson.copy(alpha = 0.4f))
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            Brush.verticalGradient(
                                if (busy) listOf(Color(0xFF3E1C1E), Color(0xFF240F10))
                                else listOf(AuthCrimsonBtnTop, AuthCrimsonBtnBottom)
                            )
                        )
                        .border(1.dp, BrightCrimson.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                        .clickable(enabled = !busy, onClick = submitEmailAuth)
                        .testTag("email_sign_in_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = AuthParchment,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            FitButtonText(
                                text = if (isSignUpMode) "CREATING ACCOUNT..." else "SIGNING IN...",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = PirataOneFontFamily,
                                    color = AuthParchment,
                                    fontSize = 16.sp,
                                    letterSpacing = 1.0.sp
                                ),
                                minFontSize = 10.sp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = null,
                                tint = AuthParchment,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            FitButtonText(
                                text = if (isSignUpMode) "CREATE ACCOUNT" else "SIGN IN WITH EMAIL",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = PirataOneFontFamily,
                                    color = AuthParchment,
                                    fontSize = 16.sp,
                                    letterSpacing = 1.0.sp
                                ),
                                minFontSize = 10.sp
                            )
                        }
                    }
                }

                // Antique Brass — OR — Divider
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(1.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color.Transparent, AuthGoldBorder.copy(alpha = 0.85f))
                                )
                            )
                    )
                    Text(
                        text = "OR",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = PirataOneFontFamily,
                            color = AuthParchment,
                            fontSize = 14.sp,
                            letterSpacing = 1.6.sp
                        )
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(1.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(AuthGoldBorder.copy(alpha = 0.85f), Color.Transparent)
                                )
                            )
                    )
                }

                // Bone-White Parchment Google Sign-In CTA (6dp button corners)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .shadow(8.dp, RoundedCornerShape(6.dp), ambientColor = Color.Black, spotColor = Color.Black)
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            Brush.verticalGradient(
                                if (busy) listOf(Color(0xFFCBBBA1), Color(0xFFB5A48A))
                                else listOf(AuthCreamTop, AuthCreamBottom)
                            )
                        )
                        .border(1.dp, AuthGoldBorder, RoundedCornerShape(6.dp))
                        .clickable(enabled = !busy) {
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
                        }
                        .testTag("google_sign_in_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    ) {
                        if (isGoogleLoading || isCheckingSession) {
                            CircularProgressIndicator(
                                color = AuthDarkInk,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            FitButtonText(
                                text = if (isCheckingSession) "CHECKING SESSION..." else "SIGNING IN...",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = PirataOneFontFamily,
                                    color = AuthDarkInk,
                                    fontSize = 16.sp,
                                    letterSpacing = 1.0.sp
                                ),
                                minFontSize = 10.sp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Login,
                                contentDescription = null,
                                tint = AuthDarkInk,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            FitButtonText(
                                text = "SIGN IN WITH GOOGLE",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = PirataOneFontFamily,
                                    color = AuthDarkInk,
                                    fontSize = 16.sp,
                                    letterSpacing = 1.0.sp
                                ),
                                minFontSize = 10.sp
                            )
                        }
                    }
                }

                // Italic Parchment Welcome Disclosure
                Text(
                    text = "New accounts receive ${AppConfig.STARTING_FREE_PACKS} free Standard Crypt Packs and\n${formatCount(AppConfig.STARTING_COINS)} Coins.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = AuthParchmentMuted,
                        fontStyle = FontStyle.Italic,
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp, bottom = 18.dp)
                )
            }
        }
    }
}

@Composable
private fun GothicAuthField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePasswordVisibility: (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(AuthFieldBg)
            .border(1.dp, AuthGoldBorderSoft, RoundedCornerShape(10.dp))
            .padding(start = 14.dp, end = if (isPassword) 4.dp else 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = leadingIcon,
            contentDescription = null,
            tint = AuthParchment,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = AuthParchmentMuted,
                        fontSize = 14.5.sp
                    )
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                enabled = enabled,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = AuthParchment,
                    fontSize = 14.5.sp
                ),
                cursorBrush = SolidColor(AuthGoldBorder),
                visualTransformation = if (isPassword && !passwordVisible) {
                    PasswordVisualTransformation()
                } else {
                    VisualTransformation.None
                },
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (isPassword && onTogglePasswordVisibility != null) {
            IconButton(
                onClick = onTogglePasswordVisibility,
                modifier = Modifier.testTag("auth_toggle_password_visibility")
            ) {
                Icon(
                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = if (passwordVisible) "Hide password" else "Show password",
                    tint = AuthParchment,
                    modifier = Modifier.size(20.dp)
                )
            }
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
            .fillMaxSize()
            .padding(3.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(
                if (selected) {
                    Brush.verticalGradient(listOf(AuthCrimsonBtnTop, AuthCrimsonBtnBottom))
                } else {
                    Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                }
            )
            .then(
                if (selected) Modifier.border(1.dp, BrightCrimson.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                else Modifier
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        FitButtonText(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = PirataOneFontFamily,
                color = if (selected) AuthParchment else AuthParchmentMuted,
                letterSpacing = 0.8.sp,
                fontSize = 14.sp
            ),
            minFontSize = 9.5.sp,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
    }
}

@Composable
private fun AuthBanner(text: String, tint: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(AuthFieldBg.copy(alpha = 0.92f))
            .border(1.dp, tint.copy(alpha = 0.85f), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(
                color = AuthParchment,
                fontWeight = FontWeight.Medium
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
