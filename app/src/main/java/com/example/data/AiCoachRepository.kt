package com.example.data

import android.util.Log
import com.example.i18n.AppLanguage
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiCoachRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class GeneratedAiInsight(
    val summary: String,
    val easyTasks: List<String>,
    val needsWork: List<String>,
    val tips: List<String>,
    val completionRate: Int,
)

class AiCoachRepository {
    private val insightSchema = Schema.obj(
        properties = mapOf(
            "summary" to Schema.string(description = "2 sentence encouraging overall summary in Hindi Devanagari"),
            "easyTasks" to Schema.array(
                items = Schema.string(),
                description = "2 to 4 short bullet items in Hindi describing tasks or categories completed easily"
            ),
            "needsWork" to Schema.array(
                items = Schema.string(),
                description = "2 to 4 short bullet items in Hindi describing tasks or categories needing improvement"
            ),
            "tips" to Schema.array(
                items = Schema.string(),
                description = "3 practical, specific action tips in Hindi Devanagari"
            ),
        )
    )

    private val coachSystemInstruction = content {
        text(
            "You are an encouraging, concise, practical productivity coach. " +
                "Always reply strictly in the exact language requested in the prompt (Hindi Devanagari or English)."
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = insightSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = coachSystemInstruction,
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = coachSystemInstruction,
        )
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(block: suspend (GenerativeModel) -> T): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; failing over to flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun generateSmartSuggestions(
        recentTasks: List<TaskItem>,
        overallPercent: Int,
        categoryStats: List<CategoryProgressStats>,
        topMissedReasons: List<MissedReasonStat> = emptyList(),
        language: AppLanguage = AppLanguage.ENGLISH,
    ): Result<GeneratedAiInsight> {
        return try {
            val isEn = language == AppLanguage.ENGLISH
            val completedByTitle = recentTasks
                .filter { it.parsedStatus == TaskStatus.COMPLETED }
                .groupingBy { it.title.trim() }
                .eachCount()
                .entries
                .sortedByDescending { it.value }
                .take(8)
                .joinToString(", ") {
                    if (isEn) "${it.key} (done ${it.value}x)" else "${it.key} (${it.value} बार पूरा)"
                }
                .ifBlank { if (isEn) "No completed tasks yet" else "अभी कोई पूरा टास्क नहीं" }

            val missedByTitle = recentTasks
                .filter { it.parsedStatus == TaskStatus.MISSED || it.parsedStatus == TaskStatus.PENDING }
                .groupingBy { it.title.trim() }
                .eachCount()
                .entries
                .sortedByDescending { it.value }
                .take(8)
                .joinToString(", ") {
                    if (isEn) "${it.key} (missed/pending ${it.value}x)" else "${it.key} (${it.value} बार छूटा/बाकी)"
                }
                .ifBlank { if (isEn) "No pending or missed tasks" else "कोई अधूरा टास्क नहीं" }

            val reasonSummary = topMissedReasons
                .joinToString(", ") { "${it.reason} (${it.count}x)" }
                .ifBlank { if (isEn) "No missed reasons logged yet" else "अभी छूटे हुए टास्क का कोई कारण दर्ज नहीं है" }

            val taskReasonExamples = recentTasks
                .filter { it.parsedStatus == TaskStatus.MISSED && !it.missedReason.isNullOrBlank() }
                .groupingBy { "${it.title.trim()} [${it.parsedCategory.name}] — ${it.missedReason!!.trim()}" }
                .eachCount()
                .entries
                .sortedByDescending { it.value }
                .take(8)
                .joinToString("; ") { "${it.key} (${it.value}x)" }
                .ifBlank { if (isEn) "None" else "कोई नहीं" }

            val catSummary = categoryStats.joinToString(" | ") { stat ->
                if (isEn) {
                    "${stat.category.name}: ${stat.percent}% (${stat.completed}/${stat.total} done, ${stat.missed} missed, ${stat.totalMinutesCompleted} min)"
                } else {
                    "${stat.category.labelHi}: ${stat.percent}% (${stat.completed}/${stat.total} पूरा, ${stat.missed} छूटा, ${stat.totalMinutesCompleted} मिनट)"
                }
            }

            val prompt = if (isEn) {
                """
                    Respond strictly in clear, encouraging English.
                    My last 21 days of task tracking data:
                    - Overall completion rate: $overallPercent%
                    - Total tasks logged: ${recentTasks.size}
                    - Category breakdown: $catSummary
                    - Consistently completed tasks: $completedByTitle
                    - Missed or pending tasks: $missedByTitle
                    - Top reasons for missed tasks: $reasonSummary
                    - Specific task & missed reason logs: $taskReasonExamples

                    Provide JSON matching the schema:
                    1. summary: 2 concise encouraging sentences acknowledging patterns from missed reasons if present.
                    2. easyTasks: 2-4 tasks or areas going smoothly.
                    3. needsWork: 2-4 tasks or areas needing improvement (mention specific recurring missed reasons).
                    4. tips: 3 practical, immediately actionable tips tailored to the logged missed reasons (e.g., rescheduling heavy workouts or study blocks if tired or busy).
                """.trimIndent()
            } else {
                """
                    केवल शुद्ध हिंदी (देवनागरी) में स्पष्ट और प्रेरणादायक उत्तर दें।
                    पिछले 21 दिनों का मेरा टास्क विश्लेषण:
                    - कुल कंप्लीशन रेट: $overallPercent%
                    - कुल टास्क रिकॉर्ड: ${recentTasks.size}
                    - कैटेगरी अनुसार प्रोग्रेस: $catSummary
                    - सबसे आसानी से पूरे हुए टास्क: $completedByTitle
                    - जो टास्क छूट रहे हैं या बाकी हैं: $missedByTitle
                    - टास्क छूटने के प्रमुख कारण: $reasonSummary
                    - किस टास्क को किस कारण से छोड़ा गया: $taskReasonExamples

                    कृपया बताएं:
                    1. summary: 2 वाक्यों का सटीक और प्रेरणादायक सारांश (छूटने के मुख्य कारणों को ध्यान में रखते हुए)।
                    2. easyTasks: कौन से टास्क या कैटेगरी आसानी से पूरे हो रहे हैं।
                    3. needsWork: कहाँ सुधार की ज़रूरत है (बार-बार आने वाले कारणों का ज़िक्र करें)।
                    4. tips: दर्ज किए गए कारणों के आधार पर कल से तुरंत अपनाने लायक 3 व्यावहारिक सुझाव (जैसे थकान या व्यस्तता होने पर वर्कआउट/स्टडी का समय बदलना)।
                """.trimIndent()
            }

            val jsonString = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    buffer.append(chunk.text.orEmpty())
                }
                buffer.toString()
            }

            if (jsonString.isBlank()) {
                val msg = if (isEn) "AI returned an empty response. Please try again."
                else "AI से खाली उत्तर मिला। कृपया पुनः प्रयास करें।"
                return Result.failure(IllegalStateException(msg))
            }

            val json = JSONObject(jsonString)
            val summary = json.optString("summary").trim().take(1200)
            val easyTasks = json.optJSONArray("easyTasks").toStringList(limit = 6)
            val needsWork = json.optJSONArray("needsWork").toStringList(limit = 6)
            val tips = json.optJSONArray("tips").toStringList(limit = 6)

            if (summary.isBlank()) {
                val msg = if (isEn) "Couldn't read AI suggestions." else "AI सुझाव पढ़ने में समस्या आई।"
                return Result.failure(IllegalStateException(msg))
            }

            Result.success(
                GeneratedAiInsight(
                    summary = summary,
                    easyTasks = easyTasks,
                    needsWork = needsWork,
                    tips = tips,
                    completionRate = overallPercent.coerceIn(0, 100),
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI suggestion generation timed out", e)
            val timeoutMsg = if (language == AppLanguage.ENGLISH) {
                "AI suggestions took too long. Please try again."
            } else {
                "AI सुझाव तैयार करने में अधिक समय लगा। कृपया पुनः प्रयास करें।"
            }
            Result.failure(IllegalStateException(timeoutMsg))
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            Log.e(TAG, "AI suggestion generation failed", t)
            Result.failure(t)
        }
    }

    private val iconSchema = Schema.obj(
        properties = mapOf(
            "emoji" to Schema.string(description = "A single Unicode emoji that best represents this task"),
        )
    )

    private val iconModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = iconSchema
                maxOutputTokens = 64
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
            systemInstruction = content {
                text("Return strictly one single relevant Unicode emoji for the given daily task (English or Hindi/Hinglish).")
            },
        )
    }

    suspend fun suggestTaskIcon(title: String): String? {
        val clean = title.trim().take(120)
        if (clean.isEmpty()) return null
        return try {
            val response = withTimeout(10_000L) {
                iconModel.generateContent("Pick the single best emoji for this task: \"$clean\"")
            }
            val raw = response.text?.trim().orEmpty()
            if (raw.isEmpty()) return null
            val emoji = JSONObject(raw).optString("emoji").trim()
            if (emoji.isNotEmpty() && emoji.length <= 12 && emoji.none { it.isLetterOrDigit() }) {
                emoji
            } else {
                null
            }
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            Log.w(TAG, "Optional AI task icon suggestion skipped", t)
            null
        }
    }

    private fun org.json.JSONArray?.toStringList(limit: Int): List<String> {
        if (this == null) return emptyList()
        val result = mutableListOf<String>()
        for (i in 0 until length()) {
            val value = optString(i).trim()
            if (value.isNotEmpty() && result.size < limit) {
                result.add(value.take(220))
            }
        }
        return result
    }
}
