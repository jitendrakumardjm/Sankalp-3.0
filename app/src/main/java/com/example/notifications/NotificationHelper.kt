package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.ReminderTimeHelper
import com.example.i18n.AppLanguage
import com.example.i18n.LanguagePreferences
import java.util.Calendar

object NotificationHelper {
    const val CHANNEL_PARTNER_ID = "partner_task_alerts"
    const val CHANNEL_REMINDER_ID = "daily_task_reminders"
    const val CHANNEL_CHAT_ID = "chat_messages"
    const val EXTRA_PENDING_COUNT = "extra_pending_count"
    const val EXTRA_HOUR = "extra_hour"
    const val EXTRA_MINUTE = "extra_minute"
    const val EXTRA_OPEN_CHAT_LINK_ID = "extra_open_chat_link_id"

    @Volatile
    var activeOpenChatId: String? = null

    private const val PREFS_NAME = "sankalp_reminders"
    private const val KEY_ENABLED = "reminder_enabled"
    private const val KEY_TIMES = "reminder_times"
    private const val KEY_PENDING_COUNT = "reminder_pending_count"
    private const val KEY_SCHEDULED_CODES = "scheduled_request_codes"

    private const val REMINDER_REQUEST_CODE_BASE = 4200
    private const val REMINDER_NOTIFICATION_ID_BASE = 6200

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            val partnerChannel = NotificationChannel(
                CHANNEL_PARTNER_ID,
                context.getString(R.string.notif_channel_partner_name),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = context.getString(R.string.notif_channel_partner_desc)
            }
            val reminderChannel = NotificationChannel(
                CHANNEL_REMINDER_ID,
                context.getString(R.string.notif_channel_reminder_name),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = context.getString(R.string.notif_channel_reminder_desc)
            }
            val chatChannel = NotificationChannel(
                CHANNEL_CHAT_ID,
                context.getString(R.string.notif_channel_chat_name),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = context.getString(R.string.notif_channel_chat_desc)
                enableVibration(true)
            }
            manager.createNotificationChannel(partnerChannel)
            manager.createNotificationChannel(reminderChannel)
            manager.createNotificationChannel(chatChannel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showPartnerTaskNotification(
        context: Context,
        taskId: String,
        senderName: String,
        taskTitle: String,
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannels(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            taskId.hashCode(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val isEn = LanguagePreferences.load(context) == AppLanguage.ENGLISH
        val notification = NotificationCompat.Builder(context, CHANNEL_PARTNER_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(
                if (isEn) "$senderName sent a new task" else "$senderName ने नया टास्क भेजा"
            )
            .setContentText(
                if (isEn) "$taskTitle — open to accept or decline"
                else "$taskTitle — स्वीकार या अस्वीकार करने के लिए खोलें"
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(taskId.hashCode(), notification)
        } catch (_: SecurityException) {
            // Permission revoked mid-flight; ignore safely.
        }
    }

    fun showChatMessageNotification(
        context: Context,
        chatId: String,
        linkId: String,
        messageId: String,
        senderName: String,
        messagePreview: String,
    ) {
        if (activeOpenChatId == chatId) return
        if (!hasNotificationPermission(context)) return
        ensureChannels(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_OPEN_CHAT_LINK_ID, linkId)
        }
        val notifId = ("chat_$chatId").hashCode()
        val pendingIntent = PendingIntent.getActivity(
            context,
            (messageId.ifBlank { chatId }).hashCode(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val cleanSender = senderName.trim().ifBlank { "Partner" }
        val cleanPreview = messagePreview.trim().ifBlank { "New message" }.take(140)
        val notification = NotificationCompat.Builder(context, CHANNEL_CHAT_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(cleanSender)
            .setContentText(cleanPreview)
            .setStyle(NotificationCompat.BigTextStyle().bigText(cleanPreview))
            .setCategory(NotificationCompat.CATEGORY_MESSAGE)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notifId, notification)
        } catch (_: SecurityException) {
            // Permission revoked mid-flight; ignore safely.
        }
    }

    fun showReminderNotification(
        context: Context,
        pendingCount: Int,
        hour: Int = -1,
        minute: Int = -1,
    ) {
        if (pendingCount <= 0 || !hasNotificationPermission(context)) return
        ensureChannels(context)

        val notificationId = if (hour in 0..23 && minute in 0..59) {
            REMINDER_NOTIFICATION_ID_BASE + (hour * 60 + minute)
        } else {
            REMINDER_NOTIFICATION_ID_BASE
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val isEn = LanguagePreferences.load(context) == AppLanguage.ENGLISH
        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDER_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(
                if (isEn) {
                    if (pendingCount == 1) "1 task still pending today"
                    else "$pendingCount tasks still pending today"
                } else {
                    "आज के $pendingCount टास्क अभी बाकी हैं"
                }
            )
            .setContentText(
                if (isEn) "Complete your goals and track your progress."
                else "अपना संकल्प पूरा करें और प्रोग्रेस ट्रैक करें।"
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setOnlyAlertOnce(false)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (_: SecurityException) {
            // Permission revoked mid-flight; ignore safely.
        }
    }

    /**
     * Persists active reminder times locally and schedules one repeating daily AlarmManager
     * alarm per selected time ("HH:mm"). Cancels any previously scheduled slots that were removed.
     */
    fun scheduleDailyReminders(
        context: Context,
        enabled: Boolean,
        times: List<String>,
        pendingCount: Int,
    ) {
        try {
            val appCtx = context.applicationContext ?: return
            val alarmManager = appCtx.getSystemService(AlarmManager::class.java) ?: return
            val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

            val normalizedTimes = times
                .mapNotNull { ReminderTimeHelper.normalize(it) }
                .distinct()
                .sorted()
                .take(ReminderTimeHelper.MAX_REMINDERS)

            // Cancel all previously scheduled request codes before re-registering active slots.
            val previousCodes = prefs.getStringSet(KEY_SCHEDULED_CODES, emptySet())?.toSet().orEmpty()
            previousCodes.forEach { codeStr ->
                codeStr.toIntOrNull()?.let { code ->
                    cancelAlarmByCode(appCtx, alarmManager, code)
                }
            }
            // Also cancel the legacy single-reminder request code (4201) if present.
            cancelAlarmByCode(appCtx, alarmManager, 4201)

            val newCodes = mutableSetOf<String>()
            if (enabled && pendingCount > 0 && normalizedTimes.isNotEmpty()) {
                normalizedTimes.forEach { key ->
                    val (hour, minute) = ReminderTimeHelper.parse(key) ?: return@forEach
                    val reqCode = requestCodeFor(hour, minute)
                    if (scheduleSingleAlarm(
                            context = appCtx,
                            alarmManager = alarmManager,
                            hour = hour,
                            minute = minute,
                            pendingCount = pendingCount,
                            forceTomorrow = false,
                        )
                    ) {
                        newCodes.add(reqCode.toString())
                    }
                }
            }

            prefs.edit()
                .putBoolean(KEY_ENABLED, enabled)
                .putStringSet(KEY_TIMES, normalizedTimes.toSet())
                .putInt(KEY_PENDING_COUNT, pendingCount)
                .putStringSet(KEY_SCHEDULED_CODES, newCodes.toSet())
                .apply()
        } catch (_: Throwable) {
            // Safe no-op on restricted/OEM AlarmManager implementations.
        }
    }

    internal fun rescheduleSingleSlotForNextDay(
        context: Context,
        hour: Int,
        minute: Int,
    ) {
        try {
            val appCtx = context.applicationContext ?: return
            val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val enabled = prefs.getBoolean(KEY_ENABLED, false)
            val pendingCount = prefs.getInt(KEY_PENDING_COUNT, 0)
            val activeTimes = prefs.getStringSet(KEY_TIMES, emptySet())?.toSet().orEmpty()
            val key = ReminderTimeHelper.formatKey(hour, minute)

            if (!enabled || pendingCount <= 0 || key !in activeTimes) return

            val alarmManager = appCtx.getSystemService(AlarmManager::class.java) ?: return
            scheduleSingleAlarm(
                context = appCtx,
                alarmManager = alarmManager,
                hour = hour,
                minute = minute,
                pendingCount = pendingCount,
                forceTomorrow = true,
            )
        } catch (_: Throwable) {
            // Safe no-op.
        }
    }

    private fun requestCodeFor(hour: Int, minute: Int): Int =
        REMINDER_REQUEST_CODE_BASE + (hour.coerceIn(0, 23) * 60 + minute.coerceIn(0, 59))

    private fun scheduleSingleAlarm(
        context: Context,
        alarmManager: AlarmManager,
        hour: Int,
        minute: Int,
        pendingCount: Int,
        forceTomorrow: Boolean,
    ): Boolean {
        return try {
            val reqCode = requestCodeFor(hour, minute)
            val intent = Intent(context, ReminderReceiver::class.java).apply {
                putExtra(EXTRA_PENDING_COUNT, pendingCount)
                putExtra(EXTRA_HOUR, hour)
                putExtra(EXTRA_MINUTE, minute)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                reqCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            ) ?: return false

            val trigger = Calendar.getInstance(com.example.data.DateKeys.IST_TIME_ZONE).apply {
                set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
                set(Calendar.MINUTE, minute.coerceIn(0, 59))
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (forceTomorrow || timeInMillis <= System.currentTimeMillis()) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }

            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                trigger.timeInMillis,
                pendingIntent,
            )
            true
        } catch (_: Throwable) {
            false
        }
    }

    private fun cancelAlarmByCode(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
    ) {
        try {
            val intent = Intent(context, ReminderReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
            )
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
                pendingIntent.cancel()
            }
        } catch (_: Throwable) {
            // Safe no-op.
        }
    }

    fun readStoredPendingCount(context: Context): Int =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_PENDING_COUNT, 0)

    fun isSlotActive(context: Context, hour: Int, minute: Int): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val enabled = prefs.getBoolean(KEY_ENABLED, false)
        if (!enabled) return false
        val key = ReminderTimeHelper.formatKey(hour, minute)
        return key in prefs.getStringSet(KEY_TIMES, emptySet()).orEmpty()
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val hour = intent.getIntExtra(NotificationHelper.EXTRA_HOUR, -1)
        val minute = intent.getIntExtra(NotificationHelper.EXTRA_MINUTE, -1)
        val pendingCount = NotificationHelper.readStoredPendingCount(context)
            .takeIf { it > 0 }
            ?: intent.getIntExtra(NotificationHelper.EXTRA_PENDING_COUNT, 0)

        val shouldNotify = if (hour in 0..23 && minute in 0..59) {
            NotificationHelper.isSlotActive(context, hour, minute)
        } else {
            true
        }

        if (shouldNotify && pendingCount > 0) {
            NotificationHelper.showReminderNotification(
                context = context,
                pendingCount = pendingCount,
                hour = hour,
                minute = minute,
            )
        }

        // Immediately schedule this exact slot again for the next day so it repeats automatically.
        if (hour in 0..23 && minute in 0..59) {
            NotificationHelper.rescheduleSingleSlotForNextDay(context, hour, minute)
        }
    }
}
