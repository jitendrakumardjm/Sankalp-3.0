package com.example.ui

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.example.i18n.AppStrings
import com.example.i18n.appStrings
import com.example.ui.theme.TabAccentKind
import com.example.ui.theme.TabThemeOverride
import com.example.ui.theme.TabThemePreset
import com.example.ui.theme.TextColorPreset
import com.example.ui.theme.defaultPreset
import com.example.ui.theme.ensureReadableTextColor
import com.example.ui.theme.floatingPressScale
import com.example.ui.theme.glassSpecularHighlight
import com.example.ui.theme.resolveTabColorScheme

private fun TabThemePreset.localizedLabel(s: AppStrings): String = when (this) {
    TabThemePreset.DEFAULT -> s.tabThemeDefaultBadge
    TabThemePreset.PASTEL_SKY -> s.tabPresetSky
    TabThemePreset.PASTEL_MINT -> s.tabPresetMint
    TabThemePreset.PASTEL_PEACH -> s.tabPresetPeach
    TabThemePreset.PASTEL_LAVENDER -> s.tabPresetLavender
    TabThemePreset.PASTEL_ROSE -> s.tabPresetRose
    TabThemePreset.PASTEL_CREAM -> s.tabPresetCream
    TabThemePreset.PASTEL_AQUA -> s.tabPresetAqua
    TabThemePreset.DARK_EMERALD -> s.tabPresetDarkEmerald
    TabThemePreset.DARK_MIDNIGHT -> s.tabPresetDarkMidnight
    TabThemePreset.DARK_PLUM -> s.tabPresetDarkPlum
    TabThemePreset.DARK_SUNSET -> s.tabPresetDarkSunset
    TabThemePreset.DARK_SLATE -> s.tabPresetDarkSlate
}

