package com.example.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.database.ContentObserver
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.ScreenshotMonitor
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ChatMessage
import com.example.data.ChatMessageType
import com.example.data.ChatMetadata
import com.example.data.ChatPrivacyPreferences
import com.example.data.ChatRepository
import com.example.data.ChatTheme
import com.example.data.DateKeys
import com.example.data.DisappearingMode
import com.example.data.PartnerLink
import com.example.i18n.appStrings
import com.example.notifications.NotificationHelper
import com.example.ui.theme.MissedRed
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.floatingPressScale
import com.example.ui.theme.glassSpecularHighlight
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val chatCleanupScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

private fun Context.findActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartnerChatScreen(
    userId: String,
    myDisplayName: String,
    partnerLink: PartnerLink,
    chatRepository: ChatRepository,
    onBack: () -> Unit,
) {
    val s = appStrings()
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val partnerUid = partnerLink.partnerUidFor(userId).orEmpty()
    val chatId = if (userId.isNotBlank() && partnerUid.isNotBlank()) {
        DateKeys.pairDocId(userId, partnerUid)
    } else {
        partnerLink.id
    }
    val partnerName = partnerLink.partnerNameFor(userId)?.ifBlank { s.defaultPartnerName } ?: s.defaultPartnerName
    val partnerPhotoBase64 = partnerLink.partnerPhotoBase64For(userId)

    val metadataFlow = remember(chatId, chatRepository) { chatRepository.observeChatMetadata(chatId) }
    val messagesFlow = remember(chatId, chatRepository) { chatRepository.observeMessages(chatId) }
    val metadata by metadataFlow.collectAsStateWithLifecycle(initialValue = null as ChatMetadata?)
    val rawMessages by messagesFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    var optimisticMessages by remember(chatId) { mutableStateOf<List<ChatMessage>>(emptyList()) }

    val activeTheme = metadata?.parsedTheme ?: ChatTheme.GREEN_GLASS
    val activeMode = metadata?.parsedDisappearingMode ?: DisappearingMode.OFF

    // Merge server/listener messages with optimistic local sends and hide expired messages.
    val messages = remember(rawMessages, optimisticMessages) {
        val now = System.currentTimeMillis()
        val liveIds = rawMessages.map { it.id }.toSet()
        val pendingOnly = optimisticMessages.filter { it.id !in liveIds }
        (rawMessages + pendingOnly)
            .sortedWith(
                compareBy<ChatMessage> { it.createdAt?.toDate()?.time ?: Long.MAX_VALUE }
                    .thenBy { it.id }
            )
            .filterNot { it.isExpired(now) }
    }

    val clipboardManager = LocalClipboardManager.current
    var blockScreenshots by remember(chatId) {
        mutableStateOf(ChatPrivacyPreferences.isBlockScreenshotsEnabled(context, chatId))
    }
    var idleFreezeEnabled by remember(chatId) {
        mutableStateOf(ChatPrivacyPreferences.isIdleFreezeEnabled(context, chatId))
    }
    var isChatFrozen by remember(chatId) { mutableStateOf(false) }
    var lastInteractionTick by remember(chatId) { mutableLongStateOf(0L) }
    var draftText by remember { mutableStateOf("") }
    var replyTarget by remember(chatId) { mutableStateOf<ChatMessage?>(null) }
    var selectedMessageForMenu by remember(chatId) { mutableStateOf<ChatMessage?>(null) }
    var isSending by remember { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }
    var showThemeSheet by remember { mutableStateOf(false) }
    var showDisappearingSheet by remember { mutableStateOf(false) }
    var lastScreenshotAlertMs by remember { mutableLongStateOf(0L) }
    var lastScreenshotUri by remember(chatId) { mutableStateOf<String?>(null) }

    // 5-second (5000ms) idle timer for the creeping translucent icy Freeze Overlay
    LaunchedEffect(
        idleFreezeEnabled,
        lastInteractionTick,
        isChatFrozen,
        showOverflowMenu,
        showThemeSheet,
        showDisappearingSheet,
        selectedMessageForMenu != null,
    ) {
        if (idleFreezeEnabled && !isChatFrozen && !showOverflowMenu && !showThemeSheet && !showDisappearingSheet && selectedMessageForMenu == null) {
            delay(5_000L)
            isChatFrozen = true
        }
    }

    LaunchedEffect(listState.isScrollInProgress) {
        if (listState.isScrollInProgress && !isChatFrozen) {
            lastInteractionTick++
        }
    }

    // Track active open chat so incoming notifications are suppressed while viewing this thread.
    DisposableEffect(chatId) {
        NotificationHelper.activeOpenChatId = chatId
        onDispose {
            if (NotificationHelper.activeOpenChatId == chatId) {
                NotificationHelper.activeOpenChatId = null
            }
        }
    }

    val triggerScreenshotAlert: () -> Unit = {
        val now = System.currentTimeMillis()
        if (now - lastScreenshotAlertMs >= 4_000L) {
            lastScreenshotAlertMs = now
            val msgId = "ss_${UUID.randomUUID().toString().replace("-", "").take(18)}"
            val alertText = s.chatScreenshotAlertText(myDisplayName)
            val optimisticAlert = ChatMessage(
                id = msgId,
                senderId = userId,
                senderName = myDisplayName,
                text = alertText,
                messageType = ChatMessageType.SYSTEM_SCREENSHOT_ALERT.raw,
                disappearingMode = activeMode.raw,
                seenByUids = listOf(userId),
                createdAt = Timestamp(Date(now)),
            )
            optimisticMessages = optimisticMessages + optimisticAlert
            Toast.makeText(context, s.chatScreenshotSelfNotice, Toast.LENGTH_SHORT).show()
            scope.launch {
                try {
                    chatRepository.postScreenshotAlert(
                        chatId = chatId,
                        uidA = userId,
                        uidB = partnerUid,
                        senderName = myDisplayName,
                        alertText = alertText,
                        activeMode = activeMode,
                        messageId = msgId,
                    )
                } catch (_: Throwable) {
                    optimisticMessages = optimisticMessages.filterNot { it.id == msgId }
                }
            }
        }
    }

    val exitAndCleanup: () -> Unit = {
        val snapshot = rawMessages
        chatCleanupScope.launch {
            try {
                chatRepository.purgeViewedVanishMessages(chatId, userId, snapshot)
            } catch (_: Throwable) {
                // Best effort
            }
        }
        onBack()
    }

    BackHandler(onBack = exitAndCleanup)

    // Ensure chat document exists & run initial cleanup when screen opens.
    LaunchedEffect(chatId) {
        try {
            chatRepository.ensureChatMetadata(chatId, userId, partnerUid)
        } catch (_: Throwable) {
            // Will retry on send/update
        }
    }

    // Automatically prune confirmed optimistic messages, remove expired 24h messages & mark incoming seen.
    LaunchedEffect(rawMessages) {
        if (rawMessages.isNotEmpty()) {
            val confirmedIds = rawMessages.map { it.id }.toSet()
            if (optimisticMessages.any { it.id in confirmedIds }) {
                optimisticMessages = optimisticMessages.filterNot { it.id in confirmedIds }
            }
            try {
                chatRepository.cleanupExpiredMessages(chatId, rawMessages)
                chatRepository.markMessagesSeen(chatId, userId, rawMessages)
            } catch (_: Throwable) {
                // Best effort
            }
        }
    }

    // Auto-scroll to latest message when new messages arrive.
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    // Toggle FLAG_SECURE scoped strictly to this Chat screen; always cleared on exit.
    DisposableEffect(activity, blockScreenshots) {
        val window = activity?.window
        if (window != null && blockScreenshots) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    // Screenshot detection: native Android 14+ callback, plus safe MediaStore ContentObserver fallback for older versions.
    DisposableEffect(activity, chatId, activeMode) {
        if (activity != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val callback = Activity.ScreenCaptureCallback {
                triggerScreenshotAlert()
            }
            try {
                activity.registerScreenCaptureCallback(
                    ContextCompat.getMainExecutor(activity),
                    callback,
                )
            } catch (_: Throwable) {
                // Safe no-op if OEM blocks callback
            }
            onDispose {
                try {
                    activity.unregisterScreenCaptureCallback(callback)
                } catch (_: Throwable) {
                    // Safe no-op
                }
            }
        } else {
            val resolver = context.contentResolver
            val handler = Handler(Looper.getMainLooper())
            val observer = object : ContentObserver(handler) {
                override fun onChange(selfChange: Boolean, uri: Uri?) {
                    super.onChange(selfChange, uri)
                    if (uri == null || !uri.toString().startsWith(MediaStore.Images.Media.EXTERNAL_CONTENT_URI.toString())) {
                        return
                    }
                    val uriKey = uri.toString()
                    if (uriKey == lastScreenshotUri) return
                    try {
                        val projection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            arrayOf(
                                MediaStore.Images.Media.DISPLAY_NAME,
                                MediaStore.Images.Media.RELATIVE_PATH,
                                MediaStore.Images.Media.DATE_ADDED,
                            )
                        } else {
                            arrayOf(
                                MediaStore.Images.Media.DISPLAY_NAME,
                                MediaStore.Images.Media.DATA,
                                MediaStore.Images.Media.DATE_ADDED,
                            )
                        }
                        resolver.query(uri, projection, null, null, null)?.use { cursor ->
                            if (cursor.moveToFirst()) {
                                val nameIdx = cursor.getColumnIndex(MediaStore.Images.Media.DISPLAY_NAME)
                                val pathIdx = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                    cursor.getColumnIndex(MediaStore.Images.Media.RELATIVE_PATH)
                                } else {
                                    @Suppress("DEPRECATION")
                                    cursor.getColumnIndex(MediaStore.Images.Media.DATA)
                                }
                                val dateIdx = cursor.getColumnIndex(MediaStore.Images.Media.DATE_ADDED)
                                val displayName = if (nameIdx >= 0) cursor.getString(nameIdx).orEmpty() else ""
                                val path = if (pathIdx >= 0) cursor.getString(pathIdx).orEmpty() else ""
                                val dateAddedSec = if (dateIdx >= 0) cursor.getLong(dateIdx) else 0L
                                val nowSec = System.currentTimeMillis() / 1000L
                                val isRecent = dateAddedSec <= 0L || (nowSec - dateAddedSec) in -5L..10L
                                val looksLikeScreenshot = displayName.contains("screenshot", ignoreCase = true) ||
                                    path.contains("screenshot", ignoreCase = true)
                                if (isRecent && looksLikeScreenshot) {
                                    lastScreenshotUri = uriKey
                                    triggerScreenshotAlert()
                                }
                            }
                        }
                    } catch (_: SecurityException) {
                        // Safe no-op without broad storage permissions
                    } catch (_: Throwable) {
                        // Safe no-op on vendor MediaStore quirks
                    }
                }
            }
            try {
                resolver.registerContentObserver(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    true,
                    observer,
                )
            } catch (_: Throwable) {
                // Safe no-op
            }
            onDispose {
                try {
                    resolver.unregisterContentObserver(observer)
                } catch (_: Throwable) {
                    // Safe no-op
                }
            }
        }
    }

    // Purge viewed vanish messages if composable disposes unexpectedly.
    val latestRawMessages = remember { mutableStateOf(rawMessages) }
    latestRawMessages.value = rawMessages
    DisposableEffect(chatId) {
        onDispose {
            val snapshot = latestRawMessages.value
            chatCleanupScope.launch {
                try {
                    chatRepository.purgeViewedVanishMessages(chatId, userId, snapshot)
                } catch (_: Throwable) {
                    // Best effort
                }
            }
        }
    }

    if (showThemeSheet) {
        ChatThemePickerSheet(
            currentTheme = activeTheme,
            onSelectTheme = { chosen ->
                scope.launch {
                    try {
                        chatRepository.updateTheme(chatId, userId, partnerUid, chosen)
                    } catch (_: Throwable) {
                        Toast.makeText(context, s.chatMessageSentError, Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onDismiss = { showThemeSheet = false },
        )
    }

    if (showDisappearingSheet) {
        DisappearingModeSheet(
            currentMode = activeMode,
            accentColor = activeTheme.accent,
            onSelectMode = { chosen ->
                val notice = when (chosen) {
                    DisappearingMode.OFF -> s.chatNoticeModeOff
                    DisappearingMode.HOURS_24 -> s.chatNoticeMode24h
                    DisappearingMode.VANISH -> s.chatNoticeModeVanish
                }
                scope.launch {
                    try {
                        chatRepository.updateDisappearingMode(
                            chatId = chatId,
                            uidA = userId,
                            uidB = partnerUid,
                            mode = chosen,
                            senderName = myDisplayName,
                            noticeText = notice,
                        )
                    } catch (_: Throwable) {
                        Toast.makeText(context, s.chatMessageSentError, Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onDismiss = { showDisappearingSheet = false },
        )
    }

    selectedMessageForMenu?.let { targetMsg ->
        val isMineTarget = targetMsg.senderId == userId
        MessageActionDialog(
            message = targetMsg,
            myUid = userId,
            isMine = isMineTarget,
            theme = activeTheme,
            onToggleReaction = { emoji ->
                selectedMessageForMenu = null
                scope.launch {
                    try {
                        chatRepository.setReaction(
                            chatId = chatId,
                            messageId = targetMsg.id,
                            myUid = userId,
                            currentReactions = targetMsg.reactions,
                            emoji = emoji,
                        )
                    } catch (_: Throwable) {
                        Toast.makeText(context, s.chatMessageActionError, Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onReply = {
                replyTarget = targetMsg
                selectedMessageForMenu = null
            },
            onCopy = {
                clipboardManager.setText(AnnotatedString(targetMsg.text))
                Toast.makeText(context, s.chatCopiedToast, Toast.LENGTH_SHORT).show()
                selectedMessageForMenu = null
            },
            onDelete = {
                selectedMessageForMenu = null
                if (replyTarget?.id == targetMsg.id) {
                    replyTarget = null
                }
                scope.launch {
                    try {
                        chatRepository.softDeleteMessage(
                            chatId = chatId,
                            messageId = targetMsg.id,
                            deletedByName = myDisplayName,
                        )
                    } catch (_: Throwable) {
                        Toast.makeText(context, s.chatMessageActionError, Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onDismiss = { selectedMessageForMenu = null },
        )
    }

    val sendCurrentDraft: () -> Unit = {
        val textToSend = draftText.trim()
        if (textToSend.isNotEmpty() && !isSending) {
            val activeReply = replyTarget
            val msgId = "msg_${UUID.randomUUID().toString().replace("-", "").take(20)}"
            val optimisticMsg = ChatMessage(
                id = msgId,
                senderId = userId,
                senderName = myDisplayName,
                text = textToSend,
                messageType = ChatMessageType.TEXT.raw,
                disappearingMode = activeMode.raw,
                seenByUids = listOf(userId),
                replyToMessageId = activeReply?.id,
                replyToText = activeReply?.text?.take(300),
                replyToSender = activeReply?.senderName?.ifBlank { partnerName },
                createdAt = Timestamp(Date()),
            )
            optimisticMessages = optimisticMessages + optimisticMsg
            draftText = ""
            replyTarget = null
            isSending = true
            scope.launch {
                try {
                    chatRepository.sendMessage(
                        chatId = chatId,
                        uidA = userId,
                        uidB = partnerUid,
                        senderName = myDisplayName,
                        text = textToSend,
                        activeMode = activeMode,
                        messageId = msgId,
                        replyToMessageId = activeReply?.id,
                        replyToText = activeReply?.text,
                        replyToSender = activeReply?.senderName?.ifBlank { partnerName },
                    )
                } catch (_: Throwable) {
                    optimisticMessages = optimisticMessages.filterNot { it.id == msgId }
                    draftText = textToSend
                    replyTarget = activeReply
                    Toast.makeText(context, s.chatMessageSentError, Toast.LENGTH_SHORT).show()
                } finally {
                    isSending = false
                }
            }
        }
    }

    // Translucent Liquid Glass themed chat canvas with luminous radial glow
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(chatId) {
                awaitPointerEventScope {
                    while (true) {
                        awaitPointerEvent(PointerEventPass.Initial)
                        if (!isChatFrozen) {
                            lastInteractionTick++
                        }
                    }
                }
            }
            .background(
                Brush.verticalGradient(
                    colors = listOf(activeTheme.bgTop, activeTheme.bgBottom),
                )
            )
            .drawWithCache {
                val topGlow = Brush.radialGradient(
                    colors = listOf(
                        activeTheme.glow.copy(alpha = 0.28f),
                        activeTheme.glow.copy(alpha = 0.08f),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.8f, size.height * 0.14f),
                    radius = size.maxDimension * 0.65f,
                )
                val bottomGlow = Brush.radialGradient(
                    colors = listOf(
                        activeTheme.accent.copy(alpha = 0.20f),
                        Color.Transparent,
                    ),
                    center = Offset(size.width * 0.2f, size.height * 0.88f),
                    radius = size.maxDimension * 0.55f,
                )
                onDrawBehind {
                    drawRect(brush = topGlow)
                    drawRect(brush = bottomGlow)
                }
            },
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            topBar = {
                Column {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Black.copy(alpha = 0.34f),
                            titleContentColor = Color.White,
                            navigationIconContentColor = Color.White,
                            actionIconContentColor = Color.White,
                        ),
                        navigationIcon = {
                            IconButton(
                                onClick = exitAndCleanup,
                                modifier = Modifier.testTag("chat_back_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = s.backCd,
                                )
                            }
                        },
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                UserAvatar(
                                    name = partnerName,
                                    photoBase64 = partnerPhotoBase64,
                                    size = 36.dp,
                                )
                                Column(modifier = Modifier.weight(1f, fill = false)) {
                                    Text(
                                        text = partnerName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(
                                            text = s.chatSubtitleOnline,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = activeTheme.accent.copy(alpha = 0.9f),
                                            maxLines = 1,
                                        )
                                        if (activeMode != DisappearingMode.OFF) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = activeTheme.accent.copy(alpha = 0.2f),
                                                border = BorderStroke(0.5.dp, activeTheme.accent.copy(alpha = 0.55f)),
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                                ) {
                                                    Icon(
                                                        imageVector = activeMode.modeIcon(),
                                                        contentDescription = null,
                                                        tint = activeTheme.accent,
                                                        modifier = Modifier.size(10.dp),
                                                    )
                                                    Text(
                                                        text = activeMode.badgeLabel(s),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontSize = 10.sp,
                                                        color = Color.White,
                                                        fontWeight = FontWeight.SemiBold,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { showThemeSheet = true },
                                modifier = Modifier.testTag("chat_theme_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Palette,
                                    contentDescription = s.chatThemeCd,
                                    tint = activeTheme.accent,
                                )
                            }
                            Box {
                                IconButton(
                                    onClick = { showOverflowMenu = true },
                                    modifier = Modifier.testTag("chat_menu_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MoreVert,
                                        contentDescription = s.chatMenuCd,
                                        tint = Color.White,
                                    )
                                }
                                DropdownMenu(
                                    expanded = showOverflowMenu,
                                    onDismissRequest = { showOverflowMenu = false },
                                    containerColor = Color(0xEE111816),
                                ) {
                                    DropdownMenuItem(
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Rounded.Palette,
                                                contentDescription = null,
                                                tint = activeTheme.accent,
                                            )
                                        },
                                        text = {
                                            Text(s.chatThemePickerTitle, color = Color.White)
                                        },
                                        onClick = {
                                            showOverflowMenu = false
                                            showThemeSheet = true
                                        },
                                        modifier = Modifier.testTag("menu_chat_theme"),
                                    )
                                    DropdownMenuItem(
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Rounded.Timer,
                                                contentDescription = null,
                                                tint = activeTheme.accent,
                                            )
                                        },
                                        text = {
                                            Column {
                                                Text(s.chatDisappearingTitle, color = Color.White)
                                                Text(
                                                    text = activeMode.badgeLabel(s),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = activeTheme.accent,
                                                )
                                            }
                                        },
                                        onClick = {
                                            showOverflowMenu = false
                                            showDisappearingSheet = true
                                        },
                                        modifier = Modifier.testTag("menu_disappearing_mode"),
                                    )
                                    DropdownMenuItem(
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Rounded.Security,
                                                contentDescription = null,
                                                tint = if (blockScreenshots) activeTheme.accent else Color.White.copy(alpha = 0.72f),
                                            )
                                        },
                                        text = {
                                            Column(modifier = Modifier.widthIn(max = 200.dp)) {
                                                Text(s.chatBlockScreenshotsTitle, color = Color.White)
                                                Text(
                                                    text = s.chatBlockScreenshotsSubtitle,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White.copy(alpha = 0.6f),
                                                    maxLines = 2,
                                                )
                                            }
                                        },
                                        trailingIcon = {
                                            Switch(
                                                checked = blockScreenshots,
                                                onCheckedChange = null,
                                                colors = SwitchDefaults.colors(
                                                    checkedThumbColor = Color.White,
                                                    checkedTrackColor = activeTheme.accent.copy(alpha = 0.7f),
                                                ),
                                            )
                                        },
                                        onClick = {
                                            val next = !blockScreenshots
                                            blockScreenshots = next
                                            ChatPrivacyPreferences.setBlockScreenshotsEnabled(context, chatId, next)
                                            Toast.makeText(
                                                context,
                                                if (next) s.chatBlockScreenshotsOnToast else s.chatBlockScreenshotsOffToast,
                                                Toast.LENGTH_SHORT,
                                            ).show()
                                            showOverflowMenu = false
                                        },
                                        modifier = Modifier.testTag("menu_block_screenshots"),
                                    )
                                    DropdownMenuItem(
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Rounded.AcUnit,
                                                contentDescription = null,
                                                tint = if (idleFreezeEnabled) Color(0xFF7DD3FC) else Color.White.copy(alpha = 0.72f),
                                            )
                                        },
                                        text = {
                                            Column(modifier = Modifier.widthIn(max = 200.dp)) {
                                                Text(s.chatFreezeToggleTitle, color = Color.White)
                                                Text(
                                                    text = s.chatFreezeToggleSubtitle,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White.copy(alpha = 0.6f),
                                                    maxLines = 2,
                                                )
                                            }
                                        },
                                        trailingIcon = {
                                            Switch(
                                                checked = idleFreezeEnabled,
                                                onCheckedChange = null,
                                                colors = SwitchDefaults.colors(
                                                    checkedThumbColor = Color.White,
                                                    checkedTrackColor = Color(0xFF38BDF8).copy(alpha = 0.75f),
                                                ),
                                            )
                                        },
                                        onClick = {
                                            val next = !idleFreezeEnabled
                                            idleFreezeEnabled = next
                                            if (!next) {
                                                isChatFrozen = false
                                            } else {
                                                lastInteractionTick++
                                            }
                                            ChatPrivacyPreferences.setIdleFreezeEnabled(context, chatId, next)
                                            Toast.makeText(
                                                context,
                                                if (next) s.chatFreezeOnToast else s.chatFreezeOffToast,
                                                Toast.LENGTH_SHORT,
                                            ).show()
                                            showOverflowMenu = false
                                        },
                                        modifier = Modifier.testTag("menu_idle_freeze_toggle"),
                                    )
                                }
                            }
                        },
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(activeTheme.accent.copy(alpha = 0.22f)),
                    )
                }
            },
            bottomBar = {
                ChatInputBar(
                    draft = draftText,
                    onDraftChange = {
                        draftText = it
                        lastInteractionTick++
                    },
                    activeTheme = activeTheme,
                    replyTarget = replyTarget,
                    partnerFallbackName = partnerName,
                    onCancelReply = {
                        replyTarget = null
                        lastInteractionTick++
                    },
                    isSending = isSending,
                    onSend = {
                        lastInteractionTick++
                        sendCurrentDraft()
                    },
                )
            },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (activeMode == DisappearingMode.VANISH) {
                    Surface(
                        color = activeTheme.accent.copy(alpha = 0.14f),
                        border = BorderStroke(0.5.dp, activeTheme.accent.copy(alpha = 0.35f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VisibilityOff,
                                contentDescription = null,
                                tint = activeTheme.accent,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = s.chatVanishExitNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.88f),
                            )
                        }
                    }
                }

                if (messages.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 28.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = Color.White.copy(alpha = 0.06f),
                            border = BorderStroke(1.dp, activeTheme.accent.copy(alpha = 0.25f)),
                            modifier = Modifier.glassSpecularHighlight(
                                cornerRadius = 24.dp,
                                glowActive = true,
                                accentColor = activeTheme.accent,
                            ),
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                UserAvatar(
                                    name = partnerName,
                                    photoBase64 = partnerPhotoBase64,
                                    size = 56.dp,
                                )
                                Text(
                                    text = s.chatEmptyTitle(partnerName),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                                Text(
                                    text = s.chatEmptySubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.68f),
                                )
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(
                            items = messages,
                            key = { it.id.ifBlank { "${it.senderId}_${it.text.hashCode()}" } },
                        ) { msg ->
                            when (msg.parsedType) {
                                ChatMessageType.SYSTEM_MODE_CHANGE -> {
                                    SystemNoticePill(
                                        text = msg.text,
                                        icon = Icons.Rounded.Timer,
                                        tint = activeTheme.accent,
                                        containerColor = activeTheme.accent.copy(alpha = 0.14f),
                                    )
                                }

                                ChatMessageType.SYSTEM_SCREENSHOT_ALERT -> {
                                    val displayAlert = if (msg.senderId == userId) {
                                        s.chatScreenshotSelfNotice
                                    } else {
                                        s.chatScreenshotPartnerNotice(msg.senderName.ifBlank { partnerName })
                                    }
                                    SystemNoticePill(
                                        text = displayAlert,
                                        icon = Icons.Rounded.ScreenshotMonitor,
                                        tint = PendingAmber,
                                        containerColor = PendingAmber.copy(alpha = 0.18f),
                                    )
                                }

                                ChatMessageType.TEXT -> {
                                    val isMine = msg.senderId == userId
                                    val isSeenByPartner = msg.seenByUids.any { it != userId }
                                    ChatMessageBubble(
                                        message = msg,
                                        isMine = isMine,
                                        isSeen = isSeenByPartner,
                                        partnerName = partnerName,
                                        theme = activeTheme,
                                        seenLabel = s.chatSeenLabel,
                                        onLongPress = {
                                            if (!msg.isDeleted) {
                                                selectedMessageForMenu = msg
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Creeping 5-second idle icy frost overlay (reverse-recedes gently on single tap while unlocking chat immediately)
        ChatFreezeOverlay(
            visible = isChatFrozen && idleFreezeEnabled,
            onDismiss = {
                isChatFrozen = false
                lastInteractionTick++
            },
        )
    }
}

@Composable
private fun SystemNoticePill(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    containerColor: Color,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = containerColor,
            border = BorderStroke(0.75.dp, tint.copy(alpha = 0.45f)),
            modifier = Modifier.widthIn(max = 310.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.92f),
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatMessageBubble(
    message: ChatMessage,
    isMine: Boolean,
    isSeen: Boolean,
    partnerName: String,
    theme: ChatTheme,
    seenLabel: String,
    onLongPress: () -> Unit,
) {
    val s = appStrings()
    val timeText = remember(message.createdAt) {
        val date = message.createdAt?.toDate() ?: return@remember ""
        SimpleDateFormat("HH:mm", Locale.getDefault()).apply {
            timeZone = com.example.data.DateKeys.IST_TIME_ZONE
        }.format(date)
    }
    val bubbleShape = RoundedCornerShape(
        topStart = 18.dp,
        topEnd = 18.dp,
        bottomStart = if (isMine) 18.dp else 4.dp,
        bottomEnd = if (isMine) 4.dp else 18.dp,
    )

    if (message.isDeleted) {
        val deletedText = if (isMine) {
            s.chatMessageDeletedSelf
        } else {
            s.chatMessageDeletedPartner(
                message.deletedByName?.ifBlank { partnerName }
                    ?: message.senderName.ifBlank { partnerName }
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
        ) {
            Surface(
                shape = bubbleShape,
                color = Color.White.copy(alpha = 0.05f),
                border = BorderStroke(0.75.dp, Color.White.copy(alpha = 0.14f)),
                modifier = Modifier
                    .widthIn(max = 280.dp)
                    .testTag("chat_deleted_bubble_${message.id}"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Block,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.48f),
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = deletedText,
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = FontStyle.Italic,
                        color = Color.White.copy(alpha = 0.56f),
                    )
                }
            }
        }
        return
    }

    val reactionCounts = remember(message.reactions) {
        message.reactions.values.filter { it.isNotBlank() }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start,
    ) {
        Surface(
            shape = bubbleShape,
            color = if (isMine) theme.outgoingBubble else theme.incomingBubble,
            border = BorderStroke(
                width = 1.dp,
                color = if (isMine) theme.accent.copy(alpha = 0.42f) else Color.White.copy(alpha = 0.14f),
            ),
            modifier = Modifier
                .widthIn(max = 290.dp)
                .clip(bubbleShape)
                .combinedClickable(
                    onClick = {},
                    onLongClick = onLongPress,
                )
                .glassSpecularHighlight(
                    cornerRadius = 18.dp,
                    glowActive = isMine,
                    accentColor = theme.accent,
                )
                .testTag("chat_bubble_${message.id}"),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (!message.replyToText.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.Black.copy(alpha = 0.28f),
                        border = BorderStroke(0.5.dp, theme.accent.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(2.5.dp)
                                    .height(24.dp)
                                    .background(theme.accent, RoundedCornerShape(2.dp)),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = message.replyToSender?.ifBlank { partnerName } ?: partnerName,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = theme.accent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = message.replyToText,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontSize = 11.sp,
                                    color = Color.White.copy(alpha = 0.72f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                )
                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (message.parsedDisappearingMode != DisappearingMode.OFF) {
                        Icon(
                            imageVector = message.parsedDisappearingMode.modeIcon(),
                            contentDescription = null,
                            tint = theme.accent.copy(alpha = 0.85f),
                            modifier = Modifier.size(11.dp),
                        )
                    }
                    if (timeText.isNotEmpty()) {
                        Text(
                            text = timeText,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.6f),
                        )
                    }
                    if (isMine && isSeen) {
                        Icon(
                            imageVector = Icons.Rounded.DoneAll,
                            contentDescription = seenLabel,
                            tint = theme.accent,
                            modifier = Modifier.size(13.dp),
                        )
                    }
                }
            }
        }
        if (reactionCounts.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0xE6151E22),
                border = BorderStroke(0.75.dp, theme.accent.copy(alpha = 0.45f)),
                modifier = Modifier
                    .padding(top = 2.dp, start = 6.dp, end = 6.dp)
                    .clickable(onClick = onLongPress)
                    .testTag("chat_reactions_${message.id}"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    reactionCounts.forEach { emoji ->
                        Text(text = emoji, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

private val CHAT_QUICK_REACTIONS = listOf("👍", "❤️", "😂", "😮", "🙏")

@Composable
private fun MessageActionDialog(
    message: ChatMessage,
    myUid: String,
    isMine: Boolean,
    theme: ChatTheme,
    onToggleReaction: (String) -> Unit,
    onReply: () -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    val s = appStrings()
    val myCurrentReaction = message.reactions[myUid]

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xF011181C),
            border = BorderStroke(1.dp, theme.accent.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .glassSpecularHighlight(
                    cornerRadius = 24.dp,
                    glowActive = true,
                    accentColor = theme.accent,
                )
                .testTag("chat_message_action_menu"),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Message snippet preview
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.72f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )

                // Emoji reaction bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CHAT_QUICK_REACTIONS.forEach { emoji ->
                        val active = myCurrentReaction == emoji
                        Surface(
                            shape = CircleShape,
                            color = if (active) {
                                theme.accent.copy(alpha = 0.25f)
                            } else {
                                Color.White.copy(alpha = 0.08f)
                            },
                            border = BorderStroke(
                                width = if (active) 1.5.dp else 0.75.dp,
                                color = if (active) theme.accent else Color.White.copy(alpha = 0.14f),
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { onToggleReaction(emoji) }
                                .testTag("chat_react_$emoji"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = emoji, fontSize = 22.sp)
                            }
                        }
                    }
                }

                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))

                // Reply action
                ChatActionMenuRow(
                    icon = Icons.AutoMirrored.Rounded.Reply,
                    label = s.chatActionReply,
                    tint = theme.accent,
                    testTag = "chat_action_reply",
                    onClick = onReply,
                )

                // Copy action
                ChatActionMenuRow(
                    icon = Icons.Rounded.ContentCopy,
                    label = s.chatActionCopy,
                    tint = Color.White,
                    testTag = "chat_action_copy",
                    onClick = onCopy,
                )

                // Delete action (sender only)
                if (isMine) {
                    ChatActionMenuRow(
                        icon = Icons.Rounded.DeleteOutline,
                        label = s.chatActionDelete,
                        tint = MissedRed,
                        testTag = "chat_action_delete",
                        onClick = onDelete,
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatActionMenuRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    testTag: String,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.05f),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = tint,
            )
        }
    }
}

@Composable
private fun ChatInputBar(
    draft: String,
    onDraftChange: (String) -> Unit,
    activeTheme: ChatTheme,
    replyTarget: ChatMessage?,
    partnerFallbackName: String,
    onCancelReply: () -> Unit,
    isSending: Boolean,
    onSend: () -> Unit,
) {
    val s = appStrings()
    val canSend = draft.isNotBlank() && !isSending
    val sendInteraction = remember { MutableInteractionSource() }
    val sendPressed by sendInteraction.collectIsPressedAsState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black.copy(alpha = 0.28f))
            .navigationBarsPadding()
            .imePadding()
            .padding(top = 8.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (replyTarget != null) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White.copy(alpha = 0.08f),
                border = BorderStroke(0.75.dp, activeTheme.accent.copy(alpha = 0.35f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .testTag("chat_reply_preview"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 10.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(30.dp)
                            .background(activeTheme.accent, RoundedCornerShape(2.dp)),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = s.chatReplyingTo(replyTarget.senderName.ifBlank { partnerFallbackName }),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = activeTheme.accent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = replyTarget.text,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(
                        onClick = onCancelReply,
                        modifier = Modifier.testTag("chat_cancel_reply"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = s.chatCancelReplyCd,
                            tint = Color.White.copy(alpha = 0.72f),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        // Rich Idle Frost input capsule + glowing Send button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White.copy(alpha = if (draft.isNotEmpty()) 0.13f else 0.09f),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (draft.isNotEmpty()) {
                        activeTheme.accent.copy(alpha = 0.55f)
                    } else {
                        Color.White.copy(alpha = 0.18f)
                    },
                ),
                modifier = Modifier
                    .weight(1f)
                    .glassSpecularHighlight(
                        cornerRadius = 24.dp,
                        glowActive = draft.isNotEmpty(),
                        accentColor = activeTheme.accent,
                    ),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    if (draft.isEmpty()) {
                        Text(
                            text = s.chatInputPlaceholder,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.5f),
                        )
                    }
                    BasicTextField(
                        value = draft,
                        onValueChange = { if (it.length <= 1000) onDraftChange(it) },
                        textStyle = TextStyle(
                            color = Color.White,
                            fontSize = 15.sp,
                        ),
                        cursorBrush = SolidColor(activeTheme.accent),
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("chat_message_input"),
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = if (canSend) activeTheme.accent else Color.White.copy(alpha = 0.12f),
                modifier = Modifier
                    .size(48.dp)
                    .floatingPressScale(sendInteraction, pressedScale = 0.92f)
                    .glassSpecularHighlight(
                        cornerRadius = 24.dp,
                        glowActive = canSend || sendPressed,
                        accentColor = activeTheme.accent,
                    )
                    .clickable(
                        interactionSource = sendInteraction,
                        indication = null,
                        enabled = canSend,
                        onClick = onSend,
                    )
                    .testTag("chat_send_button"),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = s.chatSendCd,
                        tint = if (canSend) Color(0xFF06130E) else Color.White.copy(alpha = 0.45f),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        }
    }
}
