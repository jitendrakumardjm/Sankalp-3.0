package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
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
import com.example.data.TaskItem
import com.example.i18n.appStrings
import com.example.i18n.localizedLabel
import com.example.ui.theme.MissedRed
import com.example.ui.theme.MissedRedContainer
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.glassSpecularHighlight
import com.example.ui.theme.glassStyle
import com.example.viewmodel.AiUiState
import com.example.viewmodel.DashboardMetrics
import com.example.viewmodel.DataUiState

@Composable
fun ProgressScreen(
    metrics: DashboardMetrics,
    aiInsightState: DataUiState<AiInsight?>,
    aiActionState: AiUiState,
    isOfflineGuest: Boolean = false,
    canSignInWithGoogle: Boolean = true,
    credentialManager: CredentialManager? = null,
    onGoogleSignInSuccess: () -> Unit = {},
    onGenerateAi: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = appStrings()
    val glass = glassStyle()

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

                        Text(
                            text = s.heatmapTitle,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                        HeatmapGrid(points = metrics.last21Days)
                    }
                }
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
private fun HeatmapGrid(points: List<DailyProgressPoint>) {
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
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = cellColor,
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp),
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

