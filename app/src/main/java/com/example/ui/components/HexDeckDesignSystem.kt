package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.config.AppConfig
import com.example.model.BottomTab
import com.example.model.Rarity
import com.example.model.formatCount
import com.example.ui.theme.AgedBrass
import com.example.ui.theme.AntiqueBronze
import com.example.ui.theme.BurgundyContainer
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.CoinGold
import com.example.ui.theme.DeepBurgundy
import com.example.ui.theme.HexBackground
import com.example.ui.theme.HexBorder
import com.example.ui.theme.HexCharcoal
import com.example.ui.theme.HexSurface
import com.example.ui.theme.HexSurfaceHigh
import com.example.ui.theme.MutedParchment
import com.example.ui.theme.ShardViolet
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Centralized spacing, corner radius, and motion tokens for HEXDECK.
 */
object HexDeckTokens {
    val ScreenHorizontalPadding = 16.dp
    val SectionSpacing = 20.dp
    val ItemSpacing = 12.dp
    val CardCorner = 14.dp
    val LargeCardCorner = 18.dp
    val PillCorner = 10.dp
    const val TabTransitionMs = 200
}

/**
 * Floating iOS 26-inspired Liquid Glass navigation bar:
 * - No full-width bar background, no bottom hairline divider
 * - Plain unboxed floating title over the edge-to-edge canvas
 * - Leading circular glass button (back chevron on secondary tabs, brand emblem on Home)
 * - Trailing grouped glass capsules: currency capsule + utility actions capsule
 */