private fun TextColorPreset.localizedLabel(s: AppStrings): String = when (this) {
    TextColorPreset.AUTO -> s.textColorAuto
    TextColorPreset.PURE_WHITE -> s.textColorWhite
    TextColorPreset.SOFT_CREAM -> s.textColorCream
    TextColorPreset.MINT_GLOW -> s.textColorMint
    TextColorPreset.ICE_BLUE -> s.textColorBlue
    TextColorPreset.SOFT_LAVENDER -> s.textColorLavender
    TextColorPreset.GOLDEN_SAND -> s.textColorGold
    TextColorPreset.SOFT_ROSE -> s.textColorRose
    TextColorPreset.CHARCOAL -> s.textColorCharcoal
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TabThemePickerSheet(
    tabKind: TabAccentKind,
    tabLabel: String,
    currentOverride: TabThemeOverride,
    preferDarkMode: Boolean = true,
    onUpdateOverride: (TabThemeOverride) -> Unit,
    onResetToDefault: () -> Unit,
    onDismiss: () -> Unit,
) {
    val s = appStrings()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val defaultPreset = remember(tabKind) { tabKind.defaultPreset() }
    val activePreset = if (currentOverride.themePreset == TabThemePreset.DEFAULT) {
        defaultPreset
    } else {
        currentOverride.themePreset
    }
    val (previewScheme, isPreviewDark) = remember(tabKind, currentOverride, preferDarkMode) {
        resolveTabColorScheme(tabKind, currentOverride, preferDarkMode)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        modifier = Modifier.testTag("tab_theme_picker_sheet"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(42.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = s.customizeTabThemeTitle(tabLabel),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = s.customizeTabThemeSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Live Mini Preview Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = previewScheme.background,
                border = BorderStroke(1.dp, previewScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = tabLabel,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = previewScheme.onBackground,
                        )
                        Text(
                            text = activePreset.localizedLabel(s),
                            style = MaterialTheme.typography.labelSmall,
                            color = previewScheme.onSurfaceVariant,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = previewScheme.primary,
                    ) {
                        Text(
                            text = s.tabThemeDefaultBadge.takeIf { !currentOverride.isCustomized }
                                ?: currentOverride.textColor.localizedLabel(s),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = previewScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }
            }

            // Section 1: Soft Light Pastels
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = s.tabThemeLightPastelsLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    TabThemePreset.lightPastels.forEach { preset ->
                        val selected = if (currentOverride.themePreset == TabThemePreset.DEFAULT && preferDarkMode) {
                            false
                        } else {
                            activePreset == preset
                        }
                        val isTabDefault = !preferDarkMode && preset == defaultPreset
                        TabThemeSwatchItem(
                            preset = preset,
                            label = preset.localizedLabel(s),
                            selected = selected,
                            showDefaultBadge = isTabDefault,
                            onClick = {
                                val nextPreset = if (!preferDarkMode && preset == defaultPreset) {
                                    TabThemePreset.DEFAULT
                                } else {
                                    preset
                                }
                                onUpdateOverride(currentOverride.copy(themePreset = nextPreset))
                            },
                            testTag = "tab_theme_preset_${preset.raw.lowercase()}",
                        )
                    }
                }
            }

            // Section 2: Dark Themes
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = s.tabThemeDarkThemesLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    TabThemePreset.darkThemes.forEach { preset ->
                        val selected = activePreset == preset
                        TabThemeSwatchItem(
                            preset = preset,
                            label = preset.localizedLabel(s),
                            selected = selected,
                            showDefaultBadge = false,
                            onClick = {
                                onUpdateOverride(currentOverride.copy(themePreset = preset))
                            },
                            testTag = "tab_theme_preset_${preset.raw.lowercase()}",
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))

            // Section 3: Text Color (auto contrast-safe)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = s.themeTextColorLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    TextColorPreset.entries.forEach { preset ->
                        val selected = currentOverride.textColor == preset
                        val swatchInteraction = remember { MutableInteractionSource() }
                        val swatchPressed by swatchInteraction.collectIsPressedAsState()
                        val displayColor = when (preset) {
                            TextColorPreset.AUTO -> if (isPreviewDark) Color(0xFFE8ECEB) else Color(0xFF1A2024)
                            else -> ensureReadableTextColor(preset.color, previewScheme.background, isPreviewDark)
                        }
                        val iconTint = if (
                            preset == TextColorPreset.CHARCOAL ||
                            (preset == TextColorPreset.AUTO && !isPreviewDark) ||
                            !isPreviewDark
                        ) {
                            Color.White
                        } else {
                            Color(0xFF101716)
                        }
                        val label = preset.localizedLabel(s)

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .floatingPressScale(swatchInteraction, pressedScale = 0.94f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(
                                    interactionSource = swatchInteraction,
                                    indication = LocalIndication.current,
                                    onClick = {
                                        onUpdateOverride(currentOverride.copy(textColor = preset))
                                    },
                                )
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                                .testTag("tab_text_color_${preset.raw.lowercase()}"),
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = displayColor,
                                border = if (selected || swatchPressed) {
                                    BorderStroke(3.dp, MaterialTheme.colorScheme.primary)
                                } else {
                                    BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                                },
                                modifier = Modifier
                                    .size(40.dp)
                                    .glassSpecularHighlight(
                                        cornerRadius = 20.dp,
                                        glowActive = selected || swatchPressed,
                                        accentColor = MaterialTheme.colorScheme.primary,
                                    ),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = label,
                                            tint = iconTint,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    } else if (preset == TextColorPreset.AUTO) {
                                        Text(
                                            text = "A",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = iconTint,
                                        )
                                    }
                                }
                            }
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }

            // Action row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                if (currentOverride.isCustomized) {
                    TextButton(
                        onClick = onResetToDefault,
                        modifier = Modifier.testTag("tab_theme_reset_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(s.tabThemeResetBtn)
                    }
                } else {
                    Spacer(Modifier.width(8.dp))
                }
                Button(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("tab_theme_done_button"),
                ) {
                    Text(
                        text = s.tabThemeDoneBtn,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun TabThemeSwatchItem(
    preset: TabThemePreset,
    label: String,
    selected: Boolean,
    showDefaultBadge: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .floatingPressScale(interaction, pressedScale = 0.94f)
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .padding(horizontal = 4.dp, vertical = 4.dp)
            .testTag(testTag),
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = preset.previewBg,
            border = if (selected || pressed) {
                BorderStroke(3.dp, MaterialTheme.colorScheme.primary)
            } else {
                BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
            },
            modifier = Modifier
                .size(width = 58.dp, height = 46.dp)
                .glassSpecularHighlight(
                    cornerRadius = 16.dp,
                    glowActive = selected || pressed,
                    accentColor = preset.previewAccent,
                ),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(preset.previewAccent),
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = label,
                            tint = if (preset.isDark) Color(0xFF101716) else Color.White,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
        if (showDefaultBadge) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)),
            )
        }
    }
}
