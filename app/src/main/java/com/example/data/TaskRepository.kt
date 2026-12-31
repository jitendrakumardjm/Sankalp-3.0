package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.FirebaseSafety
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID
import kotlin.random.Random

private const val INVITE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
const val MAX_LINKED_PARTNERS = 9
const val MAX_TASK_VIEWERS = 10

class TaskRepository(
    private val db: FirebaseFirestore,
    private val authProvider: () -> FirebaseAuth? = {
        try {
            Firebase.auth
        } catch (_: Throwable) {
            null
        }
    },
) : TaskDataSource {
    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        authProvider = { FirebaseSafety.safeAuth(context) },
    )

    companion object {
        fun createSafe(context: Context): TaskRepository? {
            val db = FirebaseSafety.safeFirestore(context) ?: return null
            return TaskRepository(
                db = db,
                authProvider = { FirebaseSafety.safeAuth(context) },
            )
        }
    }

    override val isOfflineGuest: Boolean = false

    private val auth: FirebaseAuth
        get() = authProvider() ?: throw IllegalStateException("Sign-in required.")

    private fun currentUidOrNull(): String? = try {
        authProvider()?.currentUser?.uid
    } catch (_: Throwable) {
        null
    }

    private fun requireUserId(): String =
        currentUidOrNull()
            ?: throw IllegalStateException("Sign-in required.")

    private fun generateRandomCode(): String {
        val chars = CharArray(6) {
            INVITE_ALPHABET[Random.nextInt(INVITE_ALPHABET.length)]
        }
        return String(chars)
    }

    private fun <T> Flow<T>.logAndRethrowFirestore(
        uid: String,
        operationType: OperationType,
        path: String,
    ): Flow<T> = catch { error ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && currentUidOrNull() == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    private suspend fun pickUniqueCode(excluding: Set<String> = emptySet()): String {
        var chosen = generateRandomCode()
        for (attempt in 0 until 8) {
            if (chosen !in excluding) {
                val snap = db.collection("inviteCodes").document(chosen).get().await()
                if (!snap.exists()) return chosen
            }
            chosen = generateRandomCode()
        }
        return chosen
    }

    override suspend fun ensureUserProfile(): Result<UserProfile> {
        val uid = currentUidOrNull() ?: return Result.failure(IllegalStateException("Sign-in required."))
        val path = "users/$uid"
        val codeRegex = Regex("^[A-Z0-9]{6}$")
        return try {
            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            if (snap.exists()) {
                val existing = snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (existing != null && existing.inviteCode.matches(codeRegex)) {
                    val hasFriend = existing.friendCode?.matches(codeRegex) == true
                    val hasPartner = existing.partnerCode?.matches(codeRegex) == true
                    if (hasFriend && hasPartner) {
                        return Result.success(existing)
                    }
                    // Backfill missing role-specific invite codes seamlessly.
                    val used = mutableSetOf<String>()
                    val pCode = if (hasPartner) existing.partnerCode!! else existing.inviteCode
                    used.add(pCode)
                    val fCode = if (hasFriend && existing.friendCode !in used) {
                        existing.friendCode!!
                    } else {
                        pickUniqueCode(used)
                    }
                    used.add(fCode)
                    val ownerName = existing.displayName.trim().ifBlank { "Sankalp User" }.take(80)
                    val backfillBatch = db.batch()
                    val userUpdates = mutableMapOf<String, Any>(
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                    if (!hasPartner) {
                        userUpdates["partnerCode"] = pCode
                        // Also ensure existing inviteCodes/{pCode} exists with PARTNER role if newly added
                        val existingPartnerCodeSnap = db.collection("inviteCodes").document(pCode).get().await()
                        if (existingPartnerCodeSnap.exists()) {
                            backfillBatch.update(
                                db.collection("inviteCodes").document(pCode),
                                mapOf("role" to ConnectionRole.PARTNER.raw),
                            )
                        } else {
                            backfillBatch.set(
                                db.collection("inviteCodes").document(pCode),
                                mapOf(
                                    "code" to pCode,
                                    "ownerUid" to uid,
                                    "ownerName" to ownerName,
                                    "role" to ConnectionRole.PARTNER.raw,
                                    "createdAt" to FieldValue.serverTimestamp(),
                                ),
                            )
                        }
                    }
                    if (!hasFriend) {
                        userUpdates["friendCode"] = fCode
                        backfillBatch.set(
                            db.collection("inviteCodes").document(fCode),
                            mapOf(
                                "code" to fCode,
                                "ownerUid" to uid,
                                "ownerName" to ownerName,
                                "role" to ConnectionRole.FRIEND.raw,
                                "createdAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    }
                    backfillBatch.update(userRef, userUpdates)
                    backfillBatch.commit().await()
                    return Result.success(
                        existing.copy(
                            friendCode = fCode,
                            partnerCode = pCode,
                        )
                    )
                }
            }

            val firebaseUser = auth.currentUser
            val displayName = firebaseUser?.displayName?.trim().orEmpty()
                .ifBlank { firebaseUser?.email?.substringBefore("@").orEmpty() }
                .ifBlank { "Sankalp User" }
                .take(80)
            val email = firebaseUser?.email?.trim()?.take(200)
            val photoUrl = firebaseUser?.photoUrl?.toString()?.take(500)

            val used = mutableSetOf<String>()
            val friendCode = pickUniqueCode(used).also { used.add(it) }
            val partnerCode = pickUniqueCode(used).also { used.add(it) }

            val batch = db.batch()
            listOf(
                friendCode to ConnectionRole.FRIEND,
                partnerCode to ConnectionRole.PARTNER,
            ).forEach { (code, role) ->
                batch.set(
                    db.collection("inviteCodes").document(code),
                    mapOf(
                        "code" to code,
                        "ownerUid" to uid,
                        "ownerName" to displayName,
                        "role" to role.raw,
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }

            val defaultTimes = listOf("12:00", "20:00")
            val profileMap = mutableMapOf<String, Any?>(
                "userId" to uid,
                "displayName" to displayName,
                "email" to email,
                "photoUrl" to photoUrl,
                "profileCompleted" to false,
                "inviteCode" to partnerCode,
                "friendCode" to friendCode,
                "partnerCode" to partnerCode,
                "reminderEnabled" to true,
                "reminderHour" to 12,
                "reminderMinute" to 0,
                "reminderTimes" to defaultTimes,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }

            batch.set(userRef, profileMap)
            batch.commit().await()

            val created = UserProfile(
                docId = uid,
                userId = uid,
                displayName = displayName,
                email = email,
                photoUrl = photoUrl,
                profileCompleted = false,
                inviteCode = partnerCode,
                friendCode = friendCode,
                partnerCode = partnerCode,
                reminderEnabled = true,
                reminderHour = 12,
                reminderMinute = 0,
                reminderTimes = defaultTimes,
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now(),
            )
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        if (uid.isBlank()) return@flow
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrowFirestore(uid, OperationType.GET, path)
        )
    }

    override fun observePartnerLinks(uid: String): Flow<List<PartnerLink>> = flow {
        if (uid.isBlank()) return@flow
        val path = "partnerLinks"
        emitAll(
            db.collection(path)
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PartnerLink::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrowFirestore(uid, OperationType.LIST, path)
        )
    }

    override fun observeRoleRequests(uid: String): Flow<List<RoleRequest>> = flow {
        if (uid.isBlank()) return@flow
        val path = "roleRequests"
        val receivedFlow = db.collection(path)
            .whereEqualTo("receiverId", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(RoleRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
        val sentFlow = db.collection(path)
            .whereEqualTo("senderId", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(RoleRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
        emitAll(
            combine(receivedFlow, sentFlow) { received, sent ->
                (received + sent)
                    .distinctBy { it.id }
                    .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            }.logAndRethrowFirestore(uid, OperationType.LIST, path)
        )
    }

    override fun observeVisibleTasks(uid: String): Flow<List<TaskItem>> = flow {
        if (uid.isBlank()) return@flow
        val path = "tasks"
        emitAll(
            db.collection(path)
                .whereArrayContains("viewerUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(TaskItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrowFirestore(uid, OperationType.LIST, path)
        )
    }

    override fun observeTaskInvites(uid: String): Flow<List<TaskInvite>> = flow {
        if (uid.isBlank()) return@flow
        val path = "taskInvites"
        val receivedFlow = db.collection(path)
            .whereEqualTo("receiverId", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(TaskInvite::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
        val sentFlow = db.collection(path)
            .whereEqualTo("senderId", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(TaskInvite::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
        emitAll(
            combine(receivedFlow, sentFlow) { received, sent ->
                (received + sent)
                    .distinctBy { it.id }
                    .sortedByDescending { it.createdAt?.toDate()?.time ?: 0L }
            }.logAndRethrowFirestore(uid, OperationType.LIST, path)
        )
    }

    override fun observeAiInsight(uid: String): Flow<AiInsight?> = flow {
        if (uid.isBlank()) return@flow
        val path = "aiInsights/$uid"
        emitAll(
            db.collection("aiInsights").document(uid)
                .snapshots()
                .map { snap ->
                    snap.toObject(AiInsight::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrowFirestore(uid, OperationType.GET, path)
        )
    }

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
        val cleanTitle = title.trim().take(140)
        if (cleanTitle.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter a task name."))
        }
        val cleanNotes = notes.trim().take(400)
        val cleanName = myName.trim().ifBlank { "User" }.take(80)
        val safeMinutes = targetMinutes.coerceIn(0, 600)
        val normalizedTimes = (reminderTimes + listOfNotNull(reminderTime))
            .mapNotNull { ReminderTimeHelper.normalize(it) }
            .distinct()
            .sorted()
            .take(ReminderTimeHelper.MAX_REMINDERS)
        val cleanReminderTime = normalizedTimes.firstOrNull()
        val safeRepeatCount = reminderRepeatCount.coerceIn(1, 10)
        val cleanSchedule = scheduleType?.let { TaskScheduleType.fromRaw(it)?.raw }
        val cleanPartnerUid = invitePartnerUid?.trim()?.takeIf { it.isNotBlank() }
        val cleanPartnerName = invitePartnerName?.trim()?.ifBlank { "Partner" }?.take(80)
        var docPath = "tasks"
        return try {
            val uid = requireUserId()
            val resolvedInviteRecipients: List<Pair<String, String>> = if (visibility == TaskVisibility.INVITE) {
                val baseList = inviteRecipients
                    .map { (id, name) -> id.trim() to name.trim().ifBlank { "Partner" }.take(80) }
                    .filter { (id, _) -> id.isNotBlank() && id != uid }
                    .distinctBy { it.first }
                    .take(MAX_LINKED_PARTNERS)
                if (baseList.isNotEmpty()) {
                    baseList
                } else if (cleanPartnerUid != null && cleanPartnerUid != uid) {
                    listOf(cleanPartnerUid to (cleanPartnerName ?: "Partner"))
                } else {
                    return Result.failure(IllegalArgumentException("Select at least one Friend or Partner to invite."))
                }
            } else {
                emptyList()
            }

            val cleanSharedIds = when (visibility) {
                TaskVisibility.PRIVATE -> emptyList()
                TaskVisibility.SHARE -> sharedWithIds
                    .filter { it.isNotBlank() && it != uid }
                    .distinct()
                    .take(MAX_LINKED_PARTNERS)
                TaskVisibility.INVITE -> resolvedInviteRecipients.map { it.first }
            }

            val effectiveViewerUids = (listOf(uid) + cleanSharedIds)
                .distinct()
                .take(MAX_TASK_VIEWERS)

            val docRef = db.collection("tasks").document()
            docPath = docRef.path
            val jointGroupId = if (visibility == TaskVisibility.INVITE) UUID.randomUUID().toString() else null
            val primaryInvite = resolvedInviteRecipients.firstOrNull()
            val jointPartnerLabel = when {
                resolvedInviteRecipients.size == 1 -> primaryInvite?.second
                resolvedInviteRecipients.size > 1 -> "${primaryInvite?.second} +${resolvedInviteRecipients.size - 1}".take(80)
                else -> null
            }

            val payload = mutableMapOf<String, Any?>(
                "ownerUid" to uid,
                "createdByUid" to uid,
                "createdByName" to cleanName,
                "viewerUids" to effectiveViewerUids,
                "sharedWithIds" to cleanSharedIds,
                "title" to cleanTitle,
                "notes" to cleanNotes.ifBlank { null },
                "category" to category.raw,
                "dateKey" to dateKey,
                "status" to TaskStatus.PENDING.raw,
                "targetMinutes" to safeMinutes,
                "reminderType" to reminderType.raw,
                "reminderTime" to cleanReminderTime,
                "reminderTimes" to normalizedTimes,
                "reminderRepeatCount" to safeRepeatCount,
                "reminderActive" to true,
                "visibility" to visibility.raw,
                "jointGroupId" to jointGroupId,
                "jointPartnerUid" to primaryInvite?.first,
                "jointPartnerName" to jointPartnerLabel,
                "scheduleType" to cleanSchedule,
                "taskIcon" to TaskIconMatcher.match(cleanTitle, category, isPartnerContext = false),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }

            if (visibility == TaskVisibility.INVITE && resolvedInviteRecipients.isNotEmpty() && jointGroupId != null) {
                val batch = db.batch()
                batch.set(docRef, payload)
                resolvedInviteRecipients.forEach { (recUid, recName) ->
                    val inviteRef = db.collection("taskInvites").document()
                    val invitePayload = mutableMapOf<String, Any?>(
                        "taskTitle" to cleanTitle,
                        "taskNotes" to cleanNotes.ifBlank { null },
                        "category" to category.raw,
                        "scheduleType" to (cleanSchedule ?: TaskScheduleType.TODAY.raw),
                        "dateKey" to dateKey,
                        "time" to cleanReminderTime,
                        "targetMinutes" to safeMinutes,
                        "reminderType" to reminderType.raw,
                        "senderId" to uid,
                        "senderName" to cleanName,
                        "receiverId" to recUid,
                        "receiverName" to recName,
                        "status" to TaskInviteStatus.PENDING.raw,
                        "originalTaskId" to docRef.id,
                        "jointGroupId" to jointGroupId,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ).filterValues { it != null }
                    batch.set(inviteRef, invitePayload)
                }
                batch.commit().await()
            } else {
                docRef.set(payload).await()
            }
            onCreatedTaskId?.invoke(docRef.id)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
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
        if (taskId.isBlank()) return Result.failure(IllegalArgumentException("Invalid task ID."))
        val cleanTitle = title.trim().take(140)
        if (cleanTitle.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter a task name."))
        }
        val cleanNotes = notes.trim().take(400)
        val safeMinutes = targetMinutes.coerceIn(0, 600)
        val normalizedTimes = (reminderTimes + listOfNotNull(reminderTime))
            .mapNotNull { ReminderTimeHelper.normalize(it) }
            .distinct()
            .sorted()
            .take(ReminderTimeHelper.MAX_REMINDERS)
        val cleanReminderTime = normalizedTimes.firstOrNull()
        val safeRepeatCount = reminderRepeatCount.coerceIn(1, 10)
        val cleanSchedule = scheduleType?.let { TaskScheduleType.fromRaw(it)?.raw }
        val cleanPartnerUid = invitePartnerUid?.trim()?.takeIf { it.isNotBlank() }
        val cleanPartnerName = invitePartnerName?.trim()?.ifBlank { "Partner" }?.take(80)
        val cleanMyName = myName.trim().ifBlank { "User" }.take(80)
        val path = "tasks/$taskId"
        return try {
            val uid = requireUserId()
            val taskRef = db.collection("tasks").document(taskId)
            val updates = mutableMapOf<String, Any>(
                "title" to cleanTitle,
                "notes" to (cleanNotes.ifBlank { null } ?: FieldValue.delete()),
                "category" to category.raw,
                "dateKey" to dateKey,
                "targetMinutes" to safeMinutes,
                "reminderType" to reminderType.raw,
                "reminderTime" to (cleanReminderTime ?: FieldValue.delete()),
                "reminderTimes" to normalizedTimes,
                "reminderRepeatCount" to safeRepeatCount,
                "reminderActive" to (cleanReminderTime != null),
                "reminderSkippedDate" to FieldValue.delete(),
                "taskIcon" to TaskIconMatcher.match(cleanTitle, category, isPartnerContext = false),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (cleanSchedule != null) {
                updates["scheduleType"] = cleanSchedule
            } else if (visibility != null) {
                updates["scheduleType"] = FieldValue.delete()
            }

            if (visibility != null) {
                val existingSnap = taskRef.get().await()
                val existingOwner = existingSnap.getString("ownerUid")
                val existingCreator = existingSnap.getString("createdByUid")
                val existingJointGroupId = existingSnap.getString("jointGroupId")
                val isSelfCreated = existingOwner == uid && existingCreator == uid
                val isAlreadyJoint = !existingJointGroupId.isNullOrBlank()

                if (isAlreadyJoint) {
                    updates["visibility"] = TaskVisibility.INVITE.raw
                    taskRef.update(updates).await()
                } else if (isSelfCreated) {
                    when (visibility) {
                        TaskVisibility.PRIVATE -> {
                            updates["visibility"] = TaskVisibility.PRIVATE.raw
                            updates["viewerUids"] = listOf(uid)
                            updates["sharedWithIds"] = emptyList<String>()
                            taskRef.update(updates).await()
                        }
                        TaskVisibility.SHARE -> {
                            val cleanShared = sharedWithIds
                                .filter { it.isNotBlank() && it != uid }
                                .distinct()
                                .take(MAX_LINKED_PARTNERS)
                            updates["visibility"] = TaskVisibility.SHARE.raw
                            updates["sharedWithIds"] = cleanShared
                            updates["viewerUids"] = (listOf(uid) + cleanShared)
                                .distinct()
                                .take(MAX_TASK_VIEWERS)
                            taskRef.update(updates).await()
                        }
                        TaskVisibility.INVITE -> {
                            val resolvedInviteRecipients = inviteRecipients
                                .map { (id, name) -> id.trim() to name.trim().ifBlank { "Partner" }.take(80) }
                                .filter { (id, _) -> id.isNotBlank() && id != uid }
                                .distinctBy { it.first }
                                .take(MAX_LINKED_PARTNERS)
                                .ifEmpty {
                                    if (cleanPartnerUid != null && cleanPartnerUid != uid) {
                                        listOf(cleanPartnerUid to (cleanPartnerName ?: "Partner"))
                                    } else {
                                        return Result.failure(IllegalArgumentException("Select at least one Friend or Partner to invite."))
                                    }
                                }
                            val selectedIds = resolvedInviteRecipients.map { it.first }
                            val primary = resolvedInviteRecipients.first()
                            val jointLabel = if (resolvedInviteRecipients.size == 1) {
                                primary.second
                            } else {
                                "${primary.second} +${resolvedInviteRecipients.size - 1}".take(80)
                            }
                            val newJointGroupId = UUID.randomUUID().toString()
                            updates["visibility"] = TaskVisibility.INVITE.raw
                            updates["jointGroupId"] = newJointGroupId
                            updates["jointPartnerUid"] = primary.first
                            updates["jointPartnerName"] = jointLabel
                            updates["sharedWithIds"] = selectedIds
                            updates["viewerUids"] = (listOf(uid) + selectedIds).distinct().take(MAX_TASK_VIEWERS)

                            val batch = db.batch()
                            batch.update(taskRef, updates)
                            resolvedInviteRecipients.forEach { (recUid, recName) ->
                                val inviteRef = db.collection("taskInvites").document()
                                val invitePayload = mutableMapOf<String, Any?>(
                                    "taskTitle" to cleanTitle,
                                    "taskNotes" to cleanNotes.ifBlank { null },
                                    "category" to category.raw,
                                    "scheduleType" to (cleanSchedule ?: TaskScheduleType.TODAY.raw),
                                    "dateKey" to dateKey,
                                    "time" to cleanReminderTime,
                                    "targetMinutes" to safeMinutes,
                                    "reminderType" to reminderType.raw,
                                    "senderId" to uid,
                                    "senderName" to cleanMyName,
                                    "receiverId" to recUid,
                                    "receiverName" to recName,
                                    "status" to TaskInviteStatus.PENDING.raw,
                                    "originalTaskId" to taskId,
                                    "jointGroupId" to newJointGroupId,
                                    "createdAt" to FieldValue.serverTimestamp(),
                                    "updatedAt" to FieldValue.serverTimestamp(),
                                ).filterValues { it != null }
                                batch.set(inviteRef, invitePayload)
                            }
                            batch.commit().await()
                        }
                    }
                } else {
                    taskRef.update(updates).await()
                }
            } else {
                taskRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun sendTaskToPartner(
        partnerUid: String,
        myName: String,
        title: String,
        notes: String,
        category: TaskCategory,
        dateKey: String,
        targetMinutes: Int,
    ): Result<Unit> {
        val cleanTitle = title.trim().take(140)
        if (cleanTitle.isEmpty()) {
            return Result.failure(IllegalArgumentException("Write a task for your partner."))
        }
        if (partnerUid.isBlank()) {
            return Result.failure(IllegalArgumentException("Link a partner first."))
        }
        val cleanNotes = notes.trim().take(400)
        val cleanName = myName.trim().ifBlank { "Partner" }.take(80)
        val safeMinutes = targetMinutes.coerceIn(0, 600)
        var docPath = "tasks"
        return try {
            val uid = requireUserId()
            if (partnerUid == uid) {
                return Result.failure(IllegalArgumentException("You can't send a task to your own code."))
            }
            val docRef = db.collection("tasks").document()
            docPath = docRef.path
            val safeDateKey = if (dateKey.matches(Regex("^\\d{4}-\\d{2}-\\d{2}$"))) dateKey else DateKeys.today()
            val payload = mutableMapOf<String, Any?>(
                "ownerUid" to partnerUid,
                "createdByUid" to uid,
                "createdByName" to cleanName,
                "viewerUids" to listOf(partnerUid, uid),
                "title" to cleanTitle,
                "notes" to cleanNotes.ifBlank { null },
                "category" to category.raw,
                "dateKey" to safeDateKey,
                "status" to TaskStatus.PENDING_APPROVAL.raw,
                "targetMinutes" to safeMinutes,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    override suspend fun updateTaskStatus(
        taskId: String,
        status: TaskStatus,
        missedReason: String?,
    ): Result<Unit> {
        if (taskId.isBlank()) return Result.failure(IllegalArgumentException("Invalid task ID."))
        val path = "tasks/$taskId"
        val cleanReason = if (status == TaskStatus.MISSED) {
            missedReason?.trim()?.take(160)?.ifBlank { null }
        } else {
            null
        }
        return try {
            requireUserId()
            val payload = hashMapOf<String, Any>(
                "status" to status.raw,
                "missedReason" to (cleanReason ?: FieldValue.delete()),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection("tasks").document(taskId)
                .update(payload)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            try {
                handleFirestoreError(e, OperationType.UPDATE, path)
            } catch (_: Throwable) {
                // Never crash while logging a Firestore error.
            }
            Result.failure(e)
        }
    }

    override suspend fun acceptApprovalTask(
        taskId: String,
        targetCategory: TaskCategory,
        dateKey: String?,
    ): Result<Unit> {
        if (taskId.isBlank()) return Result.failure(IllegalArgumentException("Invalid task ID."))
        val path = "tasks/$taskId"
        return try {
            requireUserId()
            val updates = mutableMapOf<String, Any>(
                "status" to TaskStatus.PENDING.raw,
                "category" to targetCategory.raw,
                "missedReason" to FieldValue.delete(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            val safeDateKey = dateKey?.takeIf { it.matches(Regex("^\\d{4}-\\d{2}-\\d{2}$")) } ?: DateKeys.today()
            updates["dateKey"] = safeDateKey
            db.collection("tasks").document(taskId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun updateTaskReminderTime(
        taskId: String,
        reminderTime: String,
    ): Result<Unit> {
        if (taskId.isBlank()) return Result.failure(IllegalArgumentException("Invalid task ID."))
        val normalized = ReminderTimeHelper.normalize(reminderTime)
            ?: return Result.failure(IllegalArgumentException("Invalid time format."))
        val path = "tasks/$taskId"
        return try {
            requireUserId()
            db.collection("tasks").document(taskId)
                .update(
                    mapOf(
                        "reminderTime" to normalized,
                        "reminderTimes" to listOf(normalized),
                        "reminderActive" to true,
                        "reminderSkippedDate" to FieldValue.delete(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun toggleTaskReminderActive(taskId: String, active: Boolean): Result<Unit> {
        if (taskId.isBlank()) return Result.failure(IllegalArgumentException("Invalid task ID."))
        val path = "tasks/$taskId"
        return try {
            requireUserId()
            db.collection("tasks").document(taskId)
                .update(
                    mapOf(
                        "reminderActive" to active,
                        "reminderSkippedDate" to if (active) FieldValue.delete() else FieldValue.delete(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun skipTaskReminderForDate(taskId: String, dateKey: String): Result<Unit> {
        if (taskId.isBlank()) return Result.failure(IllegalArgumentException("Invalid task ID."))
        val path = "tasks/$taskId"
        return try {
            requireUserId()
            db.collection("tasks").document(taskId)
                .update(
                    mapOf(
                        "reminderSkippedDate" to dateKey,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun clearTaskReminder(taskId: String): Result<Unit> {
        if (taskId.isBlank()) return Result.failure(IllegalArgumentException("Invalid task ID."))
        val path = "tasks/$taskId"
        return try {
            requireUserId()
            db.collection("tasks").document(taskId)
                .update(
                    mapOf(
                        "reminderTime" to FieldValue.delete(),
                        "reminderTimes" to emptyList<String>(),
                        "reminderRepeatCount" to 1,
                        "reminderActive" to false,
                        "reminderSkippedDate" to FieldValue.delete(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun updateTaskIcon(taskId: String, taskIcon: String): Result<Unit> {
        val cleanIcon = taskIcon.trim().take(16)
        if (taskId.isBlank() || cleanIcon.isEmpty()) return Result.success(Unit)
        val path = "tasks/$taskId"
        return try {
            requireUserId()
            db.collection("tasks").document(taskId)
                .update(
                    mapOf(
                        "taskIcon" to cleanIcon,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun deleteTask(taskId: String): Result<Unit> {
        if (taskId.isBlank()) return Result.failure(IllegalArgumentException("Invalid task ID."))
        val path = "tasks/$taskId"
        return try {
            requireUserId()
            db.collection("tasks").document(taskId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    override suspend fun acceptTaskInvite(
        invite: TaskInvite,
        myName: String,
        targetCategory: TaskCategory,
    ): Result<Unit> {
        if (invite.id.isBlank() || invite.senderId.isBlank() || invite.jointGroupId.isBlank()) {
            return Result.failure(IllegalArgumentException("Invalid task invite."))
        }
        val cleanMyName = myName.trim().ifBlank { "Partner" }.take(80)
        val path = "taskInvites/${invite.id}"
        return try {
            val uid = requireUserId()
            if (invite.receiverId != uid) {
                return Result.failure(IllegalStateException("This invite is not addressed to you."))
            }
            val cleanSchedule = invite.parsedScheduleType
            // Always store accepted friend/partner tasks on the receiver's local Today date
            // so timezone differences never push them into Tomorrow.
            val effectiveDateKey = DateKeys.today()
            val cleanTime = invite.time?.let { ReminderTimeHelper.normalize(it) }
            val taskRef = db.collection("tasks").document()
            val taskPayload = mutableMapOf<String, Any?>(
                "ownerUid" to uid,
                "createdByUid" to uid,
                "createdByName" to cleanMyName,
                "viewerUids" to listOf(uid, invite.senderId).distinct(),
                "sharedWithIds" to listOf(invite.senderId),
                "title" to invite.taskTitle.trim().take(140),
                "notes" to invite.taskNotes?.trim()?.take(400)?.ifBlank { null },
                "category" to targetCategory.raw,
                "dateKey" to effectiveDateKey,
                "status" to TaskStatus.PENDING.raw,
                "targetMinutes" to invite.targetMinutes.toInt().coerceIn(0, 600),
                "reminderType" to invite.parsedReminderType.raw,
                "reminderTime" to cleanTime,
                "reminderTimes" to listOfNotNull(cleanTime),
                "reminderActive" to (cleanTime != null),
                "visibility" to TaskVisibility.INVITE.raw,
                "jointGroupId" to invite.jointGroupId,
                "jointPartnerUid" to invite.senderId,
                "jointPartnerName" to invite.senderName.trim().ifBlank { "Partner" }.take(80),
                "scheduleType" to cleanSchedule.raw,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }

            val inviteRef = db.collection("taskInvites").document(invite.id)
            val batch = db.batch()
            batch.update(
                inviteRef,
                mapOf(
                    "status" to TaskInviteStatus.ACCEPTED.raw,
                    "receiverName" to cleanMyName,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.set(taskRef, taskPayload)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun declineTaskInvite(inviteId: String): Result<Unit> {
        if (inviteId.isBlank()) return Result.failure(IllegalArgumentException("Invalid task invite."))
        val path = "taskInvites/$inviteId"
        return try {
            requireUserId()
            db.collection("taskInvites").document(inviteId)
                .update(
                    mapOf(
                        "status" to TaskInviteStatus.DECLINED.raw,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun linkPartnerByCode(
        rawCode: String,
        myName: String,
        existingLinks: List<PartnerLink>,
        myPhotoBase64: String?,
    ): Result<LinkCodeOutcome> {
        val code = rawCode.trim().uppercase()
        if (!code.matches(Regex("^[A-Z0-9]{6}$"))) {
            return Result.failure(IllegalArgumentException("Enter a valid 6-character invite code."))
        }
        val uid = try {
            requireUserId()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        val codePath = "inviteCodes/$code"
        return try {
            val codeSnap = db.collection("inviteCodes").document(code).get().await()
            if (!codeSnap.exists()) {
                return Result.failure(IllegalArgumentException("Invite code not found. Please check and try again."))
            }
            val codeDoc = codeSnap.toObject(InviteCodeDoc::class.java)
                ?: return Result.failure(IllegalStateException("Couldn't read invite code details."))
            val targetUid = codeDoc.ownerUid
            val targetName = codeDoc.ownerName.ifBlank { "Partner" }.take(80)
            val requestedRole = codeDoc.parsedRole

            if (targetUid == uid) {
                return Result.failure(IllegalArgumentException("You can't use your own invite code."))
            }

            val existingLink = existingLinks.firstOrNull { it.partnerUidFor(uid) == targetUid }
            val cleanMyName = myName.trim().ifBlank { "Sankalp User" }.take(80)
            val cleanPhoto = myPhotoBase64?.takeIf { it.isNotBlank() && it.length <= 100_000 }
            val pairId = DateKeys.pairDocId(uid, targetUid)

            if (existingLink != null) {
                val currentRole = existingLink.parsedRole
                if (currentRole.tier >= requestedRole.tier) {
                    return Result.failure(
                        IllegalArgumentException("Already connected with $targetName as ${currentRole.name.lowercase().replaceFirstChar { it.uppercase() }}.")
                    )
                }
                val reqRef = db.collection("roleRequests").document()
                val reqPayload = mutableMapOf<String, Any?>(
                    "pairId" to pairId,
                    "senderId" to uid,
                    "senderName" to cleanMyName,
                    "senderPhotoBase64" to cleanPhoto,
                    "receiverId" to targetUid,
                    "receiverName" to targetName,
                    "requestType" to RoleRequestType.UPGRADE.raw,
                    "currentRole" to currentRole.raw,
                    "requestedRole" to requestedRole.raw,
                    "status" to RoleRequestStatus.PENDING.raw,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                reqRef.set(reqPayload).await()
                return Result.success(LinkCodeOutcome(partnerName = targetName, role = requestedRole, isUpgrade = true))
            }

            if (existingLinks.size >= MAX_LINKED_PARTNERS) {
                return Result.failure(IllegalArgumentException("You can connect with up to $MAX_LINKED_PARTNERS people."))
            }

            // Mutual permission rule: never write partnerLinks directly from the sender side.
            val reqRef = db.collection("roleRequests").document()
            val reqPayload = mutableMapOf<String, Any?>(
                "pairId" to pairId,
                "senderId" to uid,
                "senderName" to cleanMyName,
                "senderPhotoBase64" to cleanPhoto,
                "receiverId" to targetUid,
                "receiverName" to targetName,
                "requestType" to RoleRequestType.CONNECT.raw,
                "requestedRole" to requestedRole.raw,
                "status" to RoleRequestStatus.PENDING.raw,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            reqRef.set(reqPayload).await()
            Result.success(LinkCodeOutcome(partnerName = targetName, role = requestedRole, isUpgrade = false))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, codePath)
            Result.failure(e)
        }
    }

    override suspend fun requestRoleUpgrade(
        link: PartnerLink,
        targetRole: ConnectionRole,
        myName: String,
        myPhotoBase64: String?,
    ): Result<Unit> {
        val uid = currentUidOrNull() ?: return Result.failure(IllegalStateException("Sign-in required."))
        val targetUid = link.partnerUidFor(uid)
            ?: return Result.failure(IllegalArgumentException("Invalid connection."))
        if (link.parsedRole.tier >= targetRole.tier) {
            return Result.failure(IllegalArgumentException("Already at this role or higher."))
        }
        val cleanMyName = myName.trim().ifBlank { "Sankalp User" }.take(80)
        val cleanTargetName = link.partnerNameFor(uid)?.ifBlank { "Partner" }?.take(80) ?: "Partner"
        val cleanPhoto = myPhotoBase64?.takeIf { it.isNotBlank() && it.length <= 100_000 }
        val pairId = link.id.ifBlank { DateKeys.pairDocId(uid, targetUid) }
        val path = "roleRequests"
        return try {
            val reqRef = db.collection(path).document()
            val payload = mutableMapOf<String, Any?>(
                "pairId" to pairId,
                "senderId" to uid,
                "senderName" to cleanMyName,
                "senderPhotoBase64" to cleanPhoto,
                "receiverId" to targetUid,
                "receiverName" to cleanTargetName,
                "requestType" to RoleRequestType.UPGRADE.raw,
                "currentRole" to link.parsedRole.raw,
                "requestedRole" to targetRole.raw,
                "status" to RoleRequestStatus.PENDING.raw,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            reqRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    override suspend fun acceptRoleRequest(
        request: RoleRequest,
        myName: String,
        myPhotoBase64: String?,
    ): Result<Unit> {
        if (request.id.isBlank() || request.senderId.isBlank() || request.pairId.isBlank()) {
            return Result.failure(IllegalArgumentException("Invalid request."))
        }
        val uid = currentUidOrNull() ?: return Result.failure(IllegalStateException("Sign-in required."))
        if (request.receiverId != uid) {
            return Result.failure(IllegalStateException("This request is not addressed to you."))
        }
        val path = "roleRequests/${request.id}"
        return try {
            val cleanMyName = myName.trim().ifBlank { "Sankalp User" }.take(80)
            val cleanSenderName = request.senderName.trim().ifBlank { "Partner" }.take(80)
            val cleanMyPhoto = myPhotoBase64?.takeIf { it.isNotBlank() && it.length <= 100_000 }
            val cleanSenderPhoto = request.senderPhotoBase64?.takeIf { it.isNotBlank() && it.length <= 100_000 }
            val targetRole = request.parsedRequestedRole

            val reqRef = db.collection("roleRequests").document(request.id)
            val linkRef = db.collection("partnerLinks").document(request.pairId)
            // Use the scoped list query instead of linkRef.get(): Firestore rules deny get() on
            // non-existent partnerLinks docs because resource.data is null.
            val existingLinkSnap = db.collection("partnerLinks")
                .whereArrayContains("memberUids", uid)
                .get()
                .await()
                .documents
                .firstOrNull { it.id == request.pairId }

            val batch = db.batch()
            batch.update(
                reqRef,
                mapOf(
                    "status" to RoleRequestStatus.ACCEPTED.raw,
                    "receiverName" to cleanMyName,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            if (existingLinkSnap != null && existingLinkSnap.exists()) {
                val linkUpdates = mutableMapOf<String, Any>(
                    "role" to targetRole.raw,
                    "lastRoleRequestId" to request.id,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                batch.update(linkRef, linkUpdates)
            } else {
                val userAUid = if (uid < request.senderId) uid else request.senderId
                val userAName = if (uid < request.senderId) cleanMyName else cleanSenderName
                val userAPhoto = if (uid < request.senderId) cleanMyPhoto else cleanSenderPhoto
                val userBUid = if (uid < request.senderId) request.senderId else uid
                val userBName = if (uid < request.senderId) cleanSenderName else cleanMyName
                val userBPhoto = if (uid < request.senderId) cleanSenderPhoto else cleanMyPhoto
                val linkPayload = mutableMapOf<String, Any?>(
                    "memberUids" to listOf(userAUid, userBUid),
                    "userAUid" to userAUid,
                    "userAName" to userAName,
                    "userAPhotoBase64" to userAPhoto,
                    "userBUid" to userBUid,
                    "userBName" to userBName,
                    "userBPhotoBase64" to userBPhoto,
                    "role" to targetRole.raw,
                    "lastRoleRequestId" to request.id,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                batch.set(linkRef, linkPayload)
                batch.update(
                    db.collection("users").document(uid),
                    mapOf(
                        "partnerUid" to request.senderId,
                        "partnerName" to cleanSenderName,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun declineRoleRequest(requestId: String): Result<Unit> {
        if (requestId.isBlank()) return Result.failure(IllegalArgumentException("Invalid request."))
        val path = "roleRequests/$requestId"
        return try {
            requireUserId()
            db.collection("roleRequests").document(requestId)
                .update(
                    mapOf(
                        "status" to RoleRequestStatus.DECLINED.raw,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    /**
     * Generates a brand-new unique 6-char invite code for the specified role
     * without breaking existing partnerLinks (which are keyed by UID).
     */
    override suspend fun regenerateInviteCode(
        oldCode: String,
        displayName: String,
        role: ConnectionRole,
    ): Result<String> {
        val uid = currentUidOrNull() ?: return Result.failure(IllegalStateException("Sign-in required."))
        val cleanName = displayName.trim().ifBlank { "Sankalp User" }.take(80)
        val path = "users/$uid"
        return try {
            val newCode = pickUniqueCode(excluding = setOf(oldCode))
            val batch = db.batch()
            batch.set(
                db.collection("inviteCodes").document(newCode),
                mapOf(
                    "code" to newCode,
                    "ownerUid" to uid,
                    "ownerName" to cleanName,
                    "role" to role.raw,
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            )
            val userUpdates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            when (role) {
                ConnectionRole.FRIEND -> userUpdates["friendCode"] = newCode
                ConnectionRole.PARTNER -> {
                    userUpdates["partnerCode"] = newCode
                    userUpdates["inviteCode"] = newCode
                }
            }
            batch.update(db.collection("users").document(uid), userUpdates)
            if (oldCode.matches(Regex("^[A-Z0-9]{6}$")) && oldCode != newCode) {
                batch.delete(db.collection("inviteCodes").document(oldCode))
            }
            batch.commit().await()
            Result.success(newCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    /**
     * Keeps viewerUids of the user's OWN self-created tasks safe when partners are linked/unlinked.
     * For granular tasks that carry `sharedWithIds`, unchosen people are NEVER added; we only prune
     * UIDs that are no longer linked.
     */
    override suspend fun syncMySelfTasksWithPartners(myUid: String, partnerUids: List<String>) {
        val linkedSet = partnerUids.filter { it.isNotBlank() && it != myUid }.toSet()
        val legacyTargetViewers = (listOf(myUid) + linkedSet)
            .distinct()
            .take(MAX_TASK_VIEWERS)
        val legacyTargetSet = legacyTargetViewers.toSet()
        try {
            val snap = db.collection("tasks")
                .whereArrayContains("viewerUids", myUid)
                .get()
                .await()
            val pendingUpdates = mutableListOf<Pair<com.google.firebase.firestore.DocumentReference, Map<String, Any>>>()
            snap.documents.forEach { doc ->
                val owner = doc.getString("ownerUid")
                val creator = doc.getString("createdByUid")
                if (owner != myUid || creator != myUid) return@forEach
                val vis = doc.getString("visibility")
                val jointGroup = doc.getString("jointGroupId")
                if (vis == TaskVisibility.PRIVATE.raw || vis == TaskVisibility.INVITE.raw || !jointGroup.isNullOrBlank()) {
                    return@forEach
                }
                if (doc.contains("sharedWithIds")) {
                    val explicitShared = (doc.get("sharedWithIds") as? List<*>)
                        ?.filterIsInstance<String>()
                        .orEmpty()
                        .filter { it.isNotBlank() && it != myUid }
                    val prunedShared = explicitShared.filter { it in linkedSet }.distinct()
                    val currentViewers = (doc.get("viewerUids") as? List<*>)
                        ?.filterIsInstance<String>()
                        ?.toSet()
                        .orEmpty()
                    val desiredViewers = (listOf(myUid) + prunedShared).distinct().take(MAX_TASK_VIEWERS)
                    if (prunedShared.size != explicitShared.size || currentViewers != desiredViewers.toSet()) {
                        pendingUpdates.add(
                            doc.reference to mapOf(
                                "sharedWithIds" to prunedShared,
                                "viewerUids" to desiredViewers,
                                "updatedAt" to FieldValue.serverTimestamp(),
                            )
                        )
                    }
                } else {
                    val current = (doc.get("viewerUids") as? List<*>)?.filterIsInstance<String>()?.toSet().orEmpty()
                    if (current != legacyTargetSet) {
                        pendingUpdates.add(
                            doc.reference to mapOf(
                                "viewerUids" to legacyTargetViewers,
                                "updatedAt" to FieldValue.serverTimestamp(),
                            )
                        )
                    }
                }
            }
            if (pendingUpdates.isEmpty()) return
            for (chunk in pendingUpdates.chunked(400)) {
                val batch = db.batch()
                chunk.forEach { (ref, map) -> batch.update(ref, map) }
                batch.commit().await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "tasks")
        }
    }

    override suspend fun unlinkPartner(
        pairId: String,
        partnerUid: String?,
        remainingPartnerUids: List<String>,
    ): Result<Unit> {
        val path = "partnerLinks/$pairId"
        return try {
            val uid = requireUserId()
            val remaining = remainingPartnerUids
                .filter { it.isNotBlank() && it != uid && it != partnerUid }
                .distinct()
                .take(MAX_LINKED_PARTNERS)
            // Update owned self-tasks FIRST so rules' partnerLink existence check stays valid.
            if (!partnerUid.isNullOrBlank()) {
                syncMySelfTasksWithPartners(uid, remaining)
            }

            if (pairId.isNotBlank()) {
                db.collection("partnerLinks").document(pairId).delete().await()
            }
            val userUpdates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (remaining.isEmpty()) {
                userUpdates["partnerUid"] = FieldValue.delete()
                userUpdates["partnerName"] = FieldValue.delete()
            } else {
                userUpdates["partnerUid"] = remaining.first()
            }
            db.collection("users").document(uid).update(userUpdates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    override suspend fun updateReminderSettings(
        enabled: Boolean,
        times: List<String>,
    ): Result<Unit> {
        val uid = currentUidOrNull() ?: return Result.failure(IllegalStateException("Sign-in required."))
        val path = "users/$uid"
        val cleanTimes = times
            .mapNotNull { ReminderTimeHelper.normalize(it) }
            .distinct()
            .sorted()
            .take(ReminderTimeHelper.MAX_REMINDERS)
        val primary = cleanTimes.firstOrNull()?.let { ReminderTimeHelper.parse(it) } ?: (20 to 0)
        return try {
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "reminderEnabled" to enabled,
                        "reminderHour" to primary.first,
                        "reminderMinute" to primary.second,
                        "reminderTimes" to cleanTimes,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun updateDisplayName(
        name: String,
        inviteCode: String,
        activeLinks: List<PartnerLink>,
        allInviteCodes: List<String>,
    ): Result<Unit> {
        val cleanName = name.trim().take(80)
        if (cleanName.isEmpty()) return Result.failure(IllegalArgumentException("Name cannot be empty."))
        val uid = currentUidOrNull() ?: return Result.failure(IllegalStateException("Sign-in required."))
        val path = "users/$uid"
        val codesToUpdate = (allInviteCodes + inviteCode)
            .filter { it.matches(Regex("^[A-Z0-9]{6}$")) }
            .distinct()
        return try {
            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "displayName" to cleanName,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            codesToUpdate.forEach { code ->
                batch.update(
                    db.collection("inviteCodes").document(code),
                    mapOf("ownerName" to cleanName),
                )
            }
            activeLinks.forEach { activeLink ->
                if (activeLink.id.isNotBlank()) {
                    val field = if (activeLink.userAUid == uid) "userAName" else "userBName"
                    batch.update(
                        db.collection("partnerLinks").document(activeLink.id),
                        mapOf(
                            field to cleanName,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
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
        if (cleanName.isEmpty()) return Result.failure(IllegalArgumentException("Name cannot be empty."))
        if (age != null && (age < 5 || age > 120)) {
            return Result.failure(IllegalArgumentException("Enter a valid age (5–120)."))
        }
        val cleanGender = gender?.takeIf { it in setOf("MALE", "FEMALE", "OTHER") }
        val cleanState = state?.trim()?.take(80)?.takeIf { it.isNotEmpty() }
        val cleanDistrict = district?.trim()?.take(80)?.takeIf { it.isNotEmpty() }
        val cleanPhoto = photoBase64?.takeIf { it.isNotBlank() && it.length <= 100_000 }
        val uid = currentUidOrNull() ?: return Result.failure(IllegalStateException("Sign-in required."))
        val path = "users/$uid"
        val codesToUpdate = (allInviteCodes + inviteCode)
            .filter { it.matches(Regex("^[A-Z0-9]{6}$")) }
            .distinct()
        return try {
            val batch = db.batch()
            val userUpdates = mutableMapOf<String, Any>(
                "displayName" to cleanName,
                "profileCompleted" to profileCompleted,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            userUpdates["age"] = age ?: FieldValue.delete()
            userUpdates["gender"] = cleanGender ?: FieldValue.delete()
            userUpdates["state"] = cleanState ?: FieldValue.delete()
            userUpdates["district"] = cleanDistrict ?: FieldValue.delete()
            userUpdates["photoBase64"] = cleanPhoto ?: FieldValue.delete()
            batch.update(db.collection("users").document(uid), userUpdates)

            codesToUpdate.forEach { code ->
                batch.update(
                    db.collection("inviteCodes").document(code),
                    mapOf("ownerName" to cleanName),
                )
            }
            activeLinks.forEach { activeLink ->
                if (activeLink.id.isNotBlank()) {
                    val nameField = if (activeLink.userAUid == uid) "userAName" else "userBName"
                    val photoField = if (activeLink.userAUid == uid) "userAPhotoBase64" else "userBPhotoBase64"
                    batch.update(
                        db.collection("partnerLinks").document(activeLink.id),
                        mapOf(
                            nameField to cleanName,
                            photoField to (cleanPhoto ?: FieldValue.delete()),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun markProfileCompleted(): Result<Unit> {
        val uid = currentUidOrNull() ?: return Result.failure(IllegalStateException("Sign-in required."))
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "profileCompleted" to true,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun syncMyProfileToPartnerLinks(
        myUid: String,
        displayName: String,
        photoBase64: String?,
        activeLinks: List<PartnerLink>,
    ) {
        val cleanName = displayName.trim().take(80)
        if (cleanName.isEmpty() || activeLinks.isEmpty()) return
        val cleanPhoto = photoBase64?.takeIf { it.isNotBlank() && it.length <= 100_000 }
        val toUpdate = activeLinks.filter { link ->
            if (link.id.isBlank()) return@filter false
            val currentName = if (link.userAUid == myUid) link.userAName else link.userBName
            val currentPhoto = link.myPhotoBase64For(myUid)?.takeIf { it.isNotBlank() }
            currentName != cleanName || currentPhoto != cleanPhoto
        }
        if (toUpdate.isEmpty()) return
        try {
            val batch = db.batch()
            toUpdate.forEach { link ->
                val nameField = if (link.userAUid == myUid) "userAName" else "userBName"
                val photoField = if (link.userAUid == myUid) "userAPhotoBase64" else "userBPhotoBase64"
                batch.update(
                    db.collection("partnerLinks").document(link.id),
                    mapOf(
                        nameField to cleanName,
                        photoField to (cleanPhoto ?: FieldValue.delete()),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            batch.commit().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "partnerLinks")
        }
    }

    override suspend fun updateThemePreferences(
        themePreset: String,
        darkModePref: String,
        frostedGlassEnabled: Boolean,
        glassThemeId: String?,
        tabThemesJson: String?,
    ): Result<Unit> {
        val uid = currentUidOrNull() ?: return Result.failure(IllegalStateException("Sign-in required."))
        val path = "users/$uid"
        return try {
            val payload = mutableMapOf<String, Any?>(
                "themePreset" to themePreset,
                "darkModePref" to darkModePref,
                "frostedGlassEnabled" to frostedGlassEnabled,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (glassThemeId != null) {
                payload["glassThemeId"] = glassThemeId.take(48)
            }
            if (tabThemesJson != null) {
                payload["tabThemesJson"] = tabThemesJson.take(3950)
            }
            db.collection("users").document(uid)
                .update(payload)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    override suspend fun saveAiInsight(insight: GeneratedAiInsight): Result<Unit> {
        val uid = currentUidOrNull() ?: return Result.failure(IllegalStateException("Sign-in required."))
        val path = "aiInsights/$uid"
        return try {
            val docRef = db.collection("aiInsights").document(uid)
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "summary" to insight.summary.take(1200),
                        "easyTasks" to insight.easyTasks.take(8),
                        "needsWork" to insight.needsWork.take(8),
                        "tips" to insight.tips.take(8),
                        "completionRate" to insight.completionRate.coerceIn(0, 100),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "summary" to insight.summary.take(1200),
                        "easyTasks" to insight.easyTasks.take(8),
                        "needsWork" to insight.needsWork.take(8),
                        "tips" to insight.tips.take(8),
                        "completionRate" to insight.completionRate.coerceIn(0, 100),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    override suspend fun migrateLocalGuestTasks(
        tasks: List<TaskItem>,
        myName: String,
    ): Result<Int> {
        if (tasks.isEmpty()) return Result.success(0)
        val uid = currentUidOrNull() ?: return Result.failure(IllegalStateException("Sign-in required."))
        val cleanName = myName.trim().ifBlank { "User" }.take(80)
        return try {
            var migratedCount = 0
            // Keep batches comfortably below Firestore's 500-write limit.
            tasks.chunked(350).forEach { chunk ->
                val batch = db.batch()
                var chunkWrites = 0
                chunk.forEach { task ->
                    val cleanTitle = task.title.trim().take(140)
                    if (cleanTitle.isEmpty()) return@forEach
                    val safeCategory = when (task.category) {
                        TaskCategory.WORKOUT.raw -> TaskCategory.WORKOUT.raw
                        TaskCategory.STUDY.raw -> TaskCategory.STUDY.raw
                        else -> TaskCategory.GENERAL.raw
                    }
                    val safeStatus = when (task.status) {
                        TaskStatus.COMPLETED.raw -> TaskStatus.COMPLETED.raw
                        TaskStatus.MISSED.raw -> TaskStatus.MISSED.raw
                        else -> TaskStatus.PENDING.raw
                    }
                    val safeDateKey = if (task.dateKey.matches(Regex("^\\d{4}-\\d{2}-\\d{2}$"))) {
                        task.dateKey
                    } else {
                        DateKeys.today()
                    }
                    val safeVisibility = when (task.visibility) {
                        TaskVisibility.PRIVATE.raw -> TaskVisibility.PRIVATE.raw
                        else -> TaskVisibility.SHARE.raw
                    }
                    val safeReminderType = ReminderType.fromRaw(task.reminderType).raw
                    val safeReminderTime = task.reminderTime?.let { ReminderTimeHelper.normalize(it) }
                    val safeSchedule = task.scheduleType?.let { TaskScheduleType.fromRaw(it)?.raw }
                    val safeReason = if (safeStatus == TaskStatus.MISSED.raw) {
                        task.missedReason?.trim()?.take(160)?.ifBlank { null }
                    } else {
                        null
                    }
                    val docRef = db.collection("tasks").document()
                    val payload = mutableMapOf<String, Any?>(
                        "ownerUid" to uid,
                        "createdByUid" to uid,
                        "createdByName" to cleanName,
                        "viewerUids" to listOf(uid),
                        "sharedWithIds" to emptyList<String>(),
                        "title" to cleanTitle,
                        "notes" to task.notes?.trim()?.take(400)?.ifBlank { null },
                        "category" to safeCategory,
                        "dateKey" to safeDateKey,
                        "status" to safeStatus,
                        "targetMinutes" to task.targetMinutes.coerceIn(0L, 600L).toInt(),
                        "missedReason" to safeReason,
                        "reminderType" to safeReminderType,
                        "reminderTime" to safeReminderTime,
                        "reminderTimes" to task.effectiveReminderTimes(),
                        "reminderRepeatCount" to task.repeatCountInt,
                        "reminderActive" to task.reminderActive,
                        "visibility" to safeVisibility,
                        "scheduleType" to safeSchedule,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                    batch.set(docRef, payload)
                    chunkWrites++
                }
                if (chunkWrites > 0) {
                    batch.commit().await()
                    migratedCount += chunkWrites
                }
            }
            Result.success(migratedCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "tasks")
            Result.failure(e)
        }
    }
}
