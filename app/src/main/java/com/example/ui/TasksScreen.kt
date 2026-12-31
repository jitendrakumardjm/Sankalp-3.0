package com.example.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.DateKeys
import com.example.data.DayFilter
import com.example.data.TaskCategory
import com.example.data.TaskInvite
import com.example.data.TaskItem
import com.example.data.TaskStatus
import com.example.i18n.appStrings
import com.example.i18n.localizedLabel
import com.example.ui.theme.MissedRed
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.floatingPressScale
import com.example.ui.theme.glassSpecularHighlight
import com.example.ui.theme.glassStyle
import com.example.viewmodel.DataUiState

@Composable
fun TasksScreen(
    userId: String,
    tasksState: DataUiState<List<TaskItem>>,
    selectedCategory: TaskCategory = TaskCategory.GENERAL,
    onSelectCategory: (TaskCategory) -> Unit = {},
    selectedDay: DayFilter,
    onSelectDay: (DayFilter) -> Unit,
    onQuickAdd: (TaskCategory, String, Int) -> Unit = { _, _, _ -> },
    onSetStatus: (String, TaskStatus) -> Unit,
    onDeleteTask: (String) -> Unit,
    onEditTask: (TaskItem) -> Unit = {},
    onUpdateReminderTime: (String, String) -> Unit = { _, _ -> },
    onOpenAddTask: () -> Unit,
    incomingInvites: List<TaskInvite> = emptyList(),
    onAcceptInvite: (TaskInvite) -> Unit = {},
    onDeclineInvite: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val s = appStrings()
    val glass = glassStyle()
    val activeDateKey = DateKeys.keyForOffset(selectedDay.offsetDays)
    val dayLabel = selectedDay.localizedLabel(s)
    val catLabel = selectedCategory.localizedLabel(s)
    val accent = categoryAccentColor(selectedCategory)
    val container = categoryContainerColor(selectedCategory)
    val presets = when (selectedCategory) {
        TaskCategory.GENERAL -> s.generalPresets
        TaskCategory.STUDY -> s.studyPresets
        TaskCategory.WORKOUT -> s.workoutPresets
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        when (tasksState) {
            is DataUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = accent)
                }
            }

            is DataUiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = MissedRed,
                        modifier = Modifier.size(44.dp),
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = tasksState.message,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            is DataUiState.Success -> {
                val allTasks = tasksState.data
                val partnerJointStatusMap = remember(allTasks, userId) {
                    allTasks
                        .mapNotNull { task ->
                            if (task.ownerUid == userId) return@mapNotNull null
                            val groupId = task.jointGroupId?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                            groupId to task.parsedStatus
                        }
                        .toMap()
                }
                val pendingApprovals = remember(allTasks, userId) {
                    allTasks.filter {
                        it.ownerUid == userId && it.parsedStatus == TaskStatus.PENDING_APPROVAL
                    }.distinctBy { it.id.ifBlank { it.hashCode().toString() } }
                }
                val dayTasks = remember(allTasks, userId, selectedCategory, activeDateKey) {
                    allTasks.filter {
                        it.ownerUid == userId &&
                            it.parsedCategory == selectedCategory &&
                            it.dateKey == activeDateKey &&
                            it.parsedStatus != TaskStatus.PENDING_APPROVAL &&
                            it.parsedStatus != TaskStatus.REJECTED
                    }
                        .distinctBy { it.id.ifBlank { "${it.title}_${it.dateKey}_${it.hashCode()}" } }
                        .sortedWith(
                            compareBy<TaskItem> {
                                when (it.parsedStatus) {
                                    TaskStatus.PENDING -> 0
                                    TaskStatus.MISSED -> 1
                                    TaskStatus.COMPLETED -> 2
                                    else -> 3
                                }
                            }.thenBy { it.title.lowercase() }
                        )
                }

                val completedCount = dayTasks.count { it.parsedStatus == TaskStatus.COMPLETED }
                val missedCount = dayTasks.count { it.parsedStatus == TaskStatus.MISSED }
                val pendingCount = dayTasks.count { it.parsedStatus == TaskStatus.PENDING }
                val dayPercent = if (dayTasks.isEmpty()) 0 else (completedCount * 100) / dayTasks.size

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 640.dp),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 12.dp,
                        bottom = 104.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item(key = "category_subtabs") {
                        TaskCategorySubTabRow(
                            selectedCategory = selectedCategory,
                            onSelectCategory = onSelectCategory,
                        )
                    }

                    item(key = "subtab_day_divider") {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(
                                alpha = if (glass.isDark) 0.24f else 0.35f
                            ),
                            thickness = 1.dp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }

                    item(key = "day_switcher") {
                        DaySwitcherRow(selectedDay = selectedDay, onSelect = onSelectDay)
                    }

                    if (selectedDay == DayFilter.TODAY) {
                        item(key = "today_compact_summary") {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = glass.tintedCardFill(container),
                                border = glass.border(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .glassSpecularHighlight(
                                        cornerRadius = 20.dp,
                                        glowActive = true,
                                        accentColor = accent,
                                    )
                                    .testTag("today_summary_counter_bar"),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    CompactCounterCell(
                                        label = s.summaryTotalTasks,
                                        count = dayTasks.size,
                                        tint = accent,
                                        modifier = Modifier.weight(1f),
                                    )
                                    CompactCounterCell(
                                        label = s.summaryCompleted,
                                        count = completedCount,
                                        tint = SuccessGreen,
                                        modifier = Modifier.weight(1f),
                                    )
                                    CompactCounterCell(
                                        label = s.summaryPending,
                                        count = pendingCount,
                                        tint = PendingAmber,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    } else {
                        item(key = "summary_card") {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = glass.tintedCardFill(container),
                                border = glass.border(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .glassSpecularHighlight(
                                        cornerRadius = 24.dp,
                                        accentColor = accent,
                                    ),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                ) {
                                    CircularProgressRing(
                                        percent = dayPercent,
                                        accentColor = accent,
                                        trackColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.7f),
                                        size = 86.dp,
                                        strokeWidth = 9.dp,
                                        label = s.doneLabel,
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = s.goalForDay(dayLabel),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            MiniStatPill(s.doneCountLabel, "$completedCount", SuccessGreen)
                                            MiniStatPill(s.pendingCountLabel, "$pendingCount", PendingAmber)
                                            MiniStatPill(s.missedCountLabel, "$missedCount", MissedRed)
                                        }
                                        Text(
                                            text = if (dayTasks.isEmpty()) {
                                                if (selectedDay == DayFilter.YESTERDAY) s.yesterdayEmptyMessage else s.noTasksHint
                                            } else {
                                                s.totalTasksMeta(
                                                    dayTasks.size,
                                                    DateKeys.shortLabel(activeDateKey, s.language.code),
                                                )
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (incomingInvites.isNotEmpty()) {
                        item(key = "invites_header") {
                            Text(
                                text = s.incomingTaskInvitesHeader(incomingInvites.size),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                        items(incomingInvites, key = { "invite_${it.id}" }) { invite ->
                            IncomingTaskInviteCard(
                                invite = invite,
                                onAccept = { onAcceptInvite(invite) },
                                onDecline = { onDeclineInvite(invite.id) },
                            )
                        }
                    }

                    if (pendingApprovals.isNotEmpty()) {
                        item(key = "approvals_header") {
                            Text(
                                text = s.partnerSentHeader(pendingApprovals.size),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = PendingAmber,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                        items(pendingApprovals, key = { "approval_${it.id}" }) { task ->
                            PartnerApprovalCard(
                                task = task,
                                onAccept = { onSetStatus(task.id, TaskStatus.PENDING) },
                                onDecline = { onSetStatus(task.id, TaskStatus.REJECTED) },
                            )
                        }
                    }

                    if (selectedDay != DayFilter.YESTERDAY && presets.isNotEmpty()) {
                        item(key = "quick_add_presets_${selectedCategory.name}") {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = s.quickAddForDay(dayLabel),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    presets.forEach { (presetTitle, mins) ->
                                        val chipInteraction = remember { MutableInteractionSource() }
                                        AssistChip(
                                            onClick = { onQuickAdd(selectedCategory, presetTitle, mins) },
                                            interactionSource = chipInteraction,
                                            label = { Text("$presetTitle • ${mins}m") },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Rounded.Add,
                                                    contentDescription = null,
                                                    tint = accent,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            },
                                            modifier = Modifier
                                                .floatingPressScale(chipInteraction, pressedScale = 0.96f)
                                                .testTag("quick_add_${selectedCategory.name.lowercase()}_$mins"),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item(key = "list_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "$catLabel • ${s.tasksForDay(dayLabel)}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "${completedCount}/${dayTasks.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = accent,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    if (dayTasks.isEmpty()) {
                        item(key = "empty_tasks") {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLow),
                                border = glass.border(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .glassSpecularHighlight(cornerRadius = 24.dp),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 32.dp, horizontal = 20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Icon(
                                        imageVector = categoryIcon(selectedCategory),
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(44.dp),
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = when {
                                            selectedDay == DayFilter.YESTERDAY -> s.yesterdayEmptyMessage
                                            selectedCategory == TaskCategory.GENERAL -> s.emptyDayTitle(dayLabel)
                                            else -> s.emptyCategoryTitle(dayLabel, catLabel)
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Center,
                                    )
                                    if (selectedDay != DayFilter.YESTERDAY) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = s.emptyDaySubtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                        )
                                        Spacer(Modifier.height(14.dp))
                                        Button(
                                            onClick = onOpenAddTask,
                                            colors = ButtonDefaults.buttonColors(containerColor = accent),
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.testTag("empty_add_task_button"),
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                if (selectedCategory == TaskCategory.GENERAL) {
                                                    s.addFirstTask
                                                } else {
                                                    s.addCategoryTask(catLabel)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        itemsIndexed(dayTasks, key = { idx, it -> it.id.ifBlank { "task_fallback_$idx" } }) { index, task ->
                            TaskRowCard(
                                task = task,
                                isOwner = true,
                                showCategoryChip = false,
                                partnerJointStatus = task.jointGroupId?.let { partnerJointStatusMap[it] },
                                serialNumber = index + 1,
                                onSetStatus = { status -> onSetStatus(task.id, status) },
                                onDelete = { onDeleteTask(task.id) },
                                onEdit = { onEditTask(task) },
                                onUpdateReminderTime = { time -> onUpdateReminderTime(task.id, time) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskCategorySubTabRow(
    selectedCategory: TaskCategory,
    onSelectCategory: (TaskCategory) -> Unit,
) {
    val s = appStrings()
    val glass = glassStyle()
    val categories = remember {
        listOf(TaskCategory.GENERAL, TaskCategory.STUDY, TaskCategory.WORKOUT)
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLow),
        border = BorderStroke(
            width = 1.dp,
            color = if (glass.isDark) Color.White.copy(alpha = 0.14f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.48f),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .glassSpecularHighlight(cornerRadius = 20.dp, glowActive = true, accentColor = categoryAccentColor(selectedCategory)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(5.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            categories.forEach { category ->
                val selected = selectedCategory == category
                val accent = categoryAccentColor(category)
                val pillBg by animateColorAsState(
                    targetValue = if (selected) {
                        accent.copy(alpha = if (glass.isDark) 0.28f else 0.18f)
                    } else {
                        Color.Transparent
                    },
                    label = "subtab_bg_${category.name}",
                )
                val pillBorder by animateColorAsState(
                    targetValue = if (selected) {
                        accent.copy(alpha = if (glass.isDark) 0.78f else 0.55f)
                    } else {
                        Color.Transparent
                    },
                    label = "subtab_border_${category.name}",
                )
                val contentColor by animateColorAsState(
                    targetValue = if (selected) {
                        if (glass.isDark) Color.White else accent
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                    },
                    label = "subtab_fg_${category.name}",
                )
                val interaction = remember { MutableInteractionSource() }

                Surface(
                    shape = RoundedCornerShape(15.dp),
                    color = pillBg,
                    border = if (selected) BorderStroke(1.25.dp, pillBorder) else null,
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .floatingPressScale(interaction, pressedScale = 0.96f)
                        .clip(RoundedCornerShape(15.dp))
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                            onClick = { onSelectCategory(category) },
                        )
                        .testTag("subtab_${category.name.lowercase()}"),
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = categoryIcon(category),
                                contentDescription = category.localizedLabel(s),
                                tint = if (selected) accent else contentColor,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = category.localizedLabel(s),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = contentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 3.dp)
                                    .width(34.dp)
                                    .height(3.dp)
                                    .background(accent, RoundedCornerShape(999.dp)),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactCounterCell(
    label: String,
    count: Int,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
            maxLines = 1,
        )
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = tint,
        )
    }
}

@Composable
private fun MiniStatPill(label: String, count: String, tint: Color) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.85f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = count,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = tint,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
