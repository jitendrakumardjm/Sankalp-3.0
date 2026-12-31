package com.example

import android.Manifest
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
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
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.attemptAutoSignIn
import com.example.auth.safeCreateCredentialManager
import com.example.auth.signOutUser
import com.example.data.AppUpdateInfo
import com.example.data.AppUpdateRepository
import com.example.data.ChatMessageType
import com.example.data.ChatRepository
import com.example.data.DateKeys
import com.example.data.DayFilter
import com.example.data.GUEST_USER_ID
import com.example.data.GuestModePreferences
import com.example.data.LocalGuestRepository
import com.example.data.PartnerLink
import com.example.data.RoleRequestStatus
import com.example.data.StoryRepository
import com.example.data.TaskCategory
import com.example.data.TaskDataSource
import com.example.data.TaskInvite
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
import com.example.i18n.localizedLabel
import com.example.i18n.stringsFor
import com.example.notifications.NotificationHelper
import com.example.notifications.TaskAlarmScheduler
import com.example.ui.AcceptTaskCategoryDialog
import com.example.ui.AddTaskSheet
import com.example.ui.AppUpdateOverlay
import com.example.ui.AuthScreen
import com.example.ui.CategoryScreen
import com.example.ui.CelebrationEvent
import com.example.ui.CompleteProfileScreen
import com.example.ui.ConfettiCelebrationOverlay
import com.example.ui.MissedReasonDialog
import com.example.ui.ExactAlarmPermissionDialog
import com.example.ui.NotificationCenterScreen
import com.example.ui.NotificationReadStore
import com.example.ui.PartnerChatScreen
import com.example.ui.PartnerDetailScreen
import com.example.ui.PartnerScreen
import com.example.ui.PartnerTopTab
import com.example.ui.ProfileSettingsScreen
import com.example.ui.ProgressScreen
import com.example.ui.ProgressSubTab
import com.example.ui.SankalpSplashOverlay
import com.example.ui.TasksScreen
import com.example.ui.UserAvatar
import com.example.ui.theme.AppearancePreferences
import com.example.ui.theme.AppearanceSettings
import com.example.ui.theme.BackdropPosterLayer
import com.example.ui.theme.DarkModePreference
import com.example.ui.theme.GlassThemeLibrary
import com.example.ui.theme.SankalpTheme
import com.example.ui.theme.ScopeThemeConfig
import com.example.ui.theme.TabAccentKind
import com.example.ui.theme.TabPastelTheme
import com.example.ui.theme.TabThemeOverride
import com.example.ui.theme.TabThemePreferences
import com.example.ui.theme.ThemePalette
import com.example.ui.theme.ThemeScopeKey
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
    PROGRESS(Icons.Rounded.BarChart, Icons.Outlined.BarChart, "tab_progress"),
    PARTNER(Icons.Rounded.Group, Icons.Outlined.Group, "tab_partner");

    fun label(s: AppStrings): String = when (this) {
        TASKS -> s.navTasksMain
        PROGRESS -> s.navMyProgress
        PARTNER -> s.navPartner
    }
}

class MainActivity : ComponentActivity() {
    private val pendingOpenChatLinkIdState = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must configure App Check with launch intent before Compose UI, ViewModels, or Firebase calls.
        configureAppCheck(this, intent)
        NotificationHelper.ensureChannels(this)
        pendingOpenChatLinkIdState.value = intent?.getStringExtra(NotificationHelper.EXTRA_OPEN_CHAT_LINK_ID)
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
            var dismissedVersionCode by rememberSaveable { mutableStateOf<Long?>(null) }
            val lifecycleOwner = LocalLifecycleOwner.current
            val appScope = rememberCoroutineScope()

            // Check Firestore app_config/update every time the app opens or resumes (no login required).
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        appScope.launch {
                            val latest = AppUpdateRepository.checkForUpdate(applicationContext)
                            pendingUpdate = latest
                        }
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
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
                    !showSplash && (it.forceUpdate || dismissedVersionCode != it.latestVersionCode)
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
                                contentColor = MaterialTheme.colorScheme.onBackground,
                            ) {
                                SankalpRoot(
                                    appearance = appearance,
                                    onAppearanceChange = onUpdateAppearance,
                                    onLanguageSynced = { lang -> currentLang = lang },
                                    pendingOpenChatLinkId = pendingOpenChatLinkIdState.value,
                                    onConsumeOpenChatLinkId = { pendingOpenChatLinkIdState.value = null },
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
                                        dismissedVersionCode = activeUpdate.latestVersionCode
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
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val linkId = intent.getStringExtra(NotificationHelper.EXTRA_OPEN_CHAT_LINK_ID)
        if (!linkId.isNullOrBlank()) {
            pendingOpenChatLinkIdState.value = linkId
        }
    }
}

