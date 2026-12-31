package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiCoachRepository
import com.example.data.AiInsight
import com.example.data.CategoryProgressStats
import com.example.data.ConnectedPerson
import com.example.data.ConnectionRole
import com.example.data.DailyProgressPoint
import com.example.data.DateKeys
import com.example.data.DayFilter
import com.example.data.LocalGuestStore
import com.example.data.MissedReasonStat
import com.example.data.PartnerLink
import com.example.data.ReminderTimeHelper
import com.example.data.ReminderType
import com.example.data.RoleRequest
import com.example.data.RoleRequestStatus
import com.example.data.TaskCategory
import com.example.data.TaskDataSource
import com.example.data.TaskIconMatcher
import com.example.data.TaskInvite
import com.example.data.TaskInviteStatus
import com.example.data.TaskItem
import com.example.data.TaskScheduleType
import com.example.data.TaskStatus
import com.example.data.TaskVisibility
import com.example.data.UserProfile
import com.example.i18n.AppLanguage
import com.example.i18n.AppStrings
import com.example.i18n.LanguagePreferences
import com.example.i18n.localizedLabel
import com.example.i18n.stringsFor
import com.example.notifications.NotificationHelper
import com.example.notifications.TaskAlarmScheduler
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DataUiState<out T> {
    data object Loading : DataUiState<Nothing>
    data class Success<T>(val data: T) : DataUiState<T>
    data class Error(val message: String) : DataUiState<Nothing>
}

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Error(val message: String) : AiUiState
}

data class DashboardMetrics(
    val last21Days: List<DailyProgressPoint>,
    val total21Days: Int,
    val completed21Days: Int,
    val missed21Days: Int,
    val overallPercent: Int,
    val categoryStats: List<CategoryProgressStats>,
    val streakDays: Int,
    val topMissedReasons: List<MissedReasonStat> = emptyList(),
    val recentMissedTasks: List<TaskItem> = emptyList(),
)

