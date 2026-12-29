package com.example.data

import kotlinx.coroutines.flow.Flow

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
    fun observeVisibleTasks(uid: String): Flow<List<TaskItem>>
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
    suspend fun deleteTask(taskId: String): Result<Unit>

    suspend fun linkPartnerByCode(
        rawCode: String,
        myName: String,
        existingPartnerUids: List<String>,
    ): Result<String>

    suspend fun regenerateInviteCode(oldCode: String, displayName: String): Result<String>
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
    ): Result<Unit>

    suspend fun updateProfileDetails(
        displayName: String,
        age: Int?,
        gender: String?,
        photoBase64: String?,
        profileCompleted: Boolean,
        inviteCode: String,
        activeLinks: List<PartnerLink>,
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
    ): Result<Unit>

    suspend fun saveAiInsight(insight: GeneratedAiInsight): Result<Unit>
}
