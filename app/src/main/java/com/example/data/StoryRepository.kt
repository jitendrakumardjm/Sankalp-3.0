package com.example.data

import android.content.Context
import android.util.Log
import com.example.firebase.FirebaseSafety
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import java.util.Date
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private const val STORY_TAG = "StoryRepository"

class StoryRepository(
    private val db: FirebaseFirestore,
    private val authProvider: () -> FirebaseAuth?,
) {
    companion object {
        fun createSafe(context: Context): StoryRepository? {
            val db = FirebaseSafety.safeFirestore(context) ?: return null
            return StoryRepository(
                db = db,
                authProvider = { FirebaseSafety.safeAuth(context) },
            )
        }
    }

    private fun requireUserId(): String =
        authProvider()?.currentUser?.uid
            ?: throw IllegalStateException("Sign-in required.")

    /**
     * Real-time stream of active (non-expired) 24-hour stories visible to [myUid].
     * Uses a single-field array-contains query so no composite Firestore index is required.
     */
    fun observeActiveStories(myUid: String): Flow<List<StoryItem>> {
        return db.collection("stories")
            .whereArrayContains("allowedUids", myUid)
            .snapshots()
            .map { snapshot ->
                val now = System.currentTimeMillis()
                snapshot.documents.mapNotNull { doc ->
                    try {
                        doc.toObject(StoryItem::class.java)?.copy(id = doc.id)
                    } catch (e: Exception) {
                        Log.w(STORY_TAG, "Skipping malformed story ${doc.id}", e)
                        null
                    }
                }
                    .filter { !it.isExpired(now) && it.content.isNotBlank() }
                    .sortedBy { it.createdAt?.toDate()?.time ?: Long.MAX_VALUE }
            }
            .catch { e ->
                Log.w(STORY_TAG, "Stories listener error: ${e.message}")
                emit(emptyList())
            }
    }

    suspend fun postTextStory(
        authorName: String,
        authorPhotoUrl: String?,
        text: String,
        gradientId: String,
        connectedUids: List<String>,
    ): Result<Unit> = postStoryInternal(
        authorName = authorName,
        authorPhotoUrl = authorPhotoUrl,
        type = StoryType.TEXT,
        content = text.trim().take(400),
        gradientId = gradientId,
        connectedUids = connectedUids,
    )

    suspend fun postImageStory(
        authorName: String,
        authorPhotoUrl: String?,
        base64Image: String,
        connectedUids: List<String>,
    ): Result<Unit> = postStoryInternal(
        authorName = authorName,
        authorPhotoUrl = authorPhotoUrl,
        type = StoryType.IMAGE,
        content = base64Image.trim(),
        gradientId = null,
        connectedUids = connectedUids,
    )

    private suspend fun postStoryInternal(
        authorName: String,
        authorPhotoUrl: String?,
        type: StoryType,
        content: String,
        gradientId: String?,
        connectedUids: List<String>,
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            if (content.isBlank()) {
                return Result.failure(IllegalArgumentException("Story content cannot be empty."))
            }
            val nowMs = System.currentTimeMillis()
            val createdAt = Timestamp(Date(nowMs))
            val expiresAt = Timestamp(Date(nowMs + STORY_TTL_MILLIS))
            val allowed = (listOf(uid) + connectedUids)
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinct()
                .take(50)
            val storyId = "st_${UUID.randomUUID().toString().replace("-", "").take(20)}"
            val payload = hashMapOf<String, Any?>(
                "authorUid" to uid,
                "authorName" to authorName.trim().ifBlank { "Friend" }.take(80),
                "authorPhotoUrl" to authorPhotoUrl?.takeIf { it.isNotBlank() && it.length <= 100_000 },
                "type" to type.raw,
                "content" to content,
                "gradientId" to gradientId?.takeIf { it.isNotBlank() }?.take(40),
                "allowedUids" to allowed,
                "createdAt" to createdAt,
                "expiresAt" to expiresAt,
            )
            db.collection("stories").document(storyId).set(payload).await()
            Result.success(Unit)
        } catch (t: Throwable) {
            Log.e(STORY_TAG, "Failed posting story", t)
            Result.failure(t)
        }
    }

    suspend fun deleteStory(storyId: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("stories").document(storyId).delete().await()
            Result.success(Unit)
        } catch (t: Throwable) {
            Log.e(STORY_TAG, "Failed deleting story $storyId", t)
            Result.failure(t)
        }
    }
}
