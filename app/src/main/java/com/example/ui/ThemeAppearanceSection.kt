package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.i18n.appStrings
import com.example.i18n.localizedLabel
import com.example.ui.theme.AppearancePreferences
import com.example.ui.theme.AppearanceSettings
import com.example.ui.theme.DarkModePreference
import com.example.ui.theme.PosterPreset
import com.example.ui.theme.TabAccentKind
import com.example.ui.theme.TextColorPreset
import com.example.ui.theme.ThemePalette
import com.example.ui.theme.floatingPressScale
import com.example.ui.theme.glassSpecularHighlight
import com.example.ui.theme.glassStyle
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemeAppearanceSection(
    appearance: AppearanceSettings,
    isDarkResolved: Boolean,
    onAppearanceChange: (AppearanceSettings, Boolean) -> Unit,
    onResetTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = appStrings()
    val glass = glassStyle()

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLowest),
        border = glass.border() ?: BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        tonalElevation = if (glass.enabled) 0.dp else 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("settings_theme_appearance_card"),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                    modifier = Modifier.size(36.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Column {
                    Text(
                        text = s.themeSectionTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = s.themeSectionSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            ThemeAppearanceContent(
                appearance = appearance,
                isDarkResolved = isDarkResolved,
                onAppearanceChange = onAppearanceChange,
                onResetTheme = onResetTheme,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemeAppearanceContent(
    appearance: AppearanceSettings,
    isDarkResolved: Boolean,
    onAppearanceChange: (AppearanceSettings, Boolean) -> Unit,
    onResetTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = appStrings()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isProcessingPoster by remember { mutableStateOf(false) }
    var posterError by remember { mutableStateOf<String?>(null) }

    val posterPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            posterError = null
            isProcessingPoster = true
            scope.launch {
                AppearancePreferences.saveCustomPoster(context, uri)
                    .onSuccess { version ->
                        onAppearanceChange(
                            appearance.copy(
                                posterPreset = PosterPreset.CUSTOM,
                                customPosterVersion = version,
                            ),
                            false,
                        )
                    }
                    .onFailure {
                        posterError = s.posterError
                    }
                isProcessingPoster = false
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {

            // 0. Automatic Per-Tab Pastel Colors toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("per_tab_pastel_row"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = s.perTabPastelTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = s.perTabPastelSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 2.dp),
                    ) {
                        TabAccentKind.entries.forEach { kind ->
                            Surface(
                                shape = CircleShape,
                                color = kind.previewDot,
                                border = BorderStroke(
                                    width = if (appearance.perTabPastelEnabled) 1.5.dp else 1.dp,
                                    color = MaterialTheme.colorScheme.outline.copy(
                                        alpha = if (appearance.perTabPastelEnabled) 0.55f else 0.30f,
                                    ),
                                ),
                                modifier = Modifier.size(16.dp),
                            ) {}
                        }
                    }
                }
                Spacer(Modifier.width(8.dp))
                Switch(
                    checked = appearance.perTabPastelEnabled,
                    onCheckedChange = { enabled ->
                        onAppearanceChange(appearance.copy(perTabPastelEnabled = enabled), false)
                    },
                    modifier = Modifier.testTag("per_tab_pastel_switch"),
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            // 1. Color Theme Palettes (6 swatches)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = s.themePaletteLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    ThemePalette.entries.forEach { palette ->
                        val selected = appearance.palette == palette
                        val swatchInteraction = remember { MutableInteractionSource() }
                        val swatchPressed by swatchInteraction.collectIsPressedAsState()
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
                                        onAppearanceChange(
                                            appearance.copy(
                                                palette = palette,
                                                perTabPastelEnabled = false,
                                            ),
                                            true,
                                        )
                                    },
                                )
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                                .testTag("theme_palette_${palette.raw.lowercase()}"),
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = palette.swatchColor,
                                border = if (selected || swatchPressed) {
                                    BorderStroke(3.dp, MaterialTheme.colorScheme.onSurface)
                                } else {
                                    BorderStroke(1.5.dp, Color.White.copy(alpha = 0.65f))
                                },
                                modifier = Modifier
                                    .size(42.dp)
                                    .glassSpecularHighlight(
                                        cornerRadius = 21.dp,
                                        glowActive = selected || swatchPressed,
                                        accentColor = palette.swatchColor,
                                    ),
                            ) {
                                if (selected) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = palette.localizedLabel(s),
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                            Text(
                                text = palette.localizedLabel(s),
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

            // 2. Dark / Light / System Default selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = s.themeModeLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    listOf(
                        DarkModePreference.DARK,
                        DarkModePreference.LIGHT,
                        DarkModePreference.SYSTEM,
                    ).forEach { mode ->
                        val selected = appearance.darkMode == mode
                        val modeInteraction = remember { MutableInteractionSource() }
                        val icon = when (mode) {
                            DarkModePreference.SYSTEM -> Icons.Rounded.BrightnessAuto
                            DarkModePreference.LIGHT -> Icons.Rounded.LightMode
                            DarkModePreference.DARK -> Icons.Rounded.DarkMode
                        }
                        FilterChip(
                            selected = selected,
                            onClick = {
                                onAppearanceChange(
                                    appearance.copy(
                                        darkMode = mode,
                                        perTabPastelEnabled = false,
                                    ),
                                    true,
                                )
                            },
                            interactionSource = modeInteraction,
                            label = { Text(mode.localizedLabel(s)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            modifier = Modifier
                                .floatingPressScale(modeInteraction, pressedScale = 0.96f)
                                .testTag("theme_mode_${mode.raw.lowercase()}"),
                        )
                    }
                }
            }

            // 2b. Text Color selector
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = s.themeTextColorLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    TextColorPreset.entries.forEach { preset ->
                        val selected = appearance.textColor == preset
                        val swatchInteraction = remember { MutableInteractionSource() }
                        val swatchPressed by swatchInteraction.collectIsPressedAsState()
                        val displayColor = when (preset) {
                            TextColorPreset.AUTO -> if (isDarkResolved) Color(0xFFE1E5E3) else Color(0xFF191C1B)
                            else -> preset.color
                        }
                        val checkTint = if (preset == TextColorPreset.CHARCOAL || (preset == TextColorPreset.AUTO && !isDarkResolved)) {
                            Color.White
                        } else {
                            Color(0xFF101716)
                        }
                        val label = when (preset) {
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
                                        onAppearanceChange(
                                            appearance.copy(
                                                textColor = preset,
                                                perTabPastelEnabled = false,
                                            ),
                                            false,
                                        )
                                    },
                                )
                                .padding(horizontal = 4.dp, vertical = 4.dp)
                                .testTag("theme_text_color_${preset.raw.lowercase()}"),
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
                                    .size(38.dp)
                                    .glassSpecularHighlight(
                                        cornerRadius = 19.dp,
                                        glowActive = selected || swatchPressed,
                                        accentColor = MaterialTheme.colorScheme.primary,
                                    ),
                            ) {
                                if (selected) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = label,
                                            tint = checkTint,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                } else if (preset == TextColorPreset.AUTO) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "A",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = checkTint,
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

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            // 3. Frosted Glass Effect Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Column {
                        Text(
                            text = s.frostedGlassTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = s.frostedGlassSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Switch(
                    checked = appearance.frostedGlassEnabled,
                    onCheckedChange = { enabled ->
                        onAppearanceChange(appearance.copy(frostedGlassEnabled = enabled), true)
                    },
                    modifier = Modifier.testTag("frosted_glass_switch"),
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            // 4. Poster / Background Theme Presets + Custom Gallery Upload
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = s.posterSectionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    PosterPreset.builtInPresets.forEach { preset ->
                        val selected = appearance.posterPreset == preset
                        val posterInteraction = remember { MutableInteractionSource() }
                        val posterPressed by posterInteraction.collectIsPressedAsState()
                        val gradientColors = if (isDarkResolved) preset.darkGradient else preset.lightGradient
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .floatingPressScale(posterInteraction, pressedScale = 0.95f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(
                                    interactionSource = posterInteraction,
                                    indication = LocalIndication.current,
                                    onClick = {
                                        onAppearanceChange(appearance.copy(posterPreset = preset), false)
                                    },
                                )
                                .testTag("poster_preset_${preset.raw.lowercase()}"),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (preset == PosterPreset.NONE) {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                } else {
                                    Color.Transparent
                                },
                                border = if (selected || posterPressed) {
                                    BorderStroke(2.5.dp, MaterialTheme.colorScheme.primary)
                                } else {
                                    BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                                },
                                modifier = Modifier
                                    .size(width = 64.dp, height = 46.dp)
                                    .glassSpecularHighlight(
                                        cornerRadius = 14.dp,
                                        glowActive = selected || posterPressed,
                                    ),
                            ) {
                                Box(
                                    modifier = if (gradientColors.isNotEmpty()) {
                                        Modifier.background(Brush.linearGradient(gradientColors))
                                    } else {
                                        Modifier
                                    },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (selected) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(22.dp),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = preset.localizedLabel(s),
                                                    tint = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.size(14.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            Text(
                                text = preset.localizedLabel(s),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1,
                            )
                        }
                    }
                }

                // Upload / Change / Remove custom poster buttons
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    OutlinedButton(
                        onClick = {
                            posterPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        },
                        enabled = !isProcessingPoster,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("upload_poster_button"),
                    ) {
                        if (isProcessingPoster) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(s.posterProcessing)
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Image,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (appearance.posterPreset == PosterPreset.CUSTOM) {
                                    s.posterChangeBtn
                                } else {
                                    s.posterUploadBtn
                                },
                            )
                        }
                    }

                    if (appearance.posterPreset == PosterPreset.CUSTOM) {
                        TextButton(
                            onClick = {
                                AppearancePreferences.clearCustomPoster(context)
                                onAppearanceChange(
                                    appearance.copy(
                                        posterPreset = PosterPreset.NONE,
                                        customPosterVersion = 0L,
                                    ),
                                    false,
                                )
                            },
                            modifier = Modifier.testTag("remove_poster_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = s.posterRemoveBtn,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                    }
                }

                if (!posterError.isNullOrBlank()) {
                    Text(
                        text = posterError.orEmpty(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                // Background Dim / Opacity Slider for readability
                if (appearance.hasActivePoster) {
                    val dimPercent = (appearance.posterDimOpacity * 100).toInt()
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = s.posterDimSliderLabel(dimPercent),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Slider(
                            value = appearance.posterDimOpacity,
                            onValueChange = { value ->
                                onAppearanceChange(
                                    appearance.copy(posterDimOpacity = value.coerceIn(0f, 0.75f)),
                                    false,
                                )
                            },
                            valueRange = 0f..0.75f,
                            modifier = Modifier.testTag("poster_dim_slider"),
                        )
                    }
                }
            }

            // 5. Reset to Default Theme button
            Spacer(Modifier.height(2.dp))
            OutlinedButton(
                onClick = {
                    AppearancePreferences.clearCustomPoster(context)
                    posterError = null
                    onResetTheme()
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("reset_theme_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.RestartAlt,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = s.resetThemeBtn,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
}
