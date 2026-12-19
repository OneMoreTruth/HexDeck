package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.HexDeckAudioManager
import com.example.config.AppConfig
import com.example.ui.theme.AshGray
import com.example.ui.theme.BoneWhite
import com.example.ui.theme.CinzelFontFamily
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.CryptSurface
import com.example.ui.theme.DeepCrimson
import com.example.ui.theme.Obsidian
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ShardViolet
import com.example.ui.theme.ZincBorder

@Composable
fun TopCurrencyBar(
    coins: Int,
    shards: Int,
    username: String,
    email: String,
    onOpenTutorial: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAccountDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ObsidianElevated.copy(alpha = 0.96f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 2.dp, top = 8.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f, fill = false)) {
                Text(
                    text = AppConfig.APP_TITLE.uppercase(),
                    maxLines = 1,
                    softWrap = false,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = CinzelFontFamily,
                        fontSize = 16.sp,
                        letterSpacing = 1.4.sp,
                        color = BoneWhite
                    )
                )
                Text(
                    text = AppConfig.APP_SUBTITLE,
                    maxLines = 1,
                    softWrap = false,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 7.5.sp,
                        letterSpacing = 1.1.sp,
                        color = CrimsonPrimary
                    )
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                CurrencyPill(Icons.Default.MonetizationOn, coins.toString(), CoinGold, "$coins Coins")
                Spacer(modifier = Modifier.width(2.dp))
                CurrencyPill(Icons.Default.Diamond, shards.toString(), ShardViolet, "$shards Soul Shards")
                IconButton(
                    onClick = onOpenTutorial,
                    modifier = Modifier.testTag("open_tutorial_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                        contentDescription = "How to play tutorial",
                        tint = AshGray,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = { showAccountDialog = true },
                    modifier = Modifier.testTag("account_sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Account and Sign Out",
                        tint = AshGray,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color.Transparent, DeepCrimson.copy(alpha = 0.85f), Color.Transparent)
                    )
                )
        )
    }

    if (showAccountDialog) {
        AlertDialog(
            onDismissRequest = { showAccountDialog = false },
            containerColor = CryptSurface,
            title = { Text("Account", style = MaterialTheme.typography.headlineMedium) },
            text = {
                val soundEnabled by HexDeckAudioManager.isSoundEnabled.collectAsState()
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(username, style = MaterialTheme.typography.titleMedium.copy(color = BoneWhite))
                    if (email.isNotBlank()) {
                        Text(email, style = MaterialTheme.typography.bodySmall.copy(color = AshGray))
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Obsidian)
                            .border(1.dp, ZincBorder, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                contentDescription = null,
                                tint = if (soundEnabled) CrimsonPrimary else AshGray,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Ambience & SFX",
                                style = MaterialTheme.typography.bodyMedium.copy(color = BoneWhite)
                            )
                        }
                        Switch(
                            checked = soundEnabled,
                            onCheckedChange = { HexDeckAudioManager.setSoundEnabled(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = BoneWhite,
                                checkedTrackColor = CrimsonPrimary
                            ),
                            modifier = Modifier.testTag("account_sound_switch")
                        )
                    }
                    Text(
                        "You must stay signed in to access ${AppConfig.APP_TITLE}.",
                        style = MaterialTheme.typography.bodySmall.copy(color = AshGray)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showAccountDialog = false
                        onSignOut()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                    modifier = Modifier.testTag("confirm_sign_out_button")
                ) {
                    Text("SIGN OUT", style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAccountDialog = false }) {
                    Text("CLOSE", style = MaterialTheme.typography.labelLarge.copy(color = AshGray))
                }
            }
        )
    }
}

@Composable
private fun CurrencyPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    tint: Color,
    contentDesc: String
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Obsidian)
            .border(1.dp, ZincBorder, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDesc,
            tint = tint,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                color = BoneWhite,
                fontSize = 11.sp
            )
        )
    }
}
