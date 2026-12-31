package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.DateKeys
import com.example.data.ProfilePhotoHelper
import com.example.data.ReminderTimeHelper
import com.example.data.ReminderType
import com.example.data.TaskItem
import com.example.data.TaskStatus
import com.example.data.UserGender
import com.example.data.UserProfile
import com.example.i18n.AppLanguage
import com.example.i18n.appStrings
import com.example.i18n.localizedLabel
import com.example.ui.theme.AppearanceSettings
import com.example.ui.theme.DarkModePreference
import com.example.ui.theme.GlassThemeLibrary
import com.example.ui.theme.MissedRed
import com.example.ui.theme.ScopeThemeConfig
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.ThemeScopeKey
import com.example.ui.theme.floatingPressScale
import com.example.ui.theme.glassSpecularHighlight
import com.example.ui.theme.glassStyle
import com.example.ui.theme.rememberGlassGlowBorder
import com.example.ui.theme.resolveDarkTheme
import kotlinx.coroutines.launch

private enum class SettingsSection {
    THEME,
    LANGUAGE,
    REMINDERS,
    ACCOUNT,
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProfileSettingsScreen(
    profile: UserProfile?,
    currentLanguage: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    appearance: AppearanceSettings,
    scopeThemeConfig: ScopeThemeConfig = ScopeThemeConfig(),
    onScopeThemeConfigChange: (ScopeThemeConfig) -> Unit = {},
    activeThemeScope: ThemeScopeKey = ThemeScopeKey.GLOBAL,
    onAppearanceChange: (AppearanceSettings, Boolean) -> Unit,
    onResetTheme: () -> Unit,
    isOfflineGuest: Boolean,
    canExitToSignIn: Boolean,
    isBusy: Boolean,
    snackbarHostState: SnackbarHostState,
    credentialManager: CredentialManager? = null,
    onGoogleSignInSuccess: () -> Unit,
    onBack: () -> Unit,
    onSaveProfile: (displayName: String, age: Int?, gender: String?, photoBase64: String?, state: String?, district: String?) -> Unit,
    onUpdateReminder: (enabled: Boolean, times: List<String>) -> Unit,
    onSignOut: () -> Unit,
    myTasksWithReminders: List<TaskItem> = emptyList(),
    onToggleTaskReminderActive: (taskId: String, active: Boolean) -> Unit = { _, _ -> },
    onSkipTaskReminderToday: (taskId: String) -> Unit = {},
    onClearTaskReminder: (taskId: String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    BackHandler { onBack() }

    val s = appStrings()
    val glass = glassStyle()
    val isDarkResolved = resolveDarkTheme(appearance.darkMode)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isEn = s.language == AppLanguage.ENGLISH

    // All accordion sections start collapsed by default for an ultra-clean initial view.
    var expandedSection by rememberSaveable { mutableStateOf<SettingsSection?>(null) }
    var showThemeStudioSheet by rememberSaveable { mutableStateOf(false) }
    var showPersonalDetailsSheet by rememberSaveable { mutableStateOf(false) }
    val toggleSection: (SettingsSection) -> Unit = { target ->
        expandedSection = if (expandedSection == target) null else target
    }

    val isDefaultGuestName = isOfflineGuest &&
        profile?.displayName in setOf("", "Guest User", "अतिथि यूज़र")

    var name by remember(profile?.displayName) { mutableStateOf(profile?.displayName.orEmpty()) }
    var photoBase64 by remember(profile?.photoBase64) { mutableStateOf(profile?.photoBase64) }
    var isProcessingPhoto by remember { mutableStateOf(false) }
    var photoError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            photoError = null
            isProcessingPhoto = true
            scope.launch {
                ProfilePhotoHelper.encodeUriToBase64(context, uri)
                    .onSuccess { encoded ->
                        photoBase64 = encoded
                    }
                    .onFailure {
                        photoError = s.profilePhotoError
                    }
                isProcessingPhoto = false
            }
        }
    }