@Composable
fun HEXDECKTopBar(
    coins: Int,
    shards: Int,
    username: String,
    notificationsEnabled: Boolean,
    hasActionableNotification: Boolean,
    onNotificationClick: () -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = AppConfig.APP_TITLE.uppercase(),
    subtitle: String? = null,
    showBackButton: Boolean = false,
    onBackClick: () -> Unit = {}
) {
    val reduceMotion = rememberReduceMotionEnabled()

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val isCompactWidth = maxWidth < 400.dp
        val capsuleGap = if (isCompactWidth) 6.dp else LiquidGlassTokens.CapsuleGap
        val sidePadding = if (isCompactWidth) 8.dp else 12.dp
        val coinsLabel = formatCompactCount(coins)
        val shardsLabel = formatCompactCount(shards)

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(LiquidGlassTokens.TopRowHeight)
                .padding(horizontal = sidePadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Leading circular Liquid Glass slot (back chevron on inner tabs, brand emblem on Home)
            if (showBackButton) {
                LiquidGlassIconButton(
                    icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = "Back",
                    onClick = onBackClick,
                    iconSize = 24.dp,
                    modifier = Modifier.testTag("top_back_button")
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(LiquidGlassTokens.ControlVisualSize)
                        .liquidGlassSurface(shape = CircleShape, elevation = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.hexdeck_logo),
                        contentDescription = "HEXDECK emblem",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                    )
                }
            }

            Spacer(modifier = Modifier.width(if (isCompactWidth) 6.dp else 8.dp))

            // Plain unboxed floating title (no bar container, soft contrast shadow over scrolling art)
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = CinzelFontFamily,
                        fontSize = if (isCompactWidth) 14.5.sp else 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = if (isCompactWidth) 0.7.sp else 1.2.sp,
                        color = TextPrimary,
                        shadow = Shadow(
                            color = Color.Black.copy(alpha = 0.72f),
                            offset = Offset(0f, 1.5f),
                            blurRadius = 6f
                        )
                    )
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            color = MutedParchment.copy(alpha = 0.8f),
                            letterSpacing = 0.3.sp,
                            shadow = Shadow(
                                color = Color.Black.copy(alpha = 0.65f),
                                offset = Offset(0f, 1f),
                                blurRadius = 4f
                            )
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.width(if (isCompactWidth) 4.dp else 8.dp))

            // Trailing Group 1: Shared glass capsule for Coins | Shards
            LiquidGlassCapsuleGroup(horizontalPadding = if (isCompactWidth) 7.dp else 9.dp) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MonetizationOn,
                        contentDescription = "$coins Coins",
                        tint = CoinGold,
                        modifier = Modifier.size(11.5.dp)
                    )
                    Text(
                        text = coinsLabel,
                        maxLines = 1,
                        softWrap = false,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextPrimary,
                            fontSize = if (isCompactWidth) 9.5.sp else 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
                LiquidGlassCapsuleDivider(
                    height = 14.dp,
                    modifier = Modifier.padding(horizontal = if (isCompactWidth) 4.5.dp else 6.dp)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Diamond,
                        contentDescription = "$shards Soul Shards",
                        tint = ShardViolet,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = shardsLabel,
                        maxLines = 1,
                        softWrap = false,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextPrimary,
                            fontSize = if (isCompactWidth) 9.5.sp else 10.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.width(capsuleGap))

        // Trailing Group 2: Shared glass capsule for Notifications | Profile Avatar
        val bellInteraction = remember { MutableInteractionSource() }
        val bellPressed by bellInteraction.collectIsPressedAsState()
        val bellScale by animateFloatAsState(
            targetValue = if (bellPressed && !reduceMotion) 1.12f else 1f,
            animationSpec = if (reduceMotion) tween(0) else spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            ),
            label = "glass_bell_scale"
        )
        val avatarInteraction = remember { MutableInteractionSource() }
        val avatarPressed by avatarInteraction.collectIsPressedAsState()
        val avatarScale by animateFloatAsState(
            targetValue = if (avatarPressed && !reduceMotion) 1.10f else 1f,
            animationSpec = if (reduceMotion) tween(0) else spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            ),
            label = "glass_avatar_scale"
        )

        Row(
            modifier = Modifier
                .height(LiquidGlassTokens.ControlVisualSize)
                .liquidGlassSurface(
                    shape = CircleShape,
                    accentTint = if (hasActionableNotification) AgedBrass else null,
                    elevation = 10.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .width(42.dp)
                    .fillMaxHeight()
                    .clickable(
                        interactionSource = bellInteraction,
                        indication = ripple(bounded = false, radius = 20.dp, color = AgedBrass),
                        role = Role.Button,
                        onClick = onNotificationClick
                    )
                    .testTag("top_notifications_button"),
                contentAlignment = Alignment.Center
            ) {
                BadgedBox(
                    badge = {
                        if (hasActionableNotification) {
                            Badge(
                                containerColor = AgedBrass,
                                modifier = Modifier.size(6.dp)
                            )
                        }
                    },
                    modifier = Modifier.graphicsLayer {
                        scaleX = bellScale
                        scaleY = bellScale
                    }
                ) {
                    Icon(
                        imageVector = if (notificationsEnabled) Icons.Default.NotificationsActive else Icons.Default.Notifications,
                        contentDescription = "Pack notifications",
                        tint = if (hasActionableNotification) AgedBrass else TextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            LiquidGlassCapsuleDivider(height = 16.dp)
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .width(42.dp)
                    .fillMaxHeight()
                    .clickable(
                        interactionSource = avatarInteraction,
                        indication = ripple(bounded = false, radius = 20.dp, color = AgedBrass),
                        role = Role.Button,
                        onClick = onProfileClick
                    )
                    .testTag("top_profile_avatar_button"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .graphicsLayer {
                            scaleX = avatarScale
                            scaleY = avatarScale
                        }
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(DeepBurgundy, Color(0xFF2B1218))
                            )
                        )
                        .border(0.9.dp, AgedBrass.copy(alpha = 0.72f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = username.firstOrNull()?.uppercase() ?: "H",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = CinzelFontFamily,
                            fontSize = 11.sp,
                            color = MutedParchment,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
        }
    }
}

private fun formatCompactCount(value: Int): String = when {
    value >= 1_000_000 -> String.format(java.util.Locale.US, "%.1fM", value / 1_000_000f)
    value >= 10_000 -> String.format(java.util.Locale.US, "%.1fK", value / 1_000f)
    else -> formatCount(value)
}

/**
 * Floating iOS 26-inspired Liquid Glass capsule tab bar:
 * - Inset from screen edges and floating above the system navigation bar
 * - Translucent glass pill with specular rim light and lift shadow
 * - Sliding brighter glass "lens" highlight pill gliding fluidly between tabs
 */
@Composable
fun HEXDECKBottomNavigation(
    currentTab: BottomTab,
    pendingFriendRequests: Int,
    onSelectTab: (BottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val reduceMotion = rememberReduceMotionEnabled()
    val tabs = BottomTab.entries
    val selectedIndex = tabs.indexOf(currentTab).coerceAtLeast(0)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(
                start = LiquidGlassTokens.FloatingBarHorizontalInset,
                end = LiquidGlassTokens.FloatingBarHorizontalInset,
                bottom = LiquidGlassTokens.FloatingBarBottomMargin
            ),
        contentAlignment = Alignment.Center
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(LiquidGlassTokens.FloatingBarHeight)
                .liquidGlassSurface(
                    shape = CircleShape,
                    elevation = 18.dp,
                    glassAlpha = 0.68f
                )
                .padding(4.dp)
        ) {
            val tabWidth = maxWidth / tabs.size
            val lensOffset by animateDpAsState(
                targetValue = tabWidth * selectedIndex,
                animationSpec = if (reduceMotion) tween(0) else spring(
                    dampingRatio = 0.74f,
                    stiffness = 380f
                ),
                label = "glass_tab_lens_offset"
            )

            // Sliding brighter glass "lens" pill behind the active tab
            Box(
                modifier = Modifier
                    .offset { IntOffset(lensOffset.roundToPx(), 0) }
                    .width(tabWidth)
                    .fillMaxHeight()
                    .liquidGlassSurface(
                        shape = CircleShape,
                        accentTint = AgedBrass,
                        isProminent = false,
                        elevation = 4.dp,
                        glassAlpha = 0.56f
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val selected = currentTab == tab
                    val interactionSource = remember { MutableInteractionSource() }
                    val pressed by interactionSource.collectIsPressedAsState()
                    val pressScale by animateFloatAsState(
                        targetValue = if (pressed && !reduceMotion) 1.07f else 1f,
                        animationSpec = if (reduceMotion) tween(0) else spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "tab_press_${tab.name}"
                    )
                    val icon = when (tab) {
                        BottomTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
                        BottomTab.COLLECTION -> if (selected) Icons.Filled.CollectionsBookmark else Icons.Outlined.CollectionsBookmark
                        BottomTab.MARKET -> if (selected) Icons.Filled.Storefront else Icons.Outlined.Storefront
                        BottomTab.BATTLES -> if (selected) Icons.Filled.Shield else Icons.Outlined.Shield
                        BottomTab.PROFILE -> if (selected) Icons.Filled.Person else Icons.Outlined.Person
                    }
                    val contentColor by animateColorAsState(
                        targetValue = if (selected) AgedBrass else Color.White.copy(alpha = 0.68f),
                        animationSpec = tween(if (reduceMotion) 0 else 180),
                        label = "nav_color_${tab.name}"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(bounded = true, color = AgedBrass),
                                role = Role.Tab,
                                onClick = { onSelectTab(tab) }
                            )
                            .graphicsLayer {
                                scaleX = pressScale
                                scaleY = pressScale
                            }
                            .testTag("nav_tab_${tab.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        if (tab == BottomTab.PROFILE && pendingFriendRequests > 0) {
                            BadgedBox(
                                badge = {
                                    Badge(
                                        containerColor = DeepBurgundy,
                                        contentColor = TextPrimary
                                    ) {
                                        Text("$pendingFriendRequests", fontSize = 9.sp)
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = tab.label,
                                    tint = contentColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        } else {
                            Icon(
                                imageVector = icon,
                                contentDescription = tab.label,
                                tint = contentColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        FitButtonText(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = contentColor,
                                fontSize = 9.5.sp,
                                letterSpacing = 0.15.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            minFontSize = 7.5.sp,
                            modifier = Modifier.padding(horizontal = 2.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CurrencyDisplay(
    coins: Int,
    shards: Int,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 8.dp)
    ) {
        CurrencyChip(
            icon = Icons.Default.MonetizationOn,
            amount = formatCount(coins),
            tint = CoinGold,
            contentDesc = "$coins Coins",
            compact = compact
        )
        CurrencyChip(
            icon = Icons.Default.Diamond,
            amount = formatCount(shards),
            tint = ShardViolet,
            contentDesc = "$shards Soul Shards",
            compact = compact
        )
    }
}

@Composable
private fun CurrencyChip(
    icon: ImageVector,
    amount: String,
    tint: Color,
    contentDesc: String,
    compact: Boolean
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(HexDeckTokens.PillCorner))
            .background(HexBackground)
            .border(1.dp, HexBorder, RoundedCornerShape(HexDeckTokens.PillCorner))
            .padding(horizontal = if (compact) 7.dp else 10.dp, vertical = if (compact) 4.dp else 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDesc,
            tint = tint,
            modifier = Modifier.size(if (compact) 12.dp else 14.dp)
        )
        Text(
            text = amount,
            maxLines = 1,
            style = MaterialTheme.typography.labelMedium.copy(
                color = TextPrimary,
                fontSize = if (compact) 10.5.sp else 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}

@Composable
fun RarityBadge(
    rarity: Rarity,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(rarity.color.copy(alpha = 0.16f))
            .border(0.75.dp, rarity.color.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
            .padding(horizontal = if (compact) 5.dp else 8.dp, vertical = if (compact) 2.dp else 3.dp)
    ) {
        Text(
            text = if (compact) rarity.shortCode else rarity.displayName.uppercase(),
            maxLines = 1,
            style = MaterialTheme.typography.labelSmall.copy(
                color = rarity.color,
                fontSize = if (compact) 8.5.sp else 9.5.sp,
                letterSpacing = if (compact) 0.5.sp else 0.9.sp,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = CinzelFontFamily,
                    color = MutedParchment,
                    fontSize = 13.sp,
                    letterSpacing = 1.1.sp
                )
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                )
            }
        }
        if (actionLabel != null && onAction != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = actionLabel.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = AgedBrass,
                        letterSpacing = 0.7.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
    }
}

/**
 * Single-line button label that automatically scales its font size down (smoothly down to
 * [minFontSize]) whenever the button width is too narrow for the full label to fit.
 */
@Composable
fun FitButtonText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.labelLarge,
    color: Color = Color.Unspecified,
    minFontSize: TextUnit = 8.5.sp,
    maxLines: Int = 1,
    textAlign: TextAlign = TextAlign.Center
) {
    val startSizeSp = if (style.fontSize.isSp) style.fontSize.value else 12.5f
    val minSizeSp = minFontSize.value.coerceAtMost(startSizeSp)
    var currentSizeSp by remember(text, startSizeSp, minSizeSp, maxLines) { mutableFloatStateOf(startSizeSp) }
    var readyToDraw by remember(text, startSizeSp, minSizeSp, maxLines) { mutableStateOf(false) }

    Text(
        text = text,
        color = color,
        maxLines = maxLines,
        softWrap = maxLines > 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = textAlign,
        style = style.copy(
            fontSize = currentSizeSp.sp,
            letterSpacing = if (currentSizeSp < startSizeSp) {
                if (style.letterSpacing.isSp) style.letterSpacing * (currentSizeSp / startSizeSp)
                else 0.sp
            } else {
                style.letterSpacing
            }
        ),
        onTextLayout = { result ->
            if ((result.didOverflowWidth || result.didOverflowHeight) && currentSizeSp > minSizeSp) {
                currentSizeSp = (currentSizeSp - 0.5f).coerceAtLeast(minSizeSp)
            } else {
                readyToDraw = true
            }
        },
        modifier = modifier.drawWithContent {
            if (readyToDraw) drawContent()
        }
    )
}

@Composable
fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    containerColor: Color = DeepBurgundy,
    contentColor: Color = TextPrimary,
    height: Dp = 48.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.975f else 1f,
        animationSpec = tween(100),
        label = "btn_scale"
    )
    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(HexDeckTokens.PillCorner),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = HexSurfaceHigh,
            disabledContentColor = TextMuted
        ),
        border = if (enabled && containerColor == DeepBurgundy) {
            BorderStroke(1.dp, AntiqueBronze.copy(alpha = 0.4f))
        } else null,
        modifier = modifier
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
        }
        FitButtonText(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                color = if (enabled) contentColor else TextMuted,
                letterSpacing = 0.7.sp
            ),
            minFontSize = 8.5.sp
        )
    }
}

@Composable
fun SecondaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    borderColor: Color = HexBorder,
    contentColor: Color = MutedParchment,
    height: Dp = 48.dp
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(HexDeckTokens.PillCorner),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
        border = BorderStroke(1.dp, if (enabled) borderColor else HexBorder.copy(alpha = 0.5f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.Transparent,
            contentColor = contentColor,
            disabledContentColor = TextMuted
        ),
        modifier = modifier.height(height)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(5.dp))
        }
        FitButtonText(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                color = if (enabled) contentColor else TextMuted,
                fontSize = 11.5.sp,
                letterSpacing = 0.6.sp
            ),
            minFontSize = 8.5.sp
        )
    }
}

