package com.example.ui

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Upgrade
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ConnectionRole
import com.example.data.DateKeys
import com.example.data.ReminderTimeHelper
import com.example.data.ReminderType
import com.example.data.RoleRequest
import com.example.data.RoleRequestType
import com.example.data.TaskInvite
import com.example.data.TaskItem
import com.example.i18n.AppLanguage
import com.example.i18n.appStrings
import com.example.i18n.localizedLabel
import com.example.ui.theme.MissedRed
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.floatingPressScale
import com.example.ui.theme.glassSpecularHighlight
import com.example.ui.theme.glassStyle
import java.util.Calendar

/**
 * Lightweight local store for Notification Center read IDs so unread badge counts
 * persist across restarts without adding unnecessary Firestore write traffic.
 */
object NotificationReadStore {
    private const val PREFS_NAME = "sankalp_prefs"
    private const val KEY_READ_IDS = "notif_center_read_ids"
    private const val MAX_KEYS = 250

    fun loadReadKeys(context: Context): Set<String> {
        return try {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getStringSet(KEY_READ_IDS, emptySet())
                ?.toSet()
                .orEmpty()
        } catch (_: Throwable) {
            emptySet()
        }
    }

    fun markAllRead(context: Context, keys: Collection<String>): Set<String> {
        val current = loadReadKeys(context).toMutableList()
        keys.forEach { key ->
            if (key.isNotBlank() && key !in current) {
                current.add(key)
            }
        }
        val trimmed = if (current.size > MAX_KEYS) current.takeLast(MAX_KEYS).toSet() else current.toSet()
        try {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putStringSet(KEY_READ_IDS, trimmed)
                .apply()
        } catch (_: Throwable) {
            // Safe no-op
        }
        return trimmed
    }

    fun keyForRoleRequest(id: String): String = "req_$id"
    fun keyForTaskInvite(id: String): String = "inv_$id"
    fun keyForPendingApprovalTask(id: String): String = "appr_$id"
    fun keyForReminder(taskId: String, dateKey: String = DateKeys.today()): String = "rem_${taskId}_$dateKey"
}

@Composable
fun roleAccentColor(role: ConnectionRole): Color = when (role) {
    ConnectionRole.FRIEND -> MaterialTheme.colorScheme.secondary
    ConnectionRole.PARTNER -> MaterialTheme.colorScheme.primary
}

@Composable
fun RoleBadgePill(
    role: ConnectionRole,
    modifier: Modifier = Modifier,
) {
    val s = appStrings()
    val accent = roleAccentColor(role)
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = accent.copy(alpha = 0.16f),
        border = BorderStroke(0.8.dp, accent.copy(alpha = 0.45f)),
        modifier = modifier,
    ) {
        Text(
            text = role.localizedLabel(s),
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            maxLines = 1,
        )
    }
}

private sealed class UnifiedNotification(val key: String, val sortMillis: Long) {
    class RoleReqItem(val req: RoleRequest, sortMillis: Long) :
        UnifiedNotification("role_req_${req.id}", sortMillis)

    class TaskInviteItem(val invite: TaskInvite, sortMillis: Long) :
        UnifiedNotification("task_inv_${invite.id}", sortMillis)

    class ApprovalTaskItem(val task: TaskItem, sortMillis: Long) :
        UnifiedNotification("appr_${task.id}", sortMillis)

    class ReminderTaskItem(val task: TaskItem, sortMillis: Long) :
        UnifiedNotification("rem_${task.id}", sortMillis)
}

