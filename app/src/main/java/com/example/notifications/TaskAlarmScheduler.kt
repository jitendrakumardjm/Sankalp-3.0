package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R
import com.example.data.ReminderTimeHelper
import com.example.data.ReminderType
import com.example.data.TaskCategory
import com.example.data.TaskItem
import com.example.data.TaskStatus
import com.example.i18n.AppLanguage
import com.example.i18n.LanguagePreferences
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Schedules per-task Notification or Alarm alerts using Android AlarmManager.
 * Uses SCHEDULE_EXACT_ALARM gracefully: when granted on Android 12+, schedules exact
 * AlarmManager.setAlarmClock alarms; otherwise falls back to setAndAllowWhileIdle.
 */
object TaskAlarmScheduler {
    const val CHANNEL_ALARM_ID = "task_alarm_alerts"
    const val CHANNEL_TASK_NOTIF_ID = "task_specific_notifications"

    const val EXTRA_TASK_ID = "extra_task_id"
    const val EXTRA_TASK_TITLE = "extra_task_title"
    const val EXTRA_TASK_CATEGORY = "extra_task_category"
    const val EXTRA_IS_ALARM = "extra_is_alarm"
    const val EXTRA_NOTIFICATION_ID = "extra_notification_id"

    private const val PREFS_NAME = "sankalp_task_alarms"
    private const val KEY_TASK_IDS = "scheduled_task_ids"
    private const val TASK_REQ_CODE_BASE = 10_000
    private const val TASK_NOTIF_ID_BASE = 20_000

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val alarmAudioAttrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()

