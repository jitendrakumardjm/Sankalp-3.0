package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.i18n.appStrings
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.floatingPressScale
import com.example.ui.theme.glassSpecularHighlight
import com.example.ui.theme.glassStyle

/**
 * Compact dark-mode Liquid/Frosted Glass dialog shown once upfront after the notification
 * prompt on Android 12+ when Exact Alarm permission (`SCHEDULE_EXACT_ALARM`) isn't granted yet.
 */
@Composable
fun ExactAlarmPermissionDialog(
    onAllow: () -> Unit,
    onNotNow: () -> Unit,
) {
    val s = appStrings()
    val glass = glassStyle()
    val allowInteraction = remember { MutableInteractionSource() }
    val notNowInteraction = remember { MutableInteractionSource() }

    Dialog(
        onDismissRequest = onNotNow,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = glass.cardFill(Color(0xFF0A111E).copy(alpha = 0.94f)),
            border = glass.border() ?: BorderStroke(1.dp, PendingAmber.copy(alpha = 0.36f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .clip(RoundedCornerShape(26.dp))
                .glassSpecularHighlight(cornerRadius = 26.dp, accentColor = PendingAmber)
                .testTag("exact_alarm_upfront_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                PendingAmber.copy(alpha = 0.12f),
                                Color.Transparent,
                            ),
                        ),
                    )
                    .padding(horizontal = 22.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(PendingAmber.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Alarm,
                        contentDescription = null,
                        tint = PendingAmber,
                        modifier = Modifier.size(28.dp),
                    )
                }

                Text(
                    text = s.exactAlarmDialogTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF1F5F9),
                    textAlign = TextAlign.Center,
                )

                Text(
                    text = s.exactAlarmDialogBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFCBD5E1),
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onNotNow,
                        interactionSource = notNowInteraction,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0xFF64748B).copy(alpha = 0.45f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFFCBD5E1),
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .floatingPressScale(notNowInteraction, pressedScale = 0.96f)
                            .testTag("exact_alarm_dialog_not_now"),
                    ) {
                        Text(
                            text = s.exactAlarmDialogNotNow,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                        )
                    }

                    Button(
                        onClick = onAllow,
                        interactionSource = allowInteraction,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PendingAmber,
                            contentColor = Color(0xFF1F1300),
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .floatingPressScale(allowInteraction, pressedScale = 0.96f)
                            .testTag("exact_alarm_dialog_allow"),
                    ) {
                        Text(
                            text = s.exactAlarmAllowBtn,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
