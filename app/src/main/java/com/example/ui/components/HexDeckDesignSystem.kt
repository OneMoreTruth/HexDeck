package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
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
import androidx.compose.material.icons.filled.GridView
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
import androidx.compose.ui.draw.shadow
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.config.AppConfig
import com.example.model.BottomTab
import com.example.model.Rarity
import com.example.model.formatCount
import com.example.ui.theme.AntiqueBorder
import com.example.ui.theme.BloodRed
import com.example.ui.theme.BrightCrimson
import com.example.ui.theme.BurgundyContainer
import com.example.ui.theme.CoinGold
import com.example.ui.theme.GlassCrimsonRim
import com.example.ui.theme.GlassSmokedBlack
import com.example.ui.theme.HexBackground
import com.example.ui.theme.HexBorder
import com.example.ui.theme.HexBorderStrong
import com.example.ui.theme.HexCharcoal
import com.example.ui.theme.HexSurface
import com.example.ui.theme.HexSurfaceHigh
import com.example.ui.theme.PirataOneFontFamily
import com.example.ui.theme.ShardViolet
import com.example.ui.theme.StatusDanger
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TarnishedGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.kyant.backdrop.Backdrop

/**
 * Centralized spacing, corner radius, and motion tokens for HEXDECK's gothic bloody theme.
 * Tighter corners: 16dp panels, 10dp tiles, 6dp buttons/chips.
 */
object HexDeckTokens {
    val ScreenHorizontalPadding = 16.dp
    val SectionSpacing = 20.dp
    val ItemSpacing = 12.dp
    val PanelCorner = 16.dp
    val LargeCardCorner = 16.dp
    val TileCorner = 10.dp
    val CardCorner = 10.dp
    val ButtonCorner = 6.dp
    val PillCorner = 6.dp
    const val TabTransitionMs = 200
}

