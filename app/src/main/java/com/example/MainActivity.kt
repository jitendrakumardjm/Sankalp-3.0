package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Settings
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
import com.example.data.DateKeys
import com.example.data.GUEST_USER_ID
import com.example.data.GuestModePreferences
import com.example.data.LocalGuestRepository
import com.example.data.TaskCategory
import com.example.data.TaskDataSource
import com.example.data.TaskRepository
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
import com.example.ui.AuthScreen
import com.example.ui.CategoryScreen
import com.example.ui.PartnerScreen
import com.example.ui.ProgressScreen
import com.example.ui.SettingsProfileSheet
import com.example.ui.TasksScreen
import com.example.ui.theme.SankalpTheme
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
    WORKOUT(Icons.Rounded.FitnessCenter, Icons.Outlined.FitnessCenter, "tab_workout"),
    STUDY(Icons.Rounded.MenuBook, Icons.Outlined.MenuBook, "tab_study"),
    PROGRESS(Icons.Rounded.Insights, Icons.Outlined.Insights, "tab_progress"),
    PARTNER(Icons.Rounded.Group, Icons.Outlined.Group, "tab_partner");

    fun label(s: AppStrings): String = when (this) {
        TASKS -> s.navTasks
        WORKOUT -> s.navWorkout
        STUDY -> s.navStudy
        PROGRESS -> s.navProgress
        PARTNER -> s.navPartner
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must configure App Check with launch intent before Compose UI, ViewModels, or Firebase calls.
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            SankalpTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    SankalpRoot()
                }
            }
        }
    }
}

