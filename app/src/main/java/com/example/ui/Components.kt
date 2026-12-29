package com.example.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.auth.onGoogleSignInClicked
import com.example.auth.safeCreateCredentialManager
import com.example.data.DateKeys
import com.example.data.DayFilter
import com.example.data.ProfilePhotoHelper
import com.example.data.ReminderTimeHelper
import com.example.data.ReminderType
import com.example.data.TaskCategory
import com.example.data.TaskItem
import com.example.data.TaskStatus
import com.example.data.UserGender
import com.example.data.UserProfile
import com.example.i18n.AppLanguage
import com.example.i18n.appStrings
import com.example.i18n.localizedLabel
import com.example.notifications.NotificationHelper
import com.example.notifications.TaskAlarmScheduler
import com.example.ui.theme.MissedRed
import com.example.ui.theme.MissedRedContainer
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PendingAmberContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer
import com.example.ui.theme.floatingPressScale
import com.example.ui.theme.glassSpecularHighlight
import com.example.ui.theme.glassStyle
import com.example.ui.theme.rememberGlassGlowBorder
import java.util.Calendar
import kotlinx.coroutines.launch

@Composable
fun categoryAccentColor(category: TaskCategory): Color = when (category) {
    TaskCategory.GENERAL -> MaterialTheme.colorScheme.primary
    TaskCategory.WORKOUT -> MaterialTheme.colorScheme.secondary
    TaskCategory.STUDY -> MaterialTheme.colorScheme.tertiary
}

@Composable
fun categoryContainerColor(category: TaskCategory): Color = when (category) {
    TaskCategory.GENERAL -> MaterialTheme.colorScheme.primaryContainer
    TaskCategory.WORKOUT -> MaterialTheme.colorScheme.secondaryContainer
    TaskCategory.STUDY -> MaterialTheme.colorScheme.tertiaryContainer
}

fun categoryIcon(category: TaskCategory): ImageVector = when (category) {
    TaskCategory.GENERAL -> Icons.Rounded.TaskAlt
    TaskCategory.WORKOUT -> Icons.Rounded.FitnessCenter
    TaskCategory.STUDY -> Icons.Rounded.MenuBook
}

