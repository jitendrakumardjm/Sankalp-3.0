package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HistoryToggleOff
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ChatTheme
import com.example.data.DisappearingMode
import com.example.i18n.AppStrings
import com.example.i18n.appStrings
import com.example.ui.theme.floatingPressScale
import com.example.ui.theme.glassSpecularHighlight
import com.example.ui.theme.glassStyle

fun ChatTheme.localizedLabel(s: AppStrings): String = when (this) {
    ChatTheme.GREEN_GLASS -> s.chatThemeGreenGlass
    ChatTheme.OCEAN_BLUE -> s.chatThemeOceanBlue
    ChatTheme.MIDNIGHT_PURPLE -> s.chatThemeMidnightPurple
    ChatTheme.WARM_AMBER -> s.chatThemeWarmAmber
    ChatTheme.STEALTH_DARK -> s.chatThemeStealthDark
}

fun DisappearingMode.localizedTitle(s: AppStrings): String = when (this) {
    DisappearingMode.OFF -> s.chatModeOffTitle
    DisappearingMode.HOURS_24 -> s.chatMode24hTitle
    DisappearingMode.VANISH -> s.chatModeVanishTitle
}

fun DisappearingMode.localizedDesc(s: AppStrings): String = when (this) {
    DisappearingMode.OFF -> s.chatModeOffDesc
    DisappearingMode.HOURS_24 -> s.chatMode24hDesc
    DisappearingMode.VANISH -> s.chatModeVanishDesc
}

fun DisappearingMode.badgeLabel(s: AppStrings): String = when (this) {
    DisappearingMode.OFF -> s.chatModeOffBadge
    DisappearingMode.HOURS_24 -> s.chatMode24hBadge
    DisappearingMode.VANISH -> s.chatModeVanishBadge
}

fun DisappearingMode.modeIcon(): ImageVector = when (this) {
    DisappearingMode.OFF -> Icons.Rounded.HistoryToggleOff
    DisappearingMode.HOURS_24 -> Icons.Rounded.Timer
    DisappearingMode.VANISH -> Icons.Rounded.VisibilityOff
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatThemePickerSheet(
    currentTheme: ChatTheme,
    onSelectTheme: (ChatTheme) -> Unit,
    onDismiss: () -> Unit,
) {
    val s = appStrings()
    val glass = glassStyle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = glass.dialogFill(Color(0xFF0E1412)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = currentTheme.accent,
                    modifier = Modifier.size(22.dp),
                )
                Column {
                    Text(
                        text = s.chatThemePickerTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    Text(
                        text = s.chatThemePickerSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.68f),
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            ChatTheme.entries.forEach { theme ->
                val selected = theme == currentTheme
                val interaction = remember { MutableInteractionSource() }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (selected) {
                        theme.accent.copy(alpha = 0.16f)
                    } else {
                        Color.White.copy(alpha = 0.06f)
                    },
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) {
                            theme.accent.copy(alpha = 0.72f)
                        } else {
                            Color.White.copy(alpha = 0.14f)
                        },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .floatingPressScale(interaction, pressedScale = 0.98f)
                        .glassSpecularHighlight(
                            cornerRadius = 18.dp,
                            glowActive = selected,
                            accentColor = theme.accent,
                        )
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                        ) {
                            onSelectTheme(theme)
                            onDismiss()
                        }
                        .testTag("chat_theme_option_${theme.raw.lowercase()}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(theme.swatchStart, theme.swatchEnd),
                                    )
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Text(
                            text = theme.localizedLabel(s),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = Color.White,
                            modifier = Modifier.weight(1f),
                        )
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = theme.accent,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DisappearingModeSheet(
    currentMode: DisappearingMode,
    accentColor: Color,
    onSelectMode: (DisappearingMode) -> Unit,
    onDismiss: () -> Unit,
) {
    val s = appStrings()
    val glass = glassStyle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = glass.dialogFill(Color(0xFF0E1412)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(22.dp),
                )
                Column {
                    Text(
                        text = s.chatDisappearingTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    Text(
                        text = s.chatDisappearingSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.68f),
                    )
                }
            }

            Spacer(Modifier.height(4.dp))

            DisappearingMode.entries.forEach { mode ->
                val selected = mode == currentMode
                val interaction = remember { MutableInteractionSource() }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (selected) {
                        accentColor.copy(alpha = 0.16f)
                    } else {
                        Color.White.copy(alpha = 0.06f)
                    },
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) {
                            accentColor.copy(alpha = 0.72f)
                        } else {
                            Color.White.copy(alpha = 0.14f)
                        },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .floatingPressScale(interaction, pressedScale = 0.98f)
                        .glassSpecularHighlight(
                            cornerRadius = 18.dp,
                            glowActive = selected,
                            accentColor = accentColor,
                        )
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                        ) {
                            if (mode != currentMode) {
                                onSelectMode(mode)
                            }
                            onDismiss()
                        }
                        .testTag("disappearing_mode_${mode.raw.lowercase()}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (selected) accentColor.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.09f),
                            modifier = Modifier.size(40.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = mode.modeIcon(),
                                    contentDescription = null,
                                    tint = if (selected) accentColor else Color.White.copy(alpha = 0.8f),
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mode.localizedTitle(s),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                color = Color.White,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = mode.localizedDesc(s),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.7f),
                            )
                        }
                        if (selected) {
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
