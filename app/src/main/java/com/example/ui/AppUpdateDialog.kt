package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.AppUpdateInfo
import com.example.i18n.appStrings
import com.example.ui.theme.floatingPressScale
import com.example.ui.theme.glassSpecularHighlight

/**
 * Compact, sleek glassmorphism modal for remote Firestore in-app updates.
 * Renders over a semi-transparent dimmed backdrop (with system blur applied to underlying content on API 31+).
 */
@Composable
fun AppUpdateOverlay(
    updateInfo: AppUpdateInfo,
    isDark: Boolean,
    onUpdateNow: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = appStrings()
    val accent = MaterialTheme.colorScheme.primary
    val secondaryAccent = MaterialTheme.colorScheme.tertiary

    // Swallow back button if the update is mandatory.
    BackHandler(enabled = true) {
        if (!updateInfo.forceUpdate) {
            onDismiss()
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "update_glow_pulse")
    val glowAlpha by pulseTransition.animateFloat(
        initialValue = 0.24f,
        targetValue = 0.50f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "update_glow_alpha",
    )

    val cardFill = if (isDark) {
        Color(0xD910151C)
    } else {
        Color(0xE6FFFFFF)
    }
    val cardBorderColor = if (isDark) {
        Color.White.copy(alpha = 0.22f)
    } else {
        Color.White.copy(alpha = 0.80f)
    }
    val scrimColor = if (isDark) {
        Color.Black.copy(alpha = 0.62f)
    } else {
        Color(0xFF0B1218).copy(alpha = 0.46f)
    }

    val backdropInteraction = remember { MutableInteractionSource() }
    val updateBtnInteraction = remember { MutableInteractionSource() }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(scrimColor)
            .clickable(
                interactionSource = backdropInteraction,
                indication = null,
                onClick = {
                    if (!updateInfo.forceUpdate) onDismiss()
                },
            )
            .padding(horizontal = 24.dp)
            .testTag("app_update_overlay"),
    ) {
        // Consume taps on the dialog card so they don't bubble to the backdrop.
        val cardInteraction = remember { MutableInteractionSource() }
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = cardFill,
            border = BorderStroke(1.dp, cardBorderColor),
            tonalElevation = 0.dp,
            shadowElevation = 18.dp,
            modifier = Modifier
                .widthIn(max = 324.dp)
                .fillMaxWidth()
                .glassSpecularHighlight(
                    cornerRadius = 28.dp,
                    glowActive = true,
                    accentColor = accent,
                )
                .clickable(
                    interactionSource = cardInteraction,
                    indication = null,
                    onClick = {},
                )
                .testTag("app_update_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Subtle glowing update icon badge
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(74.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(74.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        accent.copy(alpha = glowAlpha),
                                        secondaryAccent.copy(alpha = glowAlpha * 0.3f),
                                        Color.Transparent,
                                    )
                                )
                            ),
                    )
                    Surface(
                        shape = CircleShape,
                        color = accent.copy(alpha = if (isDark) 0.24f else 0.14f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                        modifier = Modifier.size(52.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.SystemUpdate,
                                contentDescription = s.cdUpdateIcon,
                                tint = accent,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                Text(
                    text = if (updateInfo.forceUpdate) s.updateDialogForceTitle else s.updateDialogTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accent.copy(alpha = if (isDark) 0.22f else 0.12f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                        modifier = Modifier.testTag("app_update_version_badge"),
                    ) {
                        Text(
                            text = s.updateVersionBadge(updateInfo.latestVersionName),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                    Text(
                        text = s.updateCurrentVersionMeta(BuildConfig.VERSION_NAME),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 120.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Text(
                        text = updateInfo.updateMessage.ifBlank { s.updateDefaultMessage },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.86f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = onUpdateNow,
                    interactionSource = updateBtnInteraction,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .floatingPressScale(updateBtnInteraction, pressedScale = 0.96f)
                        .testTag("update_now_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = s.updateNowBtn,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }

                if (!updateInfo.forceUpdate) {
                    Spacer(Modifier.height(4.dp))
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("update_later_button"),
                    ) {
                        Text(
                            text = s.updateLaterBtn,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