@Composable
fun UserAvatar(
    name: String,
    photoBase64: String? = null,
    photoUrl: String? = null,
    size: Dp = 44.dp,
    singleInitialOnly: Boolean = false,
    preferPersonIconWhenBlank: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val s = appStrings()
    val decodedBitmap = remember(photoBase64) {
        ProfilePhotoHelper.decodeBase64ToImageBitmap(photoBase64)
    }
    val initials = remember(name, singleInitialOnly) {
        val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        when {
            parts.isEmpty() -> ""
            singleInitialOnly -> parts[0].take(1).uppercase()
            parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
            parts[0].length >= 2 -> parts[0].take(2).uppercase()
            else -> parts[0].take(1).uppercase()
        }
    }

    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
        modifier = modifier.size(size),
    ) {
        when {
            decodedBitmap != null -> {
                Image(
                    bitmap = decodedBitmap,
                    contentDescription = s.cdProfilePhoto,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(size)
                        .clip(CircleShape),
                )
            }
            !photoUrl.isNullOrBlank() -> {
                AsyncImage(
                    model = photoUrl,
                    contentDescription = s.cdProfilePhoto,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(size)
                        .clip(CircleShape),
                )
            }
            preferPersonIconWhenBlank && initials.isBlank() -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(size)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = s.cdProfilePhoto,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(size * 0.56f),
                    )
                }
            }
            else -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(size)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                ) {
                    Text(
                        text = initials.ifBlank { "S" },
                        style = when {
                            size >= 80.dp -> MaterialTheme.typography.headlineMedium
                            size >= 56.dp -> MaterialTheme.typography.titleLarge
                            size >= 40.dp -> MaterialTheme.typography.titleSmall
                            else -> MaterialTheme.typography.labelLarge
                        },
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
fun CircularProgressRing(
    percent: Int,
    accentColor: Color,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    size: Dp = 84.dp,
    strokeWidth: Dp = 9.dp,
    label: String? = null,
    modifier: Modifier = Modifier,
) {
    val animatedSweep by animateFloatAsState(
        targetValue = (percent.coerceIn(0, 100) / 100f) * 360f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 220f),
        label = "ring_sweep",
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = strokeWidth.toPx()
            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
            if (animatedSweep > 0f) {
                drawArc(
                    color = accentColor,
                    startAngle = -90f,
                    sweepAngle = animatedSweep,
                    useCenter = false,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round),
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "${percent.coerceIn(0, 100)}%",
                style = if (size >= 80.dp) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (label != null) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun DaySwitcherRow(
    selectedDay: DayFilter,
    onSelect: (DayFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = appStrings()
    val glass = glassStyle()
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLow),
        border = glass.border(),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            DayFilter.entries.forEach { day ->
                val isSelected = day == selectedDay
                val dayInteraction = remember { MutableInteractionSource() }
                val dayPressed by dayInteraction.collectIsPressedAsState()
                val bgColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.surfaceContainerLowest
                    } else {
                        Color.Transparent
                    },
                    label = "day_bg",
                )
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    label = "day_fg",
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = bgColor,
                    tonalElevation = if (isSelected && !glass.enabled) 2.dp else 0.dp,
                    border = if (isSelected && glass.enabled) {
                        rememberGlassGlowBorder(active = dayPressed || isSelected)
                    } else {
                        null
                    },
                    modifier = Modifier
                        .weight(1f)
                        .floatingPressScale(dayInteraction, pressedScale = 0.96f)
                        .glassSpecularHighlight(
                            cornerRadius = 14.dp,
                            glowActive = isSelected || dayPressed,
                        )
                        .minimumInteractiveComponentSize()
                        .clickable(
                            interactionSource = dayInteraction,
                            indication = LocalIndication.current,
                            onClick = { onSelect(day) },
                        )
                        .testTag("day_tab_${day.name.lowercase()}"),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                    ) {
                        Text(
                            text = day.localizedLabel(s),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = DateKeys.shortLabel(
                                DateKeys.keyForOffset(day.offsetDays),
                                s.language.code,
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = contentColor.copy(alpha = 0.78f),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TaskRowCard(
    task: TaskItem,
    isOwner: Boolean,
    showCategoryChip: Boolean = true,
    onSetStatus: (TaskStatus) -> Unit,
    onDelete: () -> Unit,
    onEdit: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val s = appStrings()
    val glass = glassStyle()
    val status = task.parsedStatus
    val category = task.parsedCategory
    val accent = categoryAccentColor(category)
    val isCompleted = status == TaskStatus.COMPLETED
    val isMissed = status == TaskStatus.MISSED
    val isAlarm = task.parsedReminderType == ReminderType.ALARM
    val showOwnerActions = isOwner && status != TaskStatus.PENDING_APPROVAL && status != TaskStatus.REJECTED

    val borderColor = when (status) {
        TaskStatus.COMPLETED -> SuccessGreen.copy(alpha = 0.40f)
        TaskStatus.MISSED -> MissedRed.copy(alpha = 0.40f)
        TaskStatus.PENDING_APPROVAL -> PendingAmber.copy(alpha = 0.55f)
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
    }

    val chipsContent: @Composable () -> Unit = {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (showCategoryChip) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = categoryContainerColor(category),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    ) {
                        Icon(
                            imageVector = categoryIcon(category),
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(12.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = category.localizedLabel(s),
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            if (task.minutesInt > 0) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    Text(
                        text = "${task.minutesInt} ${s.minutesShort}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (isAlarm) {
                    PendingAmberContainer.copy(alpha = 0.8f)
                } else {
                    MaterialTheme.colorScheme.surfaceContainerLow
                },
                border = if (isAlarm) {
                    BorderStroke(1.dp, PendingAmber.copy(alpha = 0.35f))
                } else {
                    null
                },
                modifier = Modifier.testTag("task_reminder_badge_${task.id}"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                ) {
                    Icon(
                        imageVector = if (isAlarm) Icons.Rounded.Alarm else Icons.Rounded.Notifications,
                        contentDescription = if (isAlarm) s.cdReminderAlarm else s.cdReminderNotification,
                        tint = if (isAlarm) PendingAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(13.dp),
                    )
                    if (!task.reminderTime.isNullOrBlank()) {
                        Text(
                            text = ReminderTimeHelper.formatDisplay(
                                raw = task.reminderTime,
                                isEnglish = s.language == AppLanguage.ENGLISH,
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isAlarm) PendingAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (isAlarm) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    }
                }
            }

            if (task.createdByUid != task.ownerUid) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = PendingAmberContainer,
                ) {
                    Text(
                        text = if (isOwner) s.sentByUser(task.createdByName) else status.localizedLabel(s),
                        style = MaterialTheme.typography.labelSmall,
                        color = PendingAmber,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                }
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLowest),
        border = if (status == TaskStatus.PENDING && glass.enabled) {
            glass.border()
        } else {
            BorderStroke(1.dp, borderColor)
        },
        tonalElevation = if (glass.enabled) 0.dp else 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .glassSpecularHighlight(
                cornerRadius = 20.dp,
                glowActive = isCompleted || status == TaskStatus.PENDING_APPROVAL,
                accentColor = when (status) {
                    TaskStatus.COMPLETED -> SuccessGreen
                    TaskStatus.PENDING_APPROVAL -> PendingAmber
                    else -> accent
                },
            )
            .testTag("task_item_card_${task.id}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (showOwnerActions) {
                    val checkInteraction = remember { MutableInteractionSource() }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .floatingPressScale(checkInteraction, pressedScale = 0.90f)
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .clickable(
                                interactionSource = checkInteraction,
                                indication = LocalIndication.current,
                                onClick = {
                                    onSetStatus(if (isCompleted) TaskStatus.PENDING else TaskStatus.COMPLETED)
                                },
                            )
                            .testTag("task_check_${task.id}"),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (isCompleted) SuccessGreen else Color.Transparent,
                            border = BorderStroke(
                                width = 2.dp,
                                color = if (isCompleted) SuccessGreen else accent.copy(alpha = 0.65f),
                            ),
                            modifier = Modifier.size(26.dp),
                        ) {
                            if (isCompleted) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = s.markDone,
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }
                } else {
                    val badgeBg = when (status) {
                        TaskStatus.COMPLETED -> SuccessGreenContainer
                        TaskStatus.MISSED -> MissedRedContainer
                        TaskStatus.PENDING_APPROVAL -> PendingAmberContainer
                        TaskStatus.REJECTED -> MissedRedContainer
                        TaskStatus.PENDING -> categoryContainerColor(category)
                    }
                    val badgeTint = when (status) {
                        TaskStatus.COMPLETED -> SuccessGreen
                        TaskStatus.MISSED -> MissedRed
                        TaskStatus.PENDING_APPROVAL -> PendingAmber
                        TaskStatus.REJECTED -> MissedRed
                        TaskStatus.PENDING -> accent
                    }
                    val badgeIcon = when (status) {
                        TaskStatus.COMPLETED -> Icons.Rounded.Check
                        TaskStatus.MISSED, TaskStatus.REJECTED -> Icons.Rounded.Close
                        TaskStatus.PENDING_APPROVAL -> Icons.Rounded.Schedule
                        TaskStatus.PENDING -> categoryIcon(category)
                    }
                    Surface(
                        shape = CircleShape,
                        color = badgeBg,
                        modifier = Modifier
                            .padding(horizontal = 8.dp)
                            .size(34.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = badgeIcon,
                                contentDescription = status.localizedLabel(s),
                                tint = badgeTint,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp),
                ) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isCompleted || isMissed) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )

                    if (!task.notes.isNullOrBlank()) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = task.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    if (!showOwnerActions) {
                        Spacer(Modifier.height(6.dp))
                        chipsContent()
                    }

                    if (isMissed && !task.missedReason.isNullOrBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MissedRedContainer.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, MissedRed.copy(alpha = 0.25f)),
                            modifier = Modifier.testTag("task_missed_reason_${task.id}"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = MissedRed,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = "${s.missedReasonTagPrefix} ${task.missedReason}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MissedRed,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            if (showOwnerActions) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        chipsContent()
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (onEdit != null) {
                            IconButton(
                                onClick = onEdit,
                                modifier = Modifier.testTag("task_edit_${task.id}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = s.editTaskCd,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                onSetStatus(if (isMissed) TaskStatus.PENDING else TaskStatus.MISSED)
                            },
                            modifier = Modifier.testTag("task_miss_${task.id}"),
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (isMissed) MissedRed else MissedRedContainer.copy(alpha = 0.7f),
                                modifier = Modifier.size(28.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = s.markMissed,
                                        tint = if (isMissed) Color.White else MissedRed,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("task_delete_${task.id}"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = s.deleteTask,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PartnerApprovalCard(
    task: TaskItem,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = appStrings()
    val glass = glassStyle()
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = glass.tintedCardFill(PendingAmberContainer),
        border = BorderStroke(1.dp, PendingAmber.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
            .glassSpecularHighlight(
                cornerRadius = 22.dp,
                glowActive = true,
                accentColor = PendingAmber,
            )
            .testTag("partner_approval_card_${task.id}"),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = PendingAmber,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = s.partnerSentTaskTitle(task.createdByName.ifBlank { s.defaultPartnerName }),
                    style = MaterialTheme.typography.labelLarge,
                    color = PendingAmber,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = task.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
            )
            if (!task.notes.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = task.notes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "${task.parsedCategory.localizedLabel(s)} • ${DateKeys.shortLabel(task.dateKey, s.language.code)}" +
                    if (task.minutesInt > 0) " • ${task.minutesInt} ${s.minutesShort}" else "",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDecline,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MissedRed.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("decline_partner_task_${task.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        tint = MissedRed,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(s.decline, color = MissedRed)
                }
                Button(
                    onClick = onAccept,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("accept_partner_task_${task.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(s.accept, color = Color.White)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddTaskSheet(
    initialCategory: TaskCategory,
    initialDay: DayFilter,
    editingTask: TaskItem? = null,
    onDismiss: () -> Unit,
    onSubmit: (
        title: String,
        notes: String,
        category: TaskCategory,
        dateKey: String,
        targetMinutes: Int,
        reminderType: ReminderType,
        reminderTime: String?,
    ) -> Unit,
) {
    val s = appStrings()
    val glass = glassStyle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isEditing = editingTask != null

    val initialDayFromTask = remember(editingTask?.dateKey, initialDay) {
        if (editingTask == null) {
            initialDay
        } else {
            DayFilter.entries.firstOrNull {
                DateKeys.keyForOffset(it.offsetDays) == editingTask.dateKey
            } ?: initialDay
        }
    }

    var title by remember(editingTask?.id) { mutableStateOf(editingTask?.title.orEmpty()) }
    var notes by remember(editingTask?.id) { mutableStateOf(editingTask?.notes.orEmpty()) }
    var category by remember(editingTask?.id, initialCategory) {
        mutableStateOf(editingTask?.parsedCategory ?: initialCategory)
    }
    var selectedDay by remember(editingTask?.id, initialDay) { mutableStateOf(initialDayFromTask) }
    var dayChanged by remember(editingTask?.id) { mutableStateOf(false) }
    var minutesText by remember(editingTask?.id, initialCategory) {
        mutableStateOf(
            when {
                editingTask != null && editingTask.minutesInt > 0 -> editingTask.minutesInt.toString()
                editingTask != null -> ""
                initialCategory == TaskCategory.GENERAL -> ""
                else -> "30"
            }
        )
    }
    var reminderType by remember(editingTask?.id) {
        mutableStateOf(editingTask?.parsedReminderType ?: ReminderType.NOTIFICATION)
    }
    var reminderTime by remember(editingTask?.id) {
        mutableStateOf(editingTask?.reminderTime?.takeIf { it.isNotBlank() })
    }
    var showTimePicker by remember { mutableStateOf(false) }
    var canScheduleExact by remember {
        mutableStateOf(TaskAlarmScheduler.canScheduleExactAlarms(context))
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = {},
    )

    // Refresh exact alarm permission status when returning from system Settings.
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                canScheduleExact = TaskAlarmScheduler.canScheduleExactAlarms(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val requestNotifIfNeeded: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !NotificationHelper.hasNotificationPermission(context)
        ) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    if (showTimePicker) {
        val existingParsed = reminderTime?.let { ReminderTimeHelper.parse(it) }
        val defaultHour = existingParsed?.first ?: ((Calendar.getInstance().get(Calendar.HOUR_OF_DAY) + 1) % 24)
        val defaultMinute = existingParsed?.second ?: 0
        val timePickerState = rememberTimePickerState(
            initialHour = defaultHour,
            initialMinute = defaultMinute,
            is24Hour = false,
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            containerColor = glass.dialogFill(MaterialTheme.colorScheme.surfaceContainerLowest),
            title = {
                Text(
                    text = s.taskReminderTimeLabel,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    TimePicker(state = timePickerState)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        reminderTime = ReminderTimeHelper.formatKey(
                            hour = timePickerState.hour,
                            minute = timePickerState.minute,
                        )
                        requestNotifIfNeeded()
                        showTimePicker = false
                    },
                    modifier = Modifier.testTag("task_reminder_time_confirm"),
                ) {
                    Text(s.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(s.cancel)
                }
            },
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = glass.dialogFill(MaterialTheme.colorScheme.surfaceContainerLowest),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = if (isEditing) s.editTaskTitle else s.newTaskTitle,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )

            OutlinedTextField(
                value = title,
                onValueChange = { if (it.length <= 140) title = it },
                label = { Text(s.taskNameLabel) },
                placeholder = { Text(s.taskNamePlaceholder) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_task_title_input"),
            )

            OutlinedTextField(
                value = notes,
                onValueChange = { if (it.length <= 400) notes = it },
                label = { Text(s.taskNotesLabel) },
                placeholder = { Text(s.taskNotesPlaceholder) },
                minLines = 2,
                maxLines = 3,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_task_notes_input"),
            )

            Text(s.chooseCategory, style = MaterialTheme.typography.labelLarge)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                TaskCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat.localizedLabel(s)) },
                        leadingIcon = {
                            Icon(
                                imageVector = categoryIcon(cat),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        modifier = Modifier.testTag("cat_chip_${cat.name.lowercase()}"),
                    )
                }
            }

            Text(s.chooseDay, style = MaterialTheme.typography.labelLarge)
            DaySwitcherRow(
                selectedDay = selectedDay,
                onSelect = {
                    selectedDay = it
                    dayChanged = true
                },
            )

            OutlinedTextField(
                value = minutesText,
                onValueChange = { raw ->
                    minutesText = raw.filter { it.isDigit() }.take(3)
                },
                label = { Text(s.targetMinutesLabel) },
                placeholder = { Text(s.targetMinutesPlaceholder) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_task_minutes_input"),
            )

            Text(s.reminderTypeLabel, style = MaterialTheme.typography.labelLarge)
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                val notifSelected = reminderType == ReminderType.NOTIFICATION
                val alarmSelected = reminderType == ReminderType.ALARM
                val notifInteraction = remember { MutableInteractionSource() }
                val alarmInteraction = remember { MutableInteractionSource() }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (notifSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLow)
                    },
                    border = if (notifSelected) {
                        BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                    } else {
                        glass.border() ?: BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .floatingPressScale(notifInteraction, pressedScale = 0.96f)
                        .glassSpecularHighlight(
                            cornerRadius = 16.dp,
                            glowActive = notifSelected,
                        )
                        .minimumInteractiveComponentSize()
                        .clickable(
                            interactionSource = notifInteraction,
                            indication = LocalIndication.current,
                            onClick = { reminderType = ReminderType.NOTIFICATION },
                        )
                        .testTag("reminder_type_notification"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = s.cdReminderNotification,
                            tint = if (notifSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = s.reminderTypeNotification,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (notifSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (notifSelected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (alarmSelected) {
                        PendingAmberContainer
                    } else {
                        glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLow)
                    },
                    border = if (alarmSelected) {
                        BorderStroke(1.5.dp, PendingAmber)
                    } else {
                        glass.border() ?: BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .floatingPressScale(alarmInteraction, pressedScale = 0.96f)
                        .glassSpecularHighlight(
                            cornerRadius = 16.dp,
                            glowActive = alarmSelected,
                            accentColor = PendingAmber,
                        )
                        .minimumInteractiveComponentSize()
                        .clickable(
                            interactionSource = alarmInteraction,
                            indication = LocalIndication.current,
                            onClick = {
                                reminderType = ReminderType.ALARM
                                canScheduleExact = TaskAlarmScheduler.canScheduleExactAlarms(context)
                                requestNotifIfNeeded()
                                if (reminderTime == null) {
                                    val nextHour = (Calendar.getInstance().get(Calendar.HOUR_OF_DAY) + 1) % 24
                                    reminderTime = ReminderTimeHelper.formatKey(nextHour, 0)
                                }
                            },
                        )
                        .testTag("reminder_type_alarm"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Alarm,
                            contentDescription = s.cdReminderAlarm,
                            tint = if (alarmSelected) {
                                PendingAmber
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = s.reminderTypeAlarm,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (alarmSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (alarmSelected) {
                                PendingAmber
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // Alert time row (available for both Notification Only and Alarm)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                val timeInteraction = remember { MutableInteractionSource() }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLow),
                    border = glass.border() ?: BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .weight(1f)
                        .floatingPressScale(timeInteraction, pressedScale = 0.98f)
                        .minimumInteractiveComponentSize()
                        .clickable(
                            interactionSource = timeInteraction,
                            indication = LocalIndication.current,
                            onClick = { showTimePicker = true },
                        )
                        .testTag("task_reminder_time_button"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    ) {
                        Icon(
                            imageVector = if (reminderType == ReminderType.ALARM) Icons.Rounded.Alarm else Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = if (reminderType == ReminderType.ALARM) PendingAmber else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.taskReminderTimeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = if (reminderTime != null) {
                                    ReminderTimeHelper.formatDisplay(
                                        raw = reminderTime!!,
                                        isEnglish = s.language == AppLanguage.ENGLISH,
                                    )
                                } else {
                                    s.taskReminderTimePlaceholder
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (reminderTime != null) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (reminderTime != null) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                    }
                }
                if (reminderTime != null) {
                    IconButton(
                        onClick = { reminderTime = null },
                        modifier = Modifier.testTag("task_reminder_time_clear"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = s.taskReminderTimeClearCd,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (reminderType == ReminderType.ALARM && !canScheduleExact) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = glass.tintedCardFill(PendingAmberContainer),
                    border = BorderStroke(1.dp, PendingAmber.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("exact_alarm_permission_card"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Alarm,
                            contentDescription = null,
                            tint = PendingAmber,
                            modifier = Modifier.size(22.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.exactAlarmPermissionTitle,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = s.exactAlarmPermissionSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        TextButton(
                            onClick = { TaskAlarmScheduler.openExactAlarmSettings(context) },
                            modifier = Modifier.testTag("allow_exact_alarm_button"),
                        ) {
                            Text(
                                text = s.exactAlarmAllowBtn,
                                color = PendingAmber,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val mins = minutesText.toIntOrNull()?.coerceIn(0, 600) ?: 0
                    val targetDateKey = if (editingTask != null && !dayChanged) {
                        editingTask.dateKey
                    } else {
                        DateKeys.keyForOffset(selectedDay.offsetDays)
                    }
                    if (reminderType == ReminderType.ALARM || reminderTime != null) {
                        requestNotifIfNeeded()
                    }
                    onSubmit(
                        title.trim(),
                        notes.trim(),
                        category,
                        targetDateKey,
                        mins,
                        reminderType,
                        reminderTime,
                    )
                    onDismiss()
                },
                enabled = title.trim().isNotEmpty(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_task_button"),
            ) {
                Icon(
                    imageVector = if (isEditing) Icons.Rounded.Check else Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isEditing) s.updateTaskButton else s.saveTaskButton,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MissedReasonDialog(
    taskTitle: String,
    onSaveReason: (String) -> Unit,
    onSkip: () -> Unit,
    onDismiss: () -> Unit,
) {
    val s = appStrings()
    val glass = glassStyle()
    var selectedPreset by remember { mutableStateOf<String?>(null) }
    var customReason by remember { mutableStateOf("") }
    val activeReason = customReason.trim().ifBlank { selectedPreset.orEmpty() }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = glass.dialogFill(MaterialTheme.colorScheme.surfaceContainerLowest),
            border = glass.border() ?: BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
            tonalElevation = if (glass.enabled) 0.dp else 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .glassSpecularHighlight(
                    cornerRadius = 28.dp,
                    glowActive = true,
                    accentColor = MissedRed,
                )
                .testTag("missed_reason_dialog"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MissedRedContainer,
                        modifier = Modifier.size(36.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = null,
                                tint = MissedRed,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.missedReasonDialogTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = s.missedReasonDialogSubtitle(taskTitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    s.missedReasonPresets.forEachIndexed { index, preset ->
                        val isSelected = selectedPreset == preset && customReason.isBlank()
                        val chipInteraction = remember { MutableInteractionSource() }
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                if (isSelected) {
                                    selectedPreset = null
                                } else {
                                    selectedPreset = preset
                                    customReason = ""
                                }
                            },
                            interactionSource = chipInteraction,
                            label = {
                                Text(
                                    text = preset,
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            },
                            modifier = Modifier
                                .floatingPressScale(chipInteraction, pressedScale = 0.96f)
                                .testTag("missed_reason_chip_$index"),
                        )
                    }
                }

                OutlinedTextField(
                    value = customReason,
                    onValueChange = { value ->
                        if (value.length <= 160) {
                            customReason = value
                            if (value.isNotBlank()) selectedPreset = null
                        }
                    },
                    label = { Text(s.missedReasonCustomLabel) },
                    placeholder = { Text(s.missedReasonCustomPlaceholder) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("missed_reason_custom_input"),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(
                        onClick = onSkip,
                        modifier = Modifier.testTag("missed_reason_skip_button"),
                    ) {
                        Text(s.missedReasonSkipBtn)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { onSaveReason(activeReason) },
                        enabled = activeReason.isNotBlank(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier.testTag("missed_reason_save_button"),
                    ) {
                        Text(s.missedReasonSaveBtn, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}


@Composable
fun InlineGoogleSignInButton(
    testTag: String,
    credentialManager: CredentialManager? = null,
    enabled: Boolean = true,
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = appStrings()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val cm = remember(context, credentialManager) {
        credentialManager ?: safeCreateCredentialManager(context)
    }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (!errorMessage.isNullOrBlank()) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = errorMessage.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(10.dp),
                )
            }
        }

        Button(
            onClick = {
                errorMessage = null
                isLoading = true
                onGoogleSignInClicked(
                    context = context,
                    credentialManager = cm,
                    scope = scope,
                    onAuthSuccess = {
                        isLoading = false
                        onAuthSuccess()
                    },
                    onAuthError = { msg ->
                        isLoading = false
                        errorMessage = msg
                    },
                    onAuthCancelled = {
                        isLoading = false
                    },
                )
            },
            enabled = enabled && !isLoading,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag(testTag),
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp,
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = s.signingIn,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            } else {
                Surface(
                    color = MaterialTheme.colorScheme.onPrimary,
                    shape = CircleShape,
                    modifier = Modifier.size(24.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "G",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = s.signInGoogle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsProfileSheet(
    profile: UserProfile?,
    currentLanguage: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    isOfflineGuest: Boolean = false,
    canExitToSignIn: Boolean = true,
    isBusy: Boolean = false,
    credentialManager: CredentialManager? = null,
    onGoogleSignInSuccess: () -> Unit = {},
    onDismiss: () -> Unit,
    onSaveProfile: (displayName: String, age: Int?, gender: String?, photoBase64: String?) -> Unit,
    onUpdateReminder: (enabled: Boolean, times: List<String>) -> Unit,
    onSignOut: () -> Unit,
) {
    val s = appStrings()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isEn = s.language == AppLanguage.ENGLISH
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember(profile?.displayName) { mutableStateOf(profile?.displayName.orEmpty()) }
    var ageText by remember(profile?.age) { mutableStateOf(profile?.age?.toString().orEmpty()) }
    var selectedGender by remember(profile?.gender) { mutableStateOf(profile?.parsedGender) }
    var photoBase64 by remember(profile?.photoBase64) { mutableStateOf(profile?.photoBase64) }
    var isProcessingPhoto by remember { mutableStateOf(false) }
    var photoError by remember { mutableStateOf<String?>(null) }
    var ageError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            photoError = null
            isProcessingPhoto = true
            scope.launch {
                ProfilePhotoHelper.encodeUriToBase64(context, uri)
                    .onSuccess { encoded ->
                        photoBase64 = encoded
                    }
                    .onFailure {
                        photoError = s.profilePhotoError
                    }
                isProcessingPhoto = false
            }
        }
    }

    var reminderEnabled by remember(profile?.reminderEnabled) { mutableStateOf(profile?.reminderEnabled ?: true) }
    val initialTimes = remember(profile?.reminderTimes, profile?.reminderHour, profile?.reminderMinute) {
        profile?.effectiveReminderTimes() ?: listOf("12:00", "20:00")
    }
    var selectedTimes by remember(initialTimes) { mutableStateOf(initialTimes) }
    var reminderHintError by remember { mutableStateOf<String?>(null) }
    var showTimePickerDialog by remember { mutableStateOf(false) }

    if (showTimePickerDialog) {
        val pickerState = rememberTimePickerState(
            initialHour = 16,
            initialMinute = 0,
            is24Hour = false,
        )
        AlertDialog(
            onDismissRequest = { showTimePickerDialog = false },
            title = {
                Text(
                    text = s.reminderTimePickerTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    TimePicker(state = pickerState)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showTimePickerDialog = false },
                    modifier = Modifier.testTag("reminder_picker_cancel"),
                ) {
                    Text(s.cancel)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val key = ReminderTimeHelper.formatKey(pickerState.hour, pickerState.minute)
                        when {
                            key in selectedTimes -> {
                                reminderHintError = s.reminderAlreadyAdded
                            }
                            selectedTimes.size >= ReminderTimeHelper.MAX_REMINDERS -> {
                                reminderHintError = s.reminderMaxLimitWarning
                            }
                            else -> {
                                val updated = (selectedTimes + key).sorted()
                                selectedTimes = updated
                                reminderHintError = null
                                onUpdateReminder(reminderEnabled, updated)
                            }
                        }
                        showTimePickerDialog = false
                    },
                    modifier = Modifier.testTag("reminder_picker_confirm"),
                ) {
                    Text(s.reminderConfirmAdd)
                }
            },
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = s.settingsTitle,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )

            // Prominent Language Switcher section
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_language_card"),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = s.languageTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = s.languageSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        AppLanguage.entries.forEach { lang ->
                            val selected = currentLanguage == lang
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLowest
                                },
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    },
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clickable { onLanguageChange(lang) }
                                    .testTag("settings_lang_${lang.code}"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(Modifier.width(6.dp))
                                    }
                                    Text(
                                        text = lang.nativeLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (selected) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (isOfflineGuest) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_cloud_sign_in_card"),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = s.guestSettingsSignInTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = s.guestSettingsSignInSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (canExitToSignIn) {
                            InlineGoogleSignInButton(
                                testTag = "settings_google_sign_in_button",
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    onDismiss()
                                    onGoogleSignInSuccess()
                                },
                            )
                        } else {
                            Text(
                                text = s.guestConfigUnavailableNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Clean User Profile card (DP + Full Name + Read-only Email + Optional Age & Gender)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_user_profile_card"),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = s.profileSectionTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            UserAvatar(
                                name = name.ifBlank { profile?.displayName.orEmpty() },
                                photoBase64 = photoBase64,
                                photoUrl = if (photoBase64 == null) profile?.photoUrl else null,
                                size = 72.dp,
                            )
                            if (isProcessingPhoto) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(28.dp),
                                    strokeWidth = 2.5.dp,
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        photoPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                        )
                                    },
                                    enabled = !isProcessingPhoto && !isBusy,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.testTag("settings_pick_photo_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AddAPhoto,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (photoBase64.isNullOrBlank()) {
                                            s.profilePhotoChooseBtn
                                        } else {
                                            s.profilePhotoChangeBtn
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }

                                if (!photoBase64.isNullOrBlank()) {
                                    TextButton(
                                        onClick = {
                                            photoBase64 = null
                                            photoError = null
                                        },
                                        enabled = !isProcessingPhoto && !isBusy,
                                        modifier = Modifier.testTag("settings_remove_photo_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = s.profilePhotoRemoveBtn,
                                            color = MaterialTheme.colorScheme.error,
                                            style = MaterialTheme.typography.labelLarge,
                                        )
                                    }
                                }
                            }
                            Text(
                                text = when {
                                    isProcessingPhoto -> s.profilePhotoProcessing
                                    photoError != null -> photoError.orEmpty()
                                    else -> s.profilePhotoOptionalNote
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (photoError != null) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                    }

                    OutlinedTextField(
                        value = name,
                        onValueChange = { if (it.length <= 80) name = it },
                        label = { Text(s.profileFullNameLabel) },
                        leadingIcon = {
                            Icon(Icons.Rounded.Person, contentDescription = null)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_input"),
                    )

                    if (!profile?.email.isNullOrBlank()) {
                        OutlinedTextField(
                            value = profile?.email.orEmpty(),
                            onValueChange = {},
                            readOnly = true,
                            enabled = false,
                            label = { Text(s.profileEmailReadOnlyLabel) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Email, contentDescription = null)
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_email_field"),
                        )
                    }

                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { raw ->
                            ageText = raw.filter { it.isDigit() }.take(3)
                            ageError = null
                        },
                        label = { Text(s.profileAgeLabel) },
                        placeholder = { Text(s.profileAgePlaceholder) },
                        isError = ageError != null,
                        supportingText = ageError?.let { err -> { Text(err) } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_age_input"),
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = s.profileGenderLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            UserGender.entries.forEach { genderOption ->
                                val selected = selectedGender == genderOption
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        selectedGender = if (selected) null else genderOption
                                    },
                                    label = { Text(genderOption.localizedLabel(s)) },
                                    leadingIcon = if (selected) {
                                        {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    } else null,
                                    modifier = Modifier.testTag("profile_gender_${genderOption.raw.lowercase()}"),
                                )
                            }
                        }
                    }

                    val hasChanges = name.trim() != profile?.displayName.orEmpty().trim() ||
                        ageText.trim() != profile?.age?.toString().orEmpty() ||
                        selectedGender?.raw != profile?.gender ||
                        photoBase64 != profile?.photoBase64

                    Button(
                        onClick = {
                            val trimmedAge = ageText.trim()
                            val parsedAge = if (trimmedAge.isEmpty()) {
                                null
                            } else {
                                val num = trimmedAge.toIntOrNull()
                                if (num == null || num !in 5..120) {
                                    ageError = s.profileAgeInvalidError
                                    return@Button
                                }
                                num
                            }
                            onSaveProfile(
                                name.trim(),
                                parsedAge,
                                selectedGender?.raw,
                                photoBase64,
                            )
                        },
                        enabled = name.trim().isNotEmpty() && hasChanges && !isProcessingPhoto && !isBusy,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_profile_button"),
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Text(
                                text = s.profileSaveBtn,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = s.autoReminderTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = s.autoReminderSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = reminderEnabled,
                    onCheckedChange = {
                        reminderEnabled = it
                        reminderHintError = null
                        onUpdateReminder(it, selectedTimes)
                    },
                    modifier = Modifier.testTag("reminder_switch"),
                )
            }

            if (reminderEnabled) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_reminders_card"),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = s.reminderTimeTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = s.reminderTimesHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        // Active saved reminder times (removable)
                        Text(
                            text = s.reminderActiveTimesLabel(selectedTimes.size),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            selectedTimes.forEach { timeKey ->
                                InputChip(
                                    selected = true,
                                    onClick = {
                                        if (selectedTimes.size <= 1) {
                                            reminderHintError = s.reminderMinOneWarning
                                        } else {
                                            val updated = selectedTimes.filter { it != timeKey }
                                            selectedTimes = updated
                                            reminderHintError = null
                                            onUpdateReminder(reminderEnabled, updated)
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = ReminderTimeHelper.formatDisplay(timeKey, isEn),
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Schedule,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    },
                                    trailingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = s.reminderRemoveTimeCd,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    },
                                    colors = InputChipDefaults.inputChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        selectedLeadingIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTrailingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    ),
                                    modifier = Modifier.testTag("reminder_active_$timeKey"),
                                )
                            }
                        }

                        if (!reminderHintError.isNullOrBlank()) {
                            Text(
                                text = reminderHintError.orEmpty(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MissedRed,
                                fontWeight = FontWeight.Medium,
                            )
                        }

                        // Quick preset multi-select toggles (e.g. 9:00, 12:00, 4:00, 8:00)
                        Text(
                            text = s.reminderPresetsLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            s.reminderTimeSlots.forEach { (h, label) ->
                                val key = ReminderTimeHelper.formatKey(h, 0)
                                val isSelected = key in selectedTimes
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        if (isSelected) {
                                            if (selectedTimes.size <= 1) {
                                                reminderHintError = s.reminderMinOneWarning
                                            } else {
                                                val updated = selectedTimes.filter { it != key }
                                                selectedTimes = updated
                                                reminderHintError = null
                                                onUpdateReminder(reminderEnabled, updated)
                                            }
                                        } else {
                                            if (selectedTimes.size >= ReminderTimeHelper.MAX_REMINDERS) {
                                                reminderHintError = s.reminderMaxLimitWarning
                                            } else {
                                                val updated = (selectedTimes + key).sorted()
                                                selectedTimes = updated
                                                reminderHintError = null
                                                onUpdateReminder(reminderEnabled, updated)
                                            }
                                        }
                                    },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("reminder_preset_$h"),
                                )
                            }
                        }

                        // Custom exact time picker button
                        OutlinedButton(
                            onClick = {
                                if (selectedTimes.size >= ReminderTimeHelper.MAX_REMINDERS) {
                                    reminderHintError = s.reminderMaxLimitWarning
                                } else {
                                    reminderHintError = null
                                    showTimePickerDialog = true
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("reminder_add_custom_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(s.reminderAddCustomBtn, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            if (canExitToSignIn) {
                HorizontalDivider()

                TextButton(
                    onClick = {
                        onDismiss()
                        onSignOut()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sign_out_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Logout,
                        contentDescription = null,
                        tint = if (isOfflineGuest) MaterialTheme.colorScheme.primary else MissedRed,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isOfflineGuest) s.guestExitToSignInBtn else s.signOutBtn,
                        color = if (isOfflineGuest) MaterialTheme.colorScheme.primary else MissedRed,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}
