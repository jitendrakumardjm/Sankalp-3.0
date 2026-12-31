package com.example.data

import android.content.Context
import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class ChatTheme(
    val raw: String,
    val accent: Color,
    val glow: Color,
    val bgTop: Color,
    val bgBottom: Color,
    val outgoingBubble: Color,
    val incomingBubble: Color,
    val swatchStart: Color,
    val swatchEnd: Color,
) {
    GREEN_GLASS(
        raw = "GREEN_GLASS",
        accent = Color(0xFF2EE59D),
        glow = Color(0xFF10B981),
        bgTop = Color(0xFF071A14),
        bgBottom = Color(0xFF040D0A),
        outgoingBubble = Color(0xCC0D4F39),
        incomingBubble = Color(0xB8111D18),
        swatchStart = Color(0xFF10B981),
        swatchEnd = Color(0xFF064E3B),
    ),
    OCEAN_BLUE(
        raw = "OCEAN_BLUE",
        accent = Color(0xFF38BDF8),
        glow = Color(0xFF0284C7),
        bgTop = Color(0xFF071626),
        bgBottom = Color(0xFF040B14),
        outgoingBubble = Color(0xCC0C4A6E),
        incomingBubble = Color(0xB80E1B29),
        swatchStart = Color(0xFF38BDF8),
        swatchEnd = Color(0xFF0C4A6E),
    ),
    MIDNIGHT_PURPLE(
        raw = "MIDNIGHT_PURPLE",
        accent = Color(0xFFC084FC),
        glow = Color(0xFF9333EA),
        bgTop = Color(0xFF170B2A),
        bgBottom = Color(0xFF0A0514),
        outgoingBubble = Color(0xCC4C1D95),
        incomingBubble = Color(0xB81A1228),
        swatchStart = Color(0xFFA855F7),
        swatchEnd = Color(0xFF3B0764),
    ),
    WARM_AMBER(
        raw = "WARM_AMBER",
        accent = Color(0xFFFBBF24),
        glow = Color(0xFFD97706),
        bgTop = Color(0xFF1F1407),
        bgBottom = Color(0xFF0E0903),
        outgoingBubble = Color(0xCC78350F),
        incomingBubble = Color(0xB81E170F),
        swatchStart = Color(0xFFF59E0B),
        swatchEnd = Color(0xFF78350F),
    ),
    STEALTH_DARK(
        raw = "STEALTH_DARK",
        accent = Color(0xFF94A3B8),
        glow = Color(0xFF475569),
        bgTop = Color(0xFF0B0E12),
        bgBottom = Color(0xFF050608),
        outgoingBubble = Color(0xCC1E293B),
        incomingBubble = Color(0xCC12151B),
        swatchStart = Color(0xFF475569),
        swatchEnd = Color(0xFF0F172A),
    );

    companion object {
        fun fromRaw(raw: String?): ChatTheme =
            entries.firstOrNull { it.raw.equals(raw, ignoreCase = true) } ?: GREEN_GLASS
    }
}

enum class DisappearingMode(val raw: String) {
    OFF("OFF"),
    HOURS_24("HOURS_24"),
    VANISH("VANISH");

    companion object {
        fun fromRaw(raw: String?): DisappearingMode =
            entries.firstOrNull { it.raw.equals(raw, ignoreCase = true) } ?: OFF
    }
}

enum class ChatMessageType(val raw: String) {
    TEXT("TEXT"),
    SYSTEM_MODE_CHANGE("SYSTEM_MODE_CHANGE"),
    SYSTEM_SCREENSHOT_ALERT("SYSTEM_SCREENSHOT_ALERT");

    companion object {
        fun fromRaw(raw: String?): ChatMessageType =
            entries.firstOrNull { it.raw.equals(raw, ignoreCase = true) } ?: TEXT
    }
}

@Keep
@IgnoreExtraProperties
data class ChatMetadata(
    @DocumentId val docId: String = "",
    val chatId: String = "",
    val memberUids: List<String> = emptyList(),
    val theme: String = ChatTheme.GREEN_GLASS.raw,
    val disappearingMode: String = DisappearingMode.OFF.raw,
    val updatedByUid: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val parsedTheme: ChatTheme get() = ChatTheme.fromRaw(theme)
    val parsedDisappearingMode: DisappearingMode get() = DisappearingMode.fromRaw(disappearingMode)
}

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    val messageType: String = ChatMessageType.TEXT.raw,
    val disappearingMode: String = DisappearingMode.OFF.raw,
    val expiresAt: Timestamp? = null,
    val seenByUids: List<String> = emptyList(),
    val replyToMessageId: String? = null,
    val replyToText: String? = null,
    val replyToSender: String? = null,
    val reactions: Map<String, String> = emptyMap(),
    val isDeleted: Boolean = false,
    val deletedByUid: String? = null,
    val deletedByName: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
) {
    val parsedType: ChatMessageType get() = ChatMessageType.fromRaw(messageType)
    val parsedDisappearingMode: DisappearingMode get() = DisappearingMode.fromRaw(disappearingMode)

    fun isExpired(nowMillis: Long = System.currentTimeMillis()): Boolean {
        val exp = expiresAt ?: return false
        return exp.toDate().time <= nowMillis
    }
}

object ChatPrivacyPreferences {
    private const val PREFS_NAME = "sankalp_prefs"
    private const val KEY_BLOCK_PREFIX = "chat_block_screenshots_"
    private const val KEY_IDLE_FREEZE_PREFIX = "chat_idle_freeze_"

    fun isBlockScreenshotsEnabled(context: Context, chatId: String): Boolean {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_BLOCK_PREFIX + chatId, false)
    }

    fun setBlockScreenshotsEnabled(context: Context, chatId: String, enabled: Boolean) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_BLOCK_PREFIX + chatId, enabled).apply()
    }

    fun isIdleFreezeEnabled(context: Context, chatId: String): Boolean {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_IDLE_FREEZE_PREFIX + chatId, true)
    }

    fun setIdleFreezeEnabled(context: Context, chatId: String, enabled: Boolean) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_IDLE_FREEZE_PREFIX + chatId, enabled).apply()
    }
}
