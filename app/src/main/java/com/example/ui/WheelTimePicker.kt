package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.appStrings
import com.example.ui.theme.glassSpecularHighlight
import com.example.ui.theme.glassStyle
import kotlin.math.abs
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private val WHEEL_ITEM_HEIGHT = 44.dp
private const val WHEEL_VISIBLE_COUNT = 5
private val WHEEL_HEIGHT = WHEEL_ITEM_HEIGHT * WHEEL_VISIBLE_COUNT
private val WHEEL_VERTICAL_PADDING = WHEEL_ITEM_HEIGHT * (WHEEL_VISIBLE_COUNT / 2)

@Composable
fun WheelTimePickerDialog(
    title: String,
    initialHour24: Int,
    initialMinute: Int,
    confirmLabel: String,
    dismissLabel: String,
    confirmTestTag: String = "wheel_time_picker_confirm",
    dismissTestTag: String = "wheel_time_picker_cancel",
    onConfirm: (hour24: Int, minute: Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val s = appStrings()
    val glass = glassStyle()

    val safeHour24 = initialHour24.coerceIn(0, 23)
    val safeMinute = initialMinute.coerceIn(0, 59)
    val initialIsPm = safeHour24 >= 12
    val initialHour12 = when (val mod = safeHour24 % 12) {
        0 -> 12
        else -> mod
    }

    var selectedHour12 by remember(initialHour24) { mutableIntStateOf(initialHour12) }
    var selectedMinute by remember(initialMinute) { mutableIntStateOf(safeMinute) }
    var selectedPeriodIndex by remember(initialHour24) { mutableIntStateOf(if (initialIsPm) 1 else 0) }

    val formattedPreview = remember(selectedHour12, selectedMinute, selectedPeriodIndex) {
        val period = if (selectedPeriodIndex == 1) "PM" else "AM"
        String.format("%02d:%02d %s", selectedHour12, selectedMinute, period)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = glass.dialogFill(MaterialTheme.colorScheme.surfaceContainerHigh),
        shape = RoundedCornerShape(24.dp),
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = formattedPreview,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("wheel_time_picker_preview"),
                )
            }
        },
        text = {
            WheelTimePicker(
                selectedHour12 = selectedHour12,
                selectedMinute = selectedMinute,
                selectedPeriodIndex = selectedPeriodIndex,
                hourLabel = s.wheelHourLabel,
                minuteLabel = s.wheelMinuteLabel,
                periodLabel = s.wheelAmPmLabel,
                onHour12Change = { selectedHour12 = it },
                onMinuteChange = { selectedMinute = it },
                onPeriodIndexChange = { selectedPeriodIndex = it },
            )
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag(dismissTestTag),
            ) {
                Text(dismissLabel)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val hour24 = when {
                        selectedPeriodIndex == 0 && selectedHour12 == 12 -> 0
                        selectedPeriodIndex == 1 && selectedHour12 == 12 -> 12
                        selectedPeriodIndex == 1 -> selectedHour12 + 12
                        else -> selectedHour12
                    }
                    onConfirm(hour24, selectedMinute)
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag(confirmTestTag),
            ) {
                Text(confirmLabel)
            }
        },
    )
}

