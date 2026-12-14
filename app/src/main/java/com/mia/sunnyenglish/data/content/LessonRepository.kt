package com.mia.sunnyenglish.data.content

import android.content.Context
import com.mia.sunnyenglish.data.db.AppDatabase
import com.mia.sunnyenglish.data.db.SessionLogEntity
import com.mia.sunnyenglish.data.db.UserMasteryEntity
import com.mia.sunnyenglish.data.db.UserProfileEntity
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import kotlin.math.min

@Serializable
data class TopicInfo(
    val id: String,
    val titleVi: String,
    val titleEn: String,
    val iconEmoji: String,
    val bgColor: String
)

@Serializable
data class LessonItem(
    val id: String,
    val topicId: String,
    val en: String,
    val vi: String,
    val phonics: String,
    val sentence: String,
    val bgColor: String,
    val iconEmoji: String,
    val audioEn: String,
    val localImage: String = ""
) {
    val audioSentence: String
        get() = "audio/en/${id}_sent.ogg"
}

@Serializable
data class LessonsCatalog(
    val topics: List<TopicInfo>,
    val items: List<LessonItem>
)

/**
 * Loads the 130-word offline catalog from assets/lessons.json and manages SRS review scheduling.
 */
class LessonRepository(
    private val context: Context,
    private val db: AppDatabase
) {
    private val json = Json { ignoreUnknownKeys = true }

    val catalog: LessonsCatalog by lazy {
        val raw = context.assets.open("lessons.json").bufferedReader().use { it.readText() }
        json.decodeFromString(LessonsCatalog.serializer(), raw)
    }

    val topics: List<TopicInfo> get() = catalog.topics
    val items: List<LessonItem> get() = catalog.items

    fun itemsForTopic(topicId: String): List<LessonItem> =
        items.filter { it.topicId == topicId }

    fun findItem(itemId: String): LessonItem? =
        items.firstOrNull { it.id == itemId }

    /**
     * Ensures UserProfile row exists and updates daily streak on app launch.
     */
    suspend fun ensureProfileInitialized(): UserProfileEntity {
        val dao = db.userProfileDao()
        val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        val existing = dao.getProfile()
        if (existing == null) {
            val initial = UserProfileEntity(
                id = 1,
                stage = 1,
                stars = 5,
                enSpeed = 1.0f,
                viSpeed = 1.0f,
                pauseMs = 750L,
                sleepTimerMinutes = 20,
                streakDays = 1,
                lastActiveDate = today,
                plantedFlowers = 0,
                unlockedAccessoriesJson = "[\"bow_pink\"]",
                equippedAccessoriesJson = "[\"bow_pink\"]"
            )
            dao.upsert(initial)
            return initial
        }

        if (existing.lastActiveDate != today) {
            val yesterday = LocalDate.now().minusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE)
            val newStreak = if (existing.lastActiveDate == yesterday) existing.streakDays + 1 else 1
            val updated = existing.copy(streakDays = newStreak, lastActiveDate = today)
            dao.upsert(updated)
            return updated
        }
        return existing
    }

    /**
     * Returns an SRS-prioritized queue of items for Quiz or Speak mode.
     * Priority: due items -> unseen items -> remaining items shuffled.
     */
    suspend fun buildSrsQueue(limit: Int = 20): List<LessonItem> {
        val now = System.currentTimeMillis()
        val allMastery = db.userMasteryDao().getAll().associateBy { it.itemId }

        val dueItems = items.filter { item ->
            val m = allMastery[item.id]
            m != null && m.nextReviewAt <= now
        }.sortedBy { allMastery[it.id]?.nextReviewAt ?: 0L }

        val unseenItems = items.filter { item ->
            allMastery[item.id] == null
        }.shuffled()

        val otherItems = items.filter { item ->
            val m = allMastery[item.id]
            m != null && m.nextReviewAt > now
        }.shuffled()

        return (dueItems + unseenItems + otherItems).distinctBy { it.id }.take(limit)
    }

    /**
     * Records a practice result and updates Spaced Repetition System (SRS) interval.
     */
    suspend fun recordPracticeResult(
        itemId: String,
        passed: Boolean,
        score: Int,
        starsAwarded: Int
    ) {
        val now = System.currentTimeMillis()
        val masteryDao = db.userMasteryDao()
        val current = masteryDao.getById(itemId) ?: UserMasteryEntity(itemId = itemId)

        val newLevel = if (passed) {
            min(5, current.masteryLevel + 1)
        } else {
            (current.masteryLevel - 1).coerceAtLeast(0)
        }

        val intervalHours = when (newLevel) {
            0 -> 1L
            1 -> 12L
            2 -> 24L
            3 -> 72L
            4 -> 168L
            else -> 336L
        }

        val updatedMastery = current.copy(
            masteryLevel = newLevel,
            nextReviewAt = now + intervalHours * 3600_000L,
            bestScore = maxOf(current.bestScore, score),
            totalAttempts = current.totalAttempts + 1,
            missCount = if (passed) current.missCount else current.missCount + 1
        )
        masteryDao.upsert(updatedMastery)

        if (starsAwarded > 0) {
            db.userProfileDao().addStars(starsAwarded)
        }

        val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        val sessionDao = db.sessionLogDao()
        val log = sessionDao.getByDate(today) ?: SessionLogEntity(dateYmd = today)
        sessionDao.upsert(
            log.copy(
                starsEarned = log.starsEarned + starsAwarded,
                wordsPracticed = log.wordsPracticed + 1
            )
        )
    }

    suspend fun addSessionDurationSeconds(deltaSec: Int) {
        if (deltaSec <= 0) return
        val today = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        val sessionDao = db.sessionLogDao()
        val log = sessionDao.getByDate(today) ?: SessionLogEntity(dateYmd = today)
        sessionDao.upsert(log.copy(durationSec = log.durationSec + deltaSec))
    }
}