            val alarmChannel = NotificationChannel(
                CHANNEL_ALARM_ID,
                context.getString(R.string.notif_channel_alarm_name),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = context.getString(R.string.notif_channel_alarm_desc)
                setSound(alarmUri, alarmAudioAttrs)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 600, 300, 600, 300, 600)
                lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
            }

            val taskNotifChannel = NotificationChannel(
                CHANNEL_TASK_NOTIF_ID,
                context.getString(R.string.notif_channel_task_name),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = context.getString(R.string.notif_channel_task_desc)
            }

            manager.createNotificationChannel(alarmChannel)
            manager.createNotificationChannel(taskNotifChannel)
        }
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return false
        return alarmManager.canScheduleExactAlarms()
    }

    fun openExactAlarmSettings(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        try {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Throwable) {
            try {
                val fallback = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.parse("package:${context.packageName}")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallback)
            } catch (_: Throwable) {
                // Safe no-op on devices without settings screen
            }
        }
    }

    private fun requestCodeFor(taskId: String): Int =
        TASK_REQ_CODE_BASE + (taskId.hashCode() and 0x0FFF_FFFF) % 500_000

    private fun notificationIdFor(taskId: String): Int =
        TASK_NOTIF_ID_BASE + (taskId.hashCode() and 0x0FFF_FFFF) % 500_000

    fun computeTriggerMillis(dateKey: String, reminderTime: String): Long? {
        val (hour, minute) = ReminderTimeHelper.parse(reminderTime) ?: return null
        return try {
            val tz = com.example.data.DateKeys.IST_TIME_ZONE
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = tz }
            val date = fmt.parse(dateKey) ?: return null
            Calendar.getInstance(tz).apply {
                time = date
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        } catch (_: Throwable) {
            null
        }
    }

    fun syncTaskAlerts(context: Context, tasks: List<TaskItem>) {
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val previousIds = prefs.getStringSet(KEY_TASK_IDS, emptySet()).orEmpty()
        val now = System.currentTimeMillis()

        val activeScheduledIds = mutableSetOf<String>()
        val todayKey = com.example.data.DateKeys.today()
        tasks.forEach { task ->
            if (task.id.isBlank()) return@forEach
            if (task.parsedStatus != TaskStatus.PENDING) return@forEach
            if (!task.reminderActive) return@forEach
            if (task.isSkippedOn(todayKey) && task.dateKey == todayKey) return@forEach
            val times = task.effectiveReminderTimes()
            if (times.isEmpty()) return@forEach

            val repeats = if (task.parsedReminderType == ReminderType.NOTIFICATION) {
                task.repeatCountInt
            } else {
                1
            }
            val repeatSpacingMillis = 15L * 60L * 1000L
            times.forEachIndexed { timeIdx, timeStr ->
                val baseTrigger = computeTriggerMillis(task.dateKey, timeStr) ?: return@forEachIndexed
                for (rep in 0 until repeats) {
                    val triggerAt = baseTrigger + rep * repeatSpacingMillis
                    if (triggerAt <= now) continue
                    val slotKey = "${task.id}__${timeIdx}__${rep}"
                    scheduleTaskAlert(
                        context = context,
                        alarmManager = alarmManager,
                        task = task,
                        slotKey = slotKey,
                        triggerAtMillis = triggerAt,
                    )
                    activeScheduledIds.add(slotKey)
                }
            }
        }

        // Cancel any previously scheduled alerts that are no longer pending/scheduled.
        previousIds.filterNot { it in activeScheduledIds }.forEach { staleId ->
            cancelTaskAlert(context, staleId)
        }

        prefs.edit()
            .putStringSet(KEY_TASK_IDS, activeScheduledIds)
            .apply()
    }

    fun cancelTaskAlert(context: Context, taskIdOrSlotKey: String) {
        if (taskIdOrSlotKey.isBlank()) return
        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        val cancelOne: (String) -> Unit = { key ->
            val intent = Intent(context, TaskAlarmReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCodeFor(key),
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
            )
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
                pendingIntent.cancel()
            }
        }
        cancelOne(taskIdOrSlotKey)
        if (!taskIdOrSlotKey.contains("__")) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val prefix = "${taskIdOrSlotKey}__"
            prefs.getStringSet(KEY_TASK_IDS, emptySet()).orEmpty()
                .filter { it.startsWith(prefix) }
                .forEach { cancelOne(it) }
        }
    }

    private fun scheduleTaskAlert(
        context: Context,
        alarmManager: AlarmManager,
        task: TaskItem,
        slotKey: String,
        triggerAtMillis: Long,
    ) {
        val isAlarm = task.parsedReminderType == ReminderType.ALARM
        val receiverIntent = Intent(context, TaskAlarmReceiver::class.java).apply {
            putExtra(EXTRA_TASK_ID, slotKey)
            putExtra(EXTRA_TASK_TITLE, task.title)
            putExtra(EXTRA_TASK_CATEGORY, task.parsedCategory.raw)
            putExtra(EXTRA_IS_ALARM, isAlarm)
        }
        val reqCode = requestCodeFor(slotKey)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            reqCode,
            receiverIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        if (isAlarm && canScheduleExactAlarms(context)) {
            val openAppIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val showIntent = PendingIntent.getActivity(
                context,
                reqCode,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            try {
                alarmManager.setAlarmClock(
                    AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent),
                    pendingIntent,
                )
            } catch (_: SecurityException) {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAtMillis,
                    pendingIntent,
                )
            }
        } else {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent,
            )
        }
    }

    fun showTaskAlertNotification(
        context: Context,
        taskId: String,
        taskTitle: String,
        categoryRaw: String?,
        isAlarm: Boolean,
    ) {
        if (!NotificationHelper.hasNotificationPermission(context)) return
        ensureChannels(context)

        val isEn = LanguagePreferences.load(context) == AppLanguage.ENGLISH
        val category = TaskCategory.fromRaw(categoryRaw)
        val catLabel = when (category) {
            TaskCategory.GENERAL -> if (isEn) "Task" else "टास्क"
            TaskCategory.WORKOUT -> if (isEn) "Workout" else "वर्कआउट"
            TaskCategory.STUDY -> if (isEn) "Study" else "स्टडी"
        }
        val notifId = notificationIdFor(taskId)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPendingIntent = PendingIntent.getActivity(
            context,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val channelId = if (isAlarm) CHANNEL_ALARM_ID else CHANNEL_TASK_NOTIF_ID
        val title = if (isAlarm) {
            if (isEn) "Alarm: $taskTitle" else "अलार्म: $taskTitle"
        } else {
            if (isEn) "$catLabel reminder: $taskTitle" else "$catLabel रिमाइंडर: $taskTitle"
        }
        val body = if (isAlarm) {
            if (isEn) "Time for your $catLabel goal!" else "आपके $catLabel लक्ष्य का समय हो गया है!"
        } else {
            if (isEn) "Tap to open Sankalp and mark progress." else "संकल्प खोलकर अपना प्रोग्रेस अपडेट करें।"
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(openPendingIntent)
            .setAutoCancel(true)

        if (isAlarm) {
            val alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val dismissIntent = Intent(context, DismissAlarmReceiver::class.java).apply {
                putExtra(EXTRA_NOTIFICATION_ID, notifId)
            }
            val dismissPendingIntent = PendingIntent.getBroadcast(
                context,
                notifId,
                dismissIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            builder
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setSound(alarmUri)
                .setVibrate(longArrayOf(0, 600, 300, 600, 300, 600))
                .addAction(
                    android.R.drawable.ic_menu_close_clear_cancel,
                    if (isEn) "Dismiss" else "बंद करें",
                    dismissPendingIntent,
                )
        } else {
            builder.setPriority(NotificationCompat.PRIORITY_DEFAULT)
        }

        try {
            NotificationManagerCompat.from(context).notify(notifId, builder.build())
        } catch (_: SecurityException) {
            // Permission revoked mid-flight; ignore safely.
        }
    }
}

class TaskAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getStringExtra(TaskAlarmScheduler.EXTRA_TASK_ID) ?: return
        val title = intent.getStringExtra(TaskAlarmScheduler.EXTRA_TASK_TITLE).orEmpty()
        val category = intent.getStringExtra(TaskAlarmScheduler.EXTRA_TASK_CATEGORY)
        val isAlarm = intent.getBooleanExtra(TaskAlarmScheduler.EXTRA_IS_ALARM, false)

        TaskAlarmScheduler.showTaskAlertNotification(
            context = context,
            taskId = taskId,
            taskTitle = title,
            categoryRaw = category,
            isAlarm = isAlarm,
        )
    }
}

class DismissAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val notifId = intent.getIntExtra(TaskAlarmScheduler.EXTRA_NOTIFICATION_ID, -1)
        if (notifId != -1) {
            NotificationManagerCompat.from(context).cancel(notifId)
        }
    }
}
