package com.mia.sunnyenglish.data.backup

import com.mia.sunnyenglish.data.db.AppDatabase
import com.mia.sunnyenglish.data.db.SessionLogEntity
import com.mia.sunnyenglish.data.db.SpeechAttemptEntity
import com.mia.sunnyenglish.data.db.UserMasteryEntity
import com.mia.sunnyenglish.data.db.UserProfileEntity
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class BackupProfileDto(
    val stage: Int,
    val stars: Int,
    val enSpeed: Float,
    val viSpeed: Float,
    val pauseMs: Long,
    val sleepTimerMinutes: Int,
    val streakDays: Int,
    val lastActiveDate: String,
    val plantedFlowers: Int,
    val unlockedAccessoriesJson: String,
    val equippedAccessoriesJson: String,
    val bgmVolume: Float = 0.15f,
    val useOnlineVoice: Boolean = true,
    val unlockedStickersJson: String = "[]"
)

@Serializable
data class BackupMasteryDto(
    val itemId: String,
    val masteryLevel: Int,
    val nextReviewAt: Long,
    val bestScore: Int,
    val totalAttempts: Int,
    val missCount: Int
)

@Serializable
data class BackupSpeechAttemptDto(
    val itemId: String,
    val timestamp: Long,
    val recognizedText: String,
    val score: Int,
    val passed: Boolean,
    val wavFilePath: String?
)

@Serializable
data class BackupSessionLogDto(
    val dateYmd: String,
    val durationSec: Int,
    val starsEarned: Int,
    val wordsPracticed: Int
)

@Serializable
data class MiaBackupPayload(
    val version: Int = 2,
    val exportedAt: Long = System.currentTimeMillis(),
    val profile: BackupProfileDto,
    val mastery: List<BackupMasteryDto>,
    val speechAttempts: List<BackupSpeechAttemptDto>,
    val sessionLogs: List<BackupSessionLogDto>
)

/**
 * Exports and imports MiA's 6-year learning progress as JSON (mia_progress_backup.json).
 */
class BackupManager(private val db: AppDatabase) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    suspend fun exportToJson(): String {
        val profile = db.userProfileDao().getProfile() ?: UserProfileEntity()
        val mastery = db.userMasteryDao().getAll()
        val attempts = db.speechAttemptDao().getAll()
        val logs = db.sessionLogDao().getAll()

        val payload = MiaBackupPayload(
            profile = BackupProfileDto(
                stage = profile.stage,
                stars = profile.stars,
                enSpeed = profile.enSpeed,
                viSpeed = profile.viSpeed,
                pauseMs = profile.pauseMs,
                sleepTimerMinutes = profile.sleepTimerMinutes,
                streakDays = profile.streakDays,
                lastActiveDate = profile.lastActiveDate,
                plantedFlowers = profile.plantedFlowers,
                unlockedAccessoriesJson = profile.unlockedAccessoriesJson,
                equippedAccessoriesJson = profile.equippedAccessoriesJson,
                bgmVolume = profile.bgmVolume,
                useOnlineVoice = profile.useOnlineVoice,
                unlockedStickersJson = profile.unlockedStickersJson
            ),
            mastery = mastery.map {
                BackupMasteryDto(
                    itemId = it.itemId,
                    masteryLevel = it.masteryLevel,
                    nextReviewAt = it.nextReviewAt,
                    bestScore = it.bestScore,
                    totalAttempts = it.totalAttempts,
                    missCount = it.missCount
                )
            },
            speechAttempts = attempts.map {
                BackupSpeechAttemptDto(
                    itemId = it.itemId,
                    timestamp = it.timestamp,
                    recognizedText = it.recognizedText,
                    score = it.score,
                    passed = it.passed,
                    wavFilePath = it.wavFilePath
                )
            },
            sessionLogs = logs.map {
                BackupSessionLogDto(
                    dateYmd = it.dateYmd,
                    durationSec = it.durationSec,
                    starsEarned = it.starsEarned,
                    wordsPracticed = it.wordsPracticed
                )
            }
        )
        return json.encodeToString(payload)
    }

    suspend fun importFromJson(rawJson: String) {
        val payload = json.decodeFromString(MiaBackupPayload.serializer(), rawJson)
        val p = payload.profile
        db.userProfileDao().upsert(
            UserProfileEntity(
                id = 1,
                stage = p.stage,
                stars = p.stars,
                enSpeed = p.enSpeed,
                viSpeed = p.viSpeed,
                pauseMs = p.pauseMs,
                sleepTimerMinutes = p.sleepTimerMinutes,
                streakDays = p.streakDays,
                lastActiveDate = p.lastActiveDate,
                plantedFlowers = p.plantedFlowers,
                unlockedAccessoriesJson = p.unlockedAccessoriesJson,
                equippedAccessoriesJson = p.equippedAccessoriesJson,
                bgmVolume = p.bgmVolume,
                useOnlineVoice = p.useOnlineVoice,
                unlockedStickersJson = p.unlockedStickersJson
            )
        )
        db.userMasteryDao().clearAll()
        db.userMasteryDao().upsertAll(
            payload.mastery.map {
                UserMasteryEntity(
                    itemId = it.itemId,
                    masteryLevel = it.masteryLevel,
                    nextReviewAt = it.nextReviewAt,
                    bestScore = it.bestScore,
                    totalAttempts = it.totalAttempts,
                    missCount = it.missCount
                )
            }
        )
        db.speechAttemptDao().clearAll()
        db.speechAttemptDao().insertAll(
            payload.speechAttempts.map {
                SpeechAttemptEntity(
                    itemId = it.itemId,
                    timestamp = it.timestamp,
                    recognizedText = it.recognizedText,
                    score = it.score,
                    passed = it.passed,
                    wavFilePath = it.wavFilePath
                )
            }
        )
        db.sessionLogDao().clearAll()
        db.sessionLogDao().upsertAll(
            payload.sessionLogs.map {
                SessionLogEntity(
                    dateYmd = it.dateYmd,
                    durationSec = it.durationSec,
                    starsEarned = it.starsEarned,
                    wordsPracticed = it.wordsPracticed
                )
            }
        )
    }
}