/**
 * Floating gothic Liquid Glass top navigation bar:
 * - Sibling backdrop refraction on back button and utility capsules
 * - Pirata One title over edge-to-edge scrolling canvas
 * - Compact Coins | Shards capsule and Notifications | Profile capsule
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
    onBackClick: () -> Unit = {},
    backdrop: Backdrop? = null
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
            if (showBackButton) {
                if (backdrop != null) {
                    LiquidGlassFloatingIconButton(
                        backdrop = backdrop,
                        icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Back",
                        onClick = onBackClick,
                        iconSize = 24.dp,
                        modifier = Modifier.testTag("top_back_button")
                    )
                } else {
                    LiquidGlassIconButton(
                        icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Back",
                        onClick = onBackClick,
                        iconSize = 24.dp,
                        modifier = Modifier.testTag("top_back_button")
                    )
                }
            } else {
                val emblemShape = RoundedCornerShape(10.dp)
                if (backdrop != null) {
                    LiquidGlassBackdropSurface(
                        backdrop = backdrop,
                        shape = emblemShape,
                        refractionHeight = 12.dp,
                        refractionAmount = 24.dp,
                        elevation = 10.dp,
                        modifier = Modifier.size(LiquidGlassTokens.ControlVisualSize)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.hexdeck_logo),
                            contentDescription = "HEXDECK emblem",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(26.dp)
                                .clip(RoundedCornerShape(6.dp))
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(LiquidGlassTokens.ControlVisualSize)
                            .liquidGlassSurface(shape = emblemShape, elevation = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.hexdeck_logo),
                            contentDescription = "HEXDECK emblem",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(26.dp)
                                .clip(RoundedCornerShape(6.dp))
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(if (isCompactWidth) 8.dp else 10.dp))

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
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = PirataOneFontFamily,
                        fontSize = if (isCompactWidth) 20.sp else 22.sp,
                        letterSpacing = 0.8.sp,
                        color = TextPrimary,
                        shadow = Shadow(
                            color = Color.Black.copy(alpha = 0.82f),
                            offset = Offset(0f, 1.5f),
                            blurRadius = 8f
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
                            fontSize = 10.sp,
                            color = TextSecondary,
                            letterSpacing = 0.25.sp,
                            shadow = Shadow(
                                color = Color.Black.copy(alpha = 0.72f),
                                offset = Offset(0f, 1f),
                                blurRadius = 4f
                            )
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.width(if (isCompactWidth) 4.dp else 8.dp))

            // Trailing Group 1: Coins | Shards
            LiquidGlassCapsuleGroup(
                horizontalPadding = if (isCompactWidth) 7.dp else 9.dp,
                backdrop = backdrop
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MonetizationOn,
                        contentDescription = "$coins Coins",
                        tint = CoinGold,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = coinsLabel,
                        maxLines = 1,
                        softWrap = false,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextPrimary,
                            fontSize = if (isCompactWidth) 9.5.sp else 10.5.sp,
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
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Diamond,
                        contentDescription = "$shards Soul Shards",
                        tint = ShardViolet,
                        modifier = Modifier.size(11.5.dp)
                    )
                    Text(
                        text = shardsLabel,
                        maxLines = 1,
                        softWrap = false,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextPrimary,
                            fontSize = if (isCompactWidth) 9.5.sp else 10.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.width(capsuleGap))

            // Trailing Group 2: Notifications | Profile Avatar
            val bellInteraction = remember { MutableInteractionSource() }
            val bellPressed by bellInteraction.collectIsPressedAsState()
            val bellScale by animateFloatAsState(
                targetValue = if (bellPressed && !reduceMotion) 0.92f else 1f,
                animationSpec = if (reduceMotion) tween(0) else spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "glass_bell_scale"
            )
            val avatarInteraction = remember { MutableInteractionSource() }
            val avatarPressed by avatarInteraction.collectIsPressedAsState()
            val avatarScale by animateFloatAsState(
                targetValue = if (avatarPressed && !reduceMotion) 0.92f else 1f,
                animationSpec = if (reduceMotion) tween(0) else spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "glass_avatar_scale"
            )

            LiquidGlassCapsuleGroup(
                horizontalPadding = 0.dp,
                backdrop = backdrop
            ) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .width(42.dp)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = bellInteraction,
                            indication = ripple(bounded = false, radius = 20.dp, color = BrightCrimson),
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
                                    containerColor = BrightCrimson,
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
                            tint = if (hasActionableNotification) TarnishedGold else TextPrimary,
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
                            indication = ripple(bounded = false, radius = 20.dp, color = BrightCrimson),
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
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                Brush.verticalGradient(listOf(BloodRed, Color(0xFF4A050C)))
                            )
                            .border(0.9.dp, TarnishedGold.copy(alpha = 0.72f), RoundedCornerShape(6.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = username.firstOrNull()?.uppercase() ?: "H",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = PirataOneFontFamily,
                                fontSize = 13.sp,
                                color = TextPrimary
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
 * Floating gothic Liquid Glass bottom navigation bar matching the reference layout:
 * - Smoked-black (~36% opacity) Liquid Glass surface with faint crimson rim (`16dp` corners)
 * - Rounded-square icon containers (`10dp` corners) with labels beneath
 * - Selected item filled blood red (`#8E0E18`) with bone-white (`#EDE3D5`) icon & label
 * - Real-time lens refraction on Android 13+ with translucent fallback below API 33
 */