@Composable
private fun SankalpRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { safeCreateCredentialManager(context) }

    val firebaseReady = remember(context) { FirebaseSafety.isCloudAuthReady(context) }
    val safeAuth = remember(context, firebaseReady) {
        if (firebaseReady) FirebaseSafety.safeAuth(context) else null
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
                        credentialManager = credentialManager,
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
                        credentialManager = credentialManager,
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
                    onAuthSuccess = {
                        currentUser = try {
                            safeAuth?.currentUser
                        } catch (_: Throwable) {
                            null
                        }
                    },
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
    credentialManager: CredentialManager?,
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
    val tasksState by vm.allTasksState.collectAsStateWithLifecycle()
    val aiInsightState by vm.aiInsightState.collectAsStateWithLifecycle()
    val aiActionState by vm.aiActionState.collectAsStateWithLifecycle()
    val metrics by vm.dashboardMetrics.collectAsStateWithLifecycle()
    val selectedDay by vm.selectedDay.collectAsStateWithLifecycle()
    val partnerSelectedDay by vm.partnerSelectedDay.collectAsStateWithLifecycle()
    val pendingApprovalsCount by vm.pendingApprovalsCount.collectAsStateWithLifecycle()
    val snackbarMessage by vm.snackbarMessage.collectAsStateWithLifecycle()
    val isBusy by vm.isBusy.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(AppTab.TASKS) }
    var showAddSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    BackHandler(enabled = currentTab != AppTab.TASKS) {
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

    val defaultCategoryForTab = when (currentTab) {
        AppTab.WORKOUT -> TaskCategory.WORKOUT
        AppTab.STUDY -> TaskCategory.STUDY
        else -> TaskCategory.GENERAL
    }

    if (showAddSheet) {
        AddTaskSheet(
            initialCategory = defaultCategoryForTab,
            initialDay = selectedDay,
            onDismiss = { showAddSheet = false },
            onSubmit = { title, notes, category, dateKey, minutes ->
                vm.addSelfTask(title, notes, category, dateKey, minutes)
            },
        )
    }

    if (showSettingsSheet) {
        val profile = (profileState as? DataUiState.Success)?.data
        SettingsProfileSheet(
            profile = profile,
            currentLanguage = currentLanguage,
            onLanguageChange = { lang ->
                onLanguageChange(lang)
                scope.launch {
                    snackbarHostState.showSnackbar(stringsFor(lang).snackLanguageChanged)
                }
            },
            isOfflineGuest = vm.isOfflineGuest,
            canExitToSignIn = canExitToSignIn,
            onDismiss = { showSettingsSheet = false },
            onUpdateName = { vm.updateDisplayName(it) },
            onUpdateReminder = { enabled, times ->
                vm.updateReminderSettings(enabled, times)
            },
            onSignOut = {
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
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    AppTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            icon = {
                                TabIconWithBadge(
                                    tab = tab,
                                    selected = selected,
                                    pendingApprovalsCount = pendingApprovalsCount,
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label(s),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            modifier = Modifier.testTag(tab.testTag),
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                text = when (currentTab) {
                                    AppTab.TASKS -> s.appName
                                    AppTab.WORKOUT -> s.catWorkout
                                    AppTab.STUDY -> s.catStudy
                                    AppTab.PROGRESS -> s.topBarProgress
                                    AppTab.PARTNER -> s.topBarPartner
                                },
                                fontWeight = FontWeight.Bold,
                            )
                        },
                        actions = {
                            IconButton(
                                onClick = { showSettingsSheet = true },
                                modifier = Modifier.testTag("open_settings_button"),
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.size(34.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Settings,
                                            contentDescription = s.settingsTitle,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background,
                        ),
                    )
                },
                floatingActionButton = {
                    if (currentTab == AppTab.TASKS || currentTab == AppTab.WORKOUT || currentTab == AppTab.STUDY) {
                        FloatingActionButton(
                            onClick = { showAddSheet = true },
                            containerColor = when (currentTab) {
                                AppTab.WORKOUT -> MaterialTheme.colorScheme.secondary
                                AppTab.STUDY -> MaterialTheme.colorScheme.tertiary
                                else -> MaterialTheme.colorScheme.primary
                            },
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.testTag("fab_add_task"),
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
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            tonalElevation = 3.dp,
                        ) {
                            AppTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        TabIconWithBadge(
                                            tab = tab,
                                            selected = selected,
                                            pendingApprovalsCount = pendingApprovalsCount,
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
                                    modifier = Modifier.testTag(tab.testTag),
                                )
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
                        onSetStatus = vm::updateTaskStatus,
                        onDeleteTask = vm::deleteTask,
                        onOpenAddTask = { showAddSheet = true },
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
                        onSetStatus = vm::updateTaskStatus,
                        onDeleteTask = vm::deleteTask,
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
                        onSetStatus = vm::updateTaskStatus,
                        onDeleteTask = vm::deleteTask,
                        onOpenAddTask = { showAddSheet = true },
                        modifier = contentModifier,
                    )

                    AppTab.PROGRESS -> ProgressScreen(
                        metrics = metrics,
                        aiInsightState = aiInsightState,
                        aiActionState = aiActionState,
                        isOfflineGuest = vm.isOfflineGuest,
                        onGenerateAi = vm::generateAiSuggestions,
                        modifier = contentModifier,
                    )

                    AppTab.PARTNER -> PartnerScreen(
                        userId = userId,
                        profileState = profileState,
                        partnerLinksState = partnerLinksState,
                        tasksState = tasksState,
                        selectedDay = partnerSelectedDay,
                        isBusy = isBusy,
                        isOfflineGuest = vm.isOfflineGuest,
                        onSelectDay = vm::selectPartnerDay,
                        onLinkPartner = vm::linkPartner,
                        onRotateInviteCode = vm::regenerateInviteCode,
                        onUnlinkPartner = vm::unlinkPartner,
                        onSendTask = vm::sendTaskToPartner,
                        onSetStatus = vm::updateTaskStatus,
                        onDeleteTask = vm::deleteTask,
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
    pendingApprovalsCount: Int,
) {
    val s = appStrings()
    val icon = if (selected) tab.selectedIcon else tab.unselectedIcon
    val showBadge = (tab == AppTab.TASKS || tab == AppTab.PARTNER) && pendingApprovalsCount > 0
    if (showBadge) {
        BadgedBox(
            badge = {
                Badge { Text(pendingApprovalsCount.coerceAtMost(9).toString()) }
            }
        ) {
            Icon(imageVector = icon, contentDescription = tab.label(s))
        }
    } else {
        Icon(imageVector = icon, contentDescription = tab.label(s))
    }
}
