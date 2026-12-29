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
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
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

    override suspend fun ensureUserProfile(): Result<UserProfile> {
        val uid = currentUidOrNull() ?: return Result.failure(IllegalStateException("Sign-in required."))
        val path = "users/$uid"
        return try {
            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            if (snap.exists()) {
                val existing = snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (existing != null && existing.inviteCode.matches(Regex("^[A-Z0-9]{6}$"))) {
                    return Result.success(existing)
                }
            }

            val firebaseUser = auth.currentUser
            val displayName = firebaseUser?.displayName?.trim().orEmpty()
                .ifBlank { firebaseUser?.email?.substringBefore("@").orEmpty() }
                .ifBlank { "Sankalp User" }
                .take(80)
            val email = firebaseUser?.email?.trim()?.take(200)
            val photoUrl = firebaseUser?.photoUrl?.toString()?.take(500)

            var chosenCode = generateRandomCode()
            for (attempt in 0 until 5) {
                val codeRef = db.collection("inviteCodes").document(chosenCode)
                val codeSnap = codeRef.get().await()
                if (!codeSnap.exists()) break
                chosenCode = generateRandomCode()
            }

            val batch = db.batch()
            val codeRef = db.collection("inviteCodes").document(chosenCode)
            batch.set(
                codeRef,
                mapOf(
                    "code" to chosenCode,
                    "ownerUid" to uid,
                    "ownerName" to displayName,
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            )

            val defaultTimes = listOf("12:00", "20:00")
            val profileMap = mutableMapOf<String, Any?>(
                "userId" to uid,
                "displayName" to displayName,
                "email" to email,
                "photoUrl" to photoUrl,
                "profileCompleted" to false,
                "inviteCode" to chosenCode,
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
                inviteCode = chosenCode,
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
    ): Result<Unit> {
        val cleanTitle = title.trim().take(140)
        if (cleanTitle.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter a task name."))
        }
        val cleanNotes = notes.trim().take(400)
        val cleanName = myName.trim().ifBlank { "User" }.take(80)
        val safeMinutes = targetMinutes.coerceIn(0, 600)
        val cleanReminderTime = reminderTime?.let { ReminderTimeHelper.normalize(it) }
        var docPath = "tasks"
        return try {
            val uid = requireUserId()
            val viewerUids = (listOf(uid) + partnerUids.filter { it.isNotBlank() && it != uid })
                .distinct()
                .take(MAX_TASK_VIEWERS)
            val docRef = db.collection("tasks").document()
            docPath = docRef.path
            val payload = mutableMapOf<String, Any?>(
                "ownerUid" to uid,
                "createdByUid" to uid,
                "createdByName" to cleanName,
                "viewerUids" to viewerUids,
                "title" to cleanTitle,
                "notes" to cleanNotes.ifBlank { null },
                "category" to category.raw,
                "dateKey" to dateKey,
                "status" to TaskStatus.PENDING.raw,
                "targetMinutes" to safeMinutes,
                "reminderType" to reminderType.raw,
                "reminderTime" to cleanReminderTime,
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

    override suspend fun updateTask(
        taskId: String,
        title: String,
        notes: String,
        category: TaskCategory,
        dateKey: String,
        targetMinutes: Int,
        reminderType: ReminderType,
        reminderTime: String?,
    ): Result<Unit> {
        if (taskId.isBlank()) return Result.failure(IllegalArgumentException("Invalid task ID."))
        val cleanTitle = title.trim().take(140)
        if (cleanTitle.isEmpty()) {
            return Result.failure(IllegalArgumentException("Enter a task name."))
        }
        val cleanNotes = notes.trim().take(400)
        val safeMinutes = targetMinutes.coerceIn(0, 600)
        val cleanReminderTime = reminderTime?.let { ReminderTimeHelper.normalize(it) }
        val path = "tasks/$taskId"
        return try {
            requireUserId()
            val updates = mapOf<String, Any>(
                "title" to cleanTitle,
                "notes" to (cleanNotes.ifBlank { null } ?: FieldValue.delete()),
                "category" to category.raw,
                "dateKey" to dateKey,
                "targetMinutes" to safeMinutes,
                "reminderType" to reminderType.raw,
                "reminderTime" to (cleanReminderTime ?: FieldValue.delete()),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection("tasks").document(taskId).update(updates).await()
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
            val payload = mutableMapOf<String, Any?>(
                "ownerUid" to partnerUid,
                "createdByUid" to uid,
                "createdByName" to cleanName,
                "viewerUids" to listOf(partnerUid, uid),
                "title" to cleanTitle,
                "notes" to cleanNotes.ifBlank { null },
                "category" to category.raw,
                "dateKey" to dateKey,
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
            db.collection("tasks").document(taskId)
                .update(
                    mapOf(
                        "status" to status.raw,
                        "missedReason" to (cleanReason ?: FieldValue.delete()),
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

    override suspend fun linkPartnerByCode(
        rawCode: String,
        myName: String,
        existingPartnerUids: List<String>,
    ): Result<String> {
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
            val partnerUid = codeDoc.ownerUid
            val partnerName = codeDoc.ownerName.ifBlank { "Partner" }.take(80)

            if (partnerUid == uid) {
                return Result.failure(IllegalArgumentException("You can't link your own invite code."))
            }

            val allPartners = (existingPartnerUids.filter { it.isNotBlank() && it != uid } + partnerUid).distinct()
            if (allPartners.size > MAX_LINKED_PARTNERS) {
                return Result.failure(IllegalArgumentException("You can link up to $MAX_LINKED_PARTNERS partners."))
            }

            val cleanMyName = myName.trim().ifBlank { "Sankalp User" }.take(80)
            val pairId = DateKeys.pairDocId(uid, partnerUid)
            val userAUid = if (uid < partnerUid) uid else partnerUid
            val userAName = if (uid < partnerUid) cleanMyName else partnerName
            val userBUid = if (uid < partnerUid) partnerUid else uid
            val userBName = if (uid < partnerUid) partnerName else cleanMyName

            val linkRef = db.collection("partnerLinks").document(pairId)
            val existingLink = linkRef.get().await()
            val batch = db.batch()
            if (!existingLink.exists()) {
                batch.set(
                    linkRef,
                    mapOf(
                        "memberUids" to listOf(userAUid, userBUid),
                        "userAUid" to userAUid,
                        "userAName" to userAName,
                        "userBUid" to userBUid,
                        "userBName" to userBName,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "partnerUid" to partnerUid,
                    "partnerName" to partnerName,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.commit().await()

            // Share existing owned self-tasks with ALL linked partners (pairwise isolated).
            syncMySelfTasksWithPartners(uid, allPartners)
            Result.success(partnerName)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, codePath)
            Result.failure(e)
        }
    }

    /**
     * Generates a brand-new unique 6-char invite code so the user can share different codes
     * with different partners without breaking existing partnerLinks (which are keyed by UID).
     */
    override suspend fun regenerateInviteCode(oldCode: String, displayName: String): Result<String> {
        val uid = currentUidOrNull() ?: return Result.failure(IllegalStateException("Sign-in required."))
        val cleanName = displayName.trim().ifBlank { "Sankalp User" }.take(80)
        val path = "users/$uid"
        return try {
            var newCode = generateRandomCode()
            for (attempt in 0 until 6) {
                val snap = db.collection("inviteCodes").document(newCode).get().await()
                if (!snap.exists() && newCode != oldCode) break
                newCode = generateRandomCode()
            }
            val batch = db.batch()
            batch.set(
                db.collection("inviteCodes").document(newCode),
                mapOf(
                    "code" to newCode,
                    "ownerUid" to uid,
                    "ownerName" to cleanName,
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            )
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "inviteCode" to newCode,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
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
     * Keeps viewerUids of the user's OWN self-created tasks in sync with all linked partners.
     * Tasks sent BY a partner (createdByUid != myUid) are never exposed to other partners.
     */
    override suspend fun syncMySelfTasksWithPartners(myUid: String, partnerUids: List<String>) {
        val targetViewers = (listOf(myUid) + partnerUids.filter { it.isNotBlank() && it != myUid })
            .distinct()
            .take(MAX_TASK_VIEWERS)
        val targetSet = targetViewers.toSet()
        try {
            val snap = db.collection("tasks")
                .whereArrayContains("viewerUids", myUid)
                .get()
                .await()
            val toUpdate = snap.documents.filter { doc ->
                val owner = doc.getString("ownerUid")
                val creator = doc.getString("createdByUid")
                if (owner != myUid || creator != myUid) return@filter false
                val current = (doc.get("viewerUids") as? List<*>)?.filterIsInstance<String>()?.toSet().orEmpty()
                current != targetSet
            }
            if (toUpdate.isEmpty()) return
            for (chunk in toUpdate.chunked(400)) {
                val batch = db.batch()
                chunk.forEach { doc ->
                    batch.update(
                        doc.reference,
                        mapOf(
                            "viewerUids" to targetViewers,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    )
                }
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

    override suspend fun updateDisplayName(name: String, inviteCode: String, activeLinks: List<PartnerLink>): Result<Unit> {
        val cleanName = name.trim().take(80)
        if (cleanName.isEmpty()) return Result.failure(IllegalArgumentException("Name cannot be empty."))
        val uid = currentUidOrNull() ?: return Result.failure(IllegalStateException("Sign-in required."))
        val path = "users/$uid"
        return try {
            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "displayName" to cleanName,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            )
            if (inviteCode.matches(Regex("^[A-Z0-9]{6}$"))) {
                batch.update(
                    db.collection("inviteCodes").document(inviteCode),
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
    ): Result<Unit> {
        val cleanName = displayName.trim().take(80)
        if (cleanName.isEmpty()) return Result.failure(IllegalArgumentException("Name cannot be empty."))
        if (age != null && (age < 5 || age > 120)) {
            return Result.failure(IllegalArgumentException("Enter a valid age (5–120)."))
        }
        val cleanGender = gender?.takeIf { it in setOf("MALE", "FEMALE", "OTHER") }
        val cleanPhoto = photoBase64?.takeIf { it.isNotBlank() && it.length <= 100_000 }
        val uid = currentUidOrNull() ?: return Result.failure(IllegalStateException("Sign-in required."))
        val path = "users/$uid"
        return try {
            val batch = db.batch()
            val userUpdates = mutableMapOf<String, Any>(
                "displayName" to cleanName,
                "profileCompleted" to profileCompleted,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            userUpdates["age"] = age ?: FieldValue.delete()
            userUpdates["gender"] = cleanGender ?: FieldValue.delete()
            userUpdates["photoBase64"] = cleanPhoto ?: FieldValue.delete()
            batch.update(db.collection("users").document(uid), userUpdates)

            if (inviteCode.matches(Regex("^[A-Z0-9]{6}$"))) {
                batch.update(
                    db.collection("inviteCodes").document(inviteCode),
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
    ): Result<Unit> {
        val uid = currentUidOrNull() ?: return Result.failure(IllegalStateException("Sign-in required."))
        val path = "users/$uid"
        return try {
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "themePreset" to themePreset,
                        "darkModePref" to darkModePref,
                        "frostedGlassEnabled" to frostedGlassEnabled,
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
}