@Composable
fun HEXDECKBottomNavigation(
    currentTab: BottomTab,
    pendingFriendRequests: Int,
    onSelectTab: (BottomTab) -> Unit,
    backdrop: Backdrop,
    pendingTradeAlerts: Int = 0,
    modifier: Modifier = Modifier
) {
    val reduceMotion = rememberReduceMotionEnabled()
    val tabs = BottomTab.entries
    val barShape = RoundedCornerShape(HexDeckTokens.PanelCorner)
    val iconBoxShape = RoundedCornerShape(10.dp)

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
        LiquidGlassBackdropSurface(
            backdrop = backdrop,
            shape = barShape,
            surfaceTint = GlassSmokedBlack,
            rimAccent = GlassCrimsonRim,
            blurRadius = 2.dp,
            refractionHeight = 16.dp,
            refractionAmount = 32.dp,
            elevation = 20.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(LiquidGlassTokens.FloatingBarHeight)
                .testTag("liquid_glass_bottom_nav")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                tabs.forEach { tab ->
                    val selected = currentTab == tab
                    val interactionSource = remember { MutableInteractionSource() }
                    val pressed by interactionSource.collectIsPressedAsState()
                    val pressScale by animateFloatAsState(
                        targetValue = if (pressed && !reduceMotion) 0.94f else 1f,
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
                    val iconContainerBg by animateColorAsState(
                        targetValue = if (selected) BloodRed else HexSurfaceHigh.copy(alpha = 0.52f),
                        animationSpec = tween(if (reduceMotion) 0 else 180),
                        label = "nav_box_bg_${tab.name}"
                    )
                    val iconBorderColor by animateColorAsState(
                        targetValue = if (selected) BrightCrimson.copy(alpha = 0.72f) else AntiqueBorder.copy(alpha = 0.45f),
                        animationSpec = tween(if (reduceMotion) 0 else 180),
                        label = "nav_box_border_${tab.name}"
                    )
                    val iconTint by animateColorAsState(
                        targetValue = if (selected) TextPrimary else TextSecondary,
                        animationSpec = tween(if (reduceMotion) 0 else 180),
                        label = "nav_icon_${tab.name}"
                    )
                    val labelColor by animateColorAsState(
                        targetValue = if (selected) TextPrimary else TextSecondary,
                        animationSpec = tween(if (reduceMotion) 0 else 180),
                        label = "nav_label_${tab.name}"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(bounded = true, color = BrightCrimson),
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
                        Box(
                            modifier = Modifier
                                .size(width = 38.dp, height = 34.dp)
                                .then(
                                    if (selected) {
                                        Modifier.shadow(
                                            elevation = 8.dp,
                                            shape = iconBoxShape,
                                            ambientColor = BrightCrimson.copy(alpha = 0.45f),
                                            spotColor = BrightCrimson.copy(alpha = 0.55f)
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .clip(iconBoxShape)
                                .background(iconContainerBg)
                                .border(width = 0.9.dp, color = iconBorderColor, shape = iconBoxShape),
                            contentAlignment = Alignment.Center
                        ) {
                            val badgeCount = when (tab) {
                                BottomTab.PROFILE -> pendingFriendRequests
                                BottomTab.MARKET -> pendingTradeAlerts
                                else -> 0
                            }
                            if (badgeCount > 0) {
                                BadgedBox(
                                    badge = {
                                        Badge(
                                            containerColor = BrightCrimson,
                                            contentColor = TextPrimary
                                        ) {
                                            Text("$badgeCount", fontSize = 8.5.sp)
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = tab.label,
                                        tint = iconTint,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = tab.label,
                                    tint = iconTint,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        FitButtonText(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = labelColor,
                                fontSize = 9.5.sp,
                                letterSpacing = 0.2.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                shadow = Shadow(
                                    color = Color.Black.copy(alpha = 0.78f),
                                    offset = Offset(0f, 1f),
                                    blurRadius = 4f
                                )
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

/**
 * Reusable gothic segmented tab strip (`10dp` outer frame, `#8E0E18` active blood-red segment).
 */
@Composable
fun <T> GothicSegmentedTabs(
    options: List<T>,
    selected: T,
    labelFor: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "segmented_tab"
) {
    val containerShape = RoundedCornerShape(HexDeckTokens.TileCorner)
    val itemShape = RoundedCornerShape(HexDeckTokens.ButtonCorner)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(containerShape)
            .background(HexCharcoal)
            .border(1.dp, HexBorder, containerShape)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { option ->
            val isSelected = option == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .minimumInteractiveComponentSize()
                    .clip(itemShape)
                    .background(if (isSelected) BloodRed else Color.Transparent)
                    .then(
                        if (isSelected) {
                            Modifier.border(0.9.dp, BrightCrimson.copy(alpha = 0.55f), itemShape)
                        } else {
                            Modifier
                        }
                    )
                    .clickable(role = Role.Tab) { onSelect(option) }
                    .padding(horizontal = 8.dp)
                    .testTag("${testTagPrefix}_${labelFor(option).lowercase().replace(" ", "_")}"),
                contentAlignment = Alignment.Center
            ) {
                FitButtonText(
                    text = labelFor(option),
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = if (isSelected) TextPrimary else TextSecondary,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    minFontSize = 9.sp
                )
            }
        }
    }
}

/**
 * Reusable outlined gothic list row (`10dp` corners, thin antique border, leading icon + trailing action/switch).
 */
@Composable
fun GothicOutlinedListRow(
    title: String,
    leadingIcon: ImageVector,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leadingTint: Color = TextSecondary,
    onClick: (() -> Unit)? = null,
    trailing: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(HexDeckTokens.TileCorner)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(HexSurface)
            .border(1.dp, HexBorder, shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        role = Role.Button,
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(HexSurfaceHigh)
                .border(0.75.dp, AntiqueBorder.copy(alpha = 0.55f), RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = leadingTint,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        trailing()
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
    val shape = RoundedCornerShape(HexDeckTokens.ButtonCorner)
    Row(
        modifier = Modifier
            .clip(shape)
            .background(HexBackground)
            .border(1.dp, HexBorder, shape)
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
    val shape = RoundedCornerShape(HexDeckTokens.ButtonCorner)
    Box(
        modifier = modifier
            .clip(shape)
            .background(rarity.color.copy(alpha = 0.16f))
            .border(0.75.dp, rarity.color.copy(alpha = 0.55f), shape)
            .padding(horizontal = if (compact) 5.dp else 8.dp, vertical = if (compact) 2.dp else 3.dp)
    ) {
        Text(
            text = if (compact) rarity.shortCode else rarity.displayName.uppercase(),
            maxLines = 1,
            style = MaterialTheme.typography.labelSmall.copy(
                color = rarity.color,
                fontSize = if (compact) 8.5.sp else 9.5.sp,
                letterSpacing = if (compact) 0.45.sp else 0.8.sp,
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
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = PirataOneFontFamily,
                    color = TextPrimary,
                    fontSize = 21.sp,
                    letterSpacing = 0.4.sp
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
            Row(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(HexDeckTokens.ButtonCorner))
                    .clickable(role = Role.Button, onClick = onAction)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.GridView,
                    contentDescription = null,
                    tint = TarnishedGold,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = TextPrimary,
                        textDecoration = TextDecoration.Underline,
                        fontWeight = FontWeight.Medium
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
    containerColor: Color = BloodRed,
    contentColor: Color = TextPrimary,
    height: Dp = 48.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.97f else 1f,
        animationSpec = tween(100),
        label = "btn_scale"
    )
    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(HexDeckTokens.ButtonCorner),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = HexSurfaceHigh,
            disabledContentColor = TextMuted
        ),
        border = if (enabled && containerColor == BloodRed) {
            BorderStroke(1.dp, BrightCrimson.copy(alpha = 0.45f))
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
                letterSpacing = 0.6.sp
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
    borderColor: Color = HexBorderStrong,
    contentColor: Color = TextPrimary,
    height: Dp = 48.dp
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(HexDeckTokens.ButtonCorner),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
        border = BorderStroke(1.dp, if (enabled) borderColor else HexBorder.copy(alpha = 0.5f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = HexSurfaceHigh.copy(alpha = 0.35f),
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
                letterSpacing = 0.5.sp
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
                        color = TarnishedGold,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
        LinearProgressIndicator(
            progress = { fraction },
            color = TarnishedGold,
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
    val shape = RoundedCornerShape(HexDeckTokens.PanelCorner)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(BurgundyContainer.copy(alpha = 0.65f), HexSurface)
                )
            )
            .border(1.dp, AntiqueBorder.copy(alpha = 0.6f), shape)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(HexSurfaceHigh)
                .border(1.5.dp, TarnishedGold, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = username.firstOrNull()?.uppercase() ?: "H",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = PirataOneFontFamily,
                    color = TextPrimary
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
                        color = TarnishedGold,
                        letterSpacing = 1.sp
                    )
                )
            }
        }
        if (onSettingsClick != null) {
            SecondaryActionButton(
                text = "SETTINGS",
                onClick = onSettingsClick,
                borderColor = AntiqueBorder,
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
            color = BrightCrimson,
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
    val shape = RoundedCornerShape(HexDeckTokens.PanelCorner)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(HexSurface)
            .border(1.dp, HexBorder, shape)
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(34.dp)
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
    val shape = RoundedCornerShape(HexDeckTokens.PanelCorner)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(BurgundyContainer.copy(alpha = 0.55f))
            .border(1.dp, StatusDanger.copy(alpha = 0.55f), shape)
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
    val shape = RoundedCornerShape(HexDeckTokens.ButtonCorner)
    Box(
        modifier = modifier
            .clip(shape)
            .background(color.copy(alpha = 0.16f))
            .border(0.75.dp, color.copy(alpha = 0.45f), shape)
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = label.uppercase(),
            maxLines = 1,
            style = MaterialTheme.typography.labelSmall.copy(
                color = color,
                fontSize = 8.5.sp,
                letterSpacing = 0.55.sp,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}