@Composable
fun WheelTimePicker(
    selectedHour12: Int,
    selectedMinute: Int,
    selectedPeriodIndex: Int,
    hourLabel: String,
    minuteLabel: String,
    periodLabel: String,
    onHour12Change: (Int) -> Unit,
    onMinuteChange: (Int) -> Unit,
    onPeriodIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val glass = glassStyle()
    val accent = MaterialTheme.colorScheme.primary
    val hourItems = remember { (1..12).map { String.format("%02d", it) } }
    val minuteItems = remember { (0..59).map { String.format("%02d", it) } }
    val periodItems = remember { listOf("AM", "PM") }

    val bgSurface = if (glass.isDark) {
        Color.White.copy(alpha = 0.04f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = bgSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (glass.isDark) accent.copy(alpha = 0.25f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
        ),
        modifier = modifier
            .fillMaxWidth()
            .glassSpecularHighlight(cornerRadius = 20.dp, glowActive = true, accentColor = accent),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                Text(
                    text = hourLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = minuteLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = periodLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(0.95f),
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(WHEEL_HEIGHT),
                contentAlignment = Alignment.Center,
            ) {
                // Centered frosted selection highlight band behind all three wheels.
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = accent.copy(alpha = if (glass.isDark) 0.16f else 0.12f),
                    border = BorderStroke(1.dp, accent.copy(alpha = if (glass.isDark) 0.48f else 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(WHEEL_ITEM_HEIGHT),
                ) {}

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    WheelColumn(
                        items = hourItems,
                        selectedIndex = (selectedHour12 - 1).coerceIn(0, 11),
                        onSelectedIndexChange = { onHour12Change(it + 1) },
                        accent = accent,
                        isDark = glass.isDark,
                        testTagPrefix = "wheel_hour",
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = ":",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 2.dp),
                    )
                    WheelColumn(
                        items = minuteItems,
                        selectedIndex = selectedMinute.coerceIn(0, 59),
                        onSelectedIndexChange = onMinuteChange,
                        accent = accent,
                        isDark = glass.isDark,
                        testTagPrefix = "wheel_minute",
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    WheelColumn(
                        items = periodItems,
                        selectedIndex = selectedPeriodIndex.coerceIn(0, 1),
                        onSelectedIndexChange = onPeriodIndexChange,
                        accent = accent,
                        isDark = glass.isDark,
                        testTagPrefix = "wheel_period",
                        modifier = Modifier.weight(0.95f),
                    )
                }

                // Subtle top/bottom fade masks so wheel numbers curve out gracefully.
                val fadeColor = if (glass.isDark) Color(0xCC0D1318) else MaterialTheme.colorScheme.surfaceContainerLow
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(WHEEL_ITEM_HEIGHT * 1.4f)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(fadeColor.copy(alpha = 0.65f), Color.Transparent)
                            )
                        ),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(WHEEL_ITEM_HEIGHT * 1.4f)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, fadeColor.copy(alpha = 0.65f))
                            )
                        ),
                )
            }
        }
    }
}

@Composable
private fun WheelColumn(
    items: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    accent: Color,
    isDark: Boolean,
    testTagPrefix: String,
    modifier: Modifier = Modifier,
) {
    val safeInitial = selectedIndex.coerceIn(0, items.lastIndex.coerceAtLeast(0))
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = safeInitial)
    val snapFling = rememberSnapFlingBehavior(lazyListState = listState)
    val scope = rememberCoroutineScope()

    val centerIndex by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            if (layoutInfo.visibleItemsInfo.isEmpty()) {
                safeInitial
            } else {
                val viewportCenter = (layoutInfo.viewportStartOffset + layoutInfo.viewportEndOffset) / 2
                layoutInfo.visibleItemsInfo
                    .minByOrNull { abs((it.offset + it.size / 2) - viewportCenter) }
                    ?.index
                    ?.coerceIn(0, items.lastIndex)
                    ?: safeInitial
            }
        }
    }

    LaunchedEffect(listState, items.size) {
        snapshotFlow { centerIndex }
            .distinctUntilChanged()
            .map { it.coerceIn(0, items.lastIndex) }
            .collect { idx ->
                onSelectedIndexChange(idx)
            }
    }

    LazyColumn(
        state = listState,
        flingBehavior = snapFling,
        contentPadding = PaddingValues(vertical = WHEEL_VERTICAL_PADDING),
        modifier = modifier
            .height(WHEEL_HEIGHT)
            .testTag(testTagPrefix),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        itemsIndexed(items, key = { index, label -> "${testTagPrefix}_${index}_$label" }) { index, label ->
            val distance = abs(index - centerIndex)
            val isCentered = distance == 0
            val itemAlpha = when (distance) {
                0 -> 1f
                1 -> 0.58f
                else -> 0.30f
            }
            val itemScale = when (distance) {
                0 -> 1.12f
                1 -> 0.94f
                else -> 0.84f
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(WHEEL_ITEM_HEIGHT)
                    .clickable {
                        scope.launch {
                            listState.animateScrollToItem(index)
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    fontSize = if (isCentered) 22.sp else 17.sp,
                    fontWeight = if (isCentered) FontWeight.Bold else FontWeight.Medium,
                    color = when {
                        isCentered && isDark -> Color.White
                        isCentered -> accent
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .alpha(itemAlpha)
                        .graphicsLayer {
                            scaleX = itemScale
                            scaleY = itemScale
                        },
                )
            }
        }
    }
}
