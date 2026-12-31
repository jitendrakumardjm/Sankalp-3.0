package com.example.ui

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Button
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
import com.example.data.TaskInvite
import com.example.data.TaskItem
import com.example.data.TaskStatus
import com.example.i18n.appStrings
import com.example.i18n.localizedLabel
import com.example.ui.theme.MissedRed
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.glassSpecularHighlight
import com.example.ui.theme.glassStyle
import com.example.viewmodel.DataUiState

@Composable
fun TasksScreen(
    userId: String,
    tasksState: DataUiState<List<TaskItem>>,
    selectedDay: DayFilter,
    onSelectDay: (DayFilter) -> Unit,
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

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        when (tasksState) {
            is DataUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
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
                        .filter { it.ownerUid != userId && !it.jointGroupId.isNullOrBlank() }
                        .associate { it.jointGroupId!! to it.parsedStatus }
                }
                val pendingApprovals = remember(allTasks, userId) {
                    allTasks.filter {
                        it.ownerUid == userId && it.parsedStatus == TaskStatus.PENDING_APPROVAL
                    }
                }
                val dayTasks = remember(allTasks, userId, activeDateKey) {
                    allTasks.filter {
                        it.ownerUid == userId &&
                            it.parsedCategory == TaskCategory.GENERAL &&
                            it.dateKey == activeDateKey &&
                            it.parsedStatus != TaskStatus.PENDING_APPROVAL &&
                            it.parsedStatus != TaskStatus.REJECTED
                    }.sortedWith(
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
                    item(key = "day_switcher") {
                        DaySwitcherRow(selectedDay = selectedDay, onSelect = onSelectDay)
                    }

                    if (selectedDay == DayFilter.TODAY) {
                        item(key = "today_compact_summary") {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = glass.tintedCardFill(MaterialTheme.colorScheme.primaryContainer),
                                border = glass.border(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .glassSpecularHighlight(cornerRadius = 20.dp, glowActive = true)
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
                                        tint = MaterialTheme.colorScheme.primary,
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
                                color = glass.tintedCardFill(MaterialTheme.colorScheme.primaryContainer),
                                border = glass.border(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .glassSpecularHighlight(cornerRadius = 24.dp),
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
                                        accentColor = MaterialTheme.colorScheme.primary,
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

                    item(key = "list_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = s.tasksForDay(dayLabel),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "${completedCount}/${dayTasks.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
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
                                        imageVector = Icons.Rounded.CheckCircleOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(44.dp),
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = if (selectedDay == DayFilter.YESTERDAY) {
                                            s.yesterdayEmptyMessage
                                        } else {
                                            s.emptyDayTitle(dayLabel)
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
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.testTag("empty_add_task_button"),
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(s.addFirstTask)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        items(dayTasks, key = { it.id }) { task ->
                            TaskRowCard(
                                task = task,
                                isOwner = true,
                                showCategoryChip = true,
                                partnerJointStatus = task.jointGroupId?.let { partnerJointStatusMap[it] },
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
private fun CompactCounterCell(
    label: String,
    count: Int,
    tint: androidx.compose.ui.graphics.Color,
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
private fun MiniStatPill(label: String, count: String, tint: androidx.compose.ui.graphics.Color) {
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
