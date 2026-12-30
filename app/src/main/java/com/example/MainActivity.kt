package com.example

import android.Manifest
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.attemptAutoSignIn
import com.example.auth.safeCreateCredentialManager
import com.example.auth.signOutUser
import com.example.data.AppUpdateInfo
import com.example.data.AppUpdateRepository
import com.example.data.ChatRepository
import com.example.data.DateKeys
import com.example.data.DayFilter
import com.example.data.GUEST_USER_ID
import com.example.data.GuestModePreferences
import com.example.data.LocalGuestRepository
import com.example.data.PartnerLink
import com.example.data.RoleRequestStatus
import com.example.data.TaskCategory
import com.example.data.TaskDataSource
import com.example.data.TaskInviteStatus
import com.example.data.TaskItem
import com.example.data.TaskRepository
import com.example.data.TaskStatus
import com.example.firebase.FirebaseSafety
import com.example.firebase.configureAppCheck
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.i18n.LanguagePreferences
import com.example.i18n.LocalAppStrings
import com.example.i18n.appStrings
import com.example.i18n.stringsFor
import com.example.notifications.NotificationHelper
import com.example.ui.AddTaskSheet
import com.example.ui.AiSummaryScreen
import com.example.ui.AppUpdateOverlay
import com.example.ui.AuthScreen
import com.example.ui.CategoryScreen
import com.example.ui.CompleteProfileScreen
import com.example.ui.HistoryAnalysisScreen
import com.example.ui.MissedReasonDialog
import com.example.ui.NotificationCenterScreen
import com.example.ui.NotificationReadStore
import com.example.ui.PartnerChatScreen
import com.example.ui.PartnerDetailScreen
import com.example.ui.PartnerScreen
import com.example.ui.ProfileSettingsScreen
import com.example.ui.SankalpSplashOverlay
import com.example.ui.TasksScreen
import com.example.ui.UserAvatar
import com.example.ui.theme.AppearancePreferences
import com.example.ui.theme.AppearanceSettings
import com.example.ui.theme.BackdropPosterLayer
import com.example.ui.theme.DarkModePreference
import com.example.ui.theme.SankalpTheme
import com.example.ui.theme.ThemePalette
import com.example.ui.theme.floatingPressScale
import com.example.ui.theme.glassSpecularHighlight
import com.example.ui.theme.glassStyle
import com.example.ui.theme.resolveDarkTheme
import com.example.viewmodel.DataUiState
import com.example.viewmodel.SankalpViewModel
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.launch