class SankalpViewModel(
    private val appContext: Context,
    private val userId: String,
    private val repository: TaskDataSource,
    private val aiCoachRepository: AiCoachRepository = AiCoachRepository(),
) : ViewModel() {

    val isOfflineGuest: Boolean = repository.isOfflineGuest

    private val _selectedDay = MutableStateFlow(DayFilter.TODAY)
    val selectedDay: StateFlow<DayFilter> = _selectedDay.asStateFlow()

    private val _partnerSelectedDay = MutableStateFlow(DayFilter.TODAY)
    val partnerSelectedDay: StateFlow<DayFilter> = _partnerSelectedDay.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _snackbarIsError = MutableStateFlow(false)
    val snackbarIsError: StateFlow<Boolean> = _snackbarIsError.asStateFlow()

    private val _aiActionState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiActionState: StateFlow<AiUiState> = _aiActionState.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _processingRoleRequestIds = MutableStateFlow<Set<String>>(emptySet())
    val processingRoleRequestIds: StateFlow<Set<String>> = _processingRoleRequestIds.asStateFlow()

    private val seenApprovalTaskIds = mutableSetOf<String>()
    private var initialTaskLoadDone = false
    private val seenAcceptedInviteIds = mutableSetOf<String>()
    private var initialInvitesLoadDone = false
    private val seenAcceptedRoleRequestIds = mutableSetOf<String>()
    private var initialRoleRequestsLoadDone = false

    private fun currentLanguage(): AppLanguage = LanguagePreferences.load(appContext)
    private fun currentStrings(): AppStrings = stringsFor(currentLanguage())

    val profileState: StateFlow<DataUiState<UserProfile?>> =
        repository.observeUserProfile(userId)
            .map<UserProfile?, DataUiState<UserProfile?>> { DataUiState.Success(it) }
            .catch { error ->
                val firestoreError = unwrapFirestoreError(error)
                if (firestoreError == null && error is CancellationException) throw error
                emit(
                    DataUiState.Error(
                        (firestoreError ?: error).message
                            ?: if (currentLanguage() == AppLanguage.ENGLISH) "Failed to load profile." else "प्रोफ़ाइल लोड नहीं हो सकी।"
                    )
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = DataUiState.Loading,
            )

    private var lastSyncedPartnerUids: Set<String>? = null

    val partnerLinksState: StateFlow<DataUiState<List<PartnerLink>>> =
        repository.observePartnerLinks(userId)
            .map<List<PartnerLink>, DataUiState<List<PartnerLink>>> { links ->
                DataUiState.Success(links)
            }
            .catch { error ->
                val firestoreError = unwrapFirestoreError(error)
                if (firestoreError == null && error is CancellationException) throw error
                emit(
                    DataUiState.Error(
                        (firestoreError ?: error).message
                            ?: if (currentLanguage() == AppLanguage.ENGLISH) "Failed to load partner info." else "पार्टनर जानकारी लोड नहीं हो सकी।"
                    )
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = DataUiState.Loading,
            )

    val allTasksState: StateFlow<DataUiState<List<TaskItem>>> =
        repository.observeVisibleTasks(userId)
            .map<List<TaskItem>, DataUiState<List<TaskItem>>> { tasks ->
                handleIncomingNotifications(tasks)
                DataUiState.Success(tasks)
            }
            .catch { error ->
                val firestoreError = unwrapFirestoreError(error)
                if (firestoreError == null && error is CancellationException) throw error
                emit(
                    DataUiState.Error(
                        (firestoreError ?: error).message
                            ?: if (currentLanguage() == AppLanguage.ENGLISH) "Failed to load tasks." else "टास्क लोड करने में समस्या आई।"
                    )
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = DataUiState.Loading,
            )

    val roleRequestsState: StateFlow<List<RoleRequest>> =
        repository.observeRoleRequests(userId)
            .map { requests ->
                handleRoleRequestNotifications(requests)
                requests
            }
            .catch { error ->
                val firestoreError = unwrapFirestoreError(error)
                if (firestoreError == null && error is CancellationException) throw error
                emit(emptyList())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = emptyList(),
            )

    val connectedPeople: StateFlow<List<ConnectedPerson>> =
        partnerLinksState
            .map { state ->
                val links = (state as? DataUiState.Success)?.data.orEmpty()
                links.mapNotNull { link ->
                    val otherUid = link.partnerUidFor(userId) ?: return@mapNotNull null
                    ConnectedPerson(
                        linkId = link.id,
                        uid = otherUid,
                        name = link.partnerNameFor(userId)?.ifBlank { currentStrings().defaultPartnerName }
                            ?: currentStrings().defaultPartnerName,
                        photoBase64 = link.partnerPhotoBase64For(userId),
                        role = link.parsedRole,
                    )
                }.sortedWith(compareByDescending<ConnectedPerson> { it.role.tier }.thenBy { it.name.lowercase() })
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = emptyList(),
            )

    val taskInvitesState: StateFlow<List<TaskInvite>> =
        repository.observeTaskInvites(userId)
            .map { invites ->
                handleInviteStatusNotifications(invites)
                invites
            }
            .catch { error ->
                val firestoreError = unwrapFirestoreError(error)
                if (firestoreError == null && error is CancellationException) throw error
                emit(emptyList())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = emptyList(),
            )

    val aiInsightState: StateFlow<DataUiState<AiInsight?>> =
        repository.observeAiInsight(userId)
            .map<AiInsight?, DataUiState<AiInsight?>> { DataUiState.Success(it) }
            .catch { error ->
                val firestoreError = unwrapFirestoreError(error)
                if (firestoreError == null && error is CancellationException) throw error
                emit(
                    DataUiState.Error(
                        (firestoreError ?: error).message
                            ?: if (currentLanguage() == AppLanguage.ENGLISH) "Failed to load AI suggestions." else "AI सुझाव लोड नहीं हो सके।"
                    )
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = DataUiState.Loading,
            )

    val dashboardMetrics: StateFlow<DashboardMetrics> =
        allTasksState
            .map { state ->
                val myTasks = if (state is DataUiState.Success) {
                    state.data.filter {
                        it.ownerUid == userId &&
                            it.parsedStatus != TaskStatus.PENDING_APPROVAL &&
                            it.parsedStatus != TaskStatus.REJECTED
                    }
                } else {
                    emptyList()
                }
                computeMetrics(myTasks)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = computeMetrics(emptyList()),
            )

    val pendingApprovalsCount: StateFlow<Int> =
        allTasksState
            .map { state ->
                if (state is DataUiState.Success) {
                    state.data.count {
                        it.ownerUid == userId && it.parsedStatus == TaskStatus.PENDING_APPROVAL
                    }
                } else {
                    0
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = 0,
            )

    init {
        NotificationHelper.ensureChannels(appContext)
        TaskAlarmScheduler.ensureChannels(appContext)
        viewModelScope.launch {
            repository.ensureUserProfile()
                .onSuccess { profile ->
                    if (!isOfflineGuest) {
                        migrateGuestDataIfPending(profile)
                    }
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage
                        ?: if (currentLanguage() == AppLanguage.ENGLISH) "Failed to set up profile." else "प्रोफ़ाइल सेटअप में समस्या आई।"
                }
        }
        viewModelScope.launch {
            allTasksState.collect { tasksUi ->
                try {
                    val tasks = (tasksUi as? DataUiState.Success)?.data ?: return@collect
                    val myTasks = tasks.filter { it.ownerUid == userId }
                    withContext(Dispatchers.IO) {
                        TaskAlarmScheduler.syncTaskAlerts(appContext, myTasks)
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Throwable) {
                    // Never crash UI when syncing task alarms after a status update.
                }
            }
        }
        viewModelScope.launch {
            combine(profileState, allTasksState) { profileUi, tasksUi ->
                profileUi to tasksUi
            }.collect { (profileUi, tasksUi) ->
                try {
                    val profile = (profileUi as? DataUiState.Success)?.data ?: return@collect
                    val tasks = (tasksUi as? DataUiState.Success)?.data ?: return@collect
                    val todayKey = DateKeys.today()
                    val pendingToday = tasks.count {
                        it.ownerUid == userId &&
                            it.dateKey == todayKey &&
                            it.parsedStatus == TaskStatus.PENDING
                    }
                    withContext(Dispatchers.IO) {
                        NotificationHelper.scheduleDailyReminders(
                            context = appContext,
                            enabled = profile.reminderEnabled,
                            times = profile.effectiveReminderTimes(),
                            pendingCount = pendingToday,
                        )
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Throwable) {
                    // Never crash UI when updating daily reminders after a status update.
                }
            }
        }
        // Auto-sync own self-tasks and public profile (name + DP) whenever linked partners change (cloud mode only).
        if (!isOfflineGuest) {
            viewModelScope.launch {
                partnerLinksState.collect { linksUi ->
                    val links = (linksUi as? DataUiState.Success)?.data ?: return@collect
                    val partnerUids = links.mapNotNull { it.partnerUidFor(userId) }.distinct()
                    val partnerSet = partnerUids.toSet()
                    if (lastSyncedPartnerUids != partnerSet) {
                        lastSyncedPartnerUids = partnerSet
                        repository.syncMySelfTasksWithPartners(userId, partnerUids)
                    }
                }
            }
            viewModelScope.launch {
                combine(profileState, partnerLinksState) { profileUi, linksUi ->
                    profileUi to linksUi
                }.collect { (profileUi, linksUi) ->
                    val profile = (profileUi as? DataUiState.Success)?.data ?: return@collect
                    val links = (linksUi as? DataUiState.Success)?.data ?: return@collect
                    if (links.isNotEmpty()) {
                        repository.syncMyProfileToPartnerLinks(
                            myUid = userId,
                            displayName = profile.displayName,
                            photoBase64 = profile.photoBase64,
                            activeLinks = links,
                        )
                    }
                }
            }
        }
    }

    private fun unwrapFirestoreError(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    private suspend fun migrateGuestDataIfPending(cloudProfile: UserProfile) {
        val pendingTasks = LocalGuestStore.readPendingGuestTasks(appContext)
        val pendingGuestProfile = LocalGuestStore.readPendingGuestProfile(appContext)
        if (pendingTasks.isNotEmpty()) {
            repository.migrateLocalGuestTasks(
                tasks = pendingTasks,
                myName = cloudProfile.displayName,
            ).onSuccess { count ->
                LocalGuestStore.clearPendingGuestTasks(appContext)
                if (count > 0) {
                    _snackbarMessage.value = currentStrings().snackLocalTasksSynced(count)
                }
            }
        }
        // Carry over optional avatar/DP, age, or gender picked in guest mode if cloud profile is still blank.
        if (pendingGuestProfile != null) {
            val mergedPhoto = cloudProfile.photoBase64?.takeIf { it.isNotBlank() }
                ?: pendingGuestProfile.photoBase64?.takeIf { it.isNotBlank() }
            val mergedAge = cloudProfile.age ?: pendingGuestProfile.age
            val mergedGender = cloudProfile.gender?.takeIf { it.isNotBlank() }
                ?: pendingGuestProfile.gender?.takeIf { it.isNotBlank() }
            val needsProfileSync = mergedPhoto != cloudProfile.photoBase64 ||
                mergedAge != cloudProfile.age ||
                mergedGender != cloudProfile.gender
            if (needsProfileSync) {
                repository.updateProfileDetails(
                    displayName = cloudProfile.displayName,
                    age = mergedAge,
                    gender = mergedGender,
                    photoBase64 = mergedPhoto,
                    profileCompleted = cloudProfile.profileCompleted,
                    inviteCode = cloudProfile.inviteCode,
                    activeLinks = emptyList(),
                ).onSuccess {
                    LocalGuestStore.clearPendingGuestProfileCustomizations(appContext)
                }
            } else {
                LocalGuestStore.clearPendingGuestProfileCustomizations(appContext)
            }
        }
    }

    private fun handleIncomingNotifications(tasks: List<TaskItem>) {
        val incomingApprovals = tasks.filter {
            it.ownerUid == userId &&
                it.createdByUid != userId &&
                it.parsedStatus == TaskStatus.PENDING_APPROVAL
        }
        if (!initialTaskLoadDone) {
            seenApprovalTaskIds.addAll(incomingApprovals.map { it.id })
            initialTaskLoadDone = true
            return
        }
        incomingApprovals.forEach { task ->
            if (task.id.isNotBlank() && seenApprovalTaskIds.add(task.id)) {
                NotificationHelper.showPartnerTaskNotification(
                    context = appContext,
                    taskId = task.id,
                    senderName = task.createdByName.ifBlank { currentStrings().defaultPartnerName },
                    taskTitle = task.title,
                )
            }
        }
    }

    private fun handleInviteStatusNotifications(invites: List<TaskInvite>) {
        val acceptedSent = invites.filter {
            it.senderId == userId && it.parsedStatus == TaskInviteStatus.ACCEPTED
        }
        if (!initialInvitesLoadDone) {
            seenAcceptedInviteIds.addAll(acceptedSent.map { it.id })
            initialInvitesLoadDone = true
            return
        }
        val s = currentStrings()
        acceptedSent.forEach { invite ->
            if (invite.id.isNotBlank() && seenAcceptedInviteIds.add(invite.id)) {
                val partnerName = invite.receiverName?.trim()?.ifBlank { s.defaultPartnerName }
                    ?: s.defaultPartnerName
                _snackbarMessage.value = s.snackInviteAcceptedBy(partnerName)
            }
        }
    }

    private fun handleRoleRequestNotifications(requests: List<RoleRequest>) {
        val acceptedSent = requests.filter {
            it.senderId == userId && it.parsedStatus == RoleRequestStatus.ACCEPTED
        }
        if (!initialRoleRequestsLoadDone) {
            seenAcceptedRoleRequestIds.addAll(acceptedSent.map { it.id })
            initialRoleRequestsLoadDone = true
            return
        }
        val s = currentStrings()
        acceptedSent.forEach { req ->
            if (req.id.isNotBlank() && seenAcceptedRoleRequestIds.add(req.id)) {
                val receiverName = req.receiverName?.trim()?.ifBlank { s.defaultPartnerName }
                    ?: s.defaultPartnerName
                _snackbarMessage.value = s.roleIncomingAcceptedNotice(
                    receiverName,
                    req.parsedRequestedRole.localizedLabel(s),
                )
            }
        }
    }

    private fun computeMetrics(myTasks: List<TaskItem>): DashboardMetrics {
        return try {
            val dateKeys = DateKeys.lastNDays(21)
            val dateSet = dateKeys.toSet()
            val tasksInRange = myTasks.filter { it.dateKey in dateSet }

            val byDate = tasksInRange.groupBy { it.dateKey }
            val dailyPoints = dateKeys.map { key ->
                val items = byDate[key].orEmpty()
                DailyProgressPoint(
                    dateKey = key,
                    dayNumber = DateKeys.dayNumber(key),
                    total = items.size,
                    completed = items.count { it.parsedStatus == TaskStatus.COMPLETED },
                    missed = items.count { it.parsedStatus == TaskStatus.MISSED },
                )
            }

            val total = tasksInRange.size
            val completed = tasksInRange.count { it.parsedStatus == TaskStatus.COMPLETED }
            val missed = tasksInRange.count { it.parsedStatus == TaskStatus.MISSED }
            val overallPct = if (total == 0) 0 else ((completed * 100f) / total).toInt().coerceIn(0, 100)

            val categoryStats = TaskCategory.entries.map { cat ->
                val catTasks = tasksInRange.filter { it.parsedCategory == cat }
                CategoryProgressStats(
                    category = cat,
                    total = catTasks.size,
                    completed = catTasks.count { it.parsedStatus == TaskStatus.COMPLETED },
                    missed = catTasks.count { it.parsedStatus == TaskStatus.MISSED },
                    totalMinutesCompleted = catTasks
                        .filter { it.parsedStatus == TaskStatus.COMPLETED }
                        .sumOf { it.minutesInt },
                )
            }

            // Current consecutive streak ending today (or yesterday if today has no completed task yet).
            var streak = 0
            for (idx in dailyPoints.indices.reversed()) {
                val pt = dailyPoints[idx]
                if (pt.completed > 0) {
                    streak++
                } else if (idx == dailyPoints.lastIndex) {
                    continue
                } else {
                    break
                }
            }

            val missedWithReasons = tasksInRange
                .filter { it.parsedStatus == TaskStatus.MISSED && !it.missedReason.isNullOrBlank() }
            val topMissedReasons = missedWithReasons
                .groupBy { it.missedReason?.trim()?.lowercase().orEmpty() }
                .filterKeys { it.isNotBlank() }
                .values
                .mapNotNull { group ->
                    val reason = group.firstOrNull()?.missedReason?.trim().orEmpty()
                    if (reason.isBlank()) null else MissedReasonStat(reason = reason, count = group.size)
                }
                .sortedByDescending { it.count }
                .take(6)
            val recentMissedTasks = missedWithReasons
                .sortedByDescending { it.dateKey }
                .take(5)

            DashboardMetrics(
                last21Days = dailyPoints,
                total21Days = total,
                completed21Days = completed,
                missed21Days = missed,
                overallPercent = overallPct,
                categoryStats = categoryStats,
                streakDays = streak,
                topMissedReasons = topMissedReasons,
                recentMissedTasks = recentMissedTasks,
            )
        } catch (_: Throwable) {
            DashboardMetrics(
                last21Days = emptyList(),
                total21Days = 0,
                completed21Days = 0,
                missed21Days = 0,
                overallPercent = 0,
                categoryStats = emptyList(),
                streakDays = 0,
                topMissedReasons = emptyList(),
                recentMissedTasks = emptyList(),
            )
        }
    }

    fun selectDay(filter: DayFilter) {
        _selectedDay.value = filter
    }

    fun selectPartnerDay(filter: DayFilter) {
        _partnerSelectedDay.value = filter
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
        _snackbarIsError.value = false
    }

    private fun showSnackbar(message: String, isError: Boolean = false) {
        _snackbarIsError.value = isError
        _snackbarMessage.value = message
    }

    private fun formatActionError(err: Throwable, fallback: String): String {
        val msg = err.localizedMessage?.takeIf { it.isNotBlank() }
            ?: err.message?.takeIf { it.isNotBlank() }
        return if (err is FirebaseFirestoreException) {
            val codeName = err.code.name
            if (msg != null) "$codeName: $msg" else codeName
        } else {
            msg ?: fallback
        }
    }

    private fun activePartnerLinks(): List<PartnerLink> =
        (partnerLinksState.value as? DataUiState.Success)?.data.orEmpty()

    private fun activePartnerUids(): List<String> =
        activePartnerLinks().mapNotNull { it.partnerUidFor(userId) }.distinct()

    fun addSelfTask(
        title: String,
        notes: String,
        category: TaskCategory,
        dateKey: String,
        targetMinutes: Int,
        reminderType: ReminderType = ReminderType.NOTIFICATION,
        reminderTime: String? = null,
        reminderTimes: List<String> = emptyList(),
        reminderRepeatCount: Int = 1,
        visibility: TaskVisibility = TaskVisibility.SHARE,
        invitePartnerUid: String? = null,
        invitePartnerName: String? = null,
        scheduleType: String? = null,
        sharedWithIds: List<String> = emptyList(),
        inviteRecipients: List<Pair<String, String>> = emptyList(),
    ) {
        val s = currentStrings()
        val myName = (profileState.value as? DataUiState.Success)?.data?.displayName ?: s.defaultPartnerName
        val partnerUids = activePartnerUids()

        viewModelScope.launch {
            _isBusy.value = true
            var createdId: String? = null
            repository.addSelfTask(
                title = title,
                notes = notes,
                category = category,
                dateKey = dateKey,
                targetMinutes = targetMinutes,
                myName = myName,
                partnerUids = partnerUids,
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
                onCreatedTaskId = { createdId = it },
            ).onSuccess {
                _snackbarMessage.value = if (visibility == TaskVisibility.INVITE) {
                    s.snackInviteSent
                } else {
                    s.snackTaskAdded
                }
                val newTaskId = createdId
                if (!isOfflineGuest && newTaskId != null && TaskIconMatcher.matchSpecific(title) == null) {
                    viewModelScope.launch {
                        val aiEmoji = aiCoachRepository.suggestTaskIcon(title)
                        if (!aiEmoji.isNullOrBlank()) {
                            repository.updateTaskIcon(newTaskId, aiEmoji)
                        }
                    }
                }
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage
                    ?: if (s.language == AppLanguage.ENGLISH) "Failed to add task." else "टास्क जोड़ने में समस्या आई।"
            }
            _isBusy.value = false
        }
    }

    fun updateTask(
        taskId: String,
        title: String,
        notes: String,
        category: TaskCategory,
        dateKey: String,
        targetMinutes: Int,
        reminderType: ReminderType = ReminderType.NOTIFICATION,
        reminderTime: String? = null,
        reminderTimes: List<String> = emptyList(),
        reminderRepeatCount: Int = 1,
        visibility: TaskVisibility? = null,
        invitePartnerUid: String? = null,
        invitePartnerName: String? = null,
        scheduleType: String? = null,
        sharedWithIds: List<String> = emptyList(),
        inviteRecipients: List<Pair<String, String>> = emptyList(),
    ) {
        val s = currentStrings()
        val myName = (profileState.value as? DataUiState.Success)?.data?.displayName ?: s.defaultPartnerName
        val partnerUids = activePartnerUids()
        viewModelScope.launch {
            _isBusy.value = true
            repository.updateTask(
                taskId = taskId,
                title = title,
                notes = notes,
                category = category,
                dateKey = dateKey,
                targetMinutes = targetMinutes,
                reminderType = reminderType,
                reminderTime = reminderTime,
                reminderTimes = reminderTimes,
                reminderRepeatCount = reminderRepeatCount,
                visibility = visibility,
                invitePartnerUid = invitePartnerUid,
                invitePartnerName = invitePartnerName,
                scheduleType = scheduleType,
                partnerUids = partnerUids,
                myName = myName,
                sharedWithIds = sharedWithIds,
                inviteRecipients = inviteRecipients,
            ).onSuccess {
                _snackbarMessage.value = if (
                    visibility == TaskVisibility.INVITE &&
                    (inviteRecipients.isNotEmpty() || !invitePartnerUid.isNullOrBlank())
                ) {
                    s.snackInviteSent
                } else {
                    s.snackTaskUpdated
                }
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage
                    ?: if (s.language == AppLanguage.ENGLISH) "Failed to update task." else "टास्क अपडेट नहीं हो सका।"
            }
            _isBusy.value = false
        }
    }

    fun acceptTaskInvite(
        invite: TaskInvite,
        targetCategory: TaskCategory = invite.parsedCategory,
        onAccepted: (TaskCategory, String) -> Unit = { _, _ -> },
    ) {
        val s = currentStrings()
        val myName = (profileState.value as? DataUiState.Success)?.data?.displayName ?: s.defaultPartnerName
        val effectiveDateKey = DateKeys.today()
        viewModelScope.launch {
            _isBusy.value = true
            repository.acceptTaskInvite(invite, myName, targetCategory)
                .onSuccess {
                    onAccepted(targetCategory, effectiveDateKey)
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage
                        ?: if (s.language == AppLanguage.ENGLISH) "Failed to accept invite." else "इनवाइट स्वीकार नहीं हो सका।"
                }
            _isBusy.value = false
        }
    }

    fun acceptApprovalTask(
        task: TaskItem,
        targetCategory: TaskCategory,
        onAccepted: (TaskCategory, String) -> Unit = { _, _ -> },
    ) {
        val s = currentStrings()
        val effectiveDateKey = DateKeys.today()
        viewModelScope.launch {
            _isBusy.value = true
            repository.acceptApprovalTask(task.id, targetCategory, effectiveDateKey)
                .onSuccess {
                    onAccepted(targetCategory, effectiveDateKey)
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage
                        ?: if (s.language == AppLanguage.ENGLISH) "Failed to accept task." else "टास्क स्वीकार नहीं हो सका।"
                }
            _isBusy.value = false
        }
    }

    fun updateTaskReminderTime(taskId: String, reminderTime: String) {
        val s = currentStrings()
        val isEnglish = s.language == AppLanguage.ENGLISH
        val display = ReminderTimeHelper.formatDisplay(reminderTime, isEnglish)
        viewModelScope.launch {
            repository.updateTaskReminderTime(taskId, reminderTime)
                .onSuccess {
                    _snackbarMessage.value = s.reminderTimeUpdatedSnack(display)
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage ?: s.reminderUpdateFailedSnack
                }
        }
    }

    fun declineTaskInvite(inviteId: String) {
        val s = currentStrings()
        viewModelScope.launch {
            _isBusy.value = true
            repository.declineTaskInvite(inviteId)
                .onSuccess {
                    _snackbarMessage.value = s.snackInviteDeclined
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage
                        ?: if (s.language == AppLanguage.ENGLISH) "Failed to decline invite." else "इनवाइट अस्वीकार नहीं हो सका।"
                }
            _isBusy.value = false
        }
    }

    fun updateTaskStatus(
        taskId: String,
        newStatus: TaskStatus,
        missedReason: String? = null,
        suppressCompletedSnackbar: Boolean = false,
    ) {
        if (taskId.isBlank()) return
        val s = currentStrings()
        val cleanReason = if (newStatus == TaskStatus.MISSED) {
            missedReason?.trim()?.take(160)?.ifBlank { null }
        } else {
            null
        }
        viewModelScope.launch {
            try {
                repository.updateTaskStatus(taskId, newStatus, cleanReason)
                    .onSuccess {
                        if (newStatus != TaskStatus.PENDING) {
                            try {
                                withContext(Dispatchers.IO) {
                                    TaskAlarmScheduler.cancelTaskAlert(appContext, taskId)
                                }
                            } catch (e: CancellationException) {
                                throw e
                            } catch (_: Throwable) {
                                // Never fail or crash status completion if alarm cancel fails.
                            }
                        }
                        when (newStatus) {
                            TaskStatus.COMPLETED -> if (!suppressCompletedSnackbar) {
                                _snackbarMessage.value = s.snackTaskCompleted
                            }
                            TaskStatus.MISSED -> _snackbarMessage.value = if (cleanReason != null) {
                                s.snackTaskMissedWithReason
                            } else {
                                s.snackTaskMissed
                            }
                            TaskStatus.PENDING -> _snackbarMessage.value = s.snackTaskAccepted
                            TaskStatus.REJECTED -> _snackbarMessage.value = s.snackTaskDeclined
                            else -> Unit
                        }
                    }
                    .onFailure { err ->
                        _snackbarMessage.value = err.localizedMessage
                            ?: if (s.language == AppLanguage.ENGLISH) "Failed to update status." else "स्थिति अपडेट नहीं हो सकी।"
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (err: Throwable) {
                _snackbarMessage.value = err.localizedMessage
                    ?: if (s.language == AppLanguage.ENGLISH) "Failed to update status." else "स्थिति अपडेट नहीं हो सकी।"
            }
        }
    }

    fun toggleTaskReminderActive(taskId: String, active: Boolean) {
        val s = currentStrings()
        viewModelScope.launch {
            repository.toggleTaskReminderActive(taskId, active)
                .onSuccess {
                    _snackbarMessage.value = if (active) s.reminderResumedSnack else s.reminderPausedSnack
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage ?: s.reminderUpdateFailedSnack
                }
        }
    }

    fun skipTaskReminderToday(taskId: String) {
        val s = currentStrings()
        val today = DateKeys.today()
        viewModelScope.launch {
            repository.skipTaskReminderForDate(taskId, today)
                .onSuccess {
                    _snackbarMessage.value = s.reminderSkippedTodaySnack
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage ?: s.reminderUpdateFailedSnack
                }
        }
    }

    fun clearTaskReminder(taskId: String) {
        val s = currentStrings()
        viewModelScope.launch {
            repository.clearTaskReminder(taskId)
                .onSuccess {
                    TaskAlarmScheduler.cancelTaskAlert(appContext, taskId)
                    _snackbarMessage.value = s.reminderDeletedSnack
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage ?: s.reminderUpdateFailedSnack
                }
        }
    }

    fun deleteTask(taskId: String) {
        val s = currentStrings()
        viewModelScope.launch {
            repository.deleteTask(taskId)
                .onSuccess {
                    TaskAlarmScheduler.cancelTaskAlert(appContext, taskId)
                    _snackbarMessage.value = s.snackTaskDeleted
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage
                        ?: if (s.language == AppLanguage.ENGLISH) "Failed to delete task." else "टास्क हटाने में समस्या आई।"
                }
        }
    }

    fun linkPartner(inviteCode: String) {
        val s = currentStrings()
        val profile = (profileState.value as? DataUiState.Success)?.data
        val myName = profile?.displayName ?: s.appName
        val links = activePartnerLinks()
        viewModelScope.launch {
            _isBusy.value = true
            repository.linkPartnerByCode(inviteCode, myName, links, profile?.photoBase64)
                .onSuccess { outcome ->
                    val roleLabel = outcome.role.localizedLabel(s)
                    _snackbarMessage.value = if (outcome.isUpgrade) {
                        s.roleUpgradeRequestSent(outcome.partnerName, roleLabel)
                    } else {
                        s.roleConnectRequestSent(outcome.partnerName, roleLabel)
                    }
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage
                        ?: if (s.language == AppLanguage.ENGLISH) "Failed to send request." else "अनुरोध भेजने में समस्या आई।"
                }
            _isBusy.value = false
        }
    }

    fun requestRoleUpgrade(link: PartnerLink, targetRole: ConnectionRole) {
        val s = currentStrings()
        val profile = (profileState.value as? DataUiState.Success)?.data ?: return
        val partnerName = link.partnerNameFor(userId)?.ifBlank { s.defaultPartnerName } ?: s.defaultPartnerName
        viewModelScope.launch {
            _isBusy.value = true
            repository.requestRoleUpgrade(link, targetRole, profile.displayName, profile.photoBase64)
                .onSuccess {
                    _snackbarMessage.value = s.roleUpgradeRequestSent(partnerName, targetRole.localizedLabel(s))
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage
                        ?: if (s.language == AppLanguage.ENGLISH) "Failed to send upgrade request." else "अपग्रेड अनुरोध भेजने में समस्या आई।"
                }
            _isBusy.value = false
        }
    }

    fun acceptRoleRequest(request: RoleRequest) {
        val s = currentStrings()
        if (request.id.isNotBlank() && request.id in _processingRoleRequestIds.value) return
        val profile = (profileState.value as? DataUiState.Success)?.data
        if (profile == null) {
            val errMsg = (profileState.value as? DataUiState.Error)?.message
                ?: if (s.language == AppLanguage.ENGLISH) {
                    "Profile is still loading. Please try again in a moment."
                } else {
                    "प्रोफ़ाइल लोड हो रही है। कृपया कुछ सेकंड बाद फिर प्रयास करें।"
                }
            showSnackbar(errMsg, isError = true)
            return
        }
        viewModelScope.launch {
            _isBusy.value = true
            if (request.id.isNotBlank()) {
                _processingRoleRequestIds.value = _processingRoleRequestIds.value + request.id
            }
            try {
                repository.acceptRoleRequest(request, profile.displayName, profile.photoBase64)
                    .onSuccess {
                        showSnackbar(
                            s.roleRequestAccepted(
                                request.senderName.ifBlank { s.defaultPartnerName },
                                request.parsedRequestedRole.localizedLabel(s),
                            ),
                            isError = false,
                        )
                    }
                    .onFailure { err ->
                        val fallback = if (s.language == AppLanguage.ENGLISH) {
                            "Failed to accept request."
                        } else {
                            "अनुरोध स्वीकार नहीं हो सका।"
                        }
                        showSnackbar(formatActionError(err, fallback), isError = true)
                    }
            } finally {
                if (request.id.isNotBlank()) {
                    _processingRoleRequestIds.value = _processingRoleRequestIds.value - request.id
                }
                _isBusy.value = false
            }
        }
    }

    fun declineRoleRequest(requestId: String) {
        val s = currentStrings()
        if (requestId.isNotBlank() && requestId in _processingRoleRequestIds.value) return
        viewModelScope.launch {
            _isBusy.value = true
            if (requestId.isNotBlank()) {
                _processingRoleRequestIds.value = _processingRoleRequestIds.value + requestId
            }
            try {
                repository.declineRoleRequest(requestId)
                    .onSuccess {
                        showSnackbar(s.roleRequestDeclined, isError = false)
                    }
                    .onFailure { err ->
                        val fallback = if (s.language == AppLanguage.ENGLISH) {
                            "Failed to decline request."
                        } else {
                            "अनुरोध अस्वीकार नहीं हो सका।"
                        }
                        showSnackbar(formatActionError(err, fallback), isError = true)
                    }
            } finally {
                if (requestId.isNotBlank()) {
                    _processingRoleRequestIds.value = _processingRoleRequestIds.value - requestId
                }
                _isBusy.value = false
            }
        }
    }

    fun regenerateInviteCode(role: ConnectionRole = ConnectionRole.PARTNER) {
        val s = currentStrings()
        val profile = (profileState.value as? DataUiState.Success)?.data ?: return
        val oldCode = profile.codeFor(role)
        viewModelScope.launch {
            _isBusy.value = true
            repository.regenerateInviteCode(oldCode, profile.displayName, role)
                .onSuccess { newCode ->
                    _snackbarMessage.value = s.roleCodeRotated(role.localizedLabel(s), newCode)
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage
                        ?: if (s.language == AppLanguage.ENGLISH) "Failed to generate new code." else "नया कोड बनाने में समस्या आई।"
                }
            _isBusy.value = false
        }
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun unlinkPartner(link: PartnerLink) {
        val s = currentStrings()
        val partnerUid = link.partnerUidFor(userId)
        val remaining = activePartnerUids().filter { it != partnerUid }
        viewModelScope.launch {
            _isBusy.value = true
            repository.unlinkPartner(link.id, partnerUid, remaining)
                .onSuccess {
                    _snackbarMessage.value = s.snackPartnerUnlinked
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage
                        ?: if (s.language == AppLanguage.ENGLISH) "Failed to unlink partner." else "कनेक्शन हटाने में समस्या आई।"
                }
            _isBusy.value = false
        }
    }

    fun sendTaskToPartner(
        partnerUid: String,
        title: String,
        notes: String,
        category: TaskCategory,
        dateKey: String,
        targetMinutes: Int,
    ) {
        val s = currentStrings()
        if (partnerUid.isBlank()) {
            _snackbarMessage.value = s.errNeedPartnerFirst
            return
        }
        val myName = (profileState.value as? DataUiState.Success)?.data?.displayName ?: s.defaultPartnerName
        viewModelScope.launch {
            _isBusy.value = true
            repository.sendTaskToPartner(
                partnerUid = partnerUid,
                myName = myName,
                title = title,
                notes = notes,
                category = category,
                dateKey = dateKey,
                targetMinutes = targetMinutes,
            ).onSuccess {
                _snackbarMessage.value = s.snackTaskSent
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage
                    ?: if (s.language == AppLanguage.ENGLISH) "Failed to send task." else "टास्क भेजने में समस्या आई।"
            }
            _isBusy.value = false
        }
    }

    fun updateReminderSettings(enabled: Boolean, times: List<String>) {
        val s = currentStrings()
        val normalized = times
            .mapNotNull { com.example.data.ReminderTimeHelper.normalize(it) }
            .distinct()
            .sorted()
            .take(com.example.data.ReminderTimeHelper.MAX_REMINDERS)
        viewModelScope.launch {
            repository.updateReminderSettings(enabled, normalized)
                .onSuccess {
                    _snackbarMessage.value = if (enabled) {
                        s.snackRemindersUpdated(normalized.size)
                    } else {
                        s.snackReminderOff
                    }
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage
                        ?: if (s.language == AppLanguage.ENGLISH) "Failed to save reminder." else "रिमाइंडर सेव नहीं हो सका।"
                }
        }
    }

    fun updateDisplayName(newName: String) {
        val s = currentStrings()
        val profile = (profileState.value as? DataUiState.Success)?.data ?: return
        val links = activePartnerLinks()
        val allCodes = listOfNotNull(profile.inviteCode, profile.friendCode, profile.partnerCode)
        viewModelScope.launch {
            repository.updateDisplayName(newName, profile.inviteCode, links, allCodes)
                .onSuccess {
                    _snackbarMessage.value = s.snackNameUpdated
                }
                .onFailure { err ->
                    _snackbarMessage.value = err.localizedMessage
                        ?: if (s.language == AppLanguage.ENGLISH) "Failed to update name." else "नाम अपडेट नहीं हो सका।"
                }
        }
    }

    fun updateProfileDetails(
        displayName: String,
        age: Int?,
        gender: String?,
        photoBase64: String?,
        profileCompleted: Boolean = true,
        state: String? = null,
        district: String? = null,
        onSuccess: () -> Unit = {},
    ) {
        val s = currentStrings()
        val profile = (profileState.value as? DataUiState.Success)?.data ?: return
        val links = activePartnerLinks()
        val allCodes = listOfNotNull(profile.inviteCode, profile.friendCode, profile.partnerCode)
        viewModelScope.launch {
            _isBusy.value = true
            repository.updateProfileDetails(
                displayName = displayName,
                age = age,
                gender = gender,
                photoBase64 = photoBase64,
                profileCompleted = profileCompleted,
                inviteCode = profile.inviteCode,
                activeLinks = links,
                allInviteCodes = allCodes,
                state = state,
                district = district,
            ).onSuccess {
                _snackbarMessage.value = s.snackProfileSaved
                onSuccess()
            }.onFailure { err ->
                _snackbarMessage.value = err.localizedMessage
                    ?: if (s.language == AppLanguage.ENGLISH) "Failed to save profile." else "प्रोफ़ाइल सेव नहीं हो सकी।"
            }
            _isBusy.value = false
        }
    }

    fun skipProfileSetup() {
        viewModelScope.launch {
            _isBusy.value = true
            repository.markProfileCompleted()
            _isBusy.value = false
        }
    }

    fun updateThemePreferences(
        themePreset: String,
        darkModePref: String,
        frostedGlassEnabled: Boolean,
        glassThemeId: String? = null,
        tabThemesJson: String? = null,
    ) {
        if (isOfflineGuest) return
        viewModelScope.launch {
            try {
                repository.updateThemePreferences(
                    themePreset = themePreset,
                    darkModePref = darkModePref,
                    frostedGlassEnabled = frostedGlassEnabled,
                    glassThemeId = glassThemeId,
                    tabThemesJson = tabThemesJson,
                )
            } catch (_: Throwable) {
                // Keep local appearance active even if offline.
            }
        }
    }

    fun generateAiSuggestions() {
        val lang = currentLanguage()
        val s = stringsFor(lang)
        if (isOfflineGuest) {
            _aiActionState.value = AiUiState.Error(s.guestCloudOnlyError)
            return
        }
        val tasksState = allTasksState.value
        val myTasks = if (tasksState is DataUiState.Success) {
            val keys = DateKeys.lastNDays(21).toSet()
            tasksState.data.filter {
                it.ownerUid == userId &&
                    it.dateKey in keys &&
                    it.parsedStatus != TaskStatus.PENDING_APPROVAL &&
                    it.parsedStatus != TaskStatus.REJECTED
            }
        } else {
            emptyList()
        }

        if (myTasks.isEmpty()) {
            _aiActionState.value = AiUiState.Error(s.errAiNeedTasks)
            return
        }

        val metrics = dashboardMetrics.value
        viewModelScope.launch {
            _aiActionState.value = AiUiState.Loading
            aiCoachRepository.generateSmartSuggestions(
                recentTasks = myTasks,
                overallPercent = metrics.overallPercent,
                categoryStats = metrics.categoryStats,
                topMissedReasons = metrics.topMissedReasons,
                language = lang,
            ).onSuccess { generated ->
                repository.saveAiInsight(generated)
                    .onSuccess {
                        _aiActionState.value = AiUiState.Idle
                        _snackbarMessage.value = s.snackAiReady
                    }
                    .onFailure { saveErr ->
                        _aiActionState.value = AiUiState.Error(
                            saveErr.localizedMessage
                                ?: if (lang == AppLanguage.ENGLISH) "Failed to save AI suggestions." else "AI सुझाव सेव नहीं हो सके।"
                        )
                    }
            }.onFailure { err ->
                _aiActionState.value = AiUiState.Error(
                    err.localizedMessage
                        ?: if (lang == AppLanguage.ENGLISH) {
                            "Couldn't load AI suggestions. Please try again."
                        } else {
                            "AI सुझाव प्राप्त करने में समस्या आई। कृपया पुनः प्रयास करें।"
                        }
                )
            }
        }
    }
}
