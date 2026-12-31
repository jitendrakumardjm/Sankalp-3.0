package com.example.ui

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.DateKeys
import com.example.data.DayFilter
import com.example.data.TaskCategory
import com.example.data.TaskItem
import com.example.data.TaskStatus
import com.example.i18n.appStrings
import com.example.i18n.localizedLabel
import com.example.ui.theme.floatingPressScale
import com.example.ui.theme.glassSpecularHighlight
import com.example.ui.theme.glassStyle
import com.example.viewmodel.DataUiState

@Composable
fun CategoryScreen(
    category: TaskCategory,
    userId: String,
    tasksState: DataUiState<List<TaskItem>>,
    selectedDay: DayFilter,
    onSelectDay: (DayFilter) -> Unit,
    onQuickAdd: (title: String, defaultMinutes: Int) -> Unit,
    onSetStatus: (String, TaskStatus) -> Unit,
    onDeleteTask: (String) -> Unit,
    onEditTask: (TaskItem) -> Unit = {},
    onUpdateReminderTime: (String, String) -> Unit = { _, _ -> },
    onOpenAddTask: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = appStrings()
    val glass = glassStyle()
    val accent = categoryAccentColor(category)
    val container = categoryContainerColor(category)
    val activeDateKey = DateKeys.keyForOffset(selectedDay.offsetDays)
    val catLabel = category.localizedLabel(s)
    val dayLabel = selectedDay.localizedLabel(s)

    val presets = when (category) {
        TaskCategory.WORKOUT -> s.workoutPresets
        TaskCategory.STUDY -> s.studyPresets
        TaskCategory.GENERAL -> s.generalPresets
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
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = tasksState.message,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            is DataUiState.Success -> {
                val partnerJointStatusMap = remember(tasksState.data, userId) {
                    tasksState.data
                        .filter { it.ownerUid != userId && !it.jointGroupId.isNullOrBlank() }
                        .associate { it.jointGroupId!! to it.parsedStatus }
                }
                val allCategoryTasks = remember(tasksState.data, userId, category) {
                    tasksState.data.filter {
                        it.ownerUid == userId &&
                            it.parsedCategory == category &&
                            it.parsedStatus != TaskStatus.PENDING_APPROVAL &&
                            it.parsedStatus != TaskStatus.REJECTED
                    }
                }
                val last21Set = remember { DateKeys.lastNDays(21).toSet() }
                val recentCatTasks = allCategoryTasks.filter { it.dateKey in last21Set }
                val recentCompleted = recentCatTasks.count { it.parsedStatus == TaskStatus.COMPLETED }
                val overallCatPercent = if (recentCatTasks.isEmpty()) 0 else (recentCompleted * 100) / recentCatTasks.size
                val completedMinutes = recentCatTasks
                    .filter { it.parsedStatus == TaskStatus.COMPLETED }
                    .sumOf { it.minutesInt }

                val dayTasks = remember(allCategoryTasks, activeDateKey) {
                    allCategoryTasks.filter { it.dateKey == activeDateKey }
                }
                val dayCompleted = dayTasks.count { it.parsedStatus == TaskStatus.COMPLETED }
                val dayMissed = dayTasks.count { it.parsedStatus == TaskStatus.MISSED }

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
                    item(key = "cat_hero") {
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
                                    percent = overallCatPercent,
                                    accentColor = accent,
                                    trackColor = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.75f),
                                    size = 86.dp,
                                    strokeWidth = 9.dp,
                                    label = s.days21Label,
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = categoryIcon(category),
                                            contentDescription = null,
                                            tint = accent,
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = s.categoryProgressTitle(catLabel),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                    Text(
                                        text = if (category == TaskCategory.WORKOUT) {
                                            s.workoutSessionsSummary(recentCompleted, recentCatTasks.size, completedMinutes)
                                        } else {
                                            s.studyGoalsSummary(recentCompleted, recentCatTasks.size, completedMinutes)
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = s.daySummaryLine(dayLabel, dayCompleted, dayMissed),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = accent,
                                    )
                                }
                            }
                        }
                    }

                    item(key = "cat_day_switcher") {
                        DaySwitcherRow(selectedDay = selectedDay, onSelect = onSelectDay)
                    }

                    if (selectedDay != DayFilter.YESTERDAY) {
                        item(key = "cat_presets") {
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
                                            onClick = { onQuickAdd(presetTitle, mins) },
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
                                                .testTag("quick_add_${category.name.lowercase()}_$mins"),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (dayTasks.isEmpty()) {
                        item(key = "cat_empty") {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 28.dp, horizontal = 20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Icon(
                                        imageVector = categoryIcon(category),
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(40.dp),
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = if (selectedDay == DayFilter.YESTERDAY) {
                                            s.yesterdayEmptyMessage
                                        } else {
                                            s.emptyCategoryTitle(dayLabel, catLabel)
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Center,
                                    )
                                    if (selectedDay != DayFilter.YESTERDAY) {
                                        Spacer(Modifier.height(12.dp))
                                        Button(
                                            onClick = onOpenAddTask,
                                            colors = ButtonDefaults.buttonColors(containerColor = accent),
                                            shape = RoundedCornerShape(14.dp),
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(s.addCategoryTask(catLabel))
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        itemsIndexed(dayTasks, key = { idx, it -> it.id.ifBlank { "cat_task_fallback_$idx" } }) { index, task ->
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
