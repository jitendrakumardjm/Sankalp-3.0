package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tab
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.i18n.appStrings
import com.example.ui.theme.AppearancePreferences
import com.example.ui.theme.AppearanceSettings
import com.example.ui.theme.GlassThemeLibrary
import com.example.ui.theme.GlassThemePreset
import com.example.ui.theme.ScopeThemeConfig
import com.example.ui.theme.ThemeFamily
import com.example.ui.theme.ThemeScopeKey
import com.example.ui.theme.floatingPressScale
import com.example.ui.theme.glassSpecularHighlight
import com.example.ui.theme.glassStyle

private fun scopeLabel(scope: ThemeScopeKey, s: AppStrings): String = when (scope) {
    ThemeScopeKey.GLOBAL -> s.themeStudioScopeEntireApp
    ThemeScopeKey.TAB_TASKS -> s.navTasksMain
    ThemeScopeKey.TAB_PROGRESS -> s.navMyProgress
    ThemeScopeKey.TAB_CIRCLE -> s.navPartner
    ThemeScopeKey.SUB_TASKS_GENERAL -> s.catGeneral
    ThemeScopeKey.SUB_TASKS_STUDY -> s.navStudy
    ThemeScopeKey.SUB_TASKS_WORKOUT -> s.navWorkout
    ThemeScopeKey.SUB_PROGRESS_TODAY -> s.progressSubTabToday
    ThemeScopeKey.SUB_PROGRESS_HISTORY -> s.progressSubTabHistory
    ThemeScopeKey.SUB_PROGRESS_AI -> s.progressSubTabAi
    ThemeScopeKey.SUB_CIRCLE_PEOPLE -> s.partnerTabCircle
    ThemeScopeKey.SUB_CIRCLE_ADD_NEW -> s.partnerTabNew
}

private fun scopeFullLabel(scope: ThemeScopeKey, s: AppStrings): String {
    val parent = scope.parentMainTab ?: return scopeLabel(scope, s)
    return "${scopeLabel(parent, s)} › ${scopeLabel(scope, s)}"
}

