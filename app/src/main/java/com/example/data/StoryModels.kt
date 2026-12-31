package com.example.data

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties

const val STORY_TTL_MILLIS = 24L * 60L * 60L * 1000L

enum class StoryType(val raw: String) {
    TEXT("text"),
    IMAGE("image");

    companion object {
        fun fromRaw(raw: String?): StoryType =
            if (raw.equals("image", ignoreCase = true)) IMAGE else TEXT
    }
}

enum class StoryGradient(
    val id: String,
    val label: String,
    val colors: List<Color>,
) {
    MIDNIGHT_CYAN("midnight_cyan", "Cyan", listOf(Color(0xFF0A2438), Color(0xFF0E7490), Color(0xFF083344))),
    COSMIC_VIOLET("cosmic_violet", "Violet", listOf(Color(0xFF1E1038), Color(0xFF6D28D9), Color(0xFF31104C))),
    EMERALD_GLOW("emerald_glow", "Emerald", listOf(Color(0xFF062620), Color(0xFF059669), Color(0xFF064E3B))),
    AMBER_SUNSET("amber_sunset", "Amber", listOf(Color(0xFF2D160B), Color(0xFFD97706), Color(0xFF7C2D12))),
    NEBULA_ROSE("nebula_rose", "Rose", listOf(Color(0xFF2D0D1F), Color(0xFFBE185D), Color(0xFF581C87))),
    OBSIDIAN_GOLD("obsidian_gold", "Gold", listOf(Color(0xFF121318), Color(0xFF423217), Color(0xFF1F2430)));

    companion object {
        fun fromId(id: String?): StoryGradient =
            entries.firstOrNull { it.id == id } ?: MIDNIGHT_CYAN
    }
}

@Keep
@IgnoreExtraProperties
data class StoryItem(
    @DocumentId val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val authorPhotoUrl: String? = null,
    val type: String = StoryType.TEXT.raw,
    val content: String = "",
    val gradientId: String? = null,
    val allowedUids: List<String> = emptyList(),
    val createdAt: Timestamp? = null,
    val expiresAt: Timestamp? = null,
) {
    val parsedType: StoryType get() = StoryType.fromRaw(type)
    val parsedGradient: StoryGradient get() = StoryGradient.fromId(gradientId)
    val isImage: Boolean get() = parsedType == StoryType.IMAGE

    fun isExpired(nowMillis: Long = System.currentTimeMillis()): Boolean {
        val exp = expiresAt?.toDate()?.time ?: return false
        return exp <= nowMillis
    }
}

data class AuthorStoriesGroup(
    val authorUid: String,
    val authorName: String,
    val authorPhotoUrl: String?,
    val stories: List<StoryItem>,
    val isMine: Boolean,
)