    var reminderEnabled by remember(profile?.reminderEnabled) { mutableStateOf(profile?.reminderEnabled ?: true) }
    val initialTimes = remember(profile?.reminderTimes, profile?.reminderHour, profile?.reminderMinute) {
        profile?.effectiveReminderTimes() ?: listOf("12:00", "20:00")
    }
    var selectedTimes by remember(initialTimes) { mutableStateOf(initialTimes) }
    var reminderHintError by remember { mutableStateOf<String?>(null) }
    var showTimePickerDialog by remember { mutableStateOf(false) }

    if (showTimePickerDialog) {
        WheelTimePickerDialog(
            title = s.reminderTimePickerTitle,
            initialHour24 = 16,
            initialMinute = 0,
            confirmLabel = s.reminderConfirmAdd,
            dismissLabel = s.cancel,
            confirmTestTag = "reminder_picker_confirm",
            dismissTestTag = "reminder_picker_cancel",
            onConfirm = { hour, minute ->
                val key = ReminderTimeHelper.formatKey(hour, minute)
                when {
                    key in selectedTimes -> reminderHintError = s.reminderAlreadyAdded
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
            onDismiss = { showTimePickerDialog = false },
        )
    }

    val headerDisplayName = when {
        !name.isBlank() && !(isDefaultGuestName && name == profile?.displayName) -> name
        !profile?.displayName.isNullOrBlank() && !isDefaultGuestName -> profile?.displayName.orEmpty()
        else -> s.settingsGuestDisplayName
    }
    val headerEmail = profile?.email?.takeIf { it.isNotBlank() }
        ?: s.profileGuestEmailHint

    val activeGlobalGlassName = remember(appearance.globalGlassThemeId) {
        GlassThemeLibrary.byId(appearance.globalGlassThemeId)?.name
    }
    val customScopesCount = scopeThemeConfig.scopeThemes.size
    val themeSummary = buildString {
        append(activeGlobalGlassName ?: s.themeStudioProfileBadge(GlassThemeLibrary.allPresets.size))
        if (customScopesCount > 0) {
            append(" • ")
            append(if (isEn) "$customScopesCount custom" else "$customScopesCount कस्टम")
        }
        append(" • ")
        append(appearance.darkMode.localizedLabel(s))
    }

    if (showThemeStudioSheet) {
        ThemeStudioSheet(
            appearance = appearance,
            scopeConfig = scopeThemeConfig,
            isDarkResolved = isDarkResolved,
            initialScope = if (customScopesCount > 0) activeThemeScope else ThemeScopeKey.GLOBAL,
            onAppearanceChange = onAppearanceChange,
            onScopeConfigChange = onScopeThemeConfigChange,
            onResetAllThemes = onResetTheme,
            onNotify = { msg ->
                scope.launch { snackbarHostState.showSnackbar(msg) }
            },
            onDismiss = { showThemeStudioSheet = false },
        )
    }

    val remindersSummary = if (reminderEnabled) {
        s.settingsRowRemindersSubtitleOn(selectedTimes.size)
    } else {
        s.settingsRowRemindersSubtitleOff
    }

    val accountSummary = if (isOfflineGuest) {
        s.settingsRowAccountSubtitleGuest
    } else {
        profile?.email?.takeIf { it.isNotBlank() } ?: s.settingsRowAccountSubtitleSignedIn
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = s.profileAndSettingsTitle,
                            fontWeight = FontWeight.Bold,
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("profile_settings_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = s.backCd,
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = glass.barFill(MaterialTheme.colorScheme.background),
                    ),
                )
                if (glass.enabled) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(glass.barEdgeColor()),
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // 1. Tappable Frosted-Glass Header Card (opens Personal Details sheet!)
                if (showPersonalDetailsSheet) {
                    PersonalDetailsSheet(
                        profile = profile,
                        isOfflineGuest = isOfflineGuest,
                        isDefaultGuestName = isDefaultGuestName,
                        isProcessingPhoto = isProcessingPhoto,
                        isBusy = isBusy,
                        photoBase64 = photoBase64,
                        photoError = photoError,
                        onPickFromGallery = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        },
                        onSelectAvatar = { key ->
                            photoBase64 = if (photoBase64 == key) null else key
                            photoError = null
                        },
                        onRemovePhoto = {
                            photoBase64 = null
                            photoError = null
                        },
                        onSave = onSaveProfile,
                        onDismiss = { showPersonalDetailsSheet = false },
                    )
                }

                val headerInteraction = remember { MutableInteractionSource() }
                val headerPressed by headerInteraction.collectIsPressedAsState()
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = glass.tintedCardFill(MaterialTheme.colorScheme.primaryContainer),
                    border = rememberGlassGlowBorder(
                        active = headerPressed,
                        fallback = glass.border()
                            ?: BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                    ),
                    tonalElevation = if (glass.enabled) 0.dp else 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .floatingPressScale(headerInteraction, pressedScale = 0.98f)
                        .glassSpecularHighlight(cornerRadius = 24.dp, glowActive = headerPressed)
                        .clickable(
                            interactionSource = headerInteraction,
                            indication = LocalIndication.current,
                            onClick = { showPersonalDetailsSheet = true },
                        )
                        .testTag("settings_header_summary_card"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(contentAlignment = Alignment.BottomEnd) {
                            UserAvatar(
                                name = if (isDefaultGuestName && name == profile?.displayName) "" else name,
                                photoBase64 = photoBase64,
                                photoUrl = if (photoBase64 == null) profile?.photoUrl else null,
                                size = 64.dp,
                                singleInitialOnly = true,
                                preferPersonIconWhenBlank = true,
                            )
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                border = BorderStroke(2.dp, MaterialTheme.colorScheme.surface),
                                modifier = Modifier.size(22.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = s.settingsRowPersonalTitle,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(12.dp),
                                    )
                                }
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = headerDisplayName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = headerEmail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = s.profileTapToEditHint,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            if (!isOfflineGuest) {
                                Surface(
                                    shape = CircleShape,
                                    color = SuccessGreen.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.30f)),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CloudDone,
                                            contentDescription = null,
                                            tint = SuccessGreen,
                                            modifier = Modifier.size(13.dp),
                                        )
                                        Text(
                                            text = if (isEn) "Online" else "ऑनलाइन",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SuccessGreen,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                }
                            } else {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                                ) {
                                    Text(
                                        text = if (isEn) "Offline" else "ऑफ़लाइन",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(2.dp))

                // Quick Appearance toggle row (Dark Mode Default <-> Light Mode)
                val isDarkActive = appearance.darkMode != DarkModePreference.LIGHT
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = glass.border()
                        ?: BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                    tonalElevation = if (glass.enabled) 0.dp else 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_appearance_toggle_row"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                            modifier = Modifier.size(38.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isDarkActive) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = s.profileAppearanceTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = if (isDarkActive) s.profileAppearanceDarkSubtitle else s.profileAppearanceLightSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Switch(
                            checked = isDarkActive,
                            onCheckedChange = { darkEnabled ->
                                onAppearanceChange(
                                    appearance.copy(
                                        darkMode = if (darkEnabled) DarkModePreference.DARK else DarkModePreference.LIGHT,
                                    ),
                                    false,
                                )
                            },
                            modifier = Modifier.testTag("profile_dark_mode_switch"),
                        )
                    }
                }

                // 3. Theme & Appearance -> Opens full sleek Theme Studio sheet (180+ liquid glass themes)
                val themeRowInteraction = remember { MutableInteractionSource() }
                val themeRowPressed by themeRowInteraction.collectIsPressedAsState()
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLowest),
                    border = rememberGlassGlowBorder(
                        active = themeRowPressed,
                        fallback = glass.border()
                            ?: BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                    ),
                    tonalElevation = if (glass.enabled) 0.dp else 1.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .floatingPressScale(themeRowInteraction, pressedScale = 0.985f)
                        .glassSpecularHighlight(cornerRadius = 20.dp, glowActive = themeRowPressed)
                        .minimumInteractiveComponentSize()
                        .clickable(
                            interactionSource = themeRowInteraction,
                            indication = LocalIndication.current,
                            onClick = { showThemeStudioSheet = true },
                        )
                        .testTag("settings_accordion_theme"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                            modifier = Modifier.size(40.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Palette,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(21.dp),
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = s.themeSectionTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                ) {
                                    Text(
                                        text = s.themeStudioProfileBadge(GlassThemeLibrary.allPresets.size),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    )
                                }
                            }
                            Text(
                                text = themeSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = s.themeStudioTitle,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                // 4. Accordion Row: Language
                SettingsAccordionRow(
                    icon = Icons.Rounded.Language,
                    title = s.languageTitle,
                    subtitle = currentLanguage.nativeLabel,
                    expanded = expandedSection == SettingsSection.LANGUAGE,
                    onToggle = { toggleSection(SettingsSection.LANGUAGE) },
                    testTag = "settings_accordion_language",
                ) {
                    Text(
                        text = s.languageSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        AppLanguage.entries.forEach { lang ->
                            val selected = currentLanguage == lang
                            val langInteraction = remember { MutableInteractionSource() }
                            val langPressed by langInteraction.collectIsPressedAsState()
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLowest)
                                },
                                border = if (selected) {
                                    BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                                } else {
                                    rememberGlassGlowBorder(
                                        active = langPressed,
                                        fallback = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .floatingPressScale(langInteraction)
                                    .glassSpecularHighlight(
                                        cornerRadius = 14.dp,
                                        glowActive = langPressed || selected,
                                    )
                                    .minimumInteractiveComponentSize()
                                    .clickable(
                                        interactionSource = langInteraction,
                                        indication = LocalIndication.current,
                                        onClick = { onLanguageChange(lang) },
                                    )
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

                // 5. Accordion Row: Reminders & Timers
                SettingsAccordionRow(
                    icon = Icons.Rounded.NotificationsActive,
                    title = s.settingsRowRemindersTitle,
                    subtitle = remindersSummary,
                    expanded = expandedSection == SettingsSection.REMINDERS,
                    onToggle = { toggleSection(SettingsSection.REMINDERS) },
                    testTag = "settings_accordion_reminders",
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.autoReminderTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = s.autoReminderSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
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
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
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
                                .height(48.dp)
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

                    // Consolidated Active Task Reminders & Alarms Manager
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    Text(
                        text = s.activeTaskRemindersTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    val todayKey = DateKeys.today()
                    val pendingReminderTasks = remember(myTasksWithReminders) {
                        myTasksWithReminders.filter {
                            it.hasScheduledReminder() &&
                                it.parsedStatus != TaskStatus.COMPLETED &&
                                it.parsedStatus != TaskStatus.REJECTED
                        }
                    }
                    if (pendingReminderTasks.isEmpty()) {
                        Text(
                            text = s.activeTaskRemindersEmpty,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            pendingReminderTasks.forEach { task ->
                                val isAlarm = task.parsedReminderType == ReminderType.ALARM
                                val isSkippedToday = task.isSkippedOn(todayKey)
                                val timeLabels = task.effectiveReminderTimes()
                                    .joinToString(", ") { ReminderTimeHelper.formatDisplay(it, isEn) }
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLow),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isAlarm) {
                                            com.example.ui.theme.PendingAmber.copy(alpha = 0.45f)
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                        },
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("task_reminder_manager_item_${task.id}"),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Icon(
                                                imageVector = if (isAlarm) Icons.Rounded.Alarm else Icons.Rounded.Notifications,
                                                contentDescription = null,
                                                tint = if (isAlarm) com.example.ui.theme.PendingAmber else MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp),
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = task.title,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                Text(
                                                    text = buildString {
                                                        append(timeLabels)
                                                        if (task.repeatCountInt > 1) {
                                                            append(" • ")
                                                            append(s.taskRepeatBadge(task.repeatCountInt))
                                                        }
                                                        if (!task.reminderActive) {
                                                            append(" • ")
                                                            append(s.reminderPausedBadge)
                                                        } else if (isSkippedToday) {
                                                            append(" • ")
                                                            append(s.reminderSkippedTodayBadge)
                                                        }
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                            Switch(
                                                checked = task.reminderActive,
                                                onCheckedChange = { checked ->
                                                    onToggleTaskReminderActive(task.id, checked)
                                                },
                                                modifier = Modifier.testTag("task_reminder_toggle_${task.id}"),
                                            )
                                        }
                                        Row(
                                            horizontalArrangement = Arrangement.End,
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            if (task.reminderActive && !isSkippedToday) {
                                                TextButton(
                                                    onClick = { onSkipTaskReminderToday(task.id) },
                                                    modifier = Modifier.testTag("task_reminder_skip_${task.id}"),
                                                ) {
                                                    Icon(Icons.Rounded.SkipNext, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(4.dp))
                                                    Text(s.reminderSkipTodayBtn)
                                                }
                                            }
                                            IconButton(
                                                onClick = { onClearTaskReminder(task.id) },
                                                modifier = Modifier.testTag("task_reminder_delete_${task.id}"),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.DeleteOutline,
                                                    contentDescription = s.reminderDeleteCd,
                                                    tint = MissedRed,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 6. Accordion Row: Account (Google Sign-In / Sign Out)
                SettingsAccordionRow(
                    icon = Icons.Rounded.AccountCircle,
                    title = s.settingsRowAccountTitle,
                    subtitle = accountSummary,
                    expanded = expandedSection == SettingsSection.ACCOUNT,
                    onToggle = { toggleSection(SettingsSection.ACCOUNT) },
                    testTag = "settings_accordion_account",
                ) {
                    if (isOfflineGuest) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = glass.tintedCardFill(MaterialTheme.colorScheme.primaryContainer),
                            border = rememberGlassGlowBorder(
                                active = true,
                                fallback = BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                ),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .glassSpecularHighlight(cornerRadius = 16.dp, glowActive = true),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = s.accountSwitchOfflineNote,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Text(
                                        text = s.linkGmailCompactHint,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (!canExitToSignIn) {
                                    Text(
                                        text = s.guestConfigUnavailableNote,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                InlineGoogleSignInButton(
                                    testTag = "settings_google_sign_in_button",
                                    credentialManager = credentialManager,
                                    labelOverride = s.accountSwitchOnlineBtn,
                                    onAuthSuccess = onGoogleSignInSuccess,
                                )
                            }
                        }
                    } else {
                        // Connected Google account status pill
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SuccessGreen.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, SuccessGreen.copy(alpha = 0.32f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CloudDone,
                                    contentDescription = null,
                                    tint = SuccessGreen,
                                    modifier = Modifier.size(20.dp),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isEn) "Online Mode • Google Connected" else "ऑनलाइन मोड • Google से जुड़ा है",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = SuccessGreen,
                                    )
                                    Text(
                                        text = headerEmail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }

                        if (canExitToSignIn) {
                            val signOutInteraction = remember { MutableInteractionSource() }
                            OutlinedButton(
                                onClick = onSignOut,
                                interactionSource = signOutInteraction,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = MissedRed.copy(alpha = 0.5f),
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .floatingPressScale(signOutInteraction)
                                    .testTag("sign_out_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Logout,
                                    contentDescription = null,
                                    tint = MissedRed,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = s.signOutBtn,
                                    color = MissedRed,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }

                // 7. Subtle centered footer credit ("Designed & Built by DJM")
                Spacer(Modifier.height(14.dp))
                DjmCreditBadge(
                    onDarkBrandBackground = false,
                    modifier = Modifier.testTag("settings_credit_text"),
                )
            }
        }
    }
}

@Composable
private fun SettingsAccordionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val glass = glassStyle()
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val isGlowActive = expanded || isPressed
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 90f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "accordion_chevron_rotation",
    )

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLowest),
        border = rememberGlassGlowBorder(
            active = isGlowActive,
            fallback = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        ),
        tonalElevation = if (glass.enabled) 0.dp else 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .floatingPressScale(interactionSource)
            .glassSpecularHighlight(
                cornerRadius = 22.dp,
                glowActive = isGlowActive,
            )
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
            .testTag(testTag),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Clickable header row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 68.dp)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = LocalIndication.current,
                        onClick = onToggle,
                    )
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("${testTag}_header"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (expanded) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                    },
                    modifier = Modifier.size(40.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (expanded) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.primary
                            },
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = if (expanded) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier
                        .size(22.dp)
                        .rotate(chevronRotation),
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                ) + fadeIn(animationSpec = tween(220, easing = FastOutSlowInEasing)),
                exit = shrinkVertically(
                    animationSpec = tween(200, easing = FastOutSlowInEasing),
                ) + fadeOut(animationSpec = tween(160)),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        content = content,
                    )
                }
            }
        }
    }
}
