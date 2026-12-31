package com.example.data

import android.content.Context
import android.util.Log
import com.google.firebase.Timestamp
import com.example.i18n.AppLanguage
import com.example.i18n.LanguagePreferences
import com.example.i18n.stringsFor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

const val GUEST_USER_ID = "local_guest_user"
private const val GUEST_PREFS = "sankalp_guest_store"
private const val KEY_PROFILE = "guest_profile_json"
private const val KEY_TASKS = "guest_tasks_json"
private const val TAG = "LocalGuestRepository"

/**
 * Fully functional device-local fallback repository backed by SharedPreferences + JSON.
 * Used when google-services.json / Google Sign-In is missing or when the user chooses
 * Local / Guest Mode so tasks, Workout/Study, 21-day progress, language switch, and
 * multiple repeating reminders work seamlessly without Firebase.
 */
class LocalGuestRepository(private val appContext: Context) : TaskDataSource {
    override val isOfflineGuest: Boolean = true

    private val prefs = appContext.applicationContext.getSharedPreferences(GUEST_PREFS, Context.MODE_PRIVATE)
    private val profileFlow = MutableStateFlow(loadProfile())
    private val tasksFlow = MutableStateFlow(loadTasks())

    private fun isEnglish(): Boolean = LanguagePreferences.load(appContext) == AppLanguage.ENGLISH

    private fun cloudOnlyFailure(): Result<Nothing> {
        val msg = stringsFor(LanguagePreferences.load(appContext)).guestCloudOnlyError
        return Result.failure(IllegalStateException(msg))
    }

    private fun defaultProfile(): UserProfile {
        val name = if (isEnglish()) "Guest User" else "अतिथि यूज़र"
        return UserProfile(
            docId = GUEST_USER_ID,
            userId = GUEST_USER_ID,
            displayName = name,
            email = null,
            photoUrl = null,
            inviteCode = "",
            reminderEnabled = true,
            reminderHour = 12,
            reminderMinute = 0,
            reminderTimes = listOf("12:00", "20:00"),
        )
    }

    private fun loadProfile(): UserProfile {
        return try {
            val raw = prefs.getString(KEY_PROFILE, null) ?: return defaultProfile().also { persistProfile(it) }
            val json = JSONObject(raw)
            val timesArray = json.optJSONArray("reminderTimes")
            val times = mutableListOf<String>()
            if (timesArray != null) {
                for (i in 0 until timesArray.length()) {
                    ReminderTimeHelper.normalize(timesArray.optString(i))?.let { times.add(it) }
                }
            }
            UserProfile(
                docId = GUEST_USER_ID,
                userId = GUEST_USER_ID,
                displayName = json.optString("displayName").ifBlank { defaultProfile().displayName },
                age = if (json.has("age") && !json.isNull("age")) json.optInt("age") else null,
                gender = json.optString("gender").takeIf { it.isNotBlank() },
                state = json.optString("state").takeIf { it.isNotBlank() },
                district = json.optString("district").takeIf { it.isNotBlank() },
                photoBase64 = json.optString("photoBase64").takeIf { it.isNotBlank() },
                profileCompleted = json.optBoolean("profileCompleted", true),
                reminderEnabled = json.optBoolean("reminderEnabled", true),
                reminderHour = json.optInt("reminderHour", 12),
                reminderMinute = json.optInt("reminderMinute", 0),
                reminderTimes = if (times.isNotEmpty()) times.distinct().sorted() else listOf("12:00", "20:00"),
            )
        } catch (t: Throwable) {
            Log.w(TAG, "Failed reading guest profile, resetting default", t)
            defaultProfile()
        }
    }

