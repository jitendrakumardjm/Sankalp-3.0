package com.example.data

import kotlinx.coroutines.flow.Flow

data class LinkCodeOutcome(
    val partnerName: String,
    val role: ConnectionRole,
    val isUpgrade: Boolean,
)

/**
 * Shared contract implemented by both cloud [TaskRepository] (Firestore) and
 * offline [LocalGuestRepository] (SharedPreferences/JSON) so the app works
 * identically even when google-services.json or Sign-In is unavailable.
 */
interface TaskDataSource {
    val isOfflineGuest: Boolean

    suspend fun ensureUserProfile(): Result<UserProfile>
    fun observeUserProfile(uid: String): Flow<UserProfile?>
    fun observePartnerLinks(uid: String): Flow<List<PartnerLink>>
    fun observeRoleRequests(uid: String): Flow<List<RoleRequest>>
    fun observeVisibleTasks(uid: String): Flow<List<TaskItem>>
    fun observeTaskInvites(uid: String): Flow<List<TaskInvite>>
    fun observeAiInsight(uid: String): Flow<AiInsight?>

    suspend fun addSelfTask(
        title: String,
        notes: String,
        category: TaskCategory,
        dateKey: String,
        targetMinutes: Int,
        myName: String,
        partnerUids: List<String>,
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
        onCreatedTaskId: ((String) -> Unit)? = null,
    ): Result<Unit>

    suspend fun updateTask(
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
        partnerUids: List<String> = emptyList(),
        myName: String = "",
        sharedWithIds: List<String> = emptyList(),
        inviteRecipients: List<Pair<String, String>> = emptyList(),
    ): Result<Unit>

    suspend fun sendTaskToPartner(
        partnerUid: String,
        myName: String,
        title: String,
        notes: String,
        category: TaskCategory,
        dateKey: String,
        targetMinutes: Int,
    ): Result<Unit>

    suspend fun updateTaskStatus(taskId: String, status: TaskStatus, missedReason: String? = null): Result<Unit>
    suspend fun acceptApprovalTask(taskId: String, targetCategory: TaskCategory, dateKey: String? = null): Result<Unit>
    suspend fun updateTaskReminderTime(taskId: String, reminderTime: String): Result<Unit>
    suspend fun toggleTaskReminderActive(taskId: String, active: Boolean): Result<Unit>
    suspend fun skipTaskReminderForDate(taskId: String, dateKey: String): Result<Unit>
    suspend fun clearTaskReminder(taskId: String): Result<Unit>
    suspend fun updateTaskIcon(taskId: String, taskIcon: String): Result<Unit> = Result.success(Unit)
    suspend fun deleteTask(taskId: String): Result<Unit>
    suspend fun acceptTaskInvite(
        invite: TaskInvite,
        myName: String,
        targetCategory: TaskCategory = invite.parsedCategory,
    ): Result<Unit>
    suspend fun declineTaskInvite(inviteId: String): Result<Unit>

    suspend fun linkPartnerByCode(
        rawCode: String,
        myName: String,
        existingLinks: List<PartnerLink>,
        myPhotoBase64: String? = null,
    ): Result<LinkCodeOutcome>

    suspend fun requestRoleUpgrade(
        link: PartnerLink,
        targetRole: ConnectionRole,
        myName: String,
        myPhotoBase64: String? = null,
    ): Result<Unit>

    suspend fun acceptRoleRequest(
        request: RoleRequest,
        myName: String,
        myPhotoBase64: String? = null,
    ): Result<Unit>

    suspend fun declineRoleRequest(requestId: String): Result<Unit>

    suspend fun regenerateInviteCode(
        oldCode: String,
        displayName: String,
        role: ConnectionRole = ConnectionRole.PARTNER,
    ): Result<String>

    suspend fun syncMySelfTasksWithPartners(myUid: String, partnerUids: List<String>)
    suspend fun unlinkPartner(
        pairId: String,
        partnerUid: String?,
        remainingPartnerUids: List<String>,
    ): Result<Unit>

    suspend fun updateReminderSettings(
        enabled: Boolean,
        times: List<String>,
    ): Result<Unit>

    suspend fun updateDisplayName(
        name: String,
        inviteCode: String,
        activeLinks: List<PartnerLink>,
        allInviteCodes: List<String> = emptyList(),
    ): Result<Unit>

    suspend fun updateProfileDetails(
        displayName: String,
        age: Int?,
        gender: String?,
        photoBase64: String?,
        profileCompleted: Boolean,
        inviteCode: String,
        activeLinks: List<PartnerLink>,
        allInviteCodes: List<String> = emptyList(),
        state: String? = null,
        district: String? = null,
    ): Result<Unit>

    suspend fun markProfileCompleted(): Result<Unit>

    suspend fun syncMyProfileToPartnerLinks(
        myUid: String,
        displayName: String,
        photoBase64: String?,
        activeLinks: List<PartnerLink>,
    )

    suspend fun updateThemePreferences(
        themePreset: String,
        darkModePref: String,
        frostedGlassEnabled: Boolean,
        glassThemeId: String? = null,
        tabThemesJson: String? = null,
    ): Result<Unit>

    suspend fun saveAiInsight(insight: GeneratedAiInsight): Result<Unit>

    suspend fun migrateLocalGuestTasks(
        tasks: List<TaskItem>,
        myName: String,
    ): Result<Int> = Result.success(0)
}