private fun reminderSortMillis(task: TaskItem): Long {
    val firstTime = task.effectiveReminderTimes().firstOrNull()
    if (firstTime != null) {
        val parsed = ReminderTimeHelper.parse(firstTime)
        if (parsed != null) {
            return Calendar.getInstance(com.example.data.DateKeys.IST_TIME_ZONE).apply {
                set(Calendar.HOUR_OF_DAY, parsed.first)
                set(Calendar.MINUTE, parsed.second)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }
    }
    return task.updatedAt?.toDate()?.time ?: task.createdAt?.toDate()?.time ?: 0L
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationCenterScreen(
    incomingRoleRequests: List<RoleRequest>,
    incomingTaskInvites: List<TaskInvite>,
    incomingApprovalTasks: List<TaskItem>,
    pendingReminderTasks: List<TaskItem>,
    readKeys: Set<String>,
    isBusy: Boolean,
    processingRoleRequestIds: Set<String> = emptySet(),
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onDismiss: () -> Unit,
    onMarkAllRead: () -> Unit,
    onAcceptRoleRequest: (RoleRequest) -> Unit,
    onDeclineRoleRequest: (String) -> Unit,
    onAcceptTaskInvite: (TaskInvite) -> Unit,
    onDeclineTaskInvite: (String) -> Unit,
    onAcceptApprovalTask: (String) -> Unit,
    onDeclineApprovalTask: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler { onDismiss() }

    val s = appStrings()
    val glass = glassStyle()
    val todayKey = DateKeys.today()

    val allKeys = remember(incomingRoleRequests, incomingTaskInvites, incomingApprovalTasks, pendingReminderTasks, todayKey) {
        buildList {
            incomingRoleRequests.forEach { add(NotificationReadStore.keyForRoleRequest(it.id)) }
            incomingTaskInvites.forEach { add(NotificationReadStore.keyForTaskInvite(it.id)) }
            incomingApprovalTasks.forEach { add(NotificationReadStore.keyForPendingApprovalTask(it.id)) }
            pendingReminderTasks.forEach { add(NotificationReadStore.keyForReminder(it.id, todayKey)) }
        }
    }
    val unreadCount = allKeys.count { it !in readKeys }

    // Merge all notification items into a single newest-first timeline.
    val unifiedItems = remember(incomingRoleRequests, incomingTaskInvites, incomingApprovalTasks, pendingReminderTasks) {
        buildList<UnifiedNotification> {
            incomingRoleRequests.forEach { req ->
                val ts = req.updatedAt?.toDate()?.time ?: req.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                add(UnifiedNotification.RoleReqItem(req, ts))
            }
            incomingTaskInvites.forEach { inv ->
                val ts = inv.updatedAt?.toDate()?.time ?: inv.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                add(UnifiedNotification.TaskInviteItem(inv, ts))
            }
            incomingApprovalTasks.forEach { task ->
                val ts = task.updatedAt?.toDate()?.time ?: task.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                add(UnifiedNotification.ApprovalTaskItem(task, ts))
            }
            pendingReminderTasks.forEach { task ->
                add(UnifiedNotification.ReminderTaskItem(task, reminderSortMillis(task)))
            }
        }.sortedByDescending { it.sortMillis }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("notification_center_screen"),
        containerColor = if (glass.enabled) Color.Transparent else MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column {
                TopAppBar(
                    navigationIcon = {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("notification_center_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = s.cdBack,
                            )
                        }
                    },
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = s.notificationsTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            if (unreadCount > 0) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary,
                                ) {
                                    Text(
                                        text = unreadCount.coerceAtMost(99).toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        if (unreadCount > 0) {
                            TextButton(
                                onClick = onMarkAllRead,
                                modifier = Modifier.testTag("notif_mark_all_read_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DoneAll,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = s.notificationsMarkAllRead,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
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
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 14.dp,
                    bottom = 40.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (unifiedItems.isEmpty()) {
                    item(key = "notif_empty") {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLow),
                            border = glass.border() ?: BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .glassSpecularHighlight(cornerRadius = 22.dp),
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(32.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsNone,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                    modifier = Modifier.size(42.dp),
                                )
                                Text(
                                    text = s.notificationsEmptyTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = s.notificationsEmptySubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                } else {
                    items(unifiedItems, key = { it.key }) { item ->
                        when (item) {
                            is UnifiedNotification.RoleReqItem -> {
                                val req = item.req
                                val isUnread = NotificationReadStore.keyForRoleRequest(req.id) !in readKeys
                                val senderName = req.senderName.ifBlank { s.defaultPartnerName }
                                val targetRole = req.parsedRequestedRole
                                val isUpgrade = req.parsedType == RoleRequestType.UPGRADE
                                val headline = if (isUpgrade && req.parsedCurrentRole != null) {
                                    s.roleIncomingUpgradeTitle(
                                        senderName,
                                        req.parsedCurrentRole!!.localizedLabel(s),
                                        targetRole.localizedLabel(s),
                                    )
                                } else {
                                    s.roleIncomingConnectTitle(senderName, targetRole.localizedLabel(s))
                                }

                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = glass.tintedCardFill(
                                        if (isUnread) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surfaceContainerLow
                                    ),
                                    border = BorderStroke(
                                        width = if (isUnread) 1.3.dp else 1.dp,
                                        color = if (isUnread) {
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                        },
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .glassSpecularHighlight(cornerRadius = 18.dp, glowActive = isUnread)
                                        .testTag("notif_role_request_${req.id}"),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            UserAvatar(
                                                name = senderName,
                                                photoBase64 = req.senderPhotoBase64,
                                                size = 40.dp,
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = headline,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                )
                                                Spacer(Modifier.height(4.dp))
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                ) {
                                                    Icon(
                                                        imageVector = if (isUpgrade) Icons.Rounded.Upgrade else Icons.Rounded.PersonAdd,
                                                        contentDescription = null,
                                                        tint = roleAccentColor(targetRole),
                                                        modifier = Modifier.size(14.dp),
                                                    )
                                                    if (isUpgrade && req.parsedCurrentRole != null) {
                                                        RoleBadgePill(role = req.parsedCurrentRole!!)
                                                        Icon(
                                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                                            contentDescription = null,
                                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            modifier = Modifier.size(12.dp),
                                                        )
                                                    }
                                                    RoleBadgePill(role = targetRole)
                                                }
                                            }
                                            if (isUnread) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(8.dp),
                                                ) {}
                                            }
                                        }
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            val isProcessingReq = req.id in processingRoleRequestIds
                                            val acceptInteraction = remember { MutableInteractionSource() }
                                            Button(
                                                onClick = { onAcceptRoleRequest(req) },
                                                enabled = !isBusy && !isProcessingReq,
                                                interactionSource = acceptInteraction,
                                                shape = RoundedCornerShape(12.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    disabledContainerColor = if (isProcessingReq) {
                                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
                                                    },
                                                    disabledContentColor = if (isProcessingReq) {
                                                        MaterialTheme.colorScheme.onPrimary
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                                                    },
                                                ),
                                                contentPadding = PaddingValues(vertical = 8.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .floatingPressScale(acceptInteraction, pressedScale = 0.96f)
                                                    .testTag("accept_role_request_${req.id}"),
                                            ) {
                                                if (isProcessingReq) {
                                                    CircularProgressIndicator(
                                                        modifier = Modifier
                                                            .size(16.dp)
                                                            .testTag("accept_role_request_spinner_${req.id}"),
                                                        strokeWidth = 2.dp,
                                                        color = MaterialTheme.colorScheme.onPrimary,
                                                    )
                                                    Spacer(Modifier.width(6.dp))
                                                } else {
                                                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.width(4.dp))
                                                }
                                                Text(s.accept, fontWeight = FontWeight.Bold)
                                            }
                                            val declineInteraction = remember { MutableInteractionSource() }
                                            OutlinedButton(
                                                onClick = { onDeclineRoleRequest(req.id) },
                                                enabled = !isBusy && !isProcessingReq,
                                                interactionSource = declineInteraction,
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(1.dp, MissedRed.copy(alpha = 0.5f)),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MissedRed),
                                                contentPadding = PaddingValues(vertical = 8.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .floatingPressScale(declineInteraction, pressedScale = 0.96f)
                                                    .testTag("decline_role_request_${req.id}"),
                                            ) {
                                                Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text(s.decline, fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                    }
                                }
                            }

                            is UnifiedNotification.TaskInviteItem -> {
                                val invite = item.invite
                                val isUnread = NotificationReadStore.keyForTaskInvite(invite.id) !in readKeys
                                val senderName = invite.senderName.ifBlank { s.defaultPartnerName }
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = glass.tintedCardFill(
                                        if (isUnread) MaterialTheme.colorScheme.secondaryContainer
                                        else MaterialTheme.colorScheme.surfaceContainerLow
                                    ),
                                    border = BorderStroke(
                                        width = if (isUnread) 1.3.dp else 1.dp,
                                        color = if (isUnread) {
                                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                        },
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .glassSpecularHighlight(
                                            cornerRadius = 18.dp,
                                            glowActive = isUnread,
                                            accentColor = MaterialTheme.colorScheme.secondary,
                                        )
                                        .testTag("notif_task_invite_${invite.id}"),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.GroupAdd,
                                                contentDescription = s.cdVisibilityInvite,
                                                tint = MaterialTheme.colorScheme.secondary,
                                                modifier = Modifier.size(20.dp),
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = invite.taskTitle,
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                Text(
                                                    text = s.incomingTaskInviteTitle(senderName),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                            if (isUnread) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = MaterialTheme.colorScheme.secondary,
                                                    modifier = Modifier.size(8.dp),
                                                ) {}
                                            }
                                        }
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Button(
                                                onClick = { onAcceptTaskInvite(invite) },
                                                enabled = !isBusy,
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .testTag("notif_accept_invite_${invite.id}"),
                                            ) {
                                                Text(s.accept, fontWeight = FontWeight.Bold)
                                            }
                                            OutlinedButton(
                                                onClick = { onDeclineTaskInvite(invite.id) },
                                                enabled = !isBusy,
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(1.dp, MissedRed.copy(alpha = 0.5f)),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MissedRed),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                                    .testTag("notif_decline_invite_${invite.id}"),
                                            ) {
                                                Text(s.decline, fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                    }
                                }
                            }

                            is UnifiedNotification.ApprovalTaskItem -> {
                                val task = item.task
                                val isUnread = NotificationReadStore.keyForPendingApprovalTask(task.id) !in readKeys
                                val senderName = task.createdByName.ifBlank { s.defaultPartnerName }
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = glass.tintedCardFill(MaterialTheme.colorScheme.surfaceContainerLow),
                                    border = BorderStroke(
                                        width = if (isUnread) 1.2.dp else 1.dp,
                                        color = PendingAmber.copy(alpha = if (isUnread) 0.55f else 0.3f),
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("notif_approval_task_${task.id}"),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = s.partnerSentTaskTitle(senderName),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PendingAmber,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            text = task.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Button(
                                                onClick = { onAcceptApprovalTask(task.id) },
                                                enabled = !isBusy,
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp),
                                            ) {
                                                Text(s.accept, fontWeight = FontWeight.Bold)
                                            }
                                            OutlinedButton(
                                                onClick = { onDeclineApprovalTask(task.id) },
                                                enabled = !isBusy,
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(1.dp, MissedRed.copy(alpha = 0.5f)),
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MissedRed),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp),
                                            ) {
                                                Text(s.decline, fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                    }
                                }
                            }

                            is UnifiedNotification.ReminderTaskItem -> {
                                val task = item.task
                                val isUnread = NotificationReadStore.keyForReminder(task.id, todayKey) !in readKeys
                                val isAlarm = task.parsedReminderType == ReminderType.ALARM
                                val timesLabel = task.effectiveReminderTimes()
                                    .joinToString(", ") {
                                        ReminderTimeHelper.formatDisplay(
                                            raw = it,
                                            isEnglish = s.language == AppLanguage.ENGLISH,
                                        )
                                    }
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = glass.cardFill(MaterialTheme.colorScheme.surfaceContainerLow),
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = if (isUnread) PendingAmber.copy(alpha = 0.45f)
                                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .glassSpecularHighlight(cornerRadius = 16.dp, glowActive = isUnread, accentColor = PendingAmber)
                                        .testTag("notif_reminder_${task.id}"),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.padding(14.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (isAlarm) Icons.Rounded.Alarm else Icons.Rounded.Notifications,
                                            contentDescription = if (isAlarm) s.cdReminderAlarm else s.cdReminderNotification,
                                            tint = if (isAlarm) PendingAmber else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp),
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = s.notificationReminderText(task.title),
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = if (isUnread) FontWeight.SemiBold else FontWeight.Normal,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                            if (timesLabel.isNotBlank()) {
                                                Text(
                                                    text = timesLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                        }
                                        if (isUnread) {
                                            Surface(
                                                shape = CircleShape,
                                                color = PendingAmber,
                                                modifier = Modifier.size(8.dp),
                                            ) {}
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
