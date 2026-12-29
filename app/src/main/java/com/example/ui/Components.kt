package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.DateKeys
import com.example.data.DayFilter
import com.example.data.ReminderTimeHelper
import com.example.data.TaskCategory
import com.example.data.TaskItem
import com.example.data.TaskStatus
import com.example.data.UserProfile
import com.example.i18n.AppLanguage
import com.example.i18n.appStrings
import com.example.i18n.localizedLabel
import com.example.ui.theme.MissedRed
import com.example.ui.theme.MissedRedContainer
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PendingAmberContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer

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
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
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
                    tonalElevation = if (isSelected) 2.dp else 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clickable { onSelect(day) }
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

@Composable
fun TaskRowCard(
    task: TaskItem,
    isOwner: Boolean,
    showCategoryChip: Boolean = true,
    onSetStatus: (TaskStatus) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = appStrings()
    val status = task.parsedStatus
    val category = task.parsedCategory
    val accent = categoryAccentColor(category)
    val isCompleted = status == TaskStatus.COMPLETED
    val isMissed = status == TaskStatus.MISSED

    val borderColor = when (status) {
        TaskStatus.COMPLETED -> SuccessGreen.copy(alpha = 0.35f)
        TaskStatus.MISSED -> MissedRed.copy(alpha = 0.35f)
        TaskStatus.PENDING_APPROVAL -> PendingAmber.copy(alpha = 0.5f)
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("task_item_card_${task.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isOwner && status != TaskStatus.PENDING_APPROVAL && status != TaskStatus.REJECTED) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .clickable {
                            onSetStatus(if (isCompleted) TaskStatus.PENDING else TaskStatus.COMPLETED)
                        }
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

                Spacer(Modifier.height(6.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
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

            if (isOwner && status != TaskStatus.PENDING_APPROVAL && status != TaskStatus.REJECTED) {
                Row(verticalAlignment = Alignment.CenterVertically) {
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

@Composable
fun PartnerApprovalCard(
    task: TaskItem,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = appStrings()
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = PendingAmberContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, PendingAmber.copy(alpha = 0.45f)),
        modifier = modifier
            .fillMaxWidth()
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskSheet(
    initialCategory: TaskCategory,
    initialDay: DayFilter,
    onDismiss: () -> Unit,
    onSubmit: (title: String, notes: String, category: TaskCategory, dateKey: String, targetMinutes: Int) -> Unit,
) {
    val s = appStrings()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(initialCategory) }
    var selectedDay by remember { mutableStateOf(initialDay) }
    var minutesText by remember { mutableStateOf(if (initialCategory == TaskCategory.GENERAL) "" else "30") }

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
                text = s.newTaskTitle,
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
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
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
            DaySwitcherRow(selectedDay = selectedDay, onSelect = { selectedDay = it })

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

            Button(
                onClick = {
                    val mins = minutesText.toIntOrNull()?.coerceIn(0, 600) ?: 0
                    onSubmit(
                        title.trim(),
                        notes.trim(),
                        category,
                        DateKeys.keyForOffset(selectedDay.offsetDays),
                        mins,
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
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(s.saveTaskButton, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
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
    onDismiss: () -> Unit,
    onUpdateName: (String) -> Unit,
    onUpdateReminder: (enabled: Boolean, times: List<String>) -> Unit,
    onSignOut: () -> Unit,
) {
    val s = appStrings()
    val isEn = s.language == AppLanguage.ENGLISH
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember(profile?.displayName) { mutableStateOf(profile?.displayName.orEmpty()) }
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

            if (!profile?.email.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = profile?.email.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 80) name = it },
                label = { Text(s.yourNameLabel) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_name_input"),
            )

            Button(
                onClick = { onUpdateName(name) },
                enabled = name.trim().isNotEmpty() && name.trim() != profile?.displayName,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(s.saveNameBtn)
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