private fun defaultAccentDotForScope(scope: ThemeScopeKey): Color = when {
    scope == ThemeScopeKey.TAB_TASKS || scope.parentMainTab == ThemeScopeKey.TAB_TASKS -> Color(0xFF5B9BFF)
    scope == ThemeScopeKey.TAB_PROGRESS || scope.parentMainTab == ThemeScopeKey.TAB_PROGRESS -> Color(0xFF34D399)
    scope == ThemeScopeKey.TAB_CIRCLE || scope.parentMainTab == ThemeScopeKey.TAB_CIRCLE -> Color(0xFFFBBF24)
    else -> Color(0xFF9ED5FF)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeStudioSheet(
    appearance: AppearanceSettings,
    scopeConfig: ScopeThemeConfig,
    isDarkResolved: Boolean,
    initialScope: ThemeScopeKey = ThemeScopeKey.GLOBAL,
    onAppearanceChange: (AppearanceSettings, Boolean) -> Unit,
    onScopeConfigChange: (ScopeThemeConfig) -> Unit,
    onResetAllThemes: () -> Unit,
    onNotify: (String) -> Unit = {},
    onDismiss: () -> Unit,
) {
    val s = appStrings()
    val glass = glassStyle()
    val isEn = s.language == AppLanguage.ENGLISH
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = androidx.compose.ui.platform.LocalContext.current

    var isTabMode by rememberSaveable { mutableStateOf(!initialScope.isGlobal) }
    var selectedMainTab by rememberSaveable {
        mutableStateOf(
            when {
                initialScope.isMainTab -> initialScope
                initialScope.parentMainTab != null -> initialScope.parentMainTab
                else -> ThemeScopeKey.TAB_TASKS
            }
        )
    }
    var selectedSubTab by rememberSaveable {
        mutableStateOf(
            if (initialScope.parentMainTab != null) initialScope else null
        )
    }
    var selectedFamily by rememberSaveable { mutableStateOf(ThemeFamily.ALL) }
    var showMoreAppearance by rememberSaveable { mutableStateOf(false) }

    val activeTargetScope = if (!isTabMode) {
        ThemeScopeKey.GLOBAL
    } else {
        selectedSubTab ?: selectedMainTab
    }

    val allThemes = remember { GlassThemeLibrary.allPresets }
    val filteredThemes = remember(selectedFamily) { GlassThemeLibrary.filter(selectedFamily) }

    val resolvedThemeId = remember(activeTargetScope, scopeConfig, appearance.globalGlassThemeId) {
        if (activeTargetScope.isGlobal) {
            appearance.globalGlassThemeId
        } else {
            scopeConfig.resolveGlassThemeId(activeTargetScope, appearance.globalGlassThemeId)
        }
    }
    val resolvedPreset = remember(resolvedThemeId) { GlassThemeLibrary.byId(resolvedThemeId) }

    val previewPrimary = resolvedPreset?.primary ?: defaultAccentDotForScope(activeTargetScope)
    val previewSecondary = resolvedPreset?.secondary ?: previewPrimary.copy(alpha = 0.72f)
    val previewBg = if (isDarkResolved) {
        resolvedPreset?.darkBackground ?: Color(0xFF0A111F)
    } else {
        resolvedPreset?.lightBackground ?: Color(0xFFEDF4FF)
    }
    val previewText = if (isDarkResolved) Color(0xFFF1F5F9) else Color(0xFF141B24)
    val previewSubText = if (isDarkResolved) Color(0xFFCBD5E1) else Color(0xFF475569)

    val listState = rememberLazyListState()
    LaunchedEffect(activeTargetScope, selectedFamily, resolvedThemeId) {
        val idx = filteredThemes.indexOfFirst { it.id == resolvedThemeId }
        if (idx >= 0) {
            listState.animateScrollToItem((idx - 1).coerceAtLeast(0))
        } else {
            listState.scrollToItem(0)
        }
    }

    val sheetSurfaceColor = if (isDarkResolved) {
        Color(0xFF0C121D).copy(alpha = 0.96f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.97f)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = sheetSurfaceColor,
        scrimColor = Color.Black.copy(alpha = 0.52f),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
            )
        },
        modifier = Modifier
            .fillMaxHeight(0.92f)
            .testTag("theme_studio_sheet"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 1. Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = previewPrimary.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, previewPrimary.copy(alpha = 0.45f)),
                        modifier = Modifier.size(42.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Palette,
                                contentDescription = null,
                                tint = previewPrimary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = s.themeStudioTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = s.themeStudioSubtitle(allThemes.size),
                            style = MaterialTheme.typography.labelMedium,
                            color = previewPrimary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("theme_studio_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = s.cancel,
                    )
                }
            }

            // 2. Live Interactive Liquid Glass Preview Card
            val animatedPrimary by animateColorAsState(
                targetValue = previewPrimary,
                animationSpec = tween(320, easing = FastOutSlowInEasing),
                label = "preview_primary",
            )
            val animatedSecondary by animateColorAsState(
                targetValue = previewSecondary,
                animationSpec = tween(320, easing = FastOutSlowInEasing),
                label = "preview_secondary",
            )
            val animatedBg by animateColorAsState(
                targetValue = previewBg,
                animationSpec = tween(320, easing = FastOutSlowInEasing),
                label = "preview_bg",
            )
            val previewInteraction = remember { MutableInteractionSource() }
            val previewPressed by previewInteraction.collectIsPressedAsState()

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.Transparent,
                border = BorderStroke(1.2.dp, animatedPrimary.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .floatingPressScale(previewInteraction, pressedScale = 0.985f)
                    .glassSpecularHighlight(
                        cornerRadius = 22.dp,
                        glowActive = true,
                        accentColor = animatedPrimary,
                    )
                    .clip(RoundedCornerShape(22.dp))
                    .clickable(
                        interactionSource = previewInteraction,
                        indication = LocalIndication.current,
                        onClick = {},
                    )
                    .testTag("theme_studio_live_preview"),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    animatedBg,
                                    animatedPrimary.copy(alpha = if (isDarkResolved) 0.20f else 0.16f),
                                    animatedSecondary.copy(alpha = if (isDarkResolved) 0.16f else 0.12f),
                                )
                            )
                        )
                        .padding(14.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = animatedPrimary.copy(alpha = if (isDarkResolved) 0.22f else 0.18f),
                                border = BorderStroke(1.dp, animatedPrimary.copy(alpha = 0.50f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = animatedPrimary,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Text(
                                        text = "${s.themeStudioLivePreviewLabel} • ${scopeFullLabel(activeTargetScope, s)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = previewText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            Text(
                                text = resolvedPreset?.name ?: if (isEn) "Default" else "डिफ़ॉल्ट",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = animatedPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        // Mock liquid glass task row inside preview
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = (if (isDarkResolved) Color.White else Color.Black).copy(
                                alpha = if (previewPressed) 0.14f else if (isDarkResolved) 0.08f else 0.05f
                            ),
                            border = BorderStroke(1.dp, animatedPrimary.copy(alpha = 0.30f)),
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
                                    text = "1.",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = animatedPrimary,
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = s.themeStudioPreviewSampleTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = previewText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Schedule,
                                            contentDescription = null,
                                            tint = previewSubText,
                                            modifier = Modifier.size(12.dp),
                                        )
                                        Text(
                                            text = s.themeStudioPreviewSampleTime,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = previewSubText,
                                            maxLines = 1,
                                        )
                                    }
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = animatedPrimary.copy(alpha = 0.22f),
                                    border = BorderStroke(1.dp, animatedPrimary.copy(alpha = 0.65f)),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = animatedPrimary,
                                            modifier = Modifier.size(13.dp),
                                        )
                                        Text(
                                            text = s.taskDonePillLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = previewText,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Scope Selector (Entire App vs Individual Tabs & Sub-Tabs)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ScopeModePill(
                        label = s.themeStudioScopeEntireApp,
                        icon = Icons.Rounded.Public,
                        selected = !isTabMode,
                        accent = previewPrimary,
                        onClick = { isTabMode = false },
                        testTag = "theme_scope_global",
                        modifier = Modifier.weight(1f),
                    )
                    ScopeModePill(
                        label = s.themeStudioScopeTabs,
                        icon = Icons.Rounded.Tab,
                        selected = isTabMode,
                        accent = previewPrimary,
                        onClick = { isTabMode = true },
                        testTag = "theme_scope_tabs",
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // 3b. Individual Main Tabs + Sub-Tabs Controls
            AnimatedVisibility(
                visible = isTabMode,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLow),
                    border = glass.border()
                        ?: BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = s.themeStudioSelectScopeHint,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        // Main Tab Selector Row (Tasks / My Progress / Circle)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            ThemeScopeKey.mainTabs.forEach { mainTab ->
                                val isSelected = selectedMainTab == mainTab && selectedSubTab == null
                                val isActiveParent = selectedMainTab == mainTab
                                val tabTheme = GlassThemeLibrary.byId(
                                    scopeConfig.resolveGlassThemeId(mainTab, appearance.globalGlassThemeId)
                                )
                                val dotColor = tabTheme?.primary ?: defaultAccentDotForScope(mainTab)
                                val hasCustom = scopeConfig.hasOverride(mainTab)
                                val chipInteraction = remember { MutableInteractionSource() }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = when {
                                        isSelected -> dotColor.copy(alpha = 0.22f)
                                        isActiveParent -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f)
                                        else -> Color.Transparent
                                    },
                                    border = BorderStroke(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) dotColor.copy(alpha = 0.78f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .floatingPressScale(chipInteraction, pressedScale = 0.96f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable(
                                            interactionSource = chipInteraction,
                                            indication = LocalIndication.current,
                                            onClick = {
                                                selectedMainTab = mainTab
                                                selectedSubTab = null
                                            },
                                        )
                                        .testTag("theme_main_${mainTab.raw.lowercase()}"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(dotColor),
                                        )
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = scopeLabel(mainTab, s),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (isSelected || isActiveParent) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) dotColor else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        if (hasCustom) {
                                            Spacer(Modifier.width(3.dp))
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = s.themeStudioCustomBadge,
                                                tint = dotColor,
                                                modifier = Modifier.size(12.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // "Apply to sub-tabs too?" toggle for the selected main tab
                        val applyToSubTabs = scopeConfig.shouldApplyToSubTabs(selectedMainTab)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.35f))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = s.themeStudioApplySubTabsTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = s.themeStudioApplySubTabsSubtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Switch(
                                checked = applyToSubTabs,
                                onCheckedChange = { checked ->
                                    val updated = scopeConfig.withApplyToSubTabs(selectedMainTab, checked)
                                    onScopeConfigChange(updated)
                                    if (checked) selectedSubTab = null
                                },
                                modifier = Modifier.testTag("theme_apply_subtabs_switch"),
                            )
                        }

                        // Sub-Tab Selector Pills
                        val subTabs = selectedMainTab.subTabs()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            subTabs.forEach { sub ->
                                val isSubSelected = selectedSubTab == sub
                                val subResolved = GlassThemeLibrary.byId(
                                    scopeConfig.resolveGlassThemeId(sub, appearance.globalGlassThemeId)
                                )
                                val dotColor = subResolved?.primary ?: defaultAccentDotForScope(sub)
                                val hasOwn = scopeConfig.hasOverride(sub)
                                val subInteraction = remember { MutableInteractionSource() }
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSubSelected) dotColor.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.45f),
                                    border = BorderStroke(
                                        width = if (isSubSelected) 1.5.dp else 1.dp,
                                        color = if (isSubSelected) dotColor.copy(alpha = 0.8f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .floatingPressScale(subInteraction, pressedScale = 0.96f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable(
                                            interactionSource = subInteraction,
                                            indication = LocalIndication.current,
                                            onClick = {
                                                // Selecting a specific sub-tab automatically turns off cascade if user wants separate styling.
                                                selectedSubTab = if (isSubSelected) null else sub
                                            },
                                        )
                                        .testTag("theme_sub_${sub.raw.lowercase()}"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(9.dp)
                                                .clip(CircleShape)
                                                .background(dotColor),
                                        )
                                        Text(
                                            text = scopeLabel(sub, s),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (isSubSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSubSelected) dotColor else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                        )
                                        if (hasOwn) {
                                            Text(
                                                text = "•",
                                                color = dotColor,
                                                fontWeight = FontWeight.ExtraBold,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Color Family Filter Chips (compact horizontal scroll)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ThemeFamily.entries.forEach { family ->
                    val selected = selectedFamily == family
                    val count = remember(family) { GlassThemeLibrary.filter(family).size }
                    val label = if (isEn) "${family.labelEn} ($count)" else "${family.labelHi} ($count)"
                    val chipInteraction = remember { MutableInteractionSource() }
                    Surface(
                        shape = CircleShape,
                        color = if (selected) previewPrimary.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.5f),
                        border = BorderStroke(
                            width = if (selected) 1.4.dp else 1.dp,
                            color = if (selected) previewPrimary.copy(alpha = 0.72f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .floatingPressScale(chipInteraction, pressedScale = 0.96f)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = chipInteraction,
                                indication = LocalIndication.current,
                                onClick = { selectedFamily = family },
                            )
                            .testTag("theme_family_${family.raw.lowercase()}"),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) previewPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            // 5. Horizontal Scrollable 180+ Liquid Glass Theme Library (LazyRow)
            LazyRow(
                state = listState,
                contentPadding = PaddingValues(horizontal = 2.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("theme_library_lazy_row"),
            ) {
                itemsIndexed(
                    items = filteredThemes,
                    key = { _, preset -> preset.id },
                ) { _, preset ->
                    val isSelected = resolvedThemeId == preset.id
                    LiquidGlassSwatchCard(
                        preset = preset,
                        selected = isSelected,
                        onClick = {
                            if (activeTargetScope.isGlobal) {
                                onAppearanceChange(
                                    appearance.copy(
                                        globalGlassThemeId = preset.id,
                                        perTabPastelEnabled = true,
                                    ),
                                    true,
                                )
                                onNotify(s.themeStudioAppliedGlobalToast(preset.name))
                            } else {
                                val nextConfig = if (activeTargetScope.parentMainTab != null) {
                                    // Direct sub-tab customization turns off cascade on parent only if needed,
                                    // while preserving other sub-tabs cleanly.
                                    scopeConfig.withScopeTheme(activeTargetScope, preset.id)
                                } else {
                                    scopeConfig.withScopeTheme(activeTargetScope, preset.id)
                                }
                                onScopeConfigChange(nextConfig)
                                onNotify(s.themeStudioAppliedScopeToast(preset.name, scopeFullLabel(activeTargetScope, s)))
                            }
                        },
                    )
                }
            }

            // 6. Reset Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (!activeTargetScope.isGlobal && scopeConfig.hasOverride(activeTargetScope)) {
                    OutlinedButton(
                        onClick = {
                            onScopeConfigChange(scopeConfig.withScopeTheme(activeTargetScope, null))
                            onNotify(s.themeStudioScopeResetToast(scopeFullLabel(activeTargetScope, s)))
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("theme_studio_reset_scope_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = s.themeStudioResetScopeBtn,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
                OutlinedButton(
                    onClick = {
                        AppearancePreferences.clearCustomPoster(context)
                        onResetAllThemes()
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("theme_studio_reset_all_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = s.themeStudioResetAllBtn,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

            // 7. Collapsible Mode / Glass / Text Color / Wallpaper options (reusing existing ThemeAppearanceContent)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLow),
                border = glass.border()
                    ?: BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clickable { showMoreAppearance = !showMoreAppearance }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("theme_studio_more_options_toggle"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = s.themeStudioMoreOptionsTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            imageVector = if (showMoreAppearance) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    AnimatedVisibility(
                        visible = showMoreAppearance,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut(),
                    ) {
                        ThemeAppearanceContent(
                            appearance = appearance,
                            isDarkResolved = isDarkResolved,
                            onAppearanceChange = onAppearanceChange,
                            onResetTheme = onResetAllThemes,
                            modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScopeModePill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accent.copy(alpha = 0.22f) else Color.Transparent,
        border = if (selected) BorderStroke(1.2.dp, accent.copy(alpha = 0.72f)) else null,
        modifier = modifier
            .height(48.dp)
            .floatingPressScale(interaction, pressedScale = 0.97f)
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(17.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun LiquidGlassSwatchCard(
    preset: GlassThemePreset,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val checkTint = if (preset.primary.luminance() > 0.45f) Color(0xFF0A0F18) else Color.White

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier
            .width(74.dp)
            .minimumInteractiveComponentSize()
            .floatingPressScale(interaction, pressedScale = 0.93f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .padding(vertical = 4.dp)
            .testTag("glass_theme_swatch_${preset.id}"),
    ) {
        Surface(
            shape = CircleShape,
            color = Color.Transparent,
            border = if (selected || pressed) {
                BorderStroke(2.5.dp, preset.primary)
            } else {
                BorderStroke(1.2.dp, Color.White.copy(alpha = 0.24f))
            },
            modifier = Modifier
                .size(52.dp)
                .glassSpecularHighlight(
                    cornerRadius = 26.dp,
                    glowActive = selected || pressed,
                    accentColor = preset.primary,
                ),
        ) {
            Box(
                modifier = Modifier.background(
                    Brush.linearGradient(
                        colors = listOf(preset.darkBackground, preset.primary, preset.secondary)
                    )
                ),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Surface(
                        shape = CircleShape,
                        color = preset.primary,
                        modifier = Modifier.size(24.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = preset.name,
                                tint = checkTint,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }
                }
            }
        }
        Text(
            text = preset.name,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) preset.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
