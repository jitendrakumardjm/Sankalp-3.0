package com.example.data

import android.content.Context
import android.util.Log
import com.example.firebase.FirebaseSafety
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import java.util.Collections
import java.util.Date
import java.util.UUID
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private const val ONE_DAY_MILLIS = 24L * 60L * 60L * 1000L
private const val CHAT_TAG = "ChatRepository"

class ChatRepository(
    private val db: FirebaseFirestore,
    private val authProvider: () -> FirebaseAuth? = {
        try {
            Firebase.auth
        } catch (_: Throwable) {
            null
        }
    },
) {
    private val knownChatIds: MutableSet<String> = Collections.synchronizedSet(mutableSetOf())

    companion object {
        fun createSafe(context: Context): ChatRepository? {
            val db = FirebaseSafety.safeFirestore(context) ?: return null
            return ChatRepository(
                db = db,
                authProvider = { FirebaseSafety.safeAuth(context) },
            )
        }
    }

    private fun requireUserId(): String =
        authProvider()?.currentUser?.uid
            ?: throw IllegalStateException("Sign-in required.")

    private fun sortedMembers(uidA: String, uidB: String): List<String> =
        if (uidA < uidB) listOf(uidA, uidB) else listOf(uidB, uidA)

    fun observeChatMetadata(chatId: String): Flow<ChatMetadata?> =
        db.collection("chats")
            .document(chatId)
            .snapshots()
            .map { snap ->
                if (!snap.exists()) {
                    null
                } else {
                    knownChatIds.add(chatId)
                    snap.toObject(ChatMetadata::class.java)
                }
            }
            .catch { emit(null) }

    fun observeMessages(chatId: String): Flow<List<ChatMessage>> = callbackFlow {
        val registration = db.collection("chats")
            .document(chatId)
            .collection("messages")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
                if (error != null) {
                    Log.w(CHAT_TAG, "observeMessages error for $chatId: ${error.message}")
                    return@addSnapshotListener
                }
                if (snapshot == null) return@addSnapshotListener
                val mapped = snapshot.documents.mapNotNull { doc ->
                    val base = doc.toObject(ChatMessage::class.java) ?: return@mapNotNull null
                    val estimatedTs = doc.getTimestamp(
                        "createdAt",
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                    base.copy(
                        id = base.id.ifBlank { doc.id },
                        createdAt = base.createdAt ?: estimatedTs,
                    )
                }.sortedWith(
                    compareBy<ChatMessage> { it.createdAt?.toDate()?.time ?: Long.MAX_VALUE }
                        .thenBy { it.id }
                )
                trySend(mapped)
            }
        awaitClose { registration.remove() }
    }

    suspend fun ensureChatMetadata(chatId: String, uidA: String, uidB: String) {
        if (knownChatIds.contains(chatId)) return
        val myUid = requireUserId()
        val ref = db.collection("chats").document(chatId)
        val snap = ref.get().await()
        if (!snap.exists()) {
            val members = sortedMembers(uidA, uidB)
            ref.set(
                hashMapOf<String, Any?>(
                    "chatId" to chatId,
                    "memberUids" to members,
                    "theme" to ChatTheme.GREEN_GLASS.raw,
                    "disappearingMode" to DisappearingMode.OFF.raw,
                    "updatedByUid" to myUid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }
        knownChatIds.add(chatId)
    }

    suspend fun sendMessage(
        chatId: String,
        uidA: String,
        uidB: String,
        senderName: String,
        text: String,
        activeMode: DisappearingMode,
        messageType: ChatMessageType = ChatMessageType.TEXT,
        messageId: String? = null,
        replyToMessageId: String? = null,
        replyToText: String? = null,
        replyToSender: String? = null,
    ): String {
        val myUid = requireUserId()
        val cleanText = text.trim().take(1000)
        if (cleanText.isEmpty()) return ""
        ensureChatMetadata(chatId, uidA, uidB)

        val expiresAt = if (activeMode == DisappearingMode.HOURS_24 && messageType == ChatMessageType.TEXT) {
            Timestamp(Date(System.currentTimeMillis() + ONE_DAY_MILLIS))
        } else {
            null
        }
        val msgId = messageId?.takeIf { it.isNotBlank() }
            ?: "msg_${UUID.randomUUID().toString().replace("-", "").take(20)}"
        val payload = hashMapOf<String, Any?>(
            "senderId" to myUid,
            "senderName" to senderName.trim().ifBlank { "Partner" }.take(80),
            "text" to cleanText,
            "messageType" to messageType.raw,
            "disappearingMode" to activeMode.raw,
            "seenByUids" to listOf(myUid),
            "createdAt" to FieldValue.serverTimestamp(),
        )
        if (expiresAt != null) {
            payload["expiresAt"] = expiresAt
        }
        if (!replyToMessageId.isNullOrBlank() && !replyToText.isNullOrBlank()) {
            payload["replyToMessageId"] = replyToMessageId.take(128)
            payload["replyToText"] = replyToText.trim().take(300)
            payload["replyToSender"] = replyToSender?.trim()?.ifBlank { "Partner" }?.take(80) ?: "Partner"
        }
        db.collection("chats")
            .document(chatId)
            .collection("messages")
            .document(msgId)
            .set(payload)
            .await()
        return msgId
    }

    suspend fun setReaction(
        chatId: String,
        messageId: String,
        myUid: String,
        currentReactions: Map<String, String>,
        emoji: String,
    ) {
        if (chatId.isBlank() || messageId.isBlank() || myUid.isBlank()) return
        val existing = currentReactions[myUid]
        val nextMap = currentReactions.toMutableMap()
        if (existing == emoji) {
            nextMap.remove(myUid)
        } else {
            nextMap[myUid] = emoji
        }
        // Write the full small map (≤ 2 entries) to ensure deterministic rules evaluation
        // even when `reactions` didn't previously exist on the document.
        if (nextMap.isEmpty()) {
            db.collection("chats")
                .document(chatId)
                .collection("messages")
                .document(messageId)
                .update("reactions", emptyMap<String, String>())
                .await()
        } else {
            db.collection("chats")
                .document(chatId)
                .collection("messages")
                .document(messageId)
                .update(mapOf("reactions" to nextMap))
                .await()
        }
    }

    suspend fun softDeleteMessage(
        chatId: String,
        messageId: String,
        deletedByName: String,
    ) {
        val myUid = requireUserId()
        if (chatId.isBlank() || messageId.isBlank()) return
        db.collection("chats")
            .document(chatId)
            .collection("messages")
            .document(messageId)
            .update(
                mapOf(
                    "isDeleted" to true,
                    "deletedByUid" to myUid,
                    "deletedByName" to deletedByName.trim().ifBlank { "Partner" }.take(80),
                )
            )
            .await()
    }

    suspend fun updateTheme(
        chatId: String,
        uidA: String,
        uidB: String,
        theme: ChatTheme,
    ) {
        val myUid = requireUserId()
        val ref = db.collection("chats").document(chatId)
        val snap = ref.get().await()
        if (!snap.exists()) {
            val members = sortedMembers(uidA, uidB)
            ref.set(
                hashMapOf<String, Any?>(
                    "chatId" to chatId,
                    "memberUids" to members,
                    "theme" to theme.raw,
                    "disappearingMode" to DisappearingMode.OFF.raw,
                    "updatedByUid" to myUid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        } else {
            ref.update(
                mapOf(
                    "theme" to theme.raw,
                    "updatedByUid" to myUid,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
        }
        knownChatIds.add(chatId)
    }

    suspend fun updateDisappearingMode(
        chatId: String,
        uidA: String,
        uidB: String,
        mode: DisappearingMode,
        senderName: String,
        noticeText: String,
    ) {
        val myUid = requireUserId()
        val chatRef = db.collection("chats").document(chatId)
        val snap = chatRef.get().await()
        val msgId = "sys_${UUID.randomUUID().toString().replace("-", "").take(20)}"
        val msgRef = chatRef.collection("messages").document(msgId)

        val batch = db.batch()
        if (!snap.exists()) {
            val members = sortedMembers(uidA, uidB)
            batch.set(
                chatRef,
                hashMapOf<String, Any?>(
                    "chatId" to chatId,
                    "memberUids" to members,
                    "theme" to ChatTheme.GREEN_GLASS.raw,
                    "disappearingMode" to mode.raw,
                    "updatedByUid" to myUid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
        } else {
            batch.update(
                chatRef,
                mapOf(
                    "disappearingMode" to mode.raw,
                    "updatedByUid" to myUid,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
        }
        batch.set(
            msgRef,
            hashMapOf<String, Any?>(
                "senderId" to myUid,
                "senderName" to senderName.trim().ifBlank { "Partner" }.take(80),
                "text" to noticeText.trim().take(1000),
                "messageType" to ChatMessageType.SYSTEM_MODE_CHANGE.raw,
                "disappearingMode" to mode.raw,
                "seenByUids" to listOf(myUid),
                "createdAt" to FieldValue.serverTimestamp(),
            )
        )
        batch.commit().await()
        knownChatIds.add(chatId)
    }

    suspend fun postScreenshotAlert(
        chatId: String,
        uidA: String,
        uidB: String,
        senderName: String,
        alertText: String,
        activeMode: DisappearingMode,
        messageId: String? = null,
    ): String {
        return sendMessage(
            chatId = chatId,
            uidA = uidA,
            uidB = uidB,
            senderName = senderName,
            text = alertText,
            activeMode = activeMode,
            messageType = ChatMessageType.SYSTEM_SCREENSHOT_ALERT,
            messageId = messageId,
        )
    }

    suspend fun markMessagesSeen(
        chatId: String,
        myUid: String,
        messages: List<ChatMessage>,
    ) {
        val unseen = messages.filter { msg ->
            msg.id.isNotBlank() &&
                msg.senderId != myUid &&
                myUid !in msg.seenByUids &&
                msg.seenByUids.size < 2
        }
        if (unseen.isEmpty()) return

        val col = db.collection("chats").document(chatId).collection("messages")
        unseen.chunked(200).forEach { chunk ->
            val batch = db.batch()
            chunk.forEach { msg ->
                batch.update(col.document(msg.id), "seenByUids", FieldValue.arrayUnion(myUid))
            }
            try {
                batch.commit().await()
            } catch (_: Throwable) {
                // Best effort
            }
        }
    }

    suspend fun cleanupExpiredMessages(
        chatId: String,
        messages: List<ChatMessage>,
    ) {
        val now = System.currentTimeMillis()
        val expired = messages.filter { it.id.isNotBlank() && it.isExpired(now) }
        if (expired.isEmpty()) return

        val col = db.collection("chats").document(chatId).collection("messages")
        expired.chunked(200).forEach { chunk ->
            val batch = db.batch()
            chunk.forEach { msg ->
                batch.delete(col.document(msg.id))
            }
            try {
                batch.commit().await()
            } catch (_: Throwable) {
                // Best effort
            }
        }
    }

    suspend fun purgeViewedVanishMessages(
        chatId: String,
        myUid: String,
        messages: List<ChatMessage>,
    ) {
        val vanishToDelete = messages.filter { msg ->
            msg.id.isNotBlank() &&
                msg.parsedDisappearingMode == DisappearingMode.VANISH &&
                msg.parsedType == ChatMessageType.TEXT &&
                msg.senderId != myUid &&
                myUid in msg.seenByUids
        }
        if (vanishToDelete.isEmpty()) return

        val col = db.collection("chats").document(chatId).collection("messages")
        vanishToDelete.chunked(200).forEach { chunk ->
            val batch = db.batch()
            chunk.forEach { msg ->
                batch.delete(col.document(msg.id))
            }
            try {
                batch.commit().await()
            } catch (_: Throwable) {
                // Best effort
            }
        }
    }
}