    private fun persistProfile(profile: UserProfile) {
        try {
            val json = JSONObject().apply {
                put("displayName", profile.displayName)
                if (profile.age != null) put("age", profile.age)
                if (!profile.gender.isNullOrBlank()) put("gender", profile.gender)
                if (!profile.state.isNullOrBlank()) put("state", profile.state)
                if (!profile.district.isNullOrBlank()) put("district", profile.district)
                if (!profile.photoBase64.isNullOrBlank()) put("photoBase64", profile.photoBase64)
                put("profileCompleted", profile.profileCompleted)
                put("reminderEnabled", profile.reminderEnabled)
                put("reminderHour", profile.reminderHour)
                put("reminderMinute", profile.reminderMinute)
                put("reminderTimes", JSONArray(profile.effectiveReminderTimes()))
            }
            prefs.edit().putString(KEY_PROFILE, json.toString()).apply()
        } catch (t: Throwable) {
            Log.w(TAG, "Failed saving guest profile", t)
        }
    }

    private fun loadTasks(): List<TaskItem> {
        return try {
            val raw = prefs.getString(KEY_TASKS, null) ?: return emptyList()
            val arr = JSONArray(raw)
            val list = mutableListOf<TaskItem>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id").ifBlank { continue }
                val title = obj.optString("title").ifBlank { continue }
                list.add(
                    TaskItem(
                        id = id,
                        ownerUid = GUEST_USER_ID,
                        createdByUid = GUEST_USER_ID,
                        createdByName = obj.optString("createdByName"),
                        viewerUids = listOf(GUEST_USER_ID),
                        title = title,
                        notes = obj.optString("notes").takeIf { it.isNotBlank() },
                        category = obj.optString("category", TaskCategory.GENERAL.raw),
                        dateKey = obj.optString("dateKey", DateKeys.today()),
                        status = obj.optString("status", TaskStatus.PENDING.raw),
                        targetMinutes = obj.optLong("targetMinutes", 0L),
                        missedReason = obj.optString("missedReason").takeIf { it.isNotBlank() },
                        reminderType = ReminderType.fromRaw(obj.optString("reminderType")).raw,
                        reminderTime = obj.optString("reminderTime").takeIf { it.isNotBlank() },
                        reminderTimes = buildList {
                            val rArr = obj.optJSONArray("reminderTimes")
                            if (rArr != null) {
                                for (j in 0 until rArr.length()) {
                                    ReminderTimeHelper.normalize(rArr.optString(j))?.let { add(it) }
                                }
                            }
                        }.distinct().sorted(),
                        reminderRepeatCount = obj.optLong("reminderRepeatCount", 1L).coerceIn(1L, 10L),
                        reminderActive = obj.optBoolean("reminderActive", true),
                        reminderSkippedDate = obj.optString("reminderSkippedDate").takeIf { it.isNotBlank() },
                        visibility = TaskVisibility.fromRaw(obj.optString("visibility", TaskVisibility.SHARE.raw)).raw,
                        jointGroupId = obj.optString("jointGroupId").takeIf { it.isNotBlank() },
                        jointPartnerUid = obj.optString("jointPartnerUid").takeIf { it.isNotBlank() },
                        jointPartnerName = obj.optString("jointPartnerName").takeIf { it.isNotBlank() },
                        scheduleType = obj.optString("scheduleType").takeIf { it.isNotBlank() },
                        taskIcon = obj.optString("taskIcon").takeIf { it.isNotBlank() },
                        createdAt = obj.optLong("createdAtMillis", 0L).takeIf { it > 0L }?.let {
                            Timestamp(it / 1000L, ((it % 1000L) * 1_000_000L).toInt())
                        },
                    )
                )
            }
            list
        } catch (t: Throwable) {
            Log.w(TAG, "Failed reading guest tasks", t)
            emptyList()
        }
    }

    private fun persistTasks(tasks: List<TaskItem>) {
        try {
            val arr = JSONArray()
            tasks.forEach { task ->
                arr.put(
                    JSONObject().apply {
                        put("id", task.id)
                        put("createdByName", task.createdByName)
                        put("title", task.title)
                        put("notes", task.notes.orEmpty())
                        put("category", task.category)
                        put("dateKey", task.dateKey)
                        put("status", task.status)
                        put("targetMinutes", task.targetMinutes)
                        if (!task.missedReason.isNullOrBlank()) {
                            put("missedReason", task.missedReason)
                        }
                        put("reminderType", task.parsedReminderType.raw)
                        if (!task.reminderTime.isNullOrBlank()) {
                            put("reminderTime", task.reminderTime)
                        }
                        put("reminderTimes", JSONArray(task.effectiveReminderTimes()))
                        put("reminderRepeatCount", task.repeatCountInt)
                        put("reminderActive", task.reminderActive)
                        if (!task.reminderSkippedDate.isNullOrBlank()) {
                            put("reminderSkippedDate", task.reminderSkippedDate)
                        }
                        put("visibility", task.parsedVisibility.raw)
                        if (!task.jointGroupId.isNullOrBlank()) put("jointGroupId", task.jointGroupId)
                        if (!task.jointPartnerUid.isNullOrBlank()) put("jointPartnerUid", task.jointPartnerUid)
                        if (!task.jointPartnerName.isNullOrBlank()) put("jointPartnerName", task.jointPartnerName)
                        if (!task.scheduleType.isNullOrBlank()) put("scheduleType", task.scheduleType)
                        if (!task.taskIcon.isNullOrBlank()) put("taskIcon", task.taskIcon)
                        task.createdAt?.toDate()?.time?.let { put("createdAtMillis", it) }
                    }
                )
            }
            prefs.edit().putString(KEY_TASKS, arr.toString()).apply()
        } catch (t: Throwable) {
            Log.w(TAG, "Failed saving guest tasks", t)
        }
    }

    override suspend fun ensureUserProfile(): Result<UserProfile> {
        val current = profileFlow.value
        persistProfile(current)
        return Result.success(current)
    }

    override fun observeUserProfile(uid: String): Flow<UserProfile?> = profileFlow

    override fun observePartnerLinks(uid: String): Flow<List<PartnerLink>> = flowOf(emptyList())

    override fun observeRoleRequests(uid: String): Flow<List<RoleRequest>> = flowOf(emptyList())

    override fun observeVisibleTasks(uid: String): Flow<List<TaskItem>> = tasksFlow

    override fun observeTaskInvites(uid: String): Flow<List<TaskInvite>> = flowOf(emptyList())

    override fun observeAiInsight(uid: String): Flow<AiInsight?> = flowOf(null)

    override suspend fun addSelfTask(
        title: String,
        notes: String,
        category: TaskCategory,
        dateKey: String,
        targetMinutes: Int,
        myName: String,
        partnerUids: List<String>,
        reminderType: ReminderType,
        reminderTime: String?,
        reminderTimes: List<String>,
        reminderRepeatCount: Int,
        visibility: TaskVisibility,
        invitePartnerUid: String?,
        invitePartnerName: String?,
        scheduleType: String?,
        sharedWithIds: List<String>,
        inviteRecipients: List<Pair<String, String>>,
        onCreatedTaskId: ((String) -> Unit)?,
    ): Result<Unit> {
        if (visibility == TaskVisibility.INVITE) {
            return cloudOnlyFailure()
        }
        val cleanTitle = title.trim().take(140)
        if (cleanTitle.isEmpty()) {
            return Result.failure(
                IllegalArgumentException(if (isEnglish()) "Enter a task name." else "टास्क का नाम लिखें।")
            )
        }
        val normalizedTimes = (reminderTimes + listOfNotNull(reminderTime))
            .mapNotNull { ReminderTimeHelper.normalize(it) }
            .distinct()
            .sorted()
            .take(ReminderTimeHelper.MAX_REMINDERS)
        val item = TaskItem(
            id = "guest_${UUID.randomUUID()}",
            ownerUid = GUEST_USER_ID,
            createdByUid = GUEST_USER_ID,
            createdByName = myName.trim().ifBlank { profileFlow.value.displayName }.take(80),
            viewerUids = listOf(GUEST_USER_ID),
            title = cleanTitle,
            notes = notes.trim().take(400).ifBlank { null },
            category = category.raw,
            dateKey = dateKey,
            status = TaskStatus.PENDING.raw,
            targetMinutes = targetMinutes.coerceIn(0, 600).toLong(),
            reminderType = reminderType.raw,
            reminderTime = normalizedTimes.firstOrNull(),
            reminderTimes = normalizedTimes,
            reminderRepeatCount = reminderRepeatCount.coerceIn(1, 10).toLong(),
            reminderActive = normalizedTimes.isNotEmpty(),
            visibility = visibility.raw,
            scheduleType = scheduleType?.let { TaskScheduleType.fromRaw(it)?.raw },
            taskIcon = TaskIconMatcher.match(cleanTitle, category, isPartnerContext = false),
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now(),
        )
        val updated = listOf(item) + tasksFlow.value
        persistTasks(updated)
        tasksFlow.value = updated
        onCreatedTaskId?.invoke(item.id)
        return Result.success(Unit)
    }

    override suspend fun updateTask(
        taskId: String,
        title: String,
        notes: String,
        category: TaskCategory,
        dateKey: String,
        targetMinutes: Int,
        reminderType: ReminderType,
        reminderTime: String?,
        reminderTimes: List<String>,
        reminderRepeatCount: Int,
        visibility: TaskVisibility?,
        invitePartnerUid: String?,
        invitePartnerName: String?,
        scheduleType: String?,
        partnerUids: List<String>,
        myName: String,
        sharedWithIds: List<String>,
        inviteRecipients: List<Pair<String, String>>,
    ): Result<Unit> {
        if (visibility == TaskVisibility.INVITE) {
            return cloudOnlyFailure()
        }
        val cleanTitle = title.trim().take(140)
        if (cleanTitle.isEmpty()) {
            return Result.failure(
                IllegalArgumentException(if (isEnglish()) "Enter a task name." else "टास्क का नाम लिखें।")
            )
        }
        val normalizedTimes = (reminderTimes + listOfNotNull(reminderTime))
            .mapNotNull { ReminderTimeHelper.normalize(it) }
            .distinct()
            .sorted()
            .take(ReminderTimeHelper.MAX_REMINDERS)
        val cleanReminderTime = normalizedTimes.firstOrNull()
        val cleanSchedule = scheduleType?.let { TaskScheduleType.fromRaw(it)?.raw }
        val updated = tasksFlow.value.map { task ->
            if (task.id == taskId) {
                task.copy(
                    title = cleanTitle,
                    notes = notes.trim().take(400).ifBlank { null },
                    category = category.raw,
                    dateKey = dateKey,
                    targetMinutes = targetMinutes.coerceIn(0, 600).toLong(),
                    reminderType = reminderType.raw,
                    reminderTime = cleanReminderTime,
                    reminderTimes = normalizedTimes,
                    reminderRepeatCount = reminderRepeatCount.coerceIn(1, 10).toLong(),
                    reminderActive = normalizedTimes.isNotEmpty(),
                    reminderSkippedDate = null,
                    visibility = visibility?.raw ?: task.visibility,
                    scheduleType = if (visibility != null) cleanSchedule else task.scheduleType,
                    taskIcon = TaskIconMatcher.match(cleanTitle, category, isPartnerContext = false),
                )
            } else {
                task
            }
        }
        persistTasks(updated)
        tasksFlow.value = updated
        return Result.success(Unit)
    }

    override suspend fun sendTaskToPartner(
        partnerUid: String,
        myName: String,
        title: String,
        notes: String,
        category: TaskCategory,
        dateKey: String,
        targetMinutes: Int,
    ): Result<Unit> = cloudOnlyFailure()

    override suspend fun updateTaskStatus(
        taskId: String,
        status: TaskStatus,
        missedReason: String?,
    ): Result<Unit> {
        val cleanReason = if (status == TaskStatus.MISSED) {
            missedReason?.trim()?.take(160)?.ifBlank { null }
        } else {
            null
        }
        val updated = tasksFlow.value.map { task ->
            if (task.id == taskId) task.copy(status = status.raw, missedReason = cleanReason) else task
        }
        persistTasks(updated)
        tasksFlow.value = updated
        return Result.success(Unit)
    }

    override suspend fun acceptApprovalTask(
        taskId: String,
        targetCategory: TaskCategory,
        dateKey: String?,
    ): Result<Unit> {
        val updated = tasksFlow.value.map { task ->
            if (task.id == taskId) {
                task.copy(
                    status = TaskStatus.PENDING.raw,
                    category = targetCategory.raw,
                    dateKey = dateKey?.takeIf { it.matches(Regex("^\\d{4}-\\d{2}-\\d{2}$")) } ?: DateKeys.today(),
                    missedReason = null,
                    updatedAt = Timestamp.now(),
                )
            } else {
                task
            }
        }
        persistTasks(updated)
        tasksFlow.value = updated
        return Result.success(Unit)
    }

    override suspend fun updateTaskReminderTime(
        taskId: String,
        reminderTime: String,
    ): Result<Unit> {
        val normalized = ReminderTimeHelper.normalize(reminderTime)
            ?: return Result.failure(IllegalArgumentException("Invalid time format."))
        val updated = tasksFlow.value.map { task ->
            if (task.id == taskId) {
                task.copy(
                    reminderTime = normalized,
                    reminderTimes = listOf(normalized),
                    reminderActive = true,
                    reminderSkippedDate = null,
                    updatedAt = Timestamp.now(),
                )
            } else {
                task
            }
        }
        persistTasks(updated)
        tasksFlow.value = updated
        return Result.success(Unit)
    }

    override suspend fun toggleTaskReminderActive(taskId: String, active: Boolean): Result<Unit> {
        val updated = tasksFlow.value.map { task ->
            if (task.id == taskId) task.copy(reminderActive = active, reminderSkippedDate = null) else task
        }
        persistTasks(updated)
        tasksFlow.value = updated
        return Result.success(Unit)
    }

    override suspend fun skipTaskReminderForDate(taskId: String, dateKey: String): Result<Unit> {
        val updated = tasksFlow.value.map { task ->
            if (task.id == taskId) task.copy(reminderSkippedDate = dateKey) else task
        }
        persistTasks(updated)
        tasksFlow.value = updated
        return Result.success(Unit)
    }

    override suspend fun clearTaskReminder(taskId: String): Result<Unit> {
        val updated = tasksFlow.value.map { task ->
            if (task.id == taskId) {
                task.copy(
                    reminderTime = null,
                    reminderTimes = emptyList(),
                    reminderRepeatCount = 1L,
                    reminderActive = false,
                    reminderSkippedDate = null,
                )
            } else {
                task
            }
        }
        persistTasks(updated)
        tasksFlow.value = updated
        return Result.success(Unit)
    }

    override suspend fun deleteTask(taskId: String): Result<Unit> {
        val updated = tasksFlow.value.filterNot { it.id == taskId }
        persistTasks(updated)
        tasksFlow.value = updated
        return Result.success(Unit)
    }

    override suspend fun acceptTaskInvite(
        invite: TaskInvite,
        myName: String,
        targetCategory: TaskCategory,
    ): Result<Unit> = cloudOnlyFailure()

    override suspend fun declineTaskInvite(inviteId: String): Result<Unit> = cloudOnlyFailure()

    override suspend fun linkPartnerByCode(
        rawCode: String,
        myName: String,
        existingLinks: List<PartnerLink>,
        myPhotoBase64: String?,
    ): Result<LinkCodeOutcome> = cloudOnlyFailure()

    override suspend fun requestRoleUpgrade(
        link: PartnerLink,
        targetRole: ConnectionRole,
        myName: String,
        myPhotoBase64: String?,
    ): Result<Unit> = cloudOnlyFailure()

    override suspend fun acceptRoleRequest(
        request: RoleRequest,
        myName: String,
        myPhotoBase64: String?,
    ): Result<Unit> = cloudOnlyFailure()

    override suspend fun declineRoleRequest(requestId: String): Result<Unit> = cloudOnlyFailure()

    override suspend fun regenerateInviteCode(
        oldCode: String,
        displayName: String,
        role: ConnectionRole,
    ): Result<String> = cloudOnlyFailure()

    override suspend fun syncMySelfTasksWithPartners(myUid: String, partnerUids: List<String>) = Unit

    override suspend fun unlinkPartner(
        pairId: String,
        partnerUid: String?,
        remainingPartnerUids: List<String>,
    ): Result<Unit> = cloudOnlyFailure()

    override suspend fun updateReminderSettings(
        enabled: Boolean,
        times: List<String>,
    ): Result<Unit> {
        val cleanTimes = times
            .mapNotNull { ReminderTimeHelper.normalize(it) }
            .distinct()
            .sorted()
            .take(ReminderTimeHelper.MAX_REMINDERS)
        val primary = cleanTimes.firstOrNull()?.let { ReminderTimeHelper.parse(it) } ?: (20 to 0)
        val updated = profileFlow.value.copy(
            reminderEnabled = enabled,
            reminderHour = primary.first,
            reminderMinute = primary.second,
            reminderTimes = cleanTimes,
        )
        persistProfile(updated)
        profileFlow.value = updated
        return Result.success(Unit)
    }

    override suspend fun updateDisplayName(
        name: String,
        inviteCode: String,
        activeLinks: List<PartnerLink>,
        allInviteCodes: List<String>,
    ): Result<Unit> {
        val cleanName = name.trim().take(80)
        if (cleanName.isEmpty()) {
            return Result.failure(
                IllegalArgumentException(if (isEnglish()) "Name cannot be empty." else "नाम खाली नहीं हो सकता।")
            )
        }
        val updated = profileFlow.value.copy(displayName = cleanName)
        persistProfile(updated)
        profileFlow.value = updated
        return Result.success(Unit)
    }

    override suspend fun updateProfileDetails(
        displayName: String,
        age: Int?,
        gender: String?,
        photoBase64: String?,
        profileCompleted: Boolean,
        inviteCode: String,
        activeLinks: List<PartnerLink>,
        allInviteCodes: List<String>,
        state: String?,
        district: String?,
    ): Result<Unit> {
        val cleanName = displayName.trim().take(80)
        if (cleanName.isEmpty()) {
            return Result.failure(
                IllegalArgumentException(if (isEnglish()) "Name cannot be empty." else "नाम खाली नहीं हो सकता।")
            )
        }
        if (age != null && (age < 5 || age > 120)) {
            return Result.failure(
                IllegalArgumentException(if (isEnglish()) "Enter a valid age (5–120)." else "सही उम्र (5–120) दर्ज करें।")
            )
        }
        val updated = profileFlow.value.copy(
            displayName = cleanName,
            age = age,
            gender = gender?.takeIf { it in setOf("MALE", "FEMALE", "OTHER") },
            state = state?.trim()?.take(80)?.takeIf { it.isNotEmpty() },
            district = district?.trim()?.take(80)?.takeIf { it.isNotEmpty() },
            photoBase64 = photoBase64?.takeIf { it.isNotBlank() },
            profileCompleted = profileCompleted,
        )
        persistProfile(updated)
        profileFlow.value = updated
        return Result.success(Unit)
    }

    override suspend fun markProfileCompleted(): Result<Unit> {
        val updated = profileFlow.value.copy(profileCompleted = true)
        persistProfile(updated)
        profileFlow.value = updated
        return Result.success(Unit)
    }

    override suspend fun syncMyProfileToPartnerLinks(
        myUid: String,
        displayName: String,
        photoBase64: String?,
        activeLinks: List<PartnerLink>,
    ) = Unit

    override suspend fun updateThemePreferences(
        themePreset: String,
        darkModePref: String,
        frostedGlassEnabled: Boolean,
        glassThemeId: String?,
        tabThemesJson: String?,
    ): Result<Unit> {
        val updated = profileFlow.value.copy(
            themePreset = themePreset,
            darkModePref = darkModePref,
            frostedGlassEnabled = frostedGlassEnabled,
            glassThemeId = glassThemeId ?: profileFlow.value.glassThemeId,
            tabThemesJson = tabThemesJson ?: profileFlow.value.tabThemesJson,
        )
        persistProfile(updated)
        profileFlow.value = updated
        return Result.success(Unit)
    }

    override suspend fun saveAiInsight(insight: GeneratedAiInsight): Result<Unit> = cloudOnlyFailure()
}