@Composable
private fun SankalpRoot(
    appearance: AppearanceSettings,
    onAppearanceChange: (AppearanceSettings) -> Unit,
    onLanguageSynced: (AppLanguage) -> Unit = {},
    pendingOpenChatLinkId: String? = null,
    onConsumeOpenChatLinkId: () -> Unit = {},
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
                        pendingOpenChatLinkId = pendingOpenChatLinkId,
                        onConsumeOpenChatLinkId = onConsumeOpenChatLinkId,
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
    pendingOpenChatLinkId: String? = null,
    onConsumeOpenChatLinkId: () -> Unit = {},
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
    val snackbarIsError by vm.snackbarIsError.collectAsStateWithLifecycle()
    val isBusy by vm.isBusy.collectAsStateWithLifecycle()
    val processingRoleRequestIds by vm.processingRoleRequestIds.collectAsStateWithLifecycle()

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
    val todayKey = DateKeys.today()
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
    var selectedTaskCategory by rememberSaveable { mutableStateOf(TaskCategory.GENERAL) }
    var showAddSheet by remember { mutableStateOf(false) }
    var showNotificationsSheet by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskItem?>(null) }
    var showProfileSettings by rememberSaveable { mutableStateOf(false) }
    var activePartnerDetailLinkId by rememberSaveable { mutableStateOf<String?>(null) }
    var activeChatLink by remember { mutableStateOf<PartnerLink?>(null) }
    var pendingMissedTask by remember { mutableStateOf<TaskItem?>(null) }
    var pendingAcceptInvite by remember { mutableStateOf<TaskInvite?>(null) }
    var pendingAcceptApprovalTask by remember { mutableStateOf<TaskItem?>(null) }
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
    val storyRepository = remember(appContext, isOfflineGuest) {
        if (isOfflineGuest) null else StoryRepository.createSafe(appContext)
    }
    val snackbarHostState = remember { SnackbarHostState() }

    // Open Private Partner Chat when user taps an incoming chat message notification.
    LaunchedEffect(pendingOpenChatLinkId, allPartnerLinks, chatRepository) {
        val targetLinkId = pendingOpenChatLinkId ?: return@LaunchedEffect
        if (isOfflineGuest || chatRepository == null || allPartnerLinks.isEmpty()) return@LaunchedEffect
        val matched = allPartnerLinks.firstOrNull { it.id == targetLinkId && it.parsedRole.canChat }
        if (matched != null) {
            showProfileSettings = false
            showNotificationsSheet = false
            activePartnerDetailLinkId = null
            currentTab = AppTab.PARTNER
            activeChatLink = matched
            onConsumeOpenChatLinkId()
        }
    }

    // Listen for new incoming partner chat messages and raise a local Android notification
    // when the user is not currently viewing that exact chat screen.
    val chatEligibleLinks = remember(allPartnerLinks, userId) {
        allPartnerLinks.filter { link ->
            link.parsedRole.canChat && !link.partnerUidFor(userId).isNullOrBlank()
        }
    }
    val knownChatMessageIds = remember(userId) { mutableMapOf<String, Set<String>>() }
    val seededChatIds = remember(userId) { mutableSetOf<String>() }
    LaunchedEffect(userId, chatEligibleLinks, chatRepository, isOfflineGuest) {
        if (isOfflineGuest || chatRepository == null || chatEligibleLinks.isEmpty()) return@LaunchedEffect
        chatEligibleLinks.forEach { link ->
            val partnerUid = link.partnerUidFor(userId).orEmpty()
            val chatId = DateKeys.pairDocId(userId, partnerUid)
            launch {
                chatRepository.observeMessages(chatId).collect { list ->
                    val currentIds = list.map { it.id }.filter { it.isNotBlank() }.toSet()
                    if (!seededChatIds.contains(chatId)) {
                        seededChatIds.add(chatId)
                        knownChatMessageIds[chatId] = currentIds
                        return@collect
                    }
                    val prevIds = knownChatMessageIds[chatId].orEmpty()
                    val newlyArrived = list.filter { msg ->
                        msg.id.isNotBlank() &&
                            msg.id !in prevIds &&
                            msg.senderId != userId &&
                            !msg.isDeleted &&
                            msg.parsedType == ChatMessageType.TEXT
                    }
                    knownChatMessageIds[chatId] = prevIds + currentIds
                    if (NotificationHelper.activeOpenChatId != chatId) {
                        val latest = newlyArrived.lastOrNull()
                        if (latest != null) {
                            val senderDisplay = latest.senderName
                                .ifBlank { link.partnerNameFor(userId).orEmpty() }
                                .ifBlank { s.defaultPartnerName }
                            NotificationHelper.showChatMessageNotification(
                                context = appContext,
                                chatId = chatId,
                                linkId = link.id,
                                messageId = latest.id,
                                senderName = senderDisplay,
                                messagePreview = latest.text,
                            )
                        }
                    }
                }
            }
        }
    }

    val navigateAfterTaskAccepted: (TaskCategory, String) -> Unit = { category, effectiveDateKey ->
        val tabLabel = category.localizedLabel(s)
        Toast.makeText(context, s.taskAddedToTabToast(tabLabel), Toast.LENGTH_SHORT).show()
        currentTab = AppTab.TASKS
        selectedTaskCategory = category
        when (effectiveDateKey) {
            DateKeys.keyForOffset(0) -> vm.selectDay(DayFilter.TODAY)
            DateKeys.keyForOffset(1) -> vm.selectDay(DayFilter.TOMORROW)
            DateKeys.keyForOffset(-1) -> vm.selectDay(DayFilter.YESTERDAY)
        }
        showNotificationsSheet = false
    }

    var celebrationEvent by remember { mutableStateOf<CelebrationEvent?>(null) }

    val handleTaskStatusChange: (String, TaskStatus) -> Unit = { taskId, status ->
        try {
            if (taskId.isNotBlank()) {
                val allTasks = (tasksState as? DataUiState.Success)?.data.orEmpty()
                val target = allTasks.firstOrNull { it.id == taskId }
                when {
                    status == TaskStatus.PENDING && target?.parsedStatus == TaskStatus.PENDING_APPROVAL -> {
                        pendingAcceptApprovalTask = target
                    }
                    status == TaskStatus.MISSED -> {
                        if (target != null) {
                            pendingMissedTask = target
                        } else {
                            vm.updateTaskStatus(taskId, TaskStatus.MISSED, null)
                        }
                    }
                    status == TaskStatus.COMPLETED -> {
                        val alreadyDone = target?.parsedStatus == TaskStatus.COMPLETED
                        if (!alreadyDone) {
                            try {
                                val relevantDateKey = target?.dateKey?.takeIf { it.isNotBlank() }
                                    ?: DateKeys.keyForOffset(selectedDay.offsetDays)
                                val scopeCategory = if (currentTab == AppTab.TASKS) {
                                    selectedTaskCategory
                                } else {
                                    null
                                }
                                val scopeTasks = allTasks.filter {
                                    it.ownerUid == userId &&
                                        it.dateKey == relevantDateKey &&
                                        it.parsedStatus != TaskStatus.PENDING_APPROVAL &&
                                        it.parsedStatus != TaskStatus.REJECTED &&
                                        (scopeCategory == null || it.parsedCategory == scopeCategory)
                                }
                                val willCompleteAll = scopeTasks.isNotEmpty() && scopeTasks.all {
                                    it.id == taskId || it.parsedStatus == TaskStatus.COMPLETED
                                }
                                val message = if (willCompleteAll) {
                                    if (scopeCategory != null) {
                                        s.celebrationAllDoneTab(scopeCategory.localizedLabel(s))
                                    } else {
                                        s.celebrationAllDoneToday
                                    }
                                } else {
                                    val msgs = s.celebrationTaskMessages
                                    if (msgs.isNotEmpty()) {
                                        val seed = (taskId.hashCode() xor System.currentTimeMillis().toInt())
                                        val safeIdx = Math.floorMod(seed, msgs.size)
                                        msgs[safeIdx]
                                    } else {
                                        s.snackTaskCompleted
                                    }
                                }
                                celebrationEvent = CelebrationEvent(
                                    id = System.currentTimeMillis(),
                                    isAllComplete = willCompleteAll,
                                    message = message,
                                )
                            } catch (_: Throwable) {
                                // Never block or crash task completion if celebration fails.
                            }
                        }
                        vm.updateTaskStatus(
                            taskId = taskId,
                            newStatus = TaskStatus.COMPLETED,
                            missedReason = null,
                            suppressCompletedSnackbar = !alreadyDone,
                        )
                    }
                    else -> vm.updateTaskStatus(taskId, status, null)
                }
            }
        } catch (err: Throwable) {
            scope.launch {
                try {
                    snackbarHostState.showSnackbar(
                        err.localizedMessage ?: "Could not update task status."
                    )
                } catch (_: Throwable) {
                    // Safe no-op
                }
            }
        }
    }

    BackHandler(
        enabled = !showNotificationsSheet &&
            !showProfileSettings &&
            activeChatLink == null &&
            activePartnerDetailLink == null &&
            currentTab != AppTab.TASKS,
    ) {
        currentTab = AppTab.TASKS
    }

    var showUpfrontExactAlarmDialog by remember { mutableStateOf(false) }

    val proceedToExactAlarmCheck: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            !TaskAlarmScheduler.canScheduleExactAlarms(context)
        ) {
            showUpfrontExactAlarmDialog = true
        } else {
            TaskAlarmScheduler.markUpfrontPermissionFlowCompleted(appContext)
        }
    }

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = {
            // Immediately continue to the Exact Alarm check after the system notification step.
            proceedToExactAlarmCheck()
        },
    )

    LaunchedEffect(Unit) {
        val alreadyPrompted = TaskAlarmScheduler.hasCompletedUpfrontPermissionFlow(appContext)
        if (!alreadyPrompted) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                !NotificationHelper.hasNotificationPermission(context)
            ) {
                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                proceedToExactAlarmCheck()
            }
        }
    }

    if (showUpfrontExactAlarmDialog) {
        ExactAlarmPermissionDialog(
            onAllow = {
                TaskAlarmScheduler.markUpfrontPermissionFlowCompleted(appContext)
                showUpfrontExactAlarmDialog = false
                TaskAlarmScheduler.openExactAlarmSettings(context)
            },
            onNotNow = {
                TaskAlarmScheduler.markUpfrontPermissionFlowCompleted(appContext)
                showUpfrontExactAlarmDialog = false
            },
        )
    }

    LaunchedEffect(snackbarMessage, snackbarIsError) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(
            message = msg,
            duration = if (snackbarIsError) SnackbarDuration.Long else SnackbarDuration.Short,
        )
        vm.clearSnackbar()
    }

    // Local + Firestore-synced per-tab / per-sub-tab theme scope config
    var scopeThemeConfig by remember(appContext) {
        mutableStateOf(TabThemePreferences.loadScopeConfig(appContext))
    }
    var activeProgressSubTab by rememberSaveable { mutableStateOf(ProgressSubTab.TODAY) }
    var activePartnerTopTab by rememberSaveable { mutableStateOf(PartnerTopTab.CIRCLE) }

    val handleScopeThemeConfigChange: (ScopeThemeConfig) -> Unit = { updated ->
        scopeThemeConfig = updated
        TabThemePreferences.saveScopeConfig(appContext, updated)
        if (!vm.isOfflineGuest) {
            vm.updateThemePreferences(
                themePreset = appearance.palette.raw,
                darkModePref = appearance.darkMode.raw,
                frostedGlassEnabled = appearance.frostedGlassEnabled,
                glassThemeId = appearance.globalGlassThemeId ?: "",
                tabThemesJson = updated.toJson(),
            )
        }
    }

    // Pull synced theme preferences from Firestore when a cloud profile loads.
    val loadedProfile = (profileState as? DataUiState.Success)?.data
    var syncedThemeOnce by remember(userId) { mutableStateOf(false) }
    LaunchedEffect(
        loadedProfile?.userId,
        loadedProfile?.themePreset,
        loadedProfile?.darkModePref,
        loadedProfile?.frostedGlassEnabled,
        loadedProfile?.glassThemeId,
        loadedProfile?.tabThemesJson,
    ) {
        if (!vm.isOfflineGuest && loadedProfile != null && !syncedThemeOnce) {
            syncedThemeOnce = true
            val remotePalette = loadedProfile.themePreset?.let { ThemePalette.fromRaw(it) }
            val remoteDark = loadedProfile.darkModePref?.let { DarkModePreference.fromRaw(it) }
            val remoteGlassId = loadedProfile.glassThemeId?.takeIf { it.isNotBlank() && GlassThemeLibrary.byId(it) != null }
            if (remotePalette != null || remoteDark != null || remoteGlassId != null) {
                onAppearanceChange(
                    appearance.copy(
                        palette = remotePalette ?: appearance.palette,
                        darkMode = remoteDark ?: appearance.darkMode,
                        frostedGlassEnabled = loadedProfile.frostedGlassEnabled,
                        globalGlassThemeId = remoteGlassId ?: appearance.globalGlassThemeId,
                    )
                )
            }
            val remoteScopeJson = loadedProfile.tabThemesJson
            if (!remoteScopeJson.isNullOrBlank()) {
                val parsed = ScopeThemeConfig.fromJson(remoteScopeJson)
                if (parsed.scopeThemes.isNotEmpty() || scopeThemeConfig.scopeThemes.isEmpty()) {
                    scopeThemeConfig = parsed
                    TabThemePreferences.saveScopeConfig(appContext, parsed)
                }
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
                glassThemeId = updated.globalGlassThemeId ?: "",
                tabThemesJson = scopeThemeConfig.toJson(),
            )
        }
    }

    val handleResetTheme: () -> Unit = {
        val reset = AppearanceSettings()
        val emptyScopes = ScopeThemeConfig()
        onAppearanceChange(reset)
        scopeThemeConfig = emptyScopes
        TabThemePreferences.resetAll(appContext)
        if (!vm.isOfflineGuest) {
            vm.updateThemePreferences(
                themePreset = reset.palette.raw,
                darkModePref = reset.darkMode.raw,
                frostedGlassEnabled = reset.frostedGlassEnabled,
                glassThemeId = "",
                tabThemesJson = "",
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

    val defaultCategoryForTab = if (currentTab == AppTab.TASKS) {
        selectedTaskCategory
    } else {
        TaskCategory.GENERAL
    }

    pendingAcceptInvite?.let { invite ->
        AcceptTaskCategoryDialog(
            taskTitle = invite.taskTitle,
            senderName = invite.senderName,
            defaultCategory = invite.parsedCategory,
            onSelectCategory = { chosenCategory ->
                pendingAcceptInvite = null
                vm.acceptTaskInvite(invite, chosenCategory) { savedCat, effectiveDateKey ->
                    navigateAfterTaskAccepted(savedCat, effectiveDateKey)
                }
            },
            onDismiss = { pendingAcceptInvite = null },
        )
    }

    pendingAcceptApprovalTask?.let { task ->
        AcceptTaskCategoryDialog(
            taskTitle = task.title,
            senderName = task.createdByName,
            defaultCategory = task.parsedCategory,
            onSelectCategory = { chosenCategory ->
                pendingAcceptApprovalTask = null
                vm.acceptApprovalTask(task, chosenCategory) { savedCat, effectiveDateKey ->
                    navigateAfterTaskAccepted(savedCat, effectiveDateKey)
                }
            },
            onDismiss = { pendingAcceptApprovalTask = null },
        )
    }

    if (showNotificationsSheet) {
        NotificationCenterScreen(
            incomingRoleRequests = incomingPendingRoleRequests,
            incomingTaskInvites = incomingPendingInvites,
            incomingApprovalTasks = incomingApprovalTasks,
            pendingReminderTasks = pendingReminderTasks,
            readKeys = readNotifKeys,
            isBusy = isBusy,
            processingRoleRequestIds = processingRoleRequestIds,
            snackbarHostState = snackbarHostState,
            onDismiss = { showNotificationsSheet = false },
            onMarkAllRead = {
                readNotifKeys = NotificationReadStore.markAllRead(appContext, allNotifKeys)
                vm.showMessage(s.snackAllNotificationsRead)
            },
            onAcceptRoleRequest = { req -> vm.acceptRoleRequest(req) },
            onDeclineRoleRequest = { reqId -> vm.declineRoleRequest(reqId) },
            onAcceptTaskInvite = { inv -> pendingAcceptInvite = inv },
            onDeclineTaskInvite = { invId -> vm.declineTaskInvite(invId) },
            onAcceptApprovalTask = { taskId ->
                val target = allLoadedTasks.firstOrNull { it.id == taskId }
                if (target != null) {
                    pendingAcceptApprovalTask = target
                } else {
                    handleTaskStatusChange(taskId, TaskStatus.PENDING)
                }
            },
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
            scopeThemeConfig = scopeThemeConfig,
            onScopeThemeConfigChange = handleScopeThemeConfigChange,
            activeThemeScope = when (currentTab) {
                AppTab.TASKS -> when (selectedTaskCategory) {
                    TaskCategory.GENERAL -> ThemeScopeKey.SUB_TASKS_GENERAL
                    TaskCategory.STUDY -> ThemeScopeKey.SUB_TASKS_STUDY
                    TaskCategory.WORKOUT -> ThemeScopeKey.SUB_TASKS_WORKOUT
                }
                AppTab.PROGRESS -> when (activeProgressSubTab) {
                    ProgressSubTab.TODAY -> ThemeScopeKey.SUB_PROGRESS_TODAY
                    ProgressSubTab.HISTORY -> ThemeScopeKey.SUB_PROGRESS_HISTORY
                    ProgressSubTab.AI_SUMMARY -> ThemeScopeKey.SUB_PROGRESS_AI
                }
                AppTab.PARTNER -> when (activePartnerTopTab) {
                    PartnerTopTab.CIRCLE -> ThemeScopeKey.SUB_CIRCLE_PEOPLE
                    PartnerTopTab.NEW -> ThemeScopeKey.SUB_CIRCLE_ADD_NEW
                }
            },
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
            onSaveProfile = { displayName, age, gender, photoBase64, state, district ->
                vm.updateProfileDetails(
                    displayName = displayName,
                    age = age,
                    gender = gender,
                    photoBase64 = photoBase64,
                    profileCompleted = true,
                    state = state,
                    district = district,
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

    val outerIsDark = resolveDarkTheme(appearance.darkMode)
    val hostActivity = LocalContext.current as? ComponentActivity
    val tabThemeOverrides = remember(appContext, scopeThemeConfig) { TabThemePreferences.loadAll(appContext) }
    val activeAccentKind = when (currentTab) {
        AppTab.TASKS -> TabAccentKind.GENERAL     // Royal Blue / Cyan
        AppTab.PROGRESS -> TabAccentKind.STUDY    // Emerald Green / Teal
        AppTab.PARTNER -> TabAccentKind.PARTNER   // Amber Gold / Warm Violet
    }
    val activeScopeKey = when (currentTab) {
        AppTab.TASKS -> when (selectedTaskCategory) {
            TaskCategory.GENERAL -> ThemeScopeKey.SUB_TASKS_GENERAL
            TaskCategory.STUDY -> ThemeScopeKey.SUB_TASKS_STUDY
            TaskCategory.WORKOUT -> ThemeScopeKey.SUB_TASKS_WORKOUT
        }
        AppTab.PROGRESS -> when (activeProgressSubTab) {
            ProgressSubTab.TODAY -> ThemeScopeKey.SUB_PROGRESS_TODAY
            ProgressSubTab.HISTORY -> ThemeScopeKey.SUB_PROGRESS_HISTORY
            ProgressSubTab.AI_SUMMARY -> ThemeScopeKey.SUB_PROGRESS_AI
        }
        AppTab.PARTNER -> when (activePartnerTopTab) {
            PartnerTopTab.CIRCLE -> ThemeScopeKey.SUB_CIRCLE_PEOPLE
            PartnerTopTab.NEW -> ThemeScopeKey.SUB_CIRCLE_ADD_NEW
        }
    }
    val activeGlassPreset = remember(activeScopeKey, scopeThemeConfig, appearance.globalGlassThemeId) {
        val resolvedId = scopeThemeConfig.resolveGlassThemeId(activeScopeKey, appearance.globalGlassThemeId)
        GlassThemeLibrary.byId(resolvedId)
    }
    val activeTabOverride = tabThemeOverrides[activeAccentKind.name] ?: TabThemeOverride()
    val isPerTabThemeActive = appearance.perTabPastelEnabled || activeTabOverride.isCustomized || activeGlassPreset != null

    TabPastelTheme(
        tab = activeAccentKind,
        enabled = isPerTabThemeActive,
        appearance = appearance,
        override = activeTabOverride,
        glassPresetOverride = activeGlassPreset,
        preferDarkMode = outerIsDark,
    ) { isTabDark ->
        val tabGlass = glassStyle()

        if (isPerTabThemeActive && hostActivity != null) {
            DisposableEffect(hostActivity, isTabDark, outerIsDark) {
                val tabBarStyle = if (isTabDark) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                hostActivity.enableEdgeToEdge(
                    statusBarStyle = tabBarStyle,
                    navigationBarStyle = tabBarStyle,
                )
                onDispose {
                    val restoreBar = if (outerIsDark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    }
                    hostActivity.enableEdgeToEdge(
                        statusBarStyle = restoreBar,
                        navigationBarStyle = restoreBar,
                    )
                }
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            val targetGlowCenterX = when (currentTab) {
                AppTab.TASKS -> 0.18f
                AppTab.PROGRESS -> 0.50f
                AppTab.PARTNER -> 0.82f
            }
            val glowCenterX by animateFloatAsState(
                targetValue = targetGlowCenterX,
                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
                label = "tab_glow_center_x",
            )

            if (isPerTabThemeActive) {
                val baseBg = MaterialTheme.colorScheme.background
                val primaryColor = MaterialTheme.colorScheme.primary
                val secondaryColor = MaterialTheme.colorScheme.secondary
                val bottomWashTop = primaryColor.copy(alpha = if (isTabDark) 0.18f else 0.14f)
                val bottomWashMid = secondaryColor.copy(alpha = if (isTabDark) 0.08f else 0.06f)
                val primaryPlumeCore = primaryColor.copy(alpha = if (isTabDark) 0.30f else 0.18f)
                val primaryPlumeSoft = primaryColor.copy(alpha = if (isTabDark) 0.11f else 0.07f)
                val secondaryBloomCore = secondaryColor.copy(alpha = if (isTabDark) 0.18f else 0.11f)
                val secondaryBloomSoft = secondaryColor.copy(alpha = if (isTabDark) 0.06f else 0.04f)
                val upperAmbient = primaryColor.copy(alpha = if (isTabDark) 0.10f else 0.06f)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .drawWithCache {
                            if (size.width <= 0f || size.height <= 0f) {
                                return@drawWithCache onDrawBehind {
                                    drawRect(color = baseBg)
                                }
                            }
                            // Subtle bottom-to-top full-screen ambient tint wash
                            val verticalWash = Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to upperAmbient,
                                    0.38f to Color.Transparent,
                                    0.72f to bottomWashMid,
                                    1.0f to bottomWashTop,
                                ),
                            )
                            // Primary glow plume radiating upward from behind the active bottom tab
                            val activeTabPlume = Brush.radialGradient(
                                colors = listOf(primaryPlumeCore, primaryPlumeSoft, Color.Transparent),
                                center = Offset(size.width * glowCenterX, size.height * 0.98f),
                                radius = (size.maxDimension * 0.72f).coerceAtLeast(1f),
                            )
                            // Secondary dual-tone ambient bloom floating across upper-opposite quadrant
                            val secondaryX = 1f - (glowCenterX * 0.75f + 0.12f)
                            val secondaryOrb = Brush.radialGradient(
                                colors = listOf(secondaryBloomCore, secondaryBloomSoft, Color.Transparent),
                                center = Offset(size.width * secondaryX, size.height * 0.22f),
                                radius = (size.maxDimension * 0.60f).coerceAtLeast(1f),
                            )
                            onDrawBehind {
                                drawRect(color = baseBg)
                                drawRect(brush = verticalWash)
                                drawRect(brush = activeTabPlume)
                                drawRect(brush = secondaryOrb)
                            }
                        },
                )
            }

            Row(modifier = Modifier.fillMaxSize()) {
                if (useRail) {
                    Row {
                        NavigationRail(
                            containerColor = tabGlass.barFill(MaterialTheme.colorScheme.surfaceContainerLow),
                            contentColor = MaterialTheme.colorScheme.onBackground,
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                val railInteraction = remember { MutableInteractionSource() }
                                val railPressed by railInteraction.collectIsPressedAsState()
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    interactionSource = railInteraction,
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = if (isTabDark) 0.24f else 0.16f),
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.62f),
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.62f),
                                    ),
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
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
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
                        if (tabGlass.enabled) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .width(1.dp)
                                    .background(tabGlass.barEdgeColor()),
                            )
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = Color.Transparent,
                    contentColor = MaterialTheme.colorScheme.onBackground,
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
                                        AppTab.PROGRESS -> s.navMyProgress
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
                                containerColor = tabGlass.barFill(MaterialTheme.colorScheme.background),
                                titleContentColor = MaterialTheme.colorScheme.onBackground,
                                navigationIconContentColor = MaterialTheme.colorScheme.onBackground,
                                actionIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        )
                        if (tabGlass.enabled) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(tabGlass.barEdgeColor()),
                            )
                        }
                    }
                },
                floatingActionButton = {
                    if (currentTab == AppTab.TASKS && selectedDay != DayFilter.YESTERDAY) {
                        val fabInteraction = remember { MutableInteractionSource() }
                        FloatingActionButton(
                            onClick = { showAddSheet = true },
                            interactionSource = fabInteraction,
                            containerColor = when (selectedTaskCategory) {
                                TaskCategory.WORKOUT -> MaterialTheme.colorScheme.secondary
                                TaskCategory.STUDY -> MaterialTheme.colorScheme.tertiary
                                TaskCategory.GENERAL -> MaterialTheme.colorScheme.primary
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
                            if (tabGlass.enabled) {
                                val edgeBase = tabGlass.barEdgeColor()
                                val edgeHighlight = MaterialTheme.colorScheme.primary.copy(alpha = if (isTabDark) 0.78f else 0.62f)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.2.dp)
                                        .drawWithCache {
                                            val glowEdge = Brush.horizontalGradient(
                                                0.0f to edgeBase,
                                                (glowCenterX - 0.24f).coerceAtLeast(0f) to edgeBase,
                                                glowCenterX.coerceIn(0.01f, 0.99f) to edgeHighlight,
                                                (glowCenterX + 0.24f).coerceAtMost(1f) to edgeBase,
                                                1.0f to edgeBase,
                                            )
                                            onDrawBehind {
                                                drawRect(brush = glowEdge)
                                            }
                                        },
                                )
                            }
                            Surface(
                                color = tabGlass.barFill(MaterialTheme.colorScheme.surfaceContainerLowest),
                                tonalElevation = if (tabGlass.enabled) 0.dp else 3.dp,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .navigationBarsPadding()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    AppTab.entries.forEach { tab ->
                                        val selected = currentTab == tab
                                        val navInteraction = remember { MutableInteractionSource() }
                                        val navPressed by navInteraction.collectIsPressedAsState()
                                        val accent = MaterialTheme.colorScheme.primary
                                        val navAnimSpec = tween<Color>(durationMillis = 360, easing = FastOutSlowInEasing)
                                        val pillFill by animateColorAsState(
                                            targetValue = if (selected) accent.copy(alpha = if (isTabDark) 0.22f else 0.16f) else Color.Transparent,
                                            animationSpec = navAnimSpec,
                                            label = "nav_pill_fill_${tab.name}",
                                        )
                                        val pillBorder by animateColorAsState(
                                            targetValue = if (selected) accent.copy(alpha = if (isTabDark) 0.72f else 0.56f) else Color.Transparent,
                                            animationSpec = navAnimSpec,
                                            label = "nav_pill_border_${tab.name}",
                                        )
                                        val itemFg by animateColorAsState(
                                            targetValue = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.62f),
                                            animationSpec = navAnimSpec,
                                            label = "nav_item_fg_${tab.name}",
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(18.dp),
                                            color = pillFill,
                                            border = if (selected) BorderStroke(1.25.dp, pillBorder) else null,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(54.dp)
                                                .floatingPressScale(navInteraction)
                                                .glassSpecularHighlight(
                                                    cornerRadius = 18.dp,
                                                    glowActive = selected || navPressed,
                                                    accentColor = accent,
                                                )
                                                .clickable(
                                                    interactionSource = navInteraction,
                                                    indication = null,
                                                    onClick = { currentTab = tab },
                                                )
                                                .testTag(tab.testTag),
                                        ) {
                                            androidx.compose.foundation.layout.Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(horizontal = 6.dp),
                                            ) {
                                                androidx.compose.runtime.CompositionLocalProvider(
                                                    androidx.compose.material3.LocalContentColor provides itemFg,
                                                ) {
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
                                                }
                                                Text(
                                                    text = tab.label(s),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                    color = itemFg,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                    }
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
                        selectedCategory = selectedTaskCategory,
                        onSelectCategory = { selectedTaskCategory = it },
                        selectedDay = selectedDay,
                        onSelectDay = vm::selectDay,
                        onQuickAdd = { category, title, mins ->
                            vm.addSelfTask(
                                title = title,
                                notes = "",
                                category = category,
                                dateKey = DateKeys.keyForOffset(selectedDay.offsetDays),
                                targetMinutes = mins,
                            )
                        },
                        onSetStatus = handleTaskStatusChange,
                        onDeleteTask = vm::deleteTask,
                        onEditTask = { task -> editingTask = task },
                        onUpdateReminderTime = vm::updateTaskReminderTime,
                        onOpenAddTask = { showAddSheet = true },
                        incomingInvites = incomingPendingInvites,
                        onAcceptInvite = { inv -> pendingAcceptInvite = inv },
                        onDeclineInvite = vm::declineTaskInvite,
                        modifier = contentModifier,
                    )

                    AppTab.PROGRESS -> ProgressScreen(
                        metrics = metrics,
                        aiInsightState = aiInsightState,
                        aiActionState = aiActionState,
                        profile = loadedProfile,
                        tasksState = tasksState,
                        isOfflineGuest = vm.isOfflineGuest,
                        canSignInWithGoogle = canExitToSignIn,
                        credentialManager = credentialManager,
                        onGoogleSignInSuccess = onGoogleSignInSuccess,
                        onGenerateAi = vm::generateAiSuggestions,
                        onSubTabChanged = { activeProgressSubTab = it },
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
                        processingRoleRequestIds = processingRoleRequestIds,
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
                        onTopTabChanged = { activePartnerTopTab = it },
                        storyRepository = storyRepository,
                        onUpdateProfilePhoto = { encoded ->
                            val currentProfile = (profileState as? DataUiState.Success)?.data
                            if (currentProfile != null) {
                                vm.updateProfileDetails(
                                    displayName = currentProfile.displayName.ifBlank { s.storiesYourStory },
                                    age = currentProfile.age,
                                    gender = currentProfile.gender,
                                    photoBase64 = encoded,
                                    profileCompleted = currentProfile.profileCompleted,
                                    state = currentProfile.state,
                                    district = currentProfile.district,
                                )
                            }
                        },
                        modifier = contentModifier,
                    )
                }
            }
        }

            ConfettiCelebrationOverlay(
                event = celebrationEvent,
                onFinished = { celebrationEvent = null },
            )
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
