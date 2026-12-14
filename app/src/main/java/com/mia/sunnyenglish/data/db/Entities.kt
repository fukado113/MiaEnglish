package com.mia.sunnyenglish.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val stage: Int = 1,
    val stars: Int = 0,
    val enSpeed: Float = 1.0f,
    val viSpeed: Float = 1.0f,
    val pauseMs: Long = 750L,
    val sleepTimerMinutes: Int = 20,
    val streakDays: Int = 1,
    val lastActiveDate: String = "",
    val plantedFlowers: Int = 0,
    val unlockedAccessoriesJson: String = "[\"bow_pink\"]",
    val equippedAccessoriesJson: String = "[\"bow_pink\"]",
    val bgmVolume: Float = 0.15f,
    val useOnlineVoice: Boolean = true,
    val unlockedStickersJson: String = "[]"
)

@Entity(tableName = "user_mastery")
data class UserMasteryEntity(
    @PrimaryKey val itemId: String,
    val masteryLevel: Int = 0,
    val nextReviewAt: Long = 0L,
    val bestScore: Int = 0,
    val totalAttempts: Int = 0,
    val missCount: Int = 0
)

@Entity(tableName = "speech_attempts")
data class SpeechAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val itemId: String,
    val timestamp: Long,
    val recognizedText: String,
    val score: Int,
    val passed: Boolean,
    val wavFilePath: String?
)

@Entity(tableName = "session_logs")
data class SessionLogEntity(
    @PrimaryKey val dateYmd: String,
    val durationSec: Int = 0,
    val starsEarned: Int = 0,
    val wordsPracticed: Int = 0
)