object GuestModePreferences {
    private const val PREFS_NAME = "sankalp_prefs"
    private const val KEY_GUEST_MODE = "local_guest_mode_enabled"

    fun isEnabled(context: Context): Boolean {
        return try {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getBoolean(KEY_GUEST_MODE, false)
        } catch (_: Throwable) {
            false
        }
    }

    fun setEnabled(context: Context, enabled: Boolean) {
        try {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putBoolean(KEY_GUEST_MODE, enabled)
                .apply()
        } catch (_: Throwable) {
            // Safe no-op
        }
    }
}

/**
 * Helper used when an offline/guest user links a Gmail account so their local tasks
 * and optional profile customizations (DP/avatar, age, gender) are preserved and synced.
 */
object LocalGuestStore {
    fun readPendingGuestTasks(context: Context): List<TaskItem> {
        return try {
            val prefs = context.applicationContext.getSharedPreferences(GUEST_PREFS, Context.MODE_PRIVATE)
            val raw = prefs.getString(KEY_TASKS, null) ?: return emptyList()
            val arr = JSONArray(raw)
            val list = mutableListOf<TaskItem>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id").ifBlank { continue }
                val title = obj.optString("title").ifBlank { continue }
                list.add(
                    TaskItem(
                        id = id,
                        ownerUid = GUEST_USER_ID,
                        createdByUid = GUEST_USER_ID,
                        createdByName = obj.optString("createdByName"),
                        viewerUids = listOf(GUEST_USER_ID),
                        title = title,
                        notes = obj.optString("notes").takeIf { it.isNotBlank() },
                        category = obj.optString("category", TaskCategory.GENERAL.raw),
                        dateKey = obj.optString("dateKey", DateKeys.today()),
                        status = obj.optString("status", TaskStatus.PENDING.raw),
                        targetMinutes = obj.optLong("targetMinutes", 0L),
                        missedReason = obj.optString("missedReason").takeIf { it.isNotBlank() },
                        reminderType = ReminderType.fromRaw(obj.optString("reminderType")).raw,
                        reminderTime = obj.optString("reminderTime").takeIf { it.isNotBlank() },
                        visibility = TaskVisibility.fromRaw(obj.optString("visibility", TaskVisibility.SHARE.raw)).raw,
                        scheduleType = obj.optString("scheduleType").takeIf { it.isNotBlank() },
                        taskIcon = obj.optString("taskIcon").takeIf { it.isNotBlank() },
                    )
                )
            }
            list
        } catch (t: Throwable) {
            Log.w(TAG, "Failed reading pending guest tasks for migration", t)
            emptyList()
        }
    }

    fun readPendingGuestProfile(context: Context): UserProfile? {
        return try {
            val prefs = context.applicationContext.getSharedPreferences(GUEST_PREFS, Context.MODE_PRIVATE)
            val raw = prefs.getString(KEY_PROFILE, null) ?: return null
            val json = JSONObject(raw)
            UserProfile(
                docId = GUEST_USER_ID,
                userId = GUEST_USER_ID,
                displayName = json.optString("displayName"),
                age = if (json.has("age") && !json.isNull("age")) json.optInt("age") else null,
                gender = json.optString("gender").takeIf { it.isNotBlank() },
                photoBase64 = json.optString("photoBase64").takeIf { it.isNotBlank() },
                profileCompleted = json.optBoolean("profileCompleted", false),
            )
        } catch (t: Throwable) {
            Log.w(TAG, "Failed reading pending guest profile for migration", t)
            null
        }
    }

    fun clearPendingGuestTasks(context: Context) {
        try {
            val prefs = context.applicationContext.getSharedPreferences(GUEST_PREFS, Context.MODE_PRIVATE)
            prefs.edit().remove(KEY_TASKS).apply()
        } catch (t: Throwable) {
            Log.w(TAG, "Failed clearing migrated guest tasks", t)
        }
    }

    fun clearPendingGuestProfileCustomizations(context: Context) {
        try {
            val prefs = context.applicationContext.getSharedPreferences(GUEST_PREFS, Context.MODE_PRIVATE)
            prefs.edit().remove(KEY_PROFILE).apply()
        } catch (t: Throwable) {
            Log.w(TAG, "Failed clearing migrated guest profile", t)
        }
    }
}

