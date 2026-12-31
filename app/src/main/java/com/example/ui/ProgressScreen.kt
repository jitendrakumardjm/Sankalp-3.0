package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.AiInsight
import com.example.data.CategoryProgressStats
import com.example.data.DailyProgressPoint
import com.example.data.DateKeys
import com.example.data.MissedReasonStat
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
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.floatingPressScale
import com.example.ui.theme.glassSpecularHighlight
import com.example.ui.theme.glassStyle
import com.example.viewmodel.AiUiState
import com.example.viewmodel.DashboardMetrics
import com.example.viewmodel.DataUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

enum class ProgressSubTab(
    val testTag: String,
) {
    TODAY("progress_subtab_today"),
    HISTORY("progress_subtab_history"),
    AI_SUMMARY("progress_subtab_ai"),
}

private fun utcMillisToDateKey(millis: Long): String {
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return fmt.format(Date(millis))
}

private fun dateKeyToUtcMillis(dateKey: String): Long? = try {
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    fmt.parse(dateKey)?.time
} catch (_: Exception) {
    null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(
    metrics: DashboardMetrics,
    aiInsightState: DataUiState<AiInsight?>,
    aiActionState: AiUiState,
    profile: UserProfile? = null,
    tasksState: DataUiState<List<TaskItem>>? = null,
    isOfflineGuest: Boolean = false,
    canSignInWithGoogle: Boolean = true,
    credentialManager: CredentialManager? = null,
    onGoogleSignInSuccess: () -> Unit = {},
    onGenerateAi: () -> Unit,
    onSubTabChanged: ((ProgressSubTab) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val s = appStrings()
    val glass = glassStyle()
    val todayKey = DateKeys.today()
    var activeSubTab by rememberSaveable { mutableStateOf(ProgressSubTab.TODAY) }
    androidx.compose.runtime.LaunchedEffect(activeSubTab) {
        onSubTabChanged?.invoke(activeSubTab)
    }
    var selectedDateKey by rememberSaveable { mutableStateOf(todayKey) }
    var showDatePicker by remember { mutableStateOf(false) }

    val allTasks = (tasksState as? DataUiState.Success)?.data.orEmpty()
    val isTodaySelected = selectedDateKey == todayKey
    val selectedDateLabel = remember(selectedDateKey, todayKey, s.language.code) {
        if (selectedDateKey == todayKey) {
            s.dateToday
        } else {
            DateKeys.shortLabel(selectedDateKey, s.language.code)
        }
    }
    val selectedDateShort = remember(selectedDateKey, s.language.code) {
        DateKeys.shortLabel(selectedDateKey, s.language.code)
    }

    val selectedDayTasks = remember(allTasks, profile?.userId, selectedDateKey) {
        allTasks.filter { task ->
            val ownerMatches = profile == null || task.ownerUid == profile.userId
            ownerMatches &&
                task.dateKey == selectedDateKey &&
                task.parsedStatus != TaskStatus.PENDING_APPROVAL &&
                task.parsedStatus != TaskStatus.REJECTED
        }.sortedWith(
            compareBy<TaskItem> {
                when (it.parsedStatus) {
                    TaskStatus.COMPLETED -> 0
                    TaskStatus.PENDING -> 1
                    TaskStatus.MISSED -> 2
                    else -> 3
                }
            }.thenBy { it.title.lowercase() }
        )
    }

    val dayFallback = remember(metrics.last21Days, selectedDateKey) {
        metrics.last21Days.firstOrNull { it.dateKey == selectedDateKey }
    }
    val hasTaskList = tasksState is DataUiState.Success
    val selDone = if (hasTaskList) {
        selectedDayTasks.count { it.parsedStatus == TaskStatus.COMPLETED }
    } else {
        dayFallback?.completed ?: 0
    }
    val selPending = if (hasTaskList) {
        selectedDayTasks.count { it.parsedStatus == TaskStatus.PENDING }
    } else {
        dayFallback?.let { (it.total - it.completed - it.missed).coerceAtLeast(0) } ?: 0
    }
    val selMissed = if (hasTaskList) {
        selectedDayTasks.count { it.parsedStatus == TaskStatus.MISSED }
    } else {
        dayFallback?.missed ?: 0
    }
    val selTotal = selDone + selPending + selMissed
    val selPct = if (selTotal == 0) 0 else (selDone * 100) / selTotal

    val selectedDayCategoryStats = remember(selectedDayTasks) {
        listOf(TaskCategory.GENERAL, TaskCategory.STUDY, TaskCategory.WORKOUT).map { cat ->
            val catTasks = selectedDayTasks.filter { it.parsedCategory == cat }
            val completed = catTasks.count { it.parsedStatus == TaskStatus.COMPLETED }
            val missed = catTasks.count { it.parsedStatus == TaskStatus.MISSED }
            val mins = catTasks.filter { it.parsedStatus == TaskStatus.COMPLETED }.sumOf { it.minutesInt }
            CategoryProgressStats(
                category = cat,
                total = catTasks.size,
                completed = completed,
                missed = missed,
                totalMinutesCompleted = mins,
            )
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = dateKeyToUtcMillis(selectedDateKey)
                ?: dateKeyToUtcMillis(todayKey),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            selectedDateKey = utcMillisToDateKey(millis)
                        }
                        showDatePicker = false
                    },
                    modifier = Modifier.testTag("progress_date_picker_confirm"),
                ) {
                    Text(s.progressDatePickerConfirm, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDatePicker = false },
                    modifier = Modifier.testTag("progress_date_picker_cancel"),
                ) {
                    Text(s.progressDatePickerCancel)
                }
            },
        ) {
            DatePicker(
                state = datePickerState,
                title = {
                    Text(
                        text = s.progressDatePickerTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp),
                    )
                },
            )
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "progress_subtabs") {
                ProgressSubTabBar(
                    selectedTab = activeSubTab,
                    onSelectTab = { activeSubTab = it },
                )
            }

            when (activeSubTab) {
                ProgressSubTab.TODAY -> {
                    item(key = "progress_date_bar") {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLow),
                            border = glass.border() ?: BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .glassSpecularHighlight(cornerRadius = 18.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = if (glass.isDark) 0.22f else 0.14f),
                                    modifier = Modifier.size(38.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.CalendarMonth,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = selectedDateLabel,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = selectedDateShort,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (!isTodaySelected) {
                                    TextButton(
                                        onClick = { selectedDateKey = todayKey },
                                        modifier = Modifier.testTag("progress_back_to_today_btn"),
                                    ) {
                                        Text(
                                            text = s.progressBackToToday,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                                Button(
                                    onClick = { showDatePicker = true },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("progress_pick_date_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarMonth,
                                        contentDescription = s.progressPickDateBtn,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = s.progressPickDateBtn,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }

                    item(key = "my_progress_today_card") {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = glass.tintedCardFill(MaterialTheme.colorScheme.primaryContainer),
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            border = glass.border() ?: BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .glassSpecularHighlight(
                                    cornerRadius = 22.dp,
                                    glowActive = true,
                                    accentColor = SuccessGreen,
                                )
                                .testTag("my_progress_today_card"),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    UserAvatar(
                                        name = profile?.displayName ?: s.appName,
                                        photoBase64 = profile?.photoBase64,
                                        photoUrl = profile?.photoUrl,
                                        size = 46.dp,
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Text(
                                            text = s.myDaySummaryTitle(selectedDateLabel),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = s.statsLine(selDone, selPending, selMissed),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    CircularProgressRing(
                                        percent = selPct,
                                        accentColor = SuccessGreen,
                                        size = 60.dp,
                                        strokeWidth = 6.dp,
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    ProgressMiniCounter(
                                        label = s.summaryTotalTasks,
                                        value = selTotal,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.weight(1f),
                                    )
                                    ProgressMiniCounter(
                                        label = s.doneCountLabel,
                                        value = selDone,
                                        tint = SuccessGreen,
                                        modifier = Modifier.weight(1f),
                                    )
                                    ProgressMiniCounter(
                                        label = s.pendingCountLabel,
                                        value = selPending,
                                        tint = PendingAmber,
                                        modifier = Modifier.weight(1f),
                                    )
                                    ProgressMiniCounter(
                                        label = s.missedCountLabel,
                                        value = selMissed,
                                        tint = MissedRed,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }

                    if (selectedDayTasks.isNotEmpty()) {
                        item(key = "selected_day_category_breakdown") {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLowest),
                                border = glass.border() ?: BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .glassSpecularHighlight(cornerRadius = 22.dp),
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Text(
                                        text = s.progressTodayBreakdownLabel,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    selectedDayCategoryStats.forEach { stat ->
                                        CategoryStatRow(stat = stat)
                                    }
                                }
                            }
                        }
                    }

                    item(key = "selected_day_tasks_header") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = s.progressTasksForDateTitle(selectedDateLabel),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "$selDone/$selTotal",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }

                    if (selectedDayTasks.isEmpty()) {
                        item(key = "selected_day_empty") {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLow),
                                border = glass.border() ?: BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 26.dp, horizontal = 20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarMonth,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                        modifier = Modifier.size(34.dp),
                                    )
                                    Text(
                                        text = s.progressNoTasksForDate(selectedDateShort),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    } else {
                        itemsIndexed(
                            items = selectedDayTasks,
                            key = { _, task -> "prog_task_${task.id}" },
                        ) { index, task ->
                            ProgressTaskSnapshotRow(
                                serialNumber = index + 1,
                                task = task,
                            )
                        }
                    }
                }

                ProgressSubTab.HISTORY -> {
                    item(key = "overall_hero") {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLowest),
                            tonalElevation = if (glass.enabled) 0.dp else 2.dp,
                            border = glass.border() ?: BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .glassSpecularHighlight(cornerRadius = 24.dp),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(18.dp),
                            ) {
                                CircularProgressRing(
                                    percent = metrics.overallPercent,
                                    accentColor = MaterialTheme.colorScheme.primary,
                                    size = 96.dp,
                                    strokeWidth = 10.dp,
                                    label = s.days21Label,
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = s.last3WeeksTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = s.last21Summary(metrics.completed21Days, metrics.total21Days, metrics.missed21Days),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.LocalFireDepartment,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.secondary,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Spacer(Modifier.width(5.dp))
                                            Text(
                                                text = s.streakLabel(metrics.streakDays),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item(key = "history_chart") {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = glass.border() ?: BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .glassSpecularHighlight(cornerRadius = 24.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = s.graph21Title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = s.dailyCompletionSubtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }

                                HistoryBarChart(
                                    points = metrics.last21Days,
                                    barColor = MaterialTheme.colorScheme.primary,
                                    emptyBarColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    missedBarColor = MissedRed.copy(alpha = 0.55f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(110.dp),
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = s.heatmapTitle,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = s.progressTapDateHint,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                HeatmapGrid(
                                    points = metrics.last21Days,
                                    onSelectDate = { pickedKey ->
                                        selectedDateKey = pickedKey
                                        activeSubTab = ProgressSubTab.TODAY
                                    },
                                )
                            }
                        }
                    }

                    item(key = "history_date_wise_breakdown") {
                        DateWiseHistoryCard(
                            points = metrics.last21Days,
                            todayKey = todayKey,
                            onSelectDate = { pickedKey ->
                                selectedDateKey = pickedKey
                                activeSubTab = ProgressSubTab.TODAY
                            },
                        )
                    }

                    item(key = "category_breakdown") {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLowest),
                            border = glass.border() ?: BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .glassSpecularHighlight(cornerRadius = 24.dp),
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Text(
                                    text = s.categoryBreakdownTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                metrics.categoryStats.forEach { stat ->
                                    CategoryStatRow(stat = stat)
                                }
                            }
                        }
                    }

                    item(key = "top_missed_reasons") {
                        MissedReasonsCard(
                            topReasons = metrics.topMissedReasons,
                            recentMissedTasks = metrics.recentMissedTasks,
                        )
                    }
                }

                ProgressSubTab.AI_SUMMARY -> {
                    item(key = "ai_snapshot_bar") {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = glass.tintedCardFill(MaterialTheme.colorScheme.secondaryContainer),
                            border = glass.border(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .glassSpecularHighlight(
                                    cornerRadius = 20.dp,
                                    glowActive = true,
                                    accentColor = MaterialTheme.colorScheme.secondary,
                                ),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = s.last3WeeksTitle,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = s.last21Summary(metrics.completed21Days, metrics.total21Days, metrics.missed21Days),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
                                    )
                                }
                                Text(
                                    text = "${metrics.overallPercent}%",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }

                    item(key = "ai_coach_card") {
                        AiCoachCard(
                            insightState = aiInsightState,
                            actionState = aiActionState,
                            isOfflineGuest = isOfflineGuest,
                            canSignInWithGoogle = canSignInWithGoogle,
                            credentialManager = credentialManager,
                            onGoogleSignInSuccess = onGoogleSignInSuccess,
                            onGenerate = onGenerateAi,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressSubTabBar(
    selectedTab: ProgressSubTab,
    onSelectTab: (ProgressSubTab) -> Unit,
) {
    val s = appStrings()
    val glass = glassStyle()

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLow),
        border = glass.border() ?: BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .glassSpecularHighlight(cornerRadius = 18.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProgressSubTab.entries.forEach { tab ->
                val selected = selectedTab == tab
                val accent = when (tab) {
                    ProgressSubTab.TODAY -> SuccessGreen
                    ProgressSubTab.HISTORY -> MaterialTheme.colorScheme.primary
                    ProgressSubTab.AI_SUMMARY -> MaterialTheme.colorScheme.secondary
                }
                val icon = when (tab) {
                    ProgressSubTab.TODAY -> Icons.Rounded.Today
                    ProgressSubTab.HISTORY -> Icons.Rounded.BarChart
                    ProgressSubTab.AI_SUMMARY -> Icons.Rounded.AutoAwesome
                }
                val label = when (tab) {
                    ProgressSubTab.TODAY -> s.progressSubTabToday
                    ProgressSubTab.HISTORY -> s.progressSubTabHistory
                    ProgressSubTab.AI_SUMMARY -> s.progressSubTabAi
                }
                val pillBg by animateColorAsState(
                    targetValue = if (selected) {
                        accent.copy(alpha = if (glass.isDark) 0.24f else 0.16f)
                    } else {
                        Color.Transparent
                    },
                    label = "prog_subtab_bg_${tab.name}",
                )
                val pillBorder by animateColorAsState(
                    targetValue = if (selected) {
                        accent.copy(alpha = if (glass.isDark) 0.65f else 0.45f)
                    } else {
                        Color.Transparent
                    },
                    label = "prog_subtab_border_${tab.name}",
                )
                val fgColor by animateColorAsState(
                    targetValue = if (selected) {
                        if (glass.isDark) Color.White else accent
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    label = "prog_subtab_fg_${tab.name}",
                )
                val interaction = remember { MutableInteractionSource() }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = pillBg,
                    border = if (selected) BorderStroke(1.dp, pillBorder) else null,
                    modifier = Modifier
                        .weight(1f)
                        .height(62.dp)
                        .floatingPressScale(interaction, pressedScale = 0.96f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                            onClick = { onSelectTab(tab) },
                        )
                        .testTag(tab.testTag),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = if (selected) accent else fgColor,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = fgColor,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressMiniCounter(
    label: String,
    value: Int,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    val glass = glassStyle()
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (glass.isDark) {
            Color.White.copy(alpha = 0.06f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.8f)
        },
        border = BorderStroke(0.75.dp, tint.copy(alpha = 0.25f)),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = tint,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ProgressTaskSnapshotRow(
    serialNumber: Int,
    task: TaskItem,
) {
    val s = appStrings()
    val glass = glassStyle()
    val status = task.parsedStatus
    val category = task.parsedCategory
    val catAccent = categoryAccentColor(category)
    val statusTint = when (status) {
        TaskStatus.COMPLETED -> SuccessGreen
        TaskStatus.MISSED -> MissedRed
        else -> PendingAmber
    }
    val statusIcon = when (status) {
        TaskStatus.COMPLETED -> Icons.Rounded.CheckCircle
        TaskStatus.MISSED -> Icons.Rounded.Cancel
        else -> Icons.Rounded.Schedule
    }
    val scheduledLabel = remember(task.reminderTime, task.reminderTimes, s.language) {
        task.effectiveReminderTimes()
            .firstOrNull()
            ?.let {
                ReminderTimeHelper.formatDisplay(
                    raw = it,
                    isEnglish = s.language == AppLanguage.ENGLISH,
                )
            }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (status == TaskStatus.COMPLETED) {
            SuccessGreen.copy(alpha = if (glass.isDark) 0.14f else 0.08f)
        } else {
            glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLowest)
        },
        border = BorderStroke(
            width = 1.dp,
            color = statusTint.copy(alpha = if (status == TaskStatus.COMPLETED) 0.45f else 0.25f),
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "$serialNumber.",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = category.localizedLabel(s),
                        style = MaterialTheme.typography.labelSmall,
                        color = catAccent,
                        fontWeight = FontWeight.SemiBold,
                    )
                    if (!scheduledLabel.isNullOrBlank()) {
                        Text(
                            text = "• $scheduledLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (status == TaskStatus.MISSED && !task.missedReason.isNullOrBlank()) {
                    Text(
                        text = task.missedReason.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MissedRed,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = statusTint.copy(alpha = if (glass.isDark) 0.22f else 0.14f),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = statusIcon,
                        contentDescription = status.localizedLabel(s),
                        tint = statusTint,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = if (status == TaskStatus.COMPLETED) s.taskDonePillLabel else status.localizedLabel(s),
                        style = MaterialTheme.typography.labelSmall,
                        color = statusTint,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun DateWiseHistoryCard(
    points: List<DailyProgressPoint>,
    todayKey: String,
    onSelectDate: (String) -> Unit,
) {
    val s = appStrings()
    val glass = glassStyle()
    val reversed = remember(points) { points.asReversed() }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLowest),
        border = glass.border() ?: BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .glassSpecularHighlight(cornerRadius = 24.dp)
            .testTag("date_wise_history_card"),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = s.progressDateWiseTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = s.progressDateWiseSubtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            reversed.forEach { pt ->
                val isToday = pt.dateKey == todayKey
                val label = if (isToday) {
                    "${s.dateToday} • ${DateKeys.shortLabel(pt.dateKey, s.language.code)}"
                } else {
                    DateKeys.shortLabel(pt.dateKey, s.language.code)
                }
                val accent = when {
                    pt.total == 0 -> MaterialTheme.colorScheme.outline
                    pt.percent >= 80 -> SuccessGreen
                    pt.percent >= 40 -> MaterialTheme.colorScheme.primary
                    pt.completed > 0 -> PendingAmber
                    else -> MissedRed
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (glass.isDark) {
                        Color.White.copy(alpha = if (isToday) 0.09f else 0.04f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    },
                    border = BorderStroke(
                        width = if (isToday) 1.dp else 0.6.dp,
                        color = if (isToday) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectDate(pt.dateKey) }
                        .testTag("history_date_row_${pt.dateKey}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = if (pt.total == 0) "—" else "${pt.completed}/${pt.total} • ${pt.percent}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = accent,
                                )
                            }
                            LinearProgressIndicator(
                                progress = { if (pt.total == 0) 0f else (pt.percent / 100f).coerceIn(0f, 1f) },
                                color = accent,
                                trackColor = accent.copy(alpha = 0.16f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = label,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryBarChart(
    points: List<DailyProgressPoint>,
    barColor: Color,
    emptyBarColor: Color,
    missedBarColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        if (points.isEmpty()) return@Canvas
        val count = points.size
        val gap = 4.dp.toPx()
        val barWidth = ((size.width - gap * (count - 1)) / count).coerceAtLeast(3f)
        val radius = CornerRadius(barWidth / 2f, barWidth / 2f)

        points.forEachIndexed { index, pt ->
            val x = index * (barWidth + gap)
            drawRoundRect(
                color = emptyBarColor,
                topLeft = Offset(x, 0f),
                size = Size(barWidth, size.height),
                cornerRadius = radius,
            )
            if (pt.total > 0) {
                val frac = (pt.percent / 100f).coerceIn(0f, 1f)
                val fillHeight = if (pt.completed > 0) {
                    (size.height * frac).coerceAtLeast(10f)
                } else {
                    10f
                }
                drawRoundRect(
                    color = if (pt.completed > 0) barColor else missedBarColor,
                    topLeft = Offset(x, size.height - fillHeight),
                    size = Size(barWidth, fillHeight),
                    cornerRadius = radius,
                )
            }
        }
    }
}

@Composable
private fun HeatmapGrid(
    points: List<DailyProgressPoint>,
    onSelectDate: ((String) -> Unit)? = null,
) {
    val rows = points.chunked(7)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { week ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                week.forEach { pt ->
                    val cellColor = when {
                        pt.total == 0 -> MaterialTheme.colorScheme.surfaceContainerLow
                        pt.percent >= 80 -> SuccessGreen
                        pt.percent >= 40 -> MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
                        pt.completed > 0 -> PendingAmber.copy(alpha = 0.7f)
                        else -> MissedRed.copy(alpha = 0.55f)
                    }
                    val textColor = when {
                        pt.total == 0 -> MaterialTheme.colorScheme.onSurfaceVariant
                        else -> Color.White
                    }
                    val clickModifier = if (onSelectDate != null) {
                        Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectDate(pt.dateKey) }
                    } else {
                        Modifier
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = cellColor,
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .then(clickModifier),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = pt.dayNumber,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = textColor,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryStatRow(stat: CategoryProgressStats) {
    val s = appStrings()
    val accent = categoryAccentColor(stat.category)
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = categoryIcon(stat.category),
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stat.category.localizedLabel(s),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                if (stat.totalMinutesCompleted > 0) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "(${stat.totalMinutesCompleted} ${s.minutesShort})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                text = "${stat.percent}% (${stat.completed}/${stat.total})",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = accent,
            )
        }
        LinearProgressIndicator(
            progress = { stat.percent / 100f },
            color = accent,
            trackColor = accent.copy(alpha = 0.16f),
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
        )
    }
}

@Composable
private fun MissedReasonsCard(
    topReasons: List<MissedReasonStat>,
    recentMissedTasks: List<TaskItem>,
) {
    val s = appStrings()
    val glass = glassStyle()
    val maxCount = topReasons.maxOfOrNull { it.count }?.coerceAtLeast(1) ?: 1

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLowest),
        border = glass.border() ?: BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .glassSpecularHighlight(
                cornerRadius = 24.dp,
                accentColor = MissedRed,
            )
            .testTag("top_missed_reasons_card"),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = MissedRedContainer,
                    modifier = Modifier.size(32.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = MissedRed,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = s.topMissedReasonsTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = s.topMissedReasonsSubtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (topReasons.isEmpty()) {
                Text(
                    text = s.topMissedReasonsEmpty,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    topReasons.forEach { stat ->
                        val frac = (stat.count.toFloat() / maxCount.toFloat()).coerceIn(0.08f, 1f)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = stat.reason,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = s.missedCountTimes(stat.count),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MissedRed,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            LinearProgressIndicator(
                                progress = { frac },
                                color = MissedRed.copy(alpha = 0.85f),
                                trackColor = MissedRed.copy(alpha = 0.14f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                            )
                        }
                    }
                }

                if (recentMissedTasks.isNotEmpty()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    Text(
                        text = s.recentMissedHistoryTitle,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        recentMissedTasks.forEach { task ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MissedRedContainer.copy(alpha = 0.4f),
                                border = BorderStroke(1.dp, MissedRed.copy(alpha = 0.18f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = task.title,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = "${task.parsedCategory.localizedLabel(s)} • ${DateKeys.shortLabel(task.dateKey, s.language.code)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MissedRed.copy(alpha = 0.12f),
                                    ) {
                                        Text(
                                            text = task.missedReason.orEmpty(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MissedRed,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier
                                                .widthIn(max = 140.dp)
                                                .padding(horizontal = 8.dp, vertical = 4.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AiCoachCard(
    insightState: DataUiState<AiInsight?>,
    actionState: AiUiState,
    isOfflineGuest: Boolean,
    canSignInWithGoogle: Boolean,
    credentialManager: CredentialManager?,
    onGoogleSignInSuccess: () -> Unit,
    onGenerate: () -> Unit,
) {
    val s = appStrings()
    val insight = (insightState as? DataUiState.Success)?.data
    val isGenerating = actionState is AiUiState.Loading

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_suggestions_card"),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(34.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = s.aiTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = s.aiSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            AnimatedVisibility(visible = actionState is AiUiState.Error) {
                val msg = (actionState as? AiUiState.Error)?.message.orEmpty()
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = MissedRed,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            if (insight != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = insight.summary,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(14.dp),
                    )
                }

                if (insight.easyTasks.isNotEmpty()) {
                    InsightBulletGroup(
                        title = s.aiEasyTitle,
                        items = insight.easyTasks,
                        icon = Icons.Rounded.CheckCircle,
                        tint = SuccessGreen,
                    )
                }

                if (insight.needsWork.isNotEmpty()) {
                    InsightBulletGroup(
                        title = s.aiNeedsWorkTitle,
                        items = insight.needsWork,
                        icon = Icons.Rounded.WarningAmber,
                        tint = PendingAmber,
                    )
                }

                if (insight.tips.isNotEmpty()) {
                    InsightBulletGroup(
                        title = s.aiTipsTitle,
                        items = insight.tips,
                        icon = Icons.Rounded.Lightbulb,
                        tint = MaterialTheme.colorScheme.tertiary,
                    )
                }
            } else if (!isGenerating) {
                Text(
                    text = s.aiEmptyDescription,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Start,
                )
            }

            if (isOfflineGuest) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = s.guestAiNoticeTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = s.guestAiUnlockedNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (!canSignInWithGoogle) {
                            Text(
                                text = s.guestConfigUnavailableNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        InlineGoogleSignInButton(
                            testTag = "progress_google_sign_in_button",
                            credentialManager = credentialManager,
                            onAuthSuccess = onGoogleSignInSuccess,
                        )
                    }
                }
            } else {
                Button(
                    onClick = onGenerate,
                    enabled = !isGenerating,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("generate_ai_suggestions_button"),
                ) {
                    if (isGenerating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onSecondary,
                            strokeWidth = 2.dp,
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(s.aiLoading)
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.TrendingUp,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(if (insight == null) s.aiGenerateBtn else s.aiRefreshBtn)
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightBulletGroup(
    title: String,
    items: List<String>,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = tint,
            )
        }
        items.forEach { bullet ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 7.dp)
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(tint.copy(alpha = 0.7f)),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = bullet,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryAnalysisScreen(
    metrics: DashboardMetrics,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }
    val s = appStrings()
    val glass = glassStyle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = if (glass.enabled) Color.Transparent else MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = s.profileHistoryCardTitle,
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("history_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = s.cdBack,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (glass.enabled) Color.Transparent else MaterialTheme.colorScheme.surface,
                ),
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item(key = "history_hero") {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLowest),
                        tonalElevation = if (glass.enabled) 0.dp else 2.dp,
                        border = glass.border() ?: BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassSpecularHighlight(cornerRadius = 24.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                        ) {
                            CircularProgressRing(
                                percent = metrics.overallPercent,
                                accentColor = MaterialTheme.colorScheme.primary,
                                size = 96.dp,
                                strokeWidth = 10.dp,
                                label = s.days21Label,
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = s.last3WeeksTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = s.last21Summary(metrics.completed21Days, metrics.total21Days, metrics.missed21Days),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocalFireDepartment,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = s.streakLabel(metrics.streakDays),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "history_chart") {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = glass.border() ?: BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassSpecularHighlight(cornerRadius = 24.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = s.graph21Title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = s.dailyCompletionSubtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            HistoryBarChart(
                                points = metrics.last21Days,
                                barColor = MaterialTheme.colorScheme.primary,
                                emptyBarColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                missedBarColor = MissedRed.copy(alpha = 0.55f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(116.dp),
                            )
                            Text(
                                text = s.heatmapTitle,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                            )
                            HeatmapGrid(points = metrics.last21Days)
                        }
                    }
                }

                item(key = "history_categories") {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLowest),
                        border = glass.border() ?: BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassSpecularHighlight(cornerRadius = 24.dp),
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = s.categoryBreakdownTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            metrics.categoryStats.forEach { stat ->
                                CategoryStatRow(stat = stat)
                            }
                        }
                    }
                }

                item(key = "history_missed_reasons") {
                    MissedReasonsCard(
                        topReasons = metrics.topMissedReasons,
                        recentMissedTasks = metrics.recentMissedTasks,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiSummaryScreen(
    metrics: DashboardMetrics,
    aiInsightState: DataUiState<AiInsight?>,
    aiActionState: AiUiState,
    isOfflineGuest: Boolean,
    canSignInWithGoogle: Boolean,
    credentialManager: CredentialManager?,
    onGoogleSignInSuccess: () -> Unit,
    onGenerateAi: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }
    val s = appStrings()
    val glass = glassStyle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = if (glass.enabled) Color.Transparent else MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = s.profileAiCardTitle,
                        fontWeight = FontWeight.Bold,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("ai_summary_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = s.cdBack,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (glass.enabled) Color.Transparent else MaterialTheme.colorScheme.surface,
                ),
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item(key = "ai_snapshot_bar") {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = glass.tintedCardFill(MaterialTheme.colorScheme.secondaryContainer),
                        border = glass.border(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .glassSpecularHighlight(cornerRadius = 20.dp, glowActive = true, accentColor = MaterialTheme.colorScheme.secondary),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = s.last3WeeksTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = s.last21Summary(metrics.completed21Days, metrics.total21Days, metrics.missed21Days),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
                                )
                            }
                            Text(
                                text = "${metrics.overallPercent}%",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }

                item(key = "ai_coach_main") {
                    AiCoachCard(
                        insightState = aiInsightState,
                        actionState = aiActionState,
                        isOfflineGuest = isOfflineGuest,
                        canSignInWithGoogle = canSignInWithGoogle,
                        credentialManager = credentialManager,
                        onGoogleSignInSuccess = onGoogleSignInSuccess,
                        onGenerate = onGenerateAi,
                    )
                }
            }
        }
    }
}