enum class AppTab(
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    TASKS(Icons.Rounded.TaskAlt, Icons.Outlined.TaskAlt, "tab_tasks"),
    STUDY(Icons.Rounded.MenuBook, Icons.Outlined.MenuBook, "tab_study"),
    WORKOUT(Icons.Rounded.FitnessCenter, Icons.Outlined.FitnessCenter, "tab_workout"),
    PARTNER(Icons.Rounded.Group, Icons.Outlined.Group, "tab_partner");

    fun label(s: AppStrings): String = when (this) {
        TASKS -> s.navTasks
        STUDY -> s.navStudy
        WORKOUT -> s.navWorkout
        PARTNER -> s.navPartner
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must configure App Check with launch intent before Compose UI, ViewModels, or Firebase calls.
        configureAppCheck(this, intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )

        setContent {
            var appearance by remember { mutableStateOf(AppearancePreferences.load(this)) }
            val onUpdateAppearance: (AppearanceSettings) -> Unit = { updated ->
                AppearancePreferences.save(this, updated)
                appearance = updated
            }
            var showSplash by rememberSaveable { mutableStateOf(true) }
            var pendingUpdate by remember { mutableStateOf<AppUpdateInfo?>(null) }
            var updateDismissed by rememberSaveable { mutableStateOf(false) }

            // Check Firestore app_config/update on launch without requiring login.
            LaunchedEffect(Unit) {
                pendingUpdate = AppUpdateRepository.checkForUpdate(applicationContext)
            }

            SankalpTheme(appearance = appearance) {
                val isDark = resolveDarkTheme(appearance.darkMode)
                DisposableEffect(isDark) {
                    val barStyle = if (isDark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    }
                    enableEdgeToEdge(
                        statusBarStyle = barStyle,
                        navigationBarStyle = barStyle,
                    )
                    onDispose {}
                }
                val activeUpdate = pendingUpdate?.takeIf {
                    !showSplash && (it.forceUpdate || !updateDismissed)
                }
                val blurRadius = if (activeUpdate != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    12.dp
                } else {
                    0.dp
                }
                var currentLang by remember { mutableStateOf(LanguagePreferences.load(this)) }
                val rootStrings = remember(currentLang) { stringsFor(currentLang) }

                CompositionLocalProvider(LocalAppStrings provides rootStrings) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .then(if (blurRadius > 0.dp) Modifier.blur(blurRadius) else Modifier),
                        ) {
                            BackdropPosterLayer(
                                appearance = appearance,
                                isDark = isDark,
                            )
                            Surface(
                                modifier = Modifier.fillMaxSize(),
                                color = Color.Transparent,
                            ) {
                                SankalpRoot(
                                    appearance = appearance,
                                    onAppearanceChange = onUpdateAppearance,
                                    onLanguageSynced = { lang -> currentLang = lang },
                                )
                            }
                        }
                        if (activeUpdate != null) {
                            AppUpdateOverlay(
                                updateInfo = activeUpdate,
                                isDark = isDark,
                                onUpdateNow = {
                                    AppUpdateRepository.openDownloadUrl(this@MainActivity, activeUpdate.downloadUrl)
                                },
                                onDismiss = {
                                    if (!activeUpdate.forceUpdate) {
                                        updateDismissed = true
                                    }
                                },
                            )
                        }
                        if (showSplash) {
                            SankalpSplashOverlay(
                                onFinished = { showSplash = false },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SankalpRoot(
    appearance: AppearanceSettings,
    onAppearanceChange: (AppearanceSettings) -> Unit,
    onLanguageSynced: (AppLanguage) -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { safeCreateCredentialManager(context) }

    var firebaseReady by remember(context) { mutableStateOf(FirebaseSafety.isCloudAuthReady(context)) }
    val safeAuth = remember(context, firebaseReady) {
        FirebaseSafety.safeAuth(context)
    }

    var currentLanguage by remember { mutableStateOf(LanguagePreferences.load(context)) }
    val strings = remember(currentLanguage) { stringsFor(currentLanguage) }

    var currentUser by remember(safeAuth) {
        mutableStateOf(
            try {
                safeAuth?.currentUser
            } catch (_: Throwable) {
                null
            }
        )
    }
    // Automatically run in Local Guest Mode when Firebase / google-services.json is unavailable.
    var isGuestMode by remember(firebaseReady) {
        mutableStateOf(!firebaseReady || GuestModePreferences.isEnabled(context))
    }
    var checkedAutoSignIn by remember { mutableStateOf(false) }

    DisposableEffect(safeAuth) {
        if (safeAuth == null) {
            onDispose {}
        } else {
            val listener = FirebaseAuth.AuthStateListener { auth ->
                currentUser = try {
                    auth.currentUser
                } catch (_: Throwable) {
                    null
                }
            }
            try {
                safeAuth.addAuthStateListener(listener)
            } catch (_: Throwable) {
                // Safe no-op
            }
            onDispose {
                try {
                    safeAuth.removeAuthStateListener(listener)
                } catch (_: Throwable) {
                    // Safe no-op
                }
            }
        }
    }

    LaunchedEffect(safeAuth, isGuestMode) {
        if (safeAuth != null && !isGuestMode && !checkedAutoSignIn && currentUser == null) {
            checkedAutoSignIn = true
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {
                    currentUser = try {
                        safeAuth.currentUser
                    } catch (_: Throwable) {
                        null
                    }
                },
                onUnauthenticated = {},
                scope = scope,
            )
        }
    }

    val onChangeLanguage: (AppLanguage) -> Unit = { newLang ->
        if (newLang != currentLanguage) {
            LanguagePreferences.save(context, newLang)
            currentLanguage = newLang
            onLanguageSynced(newLang)
        }
    }

    val onCloudSignInSuccess: () -> Unit = {
        GuestModePreferences.setEnabled(context, false)
        isGuestMode = false
        firebaseReady = FirebaseSafety.isCloudAuthReady(context)
        currentUser = try {
            FirebaseSafety.safeAuth(context)?.currentUser
        } catch (_: Throwable) {
            null
        }
    }

    CompositionLocalProvider(LocalAppStrings provides strings) {
        when {
            currentUser != null && firebaseReady -> {
                val uid = currentUser!!.uid
                key("cloud_$uid") {
                    SankalpMainShell(
                        userId = uid,
                        isOfflineGuest = false,
                        canExitToSignIn = true,
                        currentLanguage = currentLanguage,
                        onLanguageChange = onChangeLanguage,
                        appearance = appearance,
                        onAppearanceChange = onAppearanceChange,
                        credentialManager = credentialManager,
                        onGoogleSignInSuccess = onCloudSignInSuccess,
                        onExitGuestMode = {},
                    )
                }
            }

            isGuestMode || !firebaseReady -> {
                key("guest_$GUEST_USER_ID") {
                    SankalpMainShell(
                        userId = GUEST_USER_ID,
                        isOfflineGuest = true,
                        canExitToSignIn = firebaseReady,
                        currentLanguage = currentLanguage,
                        onLanguageChange = onChangeLanguage,
                        appearance = appearance,
                        onAppearanceChange = onAppearanceChange,
                        credentialManager = credentialManager,
                        onGoogleSignInSuccess = onCloudSignInSuccess,
                        onExitGuestMode = {
                            GuestModePreferences.setEnabled(context, false)
                            isGuestMode = false
                        },
                    )
                }
            }

            else -> {
                AuthScreen(
                    currentLanguage = currentLanguage,
                    onLanguageChange = onChangeLanguage,
                    cloudAuthReady = firebaseReady,
                    onAuthSuccess = onCloudSignInSuccess,
                    onContinueGuest = {
                        GuestModePreferences.setEnabled(context, true)
                        isGuestMode = true
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SankalpMainShell(
    userId: String,
    isOfflineGuest: Boolean,
    canExitToSignIn: Boolean,
    currentLanguage: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    appearance: AppearanceSettings,
    onAppearanceChange: (AppearanceSettings) -> Unit,
    credentialManager: CredentialManager?,
    onGoogleSignInSuccess: () -> Unit,
    onExitGuestMode: () -> Unit,
) {
    val s = appStrings()
    val context = LocalContext.current
    val appContext = context.applicationContext
    val scope = rememberCoroutineScope()

    val vm: SankalpViewModel = viewModel(
        key = "${if (isOfflineGuest) "guest" else "cloud"}_$userId",
        factory = viewModelFactory {
            initializer {
                val repo: TaskDataSource = if (isOfflineGuest) {
                    LocalGuestRepository(appContext)
                } else {
                    TaskRepository.createSafe(appContext) ?: LocalGuestRepository(appContext)
                }
                SankalpViewModel(
                    appContext = appContext,
                    userId = userId,
                    repository = repo,
                )
            }
        },
    )

    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val partnerLinksState by vm.partnerLinksState.collectAsStateWithLifecycle()
    val roleRequests by vm.roleRequestsState.collectAsStateWithLifecycle()
    val connectedPeople by vm.connectedPeople.collectAsStateWithLifecycle()
    val tasksState by vm.allTasksState.collectAsStateWithLifecycle()
    val taskInvites by vm.taskInvitesState.collectAsStateWithLifecycle()
    val aiInsightState by vm.aiInsightState.collectAsStateWithLifecycle()
    val aiActionState by vm.aiActionState.collectAsStateWithLifecycle()
    val metrics by vm.dashboardMetrics.collectAsStateWithLifecycle()
    val selectedDay by vm.selectedDay.collectAsStateWithLifecycle()
    val partnerSelectedDay by vm.partnerSelectedDay.collectAsStateWithLifecycle()
    val pendingApprovalsCount by vm.pendingApprovalsCount.collectAsStateWithLifecycle()
    val snackbarMessage by vm.snackbarMessage.collectAsStateWithLifecycle()
    val isBusy by vm.isBusy.collectAsStateWithLifecycle()

    val incomingPendingInvites = remember(taskInvites, userId) {
        taskInvites.filter {
            it.receiverId == userId && it.parsedStatus == TaskInviteStatus.PENDING
        }
    }
    val incomingPendingRoleRequests = remember(roleRequests, userId) {
        roleRequests.filter {
            it.receiverId == userId && it.parsedStatus == RoleRequestStatus.PENDING
        }
    }
    val allLoadedTasks = (tasksState as? DataUiState.Success)?.data.orEmpty()
    val incomingApprovalTasks = remember(allLoadedTasks, userId) {
        allLoadedTasks.filter {
            it.ownerUid == userId && it.parsedStatus == TaskStatus.PENDING_APPROVAL
        }
    }
    val todayKey = remember { DateKeys.today() }
    val pendingReminderTasks = remember(allLoadedTasks, userId, todayKey) {
        allLoadedTasks.filter {
            it.ownerUid == userId &&
                it.dateKey == todayKey &&
                it.parsedStatus == TaskStatus.PENDING
        }
    }
    var readNotifKeys by remember { mutableStateOf(NotificationReadStore.loadReadKeys(appContext)) }
    val allNotifKeys = remember(incomingPendingRoleRequests, incomingPendingInvites, incomingApprovalTasks, pendingReminderTasks, todayKey) {
        buildList {
            incomingPendingRoleRequests.forEach { add(NotificationReadStore.keyForRoleRequest(it.id)) }
            incomingPendingInvites.forEach { add(NotificationReadStore.keyForTaskInvite(it.id)) }
            incomingApprovalTasks.forEach { add(NotificationReadStore.keyForPendingApprovalTask(it.id)) }
            pendingReminderTasks.forEach { add(NotificationReadStore.keyForReminder(it.id, todayKey)) }
        }
    }
    val unreadNotifCount = remember(allNotifKeys, readNotifKeys) {
        allNotifKeys.count { it !in readNotifKeys }
    }
    val linkedPartners = remember(partnerLinksState, userId, s.defaultPartnerName) {
        val links = (partnerLinksState as? DataUiState.Success)?.data.orEmpty()
        links.mapNotNull { link ->
            val pUid = link.partnerUidFor(userId) ?: return@mapNotNull null
            val pName = link.partnerNameFor(userId)?.ifBlank { s.defaultPartnerName } ?: s.defaultPartnerName
            pUid to pName
        }.distinctBy { it.first }
    }
    val tasksBadgeCount = pendingApprovalsCount + incomingPendingInvites.size
    val partnerBadgeCount = pendingApprovalsCount + incomingPendingRoleRequests.size

    var currentTab by rememberSaveable { mutableStateOf(AppTab.TASKS) }
    var showAddSheet by remember { mutableStateOf(false) }
    var showNotificationsSheet by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskItem?>(null) }
    var showProfileSettings by rememberSaveable { mutableStateOf(false) }
    var showHistoryScreen by rememberSaveable { mutableStateOf(false) }
    var showAiSummaryScreen by rememberSaveable { mutableStateOf(false) }
    var activePartnerDetailLinkId by rememberSaveable { mutableStateOf<String?>(null) }
    var activeChatLink by remember { mutableStateOf<PartnerLink?>(null) }
    var pendingMissedTask by remember { mutableStateOf<TaskItem?>(null) }
    val allPartnerLinks = (partnerLinksState as? DataUiState.Success)?.data.orEmpty()
    val activePartnerDetailLink = activePartnerDetailLinkId?.let { targetId ->
        allPartnerLinks.firstOrNull { it.id == targetId }
    }
    val myTasksWithReminders = remember(allLoadedTasks, userId) {
        allLoadedTasks.filter {
            it.ownerUid == userId && it.hasScheduledReminder()
        }.sortedWith(
            compareByDescending<TaskItem> { it.reminderActive }
                .thenBy { it.dateKey }
                .thenBy { it.effectiveReminderTimes().firstOrNull().orEmpty() }
        )
    }
    val chatRepository = remember(appContext, isOfflineGuest) {
        if (isOfflineGuest) null else ChatRepository.createSafe(appContext)
    }
    val snackbarHostState = remember { SnackbarHostState() }

    val handleTaskStatusChange: (String, TaskStatus) -> Unit = { taskId, status ->
        if (status == TaskStatus.MISSED) {
            val target = (tasksState as? DataUiState.Success)?.data?.firstOrNull { it.id == taskId }
            if (target != null) {
                pendingMissedTask = target
            } else {
                vm.updateTaskStatus(taskId, TaskStatus.MISSED, null)
            }
        } else {
            vm.updateTaskStatus(taskId, status, null)
        }
    }

    BackHandler(
        enabled = !showNotificationsSheet &&
            !showHistoryScreen &&
            !showAiSummaryScreen &&
            !showProfileSettings &&
            activeChatLink == null &&
            activePartnerDetailLink == null &&
            currentTab != AppTab.TASKS,
    ) {
        currentTab = AppTab.TASKS
    }

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = {},
    )

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !NotificationHelper.hasNotificationPermission(context)
        ) {
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        vm.clearSnackbar()
    }

    // Pull synced theme preferences from Firestore when a cloud profile loads.
    val loadedProfile = (profileState as? DataUiState.Success)?.data
    var syncedThemeOnce by remember(userId) { mutableStateOf(false) }
    LaunchedEffect(loadedProfile?.userId, loadedProfile?.themePreset, loadedProfile?.darkModePref, loadedProfile?.frostedGlassEnabled) {
        if (!vm.isOfflineGuest && loadedProfile != null && !syncedThemeOnce) {
            syncedThemeOnce = true
            val remotePalette = loadedProfile.themePreset?.let { ThemePalette.fromRaw(it) }
            val remoteDark = loadedProfile.darkModePref?.let { DarkModePreference.fromRaw(it) }
            if (remotePalette != null || remoteDark != null) {
                onAppearanceChange(
                    appearance.copy(
                        palette = remotePalette ?: appearance.palette,
                        darkMode = remoteDark ?: appearance.darkMode,
                        frostedGlassEnabled = loadedProfile.frostedGlassEnabled,
                    )
                )
            }
        }
    }

    val handleAppearanceUpdate: (AppearanceSettings, Boolean) -> Unit = { updated, syncCloud ->
        onAppearanceChange(updated)
        if (syncCloud && !vm.isOfflineGuest) {
            vm.updateThemePreferences(
                themePreset = updated.palette.raw,
                darkModePref = updated.darkMode.raw,
                frostedGlassEnabled = updated.frostedGlassEnabled,
            )
        }
    }

    val handleResetTheme: () -> Unit = {
        val reset = AppearanceSettings()
        onAppearanceChange(reset)
        if (!vm.isOfflineGuest) {
            vm.updateThemePreferences(
                themePreset = reset.palette.raw,
                darkModePref = reset.darkMode.raw,
                frostedGlassEnabled = reset.frostedGlassEnabled,
            )
        }
        scope.launch {
            snackbarHostState.showSnackbar(s.snackThemeReset)
        }
    }

    // Optional onboarding screen for first-time Google Sign-In users.
    if (!vm.isOfflineGuest && loadedProfile != null && !loadedProfile.profileCompleted) {
        CompleteProfileScreen(
            profile = loadedProfile,
            isBusy = isBusy,
            snackbarHostState = snackbarHostState,
            onSave = { displayName, age, gender, photoBase64 ->
                vm.updateProfileDetails(
                    displayName = displayName,
                    age = age,
                    gender = gender,
                    photoBase64 = photoBase64,
                    profileCompleted = true,
                )
            },
            onSkip = { vm.skipProfileSetup() },
        )
        return
    }

    val defaultCategoryForTab = when (currentTab) {
        AppTab.WORKOUT -> TaskCategory.WORKOUT
        AppTab.STUDY -> TaskCategory.STUDY
        else -> TaskCategory.GENERAL
    }

    if (showNotificationsSheet) {
        NotificationCenterScreen(
            incomingRoleRequests = incomingPendingRoleRequests,
            incomingTaskInvites = incomingPendingInvites,
            incomingApprovalTasks = incomingApprovalTasks,
            pendingReminderTasks = pendingReminderTasks,
            readKeys = readNotifKeys,
            isBusy = isBusy,
            onDismiss = { showNotificationsSheet = false },
            onMarkAllRead = {
                readNotifKeys = NotificationReadStore.markAllRead(appContext, allNotifKeys)
                vm.showMessage(s.snackAllNotificationsRead)
            },
            onAcceptRoleRequest = { req -> vm.acceptRoleRequest(req) },
            onDeclineRoleRequest = { reqId -> vm.declineRoleRequest(reqId) },
            onAcceptTaskInvite = { inv -> vm.acceptTaskInvite(inv) },
            onDeclineTaskInvite = { invId -> vm.declineTaskInvite(invId) },
            onAcceptApprovalTask = { taskId -> handleTaskStatusChange(taskId, TaskStatus.PENDING) },
            onDeclineApprovalTask = { taskId -> handleTaskStatusChange(taskId, TaskStatus.REJECTED) },
        )
        return
    }

    if (showAddSheet || editingTask != null) {
        val currentEditing = editingTask
        AddTaskSheet(
            initialCategory = currentEditing?.parsedCategory ?: defaultCategoryForTab,
            initialDay = selectedDay,
            editingTask = currentEditing,
            linkedPartners = linkedPartners,
            connectedPeople = connectedPeople,
            onDismiss = {
                showAddSheet = false
                editingTask = null
            },
            onSubmit = { title, notes, category, dateKey, minutes, reminderType, reminderTime, reminderTimes, reminderRepeatCount, visibility, invitePartnerUid, invitePartnerName, scheduleType, sharedWithIds, inviteRecipients ->
                if (currentEditing != null) {
                    vm.updateTask(
                        taskId = currentEditing.id,
                        title = title,
                        notes = notes,
                        category = category,
                        dateKey = dateKey,
                        targetMinutes = minutes,
                        reminderType = reminderType,
                        reminderTime = reminderTime,
                        reminderTimes = reminderTimes,
                        reminderRepeatCount = reminderRepeatCount,
                        visibility = visibility,
                        invitePartnerUid = invitePartnerUid,
                        invitePartnerName = invitePartnerName,
                        scheduleType = scheduleType,
                        sharedWithIds = sharedWithIds,
                        inviteRecipients = inviteRecipients,
                    )
                } else {
                    vm.addSelfTask(
                        title = title,
                        notes = notes,
                        category = category,
                        dateKey = dateKey,
                        targetMinutes = minutes,
                        reminderType = reminderType,
                        reminderTime = reminderTime,
                        reminderTimes = reminderTimes,
                        reminderRepeatCount = reminderRepeatCount,
                        visibility = visibility,
                        invitePartnerUid = invitePartnerUid,
                        invitePartnerName = invitePartnerName,
                        scheduleType = scheduleType,
                        sharedWithIds = sharedWithIds,
                        inviteRecipients = inviteRecipients,
                    )
                }
            },
        )
    }

    pendingMissedTask?.let { task ->
        MissedReasonDialog(
            taskTitle = task.title,
            onSaveReason = { reason ->
                vm.updateTaskStatus(task.id, TaskStatus.MISSED, reason)
                pendingMissedTask = null
            },
            onSkip = {
                vm.updateTaskStatus(task.id, TaskStatus.MISSED, null)
                pendingMissedTask = null
            },
            onDismiss = {
                pendingMissedTask = null
            },
        )
    }

    if (showHistoryScreen) {
        HistoryAnalysisScreen(
            metrics = metrics,
            onBack = { showHistoryScreen = false },
        )
        return
    }

    if (showAiSummaryScreen) {
        AiSummaryScreen(
            metrics = metrics,
            aiInsightState = aiInsightState,
            aiActionState = aiActionState,
            isOfflineGuest = vm.isOfflineGuest,
            canSignInWithGoogle = canExitToSignIn,
            credentialManager = credentialManager,
            onGoogleSignInSuccess = {
                showAiSummaryScreen = false
                showProfileSettings = false
                onGoogleSignInSuccess()
            },
            onGenerateAi = vm::generateAiSuggestions,
            onBack = { showAiSummaryScreen = false },
        )
        return
    }

    if (showProfileSettings) {
        ProfileSettingsScreen(
            profile = loadedProfile,
            currentLanguage = currentLanguage,
            onLanguageChange = { lang ->
                onLanguageChange(lang)
                scope.launch {
                    snackbarHostState.showSnackbar(stringsFor(lang).snackLanguageChanged)
                }
            },
            appearance = appearance,
            onAppearanceChange = handleAppearanceUpdate,
            onResetTheme = handleResetTheme,
            isOfflineGuest = vm.isOfflineGuest,
            canExitToSignIn = canExitToSignIn,
            isBusy = isBusy,
            snackbarHostState = snackbarHostState,
            credentialManager = credentialManager,
            onGoogleSignInSuccess = {
                showProfileSettings = false
                onGoogleSignInSuccess()
            },
            onBack = { showProfileSettings = false },
            onSaveProfile = { displayName, age, gender, photoBase64 ->
                vm.updateProfileDetails(
                    displayName = displayName,
                    age = age,
                    gender = gender,
                    photoBase64 = photoBase64,
                    profileCompleted = true,
                )
            },
            onUpdateReminder = { enabled, times ->
                vm.updateReminderSettings(enabled, times)
            },
            onSignOut = {
                showProfileSettings = false
                if (vm.isOfflineGuest) {
                    onExitGuestMode()
                } else {
                    signOutUser(
                        context = appContext,
                        credentialManager = credentialManager,
                        scope = scope,
                    )
                }
            },
            onOpenHistory = { showHistoryScreen = true },
            onOpenAiSummary = { showAiSummaryScreen = true },
            myTasksWithReminders = myTasksWithReminders,
            onToggleTaskReminderActive = vm::toggleTaskReminderActive,
            onSkipTaskReminderToday = vm::skipTaskReminderToday,
            onClearTaskReminder = vm::clearTaskReminder,
        )
        return
    }

    val openChatLink = activeChatLink
    if (openChatLink != null && chatRepository != null && !vm.isOfflineGuest) {
        PartnerChatScreen(
            userId = userId,
            myDisplayName = loadedProfile?.displayName?.ifBlank { s.defaultPartnerName } ?: s.defaultPartnerName,
            partnerLink = openChatLink,
            chatRepository = chatRepository,
            onBack = { activeChatLink = null },
        )
        return
    }

    if (activePartnerDetailLink != null) {
        PartnerDetailScreen(
            userId = userId,
            link = activePartnerDetailLink,
            roleRequests = roleRequests,
            tasksState = tasksState,
            selectedDay = partnerSelectedDay,
            isBusy = isBusy,
            onSelectDay = vm::selectPartnerDay,
            onRequestUpgrade = vm::requestRoleUpgrade,
            onUnlinkPartner = vm::unlinkPartner,
            onDeleteTask = vm::deleteTask,
            onOpenChat = { link ->
                if (!vm.isOfflineGuest && chatRepository != null && link.parsedRole.canChat) {
                    activeChatLink = link
                } else {
                    vm.showMessage(s.guestCloudOnlyError)
                }
            },
            onBack = { activePartnerDetailLinkId = null },
        )
        return
    }

    val glass = glassStyle()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail) {
                Row {
                    NavigationRail(
                        containerColor = glass.barFill(MaterialTheme.colorScheme.surfaceContainerLow),
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            val railInteraction = remember { MutableInteractionSource() }
                            val railPressed by railInteraction.collectIsPressedAsState()
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                interactionSource = railInteraction,
                                icon = {
                                    TabIconWithBadge(
                                        tab = tab,
                                        selected = selected,
                                        pressed = railPressed,
                                        pendingApprovalsCount = when (tab) {
                                            AppTab.TASKS -> tasksBadgeCount
                                            AppTab.PARTNER -> partnerBadgeCount
                                            else -> 0
                                        },
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label(s),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                modifier = Modifier
                                    .floatingPressScale(railInteraction)
                                    .testTag(tab.testTag),
                            )
                        }
                    }
                    if (glass.enabled) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(1.dp)
                                .background(glass.barEdgeColor()),
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = Color.Transparent,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    Column {
                        TopAppBar(
                            navigationIcon = {
                                if (currentTab != AppTab.TASKS) {
                                    IconButton(
                                        onClick = { currentTab = AppTab.TASKS },
                                        modifier = Modifier.testTag("top_bar_back_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                            contentDescription = s.cdBack,
                                        )
                                    }
                                }
                            },
                            title = {
                                Text(
                                    text = when (currentTab) {
                                        AppTab.TASKS -> s.appName
                                        AppTab.STUDY -> s.catStudy
                                        AppTab.WORKOUT -> s.catWorkout
                                        AppTab.PARTNER -> s.topBarPartner
                                    },
                                    fontWeight = FontWeight.Bold,
                                )
                            },
                            actions = {
                                val bellInteraction = remember { MutableInteractionSource() }
                                val bellPressed by bellInteraction.collectIsPressedAsState()
                                IconButton(
                                    onClick = { showNotificationsSheet = true },
                                    interactionSource = bellInteraction,
                                    modifier = Modifier
                                        .floatingPressScale(bellInteraction, pressedScale = 0.92f)
                                        .testTag("open_notifications_button"),
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.glassSpecularHighlight(
                                            cornerRadius = 18.dp,
                                            glowActive = bellPressed || unreadNotifCount > 0,
                                        ),
                                    ) {
                                        if (unreadNotifCount > 0) {
                                            BadgedBox(
                                                badge = {
                                                    Badge {
                                                        Text(unreadNotifCount.coerceAtMost(9).let {
                                                            if (unreadNotifCount > 9) "9+" else it.toString()
                                                        })
                                                    }
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Notifications,
                                                    contentDescription = s.cdNotificationsBell,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(22.dp),
                                                )
                                            }
                                        } else {
                                            Icon(
                                                imageVector = Icons.Rounded.Notifications,
                                                contentDescription = s.cdNotificationsBell,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(22.dp),
                                            )
                                        }
                                    }
                                }

                                val isDefaultGuestName = vm.isOfflineGuest &&
                                    loadedProfile?.displayName in setOf("", "Guest User", "अतिथि यूज़र")
                                val avatarInteraction = remember { MutableInteractionSource() }
                                val avatarPressed by avatarInteraction.collectIsPressedAsState()
                                IconButton(
                                    onClick = { showProfileSettings = true },
                                    interactionSource = avatarInteraction,
                                    modifier = Modifier
                                        .padding(end = 4.dp)
                                        .floatingPressScale(avatarInteraction, pressedScale = 0.92f)
                                        .testTag("open_settings_button"),
                                ) {
                                    UserAvatar(
                                        name = if (isDefaultGuestName) "" else loadedProfile?.displayName.orEmpty(),
                                        photoBase64 = loadedProfile?.photoBase64,
                                        photoUrl = loadedProfile?.photoUrl,
                                        size = 36.dp,
                                        singleInitialOnly = true,
                                        preferPersonIconWhenBlank = true,
                                        modifier = Modifier.glassSpecularHighlight(
                                            cornerRadius = 18.dp,
                                            glowActive = avatarPressed,
                                        ),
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
                floatingActionButton = {
                    val isTaskTab = currentTab == AppTab.TASKS || currentTab == AppTab.WORKOUT || currentTab == AppTab.STUDY
                    if (isTaskTab && selectedDay != DayFilter.YESTERDAY) {
                        val fabInteraction = remember { MutableInteractionSource() }
                        FloatingActionButton(
                            onClick = { showAddSheet = true },
                            interactionSource = fabInteraction,
                            containerColor = when (currentTab) {
                                AppTab.WORKOUT -> MaterialTheme.colorScheme.secondary
                                AppTab.STUDY -> MaterialTheme.colorScheme.tertiary
                                else -> MaterialTheme.colorScheme.primary
                            },
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier
                                .floatingPressScale(fabInteraction, pressedScale = 0.94f)
                                .testTag("fab_add_task"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = s.addTask,
                            )
                        }
                    }
                },
                bottomBar = {
                    if (!useRail) {
                        Column {
                            if (glass.enabled) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(glass.barEdgeColor()),
                                )
                            }
                            NavigationBar(
                                containerColor = glass.barFill(MaterialTheme.colorScheme.surfaceContainerLowest),
                                tonalElevation = if (glass.enabled) 0.dp else 3.dp,
                            ) {
                                AppTab.entries.forEach { tab ->
                                    val selected = currentTab == tab
                                    val navInteraction = remember { MutableInteractionSource() }
                                    val navPressed by navInteraction.collectIsPressedAsState()
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { currentTab = tab },
                                        interactionSource = navInteraction,
                                        icon = {
                                            TabIconWithBadge(
                                                tab = tab,
                                                selected = selected,
                                                pressed = navPressed,
                                                pendingApprovalsCount = when (tab) {
                                                    AppTab.TASKS -> tasksBadgeCount
                                                    AppTab.PARTNER -> partnerBadgeCount
                                                    else -> 0
                                                },
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tab.label(s),
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        },
                                        modifier = Modifier
                                            .floatingPressScale(navInteraction)
                                            .testTag(tab.testTag),
                                    )
                                }
                            }
                        }
                    }
                },
            ) { innerPadding ->
                val contentModifier = Modifier.padding(innerPadding)
                when (currentTab) {
                    AppTab.TASKS -> TasksScreen(
                        userId = userId,
                        tasksState = tasksState,
                        selectedDay = selectedDay,
                        onSelectDay = vm::selectDay,
                        onSetStatus = handleTaskStatusChange,
                        onDeleteTask = vm::deleteTask,
                        onEditTask = { task -> editingTask = task },
                        onOpenAddTask = { showAddSheet = true },
                        incomingInvites = incomingPendingInvites,
                        onAcceptInvite = vm::acceptTaskInvite,
                        onDeclineInvite = vm::declineTaskInvite,
                        modifier = contentModifier,
                    )

                    AppTab.WORKOUT -> CategoryScreen(
                        category = TaskCategory.WORKOUT,
                        userId = userId,
                        tasksState = tasksState,
                        selectedDay = selectedDay,
                        onSelectDay = vm::selectDay,
                        onQuickAdd = { title, mins ->
                            vm.addSelfTask(
                                title = title,
                                notes = "",
                                category = TaskCategory.WORKOUT,
                                dateKey = DateKeys.keyForOffset(selectedDay.offsetDays),
                                targetMinutes = mins,
                            )
                        },
                        onSetStatus = handleTaskStatusChange,
                        onDeleteTask = vm::deleteTask,
                        onEditTask = { task -> editingTask = task },
                        onOpenAddTask = { showAddSheet = true },
                        modifier = contentModifier,
                    )

                    AppTab.STUDY -> CategoryScreen(
                        category = TaskCategory.STUDY,
                        userId = userId,
                        tasksState = tasksState,
                        selectedDay = selectedDay,
                        onSelectDay = vm::selectDay,
                        onQuickAdd = { title, mins ->
                            vm.addSelfTask(
                                title = title,
                                notes = "",
                                category = TaskCategory.STUDY,
                                dateKey = DateKeys.keyForOffset(selectedDay.offsetDays),
                                targetMinutes = mins,
                            )
                        },
                        onSetStatus = handleTaskStatusChange,
                        onDeleteTask = vm::deleteTask,
                        onEditTask = { task -> editingTask = task },
                        onOpenAddTask = { showAddSheet = true },
                        modifier = contentModifier,
                    )

                    AppTab.PARTNER -> PartnerScreen(
                        userId = userId,
                        profileState = profileState,
                        partnerLinksState = partnerLinksState,
                        roleRequests = roleRequests,
                        tasksState = tasksState,
                        selectedDay = partnerSelectedDay,
                        isBusy = isBusy,
                        isOfflineGuest = vm.isOfflineGuest,
                        canSignInWithGoogle = canExitToSignIn,
                        credentialManager = credentialManager,
                        onGoogleSignInSuccess = onGoogleSignInSuccess,
                        onLinkPartner = vm::linkPartner,
                        onRotateInviteCode = vm::regenerateInviteCode,
                        onAcceptRoleRequest = vm::acceptRoleRequest,
                        onDeclineRoleRequest = vm::declineRoleRequest,
                        onSetStatus = handleTaskStatusChange,
                        onOpenPartnerDetail = { link -> activePartnerDetailLinkId = link.id },
                        onNotifyCopied = {
                            scope.launch {
                                snackbarHostState.showSnackbar(s.snackCodeCopied)
                            }
                        },
                        modifier = contentModifier,
                    )
                }
            }
        }
    }
}

@Composable
private fun TabIconWithBadge(
    tab: AppTab,
    selected: Boolean,
    pressed: Boolean = false,
    pendingApprovalsCount: Int,
) {
    val s = appStrings()
    val glass = glassStyle()
    val icon = if (selected) tab.selectedIcon else tab.unselectedIcon
    val showBadge = (tab == AppTab.TASKS || tab == AppTab.PARTNER) && pendingApprovalsCount > 0
    val glowModifier = if (glass.enabled && (selected || pressed)) {
        Modifier
            .glassSpecularHighlight(
                cornerRadius = 14.dp,
                glowActive = selected || pressed,
                accentColor = MaterialTheme.colorScheme.primary,
            )
    } else {
        Modifier
    }
    Box(modifier = glowModifier, contentAlignment = Alignment.Center) {
        if (showBadge) {
            BadgedBox(
                badge = {
                    Badge { Text(pendingApprovalsCount.coerceAtMost(9).toString()) }
                }
            ) {
                Icon(imageVector = icon, contentDescription = tab.label(s))
            }
        } else {
            Icon(
                imageVector = icon,
                contentDescription = tab.label(s),
            )
        }
    }
}