@Composable
fun CollectionProgress(
    ownedUnique: Int,
    totalCatalog: Int,
    modifier: Modifier = Modifier,
    showCounts: Boolean = true
) {
    val safeTotal = totalCatalog.coerceAtLeast(1)
    val fraction = (ownedUnique.toFloat() / safeTotal.toFloat()).coerceIn(0f, 1f)
    val pct = (fraction * 100f).toInt()
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (showCounts) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$ownedUnique / $totalCatalog Collected",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Medium
                    )
                )
                Text(
                    text = "$pct%",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = AgedBrass,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
        LinearProgressIndicator(
            progress = { fraction },
            color = AgedBrass,
            trackColor = HexBackground,
            strokeCap = StrokeCap.Round,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
        )
    }
}

@Composable
fun PlayerProfileHeader(
    username: String,
    email: String,
    friendCode: String,
    onSettingsClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(HexDeckTokens.LargeCardCorner))
            .background(
                Brush.linearGradient(
                    colors = listOf(BurgundyContainer.copy(alpha = 0.55f), HexSurface)
                )
            )
            .border(1.dp, AntiqueBronze.copy(alpha = 0.38f), RoundedCornerShape(HexDeckTokens.LargeCardCorner))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(CircleShape)
                .background(HexCharcoal)
                .border(1.5.dp, AgedBrass, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = username.firstOrNull()?.uppercase() ?: "H",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = CinzelFontFamily,
                    color = MutedParchment
                )
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = username.ifBlank { "Collector" },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary)
            )
            if (email.isNotBlank()) {
                Text(
                    text = email,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                )
            }
            if (friendCode.isNotBlank()) {
                Text(
                    text = "ID · $friendCode",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = AgedBrass,
                        letterSpacing = 1.sp
                    )
                )
            }
        }
        if (onSettingsClick != null) {
            SecondaryActionButton(
                text = "SETTINGS",
                onClick = onSettingsClick,
                borderColor = AntiqueBronze.copy(alpha = 0.45f),
                height = 48.dp,
                modifier = Modifier.testTag("profile_settings_button")
            )
        }
    }
}

