package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class TaskCategory(val raw: String, val labelHi: String) {
    GENERAL("GENERAL", "सामान्य"),
    WORKOUT("WORKOUT", "वर्कआउट"),
    STUDY("STUDY", "स्टडी");

    companion object {
        fun fromRaw(raw: String?): TaskCategory =
            entries.firstOrNull { it.name == raw } ?: GENERAL
    }
}

enum class TaskStatus(val raw: String, val labelHi: String) {
    PENDING("PENDING", "बाकी"),
    COMPLETED("COMPLETED", "पूरा हुआ"),
    MISSED("MISSED", "छूट गया"),
    PENDING_APPROVAL("PENDING_APPROVAL", "स्वीकृति बाकी"),
    REJECTED("REJECTED", "अस्वीकृत");

    companion object {
        fun fromRaw(raw: String?): TaskStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class DayFilter(val offsetDays: Int, val labelHi: String) {
    YESTERDAY(-1, "पिछला कल"),
    TODAY(0, "आज"),
    TOMORROW(1, "आने-वाला कल"),
}

enum class ReminderType(val raw: String) {
    NOTIFICATION("NOTIFICATION"),
    ALARM("ALARM");

    companion object {
        fun fromRaw(raw: String?): ReminderType =
            entries.firstOrNull { it.raw == raw } ?: NOTIFICATION
    }
}

enum class TaskVisibility(val raw: String) {
    PRIVATE("PRIVATE"),
    SHARE("SHARE"),
    INVITE("INVITE");

    companion object {
        fun fromRaw(raw: String?): TaskVisibility =
            entries.firstOrNull { it.raw == raw } ?: SHARE
    }
}

enum class TaskScheduleType(val raw: String) {
    TODAY("Today"),
    TOMORROW("Tomorrow"),
    EVERYDAY("Everyday");

    companion object {
        fun fromRaw(raw: String?): TaskScheduleType? =
            entries.firstOrNull { it.raw.equals(raw, ignoreCase = true) }

        fun fromDayFilter(day: DayFilter): TaskScheduleType = when (day) {
            DayFilter.TOMORROW -> TOMORROW
            else -> TODAY
        }
    }

    fun toDateKey(): String = when (this) {
        TODAY -> DateKeys.keyForOffset(0)
        TOMORROW -> DateKeys.keyForOffset(1)
        EVERYDAY -> DateKeys.keyForOffset(0)
    }
}

enum class TaskInviteStatus(val raw: String) {
    PENDING("pending"),
    ACCEPTED("accepted"),
    DECLINED("declined");

    companion object {
        fun fromRaw(raw: String?): TaskInviteStatus =
            entries.firstOrNull { it.raw.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

enum class UserGender(val raw: String) {
    MALE("MALE"),
    FEMALE("FEMALE"),
    OTHER("OTHER");

    companion object {
        fun fromRaw(raw: String?): UserGender? =
            entries.firstOrNull { it.raw == raw }
    }
}

enum class ConnectionRole(val raw: String, val tier: Int) {
    FRIEND("FRIEND", 1),
    PARTNER("PARTNER", 2);

    val canSendInvites: Boolean get() = true
    val canSendReminders: Boolean get() = true
    val canChat: Boolean get() = true

    fun nextUpgradeRole(): ConnectionRole? = when (this) {
        FRIEND -> PARTNER
        PARTNER -> null
    }

    fun availableUpgradeRoles(): List<ConnectionRole> =
        entries.filter { it.tier > this.tier }

    companion object {
        fun fromRaw(raw: String?): ConnectionRole = when {
            raw.equals("FRIEND", ignoreCase = true) -> FRIEND
            // Safe migration: treat any previously saved Buddy connection as Friend.
            raw.equals("BUDDY", ignoreCase = true) -> FRIEND
            raw.equals("PARTNER", ignoreCase = true) -> PARTNER
            else -> PARTNER
        }
    }
}

enum class RoleRequestType(val raw: String) {
    CONNECT("CONNECT"),
    UPGRADE("UPGRADE");

    companion object {
        fun fromRaw(raw: String?): RoleRequestType =
            entries.firstOrNull { it.raw.equals(raw, ignoreCase = true) } ?: CONNECT
    }
}

enum class RoleRequestStatus(val raw: String) {
    PENDING("pending"),
    ACCEPTED("accepted"),
    DECLINED("declined");

    companion object {
        fun fromRaw(raw: String?): RoleRequestStatus =
            entries.firstOrNull { it.raw.equals(raw, ignoreCase = true) } ?: PENDING
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val docId: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val photoUrl: String? = null,
    val photoBase64: String? = null,
    val age: Int? = null,
    val gender: String? = null,
    val state: String? = null,
    val district: String? = null,
    val profileCompleted: Boolean = false,
    val inviteCode: String = "",
    val friendCode: String? = null,
    val partnerCode: String? = null,
    val partnerUid: String? = null,
    val partnerName: String? = null,
    val reminderEnabled: Boolean = true,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val reminderTimes: List<String> = emptyList(),
    val themePreset: String? = null,
    val darkModePref: String? = null,
    val frostedGlassEnabled: Boolean = true,
    val glassThemeId: String? = null,
    val tabThemesJson: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val effectivePartnerCode: String get() = partnerCode?.takeIf { it.isNotBlank() } ?: inviteCode
    fun codeFor(role: ConnectionRole): String = when (role) {
        ConnectionRole.FRIEND -> friendCode.orEmpty()
        ConnectionRole.PARTNER -> effectivePartnerCode
    }
    val parsedGender: UserGender? get() = UserGender.fromRaw(gender)
    /**
     * Returns sorted, deduplicated reminder times as "HH:mm".
     * Falls back to legacy reminderHour/reminderMinute for existing profiles.
     */
    fun effectiveReminderTimes(): List<String> {
        val parsed = reminderTimes
            .mapNotNull { ReminderTimeHelper.normalize(it) }
            .distinct()
            .sorted()
        return if (parsed.isNotEmpty()) {
            parsed
        } else {
            listOf(ReminderTimeHelper.formatKey(reminderHour, reminderMinute))
        }
    }
}

object ReminderTimeHelper {
    const val MAX_REMINDERS = 12
    private val keyRegex = Regex("^([01]\\d|2[0-3]):([0-5]\\d)$")

    fun formatKey(hour: Int, minute: Int): String =
        String.format(Locale.US, "%02d:%02d", hour.coerceIn(0, 23), minute.coerceIn(0, 59))

    fun parse(raw: String): Pair<Int, Int>? {
        val match = keyRegex.matchEntire(raw.trim()) ?: return null
        val h = match.groupValues[1].toIntOrNull() ?: return null
        val m = match.groupValues[2].toIntOrNull() ?: return null
        return h to m
    }

    fun normalize(raw: String): String? {
        val (h, m) = parse(raw) ?: return null
        return formatKey(h, m)
    }

    fun formatDisplay(raw: String, isEnglish: Boolean): String {
        val (h, m) = parse(raw) ?: return raw
        return formatDisplay(h, m, isEnglish)
    }

    fun formatDisplay(hour: Int, minute: Int, isEnglish: Boolean): String {
        val h24 = hour.coerceIn(0, 23)
        val min = minute.coerceIn(0, 59)
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        val minStr = String.format(Locale.US, "%02d", min)
        return if (isEnglish) {
            val suffix = if (h24 < 12) "AM" else "PM"
            "$h12:$minStr $suffix"
        } else {
            val period = when (h24) {
                in 4..11 -> "सुबह"
                in 12..15 -> "दोपहर"
                in 16..19 -> "शाम"
                else -> "रात"
            }
            "$period $h12:$minStr"
        }
    }
}

@Keep
@IgnoreExtraProperties
data class InviteCodeDoc(
    @DocumentId val docId: String = "",
    val code: String = "",
    val ownerUid: String = "",
    val ownerName: String = "",
    val role: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
) {
    val parsedRole: ConnectionRole get() = ConnectionRole.fromRaw(role)
}

@Keep
@IgnoreExtraProperties
data class PartnerLink(
    @DocumentId val id: String = "",
    val memberUids: List<String> = emptyList(),
    val userAUid: String = "",
    val userAName: String = "",
    val userAPhotoBase64: String? = null,
    val userBUid: String = "",
    val userBName: String = "",
    val userBPhotoBase64: String? = null,
    val role: String? = null,
    val lastRoleRequestId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedRole: ConnectionRole get() = ConnectionRole.fromRaw(role)

    fun partnerUidFor(myUid: String): String? = when (myUid) {
        userAUid -> userBUid
        userBUid -> userAUid
        else -> null
    }

    fun partnerNameFor(myUid: String): String? = when (myUid) {
        userAUid -> userBName
        userBUid -> userAName
        else -> null
    }

    fun partnerPhotoBase64For(myUid: String): String? = when (myUid) {
        userAUid -> userBPhotoBase64
        userBUid -> userAPhotoBase64
        else -> null
    }

    fun myPhotoBase64For(myUid: String): String? = when (myUid) {
        userAUid -> userAPhotoBase64
        userBUid -> userBPhotoBase64
        else -> null
    }
}

@Keep
@IgnoreExtraProperties
data class RoleRequest(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderPhotoBase64: String? = null,
    val receiverId: String = "",
    val receiverName: String? = null,
    val pairId: String = "",
    val requestType: String = RoleRequestType.CONNECT.raw,
    val currentRole: String? = null,
    val requestedRole: String = ConnectionRole.FRIEND.raw,
    val status: String = RoleRequestStatus.PENDING.raw,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedType: RoleRequestType get() = RoleRequestType.fromRaw(requestType)
    val parsedCurrentRole: ConnectionRole? get() = currentRole?.let { ConnectionRole.fromRaw(it) }
    val parsedRequestedRole: ConnectionRole get() = ConnectionRole.fromRaw(requestedRole)
    val parsedStatus: RoleRequestStatus get() = RoleRequestStatus.fromRaw(status)
}

data class ConnectedPerson(
    val linkId: String,
    val uid: String,
    val name: String,
    val photoBase64: String?,
    val role: ConnectionRole,
)

@Keep
@IgnoreExtraProperties
data class TaskItem(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val createdByUid: String = "",
    val createdByName: String = "",
    val viewerUids: List<String> = emptyList(),
    val title: String = "",
    val notes: String? = null,
    val category: String = TaskCategory.GENERAL.raw,
    val dateKey: String = DateKeys.today(),
    val status: String = TaskStatus.PENDING.raw,
    val targetMinutes: Long = 0L,
    val missedReason: String? = null,
    val reminderType: String = ReminderType.NOTIFICATION.raw,
    val reminderTime: String? = null,
    val reminderTimes: List<String> = emptyList(),
    val reminderRepeatCount: Long = 1L,
    val reminderActive: Boolean = true,
    val reminderSkippedDate: String? = null,
    val visibility: String = TaskVisibility.SHARE.raw,
    val sharedWithIds: List<String>? = null,
    val jointGroupId: String? = null,
    val jointPartnerUid: String? = null,
    val jointPartnerName: String? = null,
    val scheduleType: String? = null,
    val taskIcon: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedCategory: TaskCategory get() = TaskCategory.fromRaw(category)
    val parsedStatus: TaskStatus get() = TaskStatus.fromRaw(status)
    val parsedReminderType: ReminderType get() = ReminderType.fromRaw(reminderType)
    val parsedVisibility: TaskVisibility get() = TaskVisibility.fromRaw(visibility)
    val parsedScheduleType: TaskScheduleType? get() = TaskScheduleType.fromRaw(scheduleType)
    val isJointTask: Boolean get() = !jointGroupId.isNullOrBlank()
    val minutesInt: Int get() = targetMinutes.toInt().coerceIn(0, 600)
    val repeatCountInt: Int get() = reminderRepeatCount.toInt().coerceIn(1, 10)

    fun resolvedIcon(isPartnerContext: Boolean = false): String =
        taskIcon?.takeIf { it.isNotBlank() }
            ?: TaskIconMatcher.match(title, parsedCategory, isPartnerContext)

    fun effectiveReminderTimes(): List<String> {
        val cleaned = reminderTimes
            .mapNotNull { ReminderTimeHelper.normalize(it) }
            .distinct()
            .sorted()
            .take(ReminderTimeHelper.MAX_REMINDERS)
        if (cleaned.isNotEmpty()) return cleaned
        return listOfNotNull(reminderTime?.let { ReminderTimeHelper.normalize(it) })
    }

    fun hasScheduledReminder(): Boolean = effectiveReminderTimes().isNotEmpty()

    fun isSkippedOn(dateKey: String): Boolean = reminderSkippedDate == dateKey
}

@Keep
@IgnoreExtraProperties
data class TaskInvite(
    @DocumentId val id: String = "",
    val taskTitle: String = "",
    val taskNotes: String? = null,
    val category: String = TaskCategory.GENERAL.raw,
    val scheduleType: String = TaskScheduleType.TODAY.raw,
    val dateKey: String = DateKeys.today(),
    val time: String? = null,
    val targetMinutes: Long = 0L,
    val reminderType: String = ReminderType.NOTIFICATION.raw,
    val senderId: String = "",
    val senderName: String = "",
    val receiverId: String = "",
    val receiverName: String? = null,
    val status: String = TaskInviteStatus.PENDING.raw,
    val originalTaskId: String = "",
    val jointGroupId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedStatus: TaskInviteStatus get() = TaskInviteStatus.fromRaw(status)
    val parsedCategory: TaskCategory get() = TaskCategory.fromRaw(category)
    val parsedReminderType: ReminderType get() = ReminderType.fromRaw(reminderType)
    val parsedScheduleType: TaskScheduleType get() =
        TaskScheduleType.fromRaw(scheduleType) ?: TaskScheduleType.TODAY
}

@Keep
@IgnoreExtraProperties
data class AiInsight(
    @DocumentId val id: String = "",
    val userId: String = "",
    val summary: String = "",
    val easyTasks: List<String> = emptyList(),
    val needsWork: List<String> = emptyList(),
    val tips: List<String> = emptyList(),
    val completionRate: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val completionPercent: Int get() = completionRate.toInt().coerceIn(0, 100)
}

data class DailyProgressPoint(
    val dateKey: String,
    val dayNumber: String,
    val total: Int,
    val completed: Int,
    val missed: Int,
) {
    val percent: Int get() = if (total == 0) 0 else ((completed * 100f) / total).toInt().coerceIn(0, 100)
}

data class CategoryProgressStats(
    val category: TaskCategory,
    val total: Int,
    val completed: Int,
    val missed: Int,
    val totalMinutesCompleted: Int,
) {
    val pending: Int get() = (total - completed - missed).coerceAtLeast(0)
    val percent: Int get() = if (total == 0) 0 else ((completed * 100f) / total).toInt().coerceIn(0, 100)
}

data class MissedReasonStat(
    val reason: String,
    val count: Int,
)

object DateKeys {
    private val keyFormatter: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
        SimpleDateFormat("yyyy-MM-dd", Locale.US)
    }

    private val shortLabelFormatterHi: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
        SimpleDateFormat("d MMM", Locale("hi", "IN"))
    }

    private val shortLabelFormatterEn: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
        SimpleDateFormat("d MMM", Locale.ENGLISH)
    }

    private val dayNumFormatter: ThreadLocal<SimpleDateFormat> = ThreadLocal.withInitial {
        SimpleDateFormat("d", Locale.US)
    }

    const val IST_ZONE_ID: String = "Asia/Kolkata"
    val IST_TIME_ZONE: java.util.TimeZone = java.util.TimeZone.getTimeZone(IST_ZONE_ID)

    private fun localTimeZone(): java.util.TimeZone = IST_TIME_ZONE

    private fun localKeyFormat(): SimpleDateFormat = keyFormatter.get()!!.apply {
        timeZone = IST_TIME_ZONE
    }

    fun today(): String = keyForOffset(0)

    fun keyForOffset(offsetDays: Int): String {
        val cal = Calendar.getInstance(IST_TIME_ZONE)
        cal.add(Calendar.DAY_OF_YEAR, offsetDays)
        return localKeyFormat().format(cal.time)
    }

    fun lastNDays(days: Int = 21): List<String> {
        return (-(days - 1)..0).map { offset -> keyForOffset(offset) }
    }

    fun shortLabel(dateKey: String, languageCode: String = "en"): String {
        return try {
            val date: Date = localKeyFormat().parse(dateKey) ?: return dateKey
            val fmt = (if (languageCode == "hi") shortLabelFormatterHi else shortLabelFormatterEn).get()!!
            fmt.timeZone = localTimeZone()
            fmt.format(date)
        } catch (_: Exception) {
            dateKey
        }
    }

    fun dayNumber(dateKey: String): String {
        return try {
            val date: Date = localKeyFormat().parse(dateKey) ?: return ""
            val fmt = dayNumFormatter.get()!!.apply { timeZone = localTimeZone() }
            fmt.format(date)
        } catch (_: Exception) {
            ""
        }
    }

    /**
     * Converts a local YYYY-MM-DD key to UTC midnight millis solely for Material 3's
     * DatePicker grid contract, ensuring M3 highlights the user's local calendar day.
     */
    fun localDateKeyToDatePickerMillis(dateKey: String): Long {
        val utcFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = java.util.TimeZone.getTimeZone("UTC")
        }
        val safeKey = if (dateKey.matches(Regex("^\\d{4}-\\d{2}-\\d{2}$"))) dateKey else today()
        return utcFmt.parse(safeKey)?.time ?: utcFmt.parse(today())?.time ?: System.currentTimeMillis()
    }

    /**
     * Extracts the selected YYYY-MM-DD wall-clock date from Material 3 DatePicker's
     * UTC midnight millis without shifting days due to timezone offsets.
     */
    fun datePickerMillisToLocalDateKey(selectedMillis: Long): String {
        val utcFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = java.util.TimeZone.getTimeZone("UTC")
        }
        return utcFmt.format(Date(selectedMillis))
    }

    fun formatCreatedBadge(timestamp: Timestamp?, languageCode: String = "en"): String? {
        val date = timestamp?.toDate() ?: return null
        val isEnglish = languageCode != "hi"
        val tz = localTimeZone()
        val cal = Calendar.getInstance(tz).apply { time = date }
        val timeStr = ReminderTimeHelper.formatDisplay(
            hour = cal.get(Calendar.HOUR_OF_DAY),
            minute = cal.get(Calendar.MINUTE),
            isEnglish = isEnglish,
        )
        val dateKey = localKeyFormat().format(date)
        return when (dateKey) {
            keyForOffset(0) -> if (isEnglish) "Today, $timeStr" else "आज, $timeStr"
            keyForOffset(-1) -> if (isEnglish) "Yesterday, $timeStr" else "कल, $timeStr"
            else -> "${shortLabel(dateKey, languageCode)}, $timeStr"
        }
    }

    fun pairDocId(uid1: String, uid2: String): String =
        if (uid1 < uid2) "${uid1}_${uid2}" else "${uid2}_${uid1}"
}