@Composable
fun LoadingState(
    message: String = "Loading archive…",
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CircularProgressIndicator(
            color = AgedBrass,
            strokeWidth = 2.dp,
            modifier = Modifier.size(28.dp)
        )
        Text(text = message, style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary))
    }
}

@Composable
fun EmptyCollectionState(
    title: String,
    subtitle: String,
    icon: ImageVector = Icons.Outlined.CollectionsBookmark,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(HexDeckTokens.LargeCardCorner))
            .background(HexSurface)
            .border(1.dp, HexBorder, RoundedCornerShape(HexDeckTokens.LargeCardCorner))
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(36.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary),
            textAlign = TextAlign.Center
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(4.dp))
            PrimaryActionButton(text = actionLabel, onClick = onAction)
        }
    }
}

@Composable
fun ErrorState(
    message: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(HexDeckTokens.LargeCardCorner))
            .background(BurgundyContainer.copy(alpha = 0.45f))
            .border(1.dp, StatusDanger.copy(alpha = 0.5f), RoundedCornerShape(HexDeckTokens.LargeCardCorner))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Default.ErrorOutline,
            contentDescription = null,
            tint = StatusDanger,
            modifier = Modifier.size(28.dp)
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
            textAlign = TextAlign.Center
        )
        if (onRetry != null) {
            SecondaryActionButton(text = "RETRY", onClick = onRetry)
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    color: Color = SuccessEmerald,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.14f))
            .border(0.75.dp, color.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = label.uppercase(),
            maxLines = 1,
            style = MaterialTheme.typography.labelSmall.copy(
                color = color,
                fontSize = 8.5.sp,
                letterSpacing = 0.6.sp,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}
