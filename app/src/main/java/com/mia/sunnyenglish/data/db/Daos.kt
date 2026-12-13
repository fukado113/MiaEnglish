package com.mia.sunnyenglish.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1")
    suspend fun getProfile(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: UserProfileEntity)

    @Query("UPDATE user_profile SET stars = stars + :delta WHERE id = 1")
    suspend fun addStars(delta: Int)
}

@Dao
interface UserMasteryDao {
    @Query("SELECT * FROM user_mastery")
    fun observeAll(): Flow<List<UserMasteryEntity>>

    @Query("SELECT * FROM user_mastery")
    suspend fun getAll(): List<UserMasteryEntity>

    @Query("SELECT * FROM user_mastery WHERE itemId = :itemId")
    suspend fun getById(itemId: String): UserMasteryEntity?

    @Query("SELECT * FROM user_mastery WHERE nextReviewAt <= :nowMs ORDER BY nextReviewAt ASC")
    suspend fun getDueForReview(nowMs: Long): List<UserMasteryEntity>

    @Query("SELECT COUNT(*) FROM user_mastery WHERE masteryLevel >= 1")
    fun observeFamiliarCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(mastery: UserMasteryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<UserMasteryEntity>)

    @Query("DELETE FROM user_mastery")
    suspend fun clearAll()
}

@Dao
interface SpeechAttemptDao {
    @Query("SELECT * FROM speech_attempts ORDER BY timestamp DESC LIMIT :limit")
    fun observeRecent(limit: Int = 30): Flow<List<SpeechAttemptEntity>>

    @Query("SELECT * FROM speech_attempts ORDER BY timestamp DESC")
    suspend fun getAll(): List<SpeechAttemptEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(attempt: SpeechAttemptEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(attempts: List<SpeechAttemptEntity>)

    @Query("DELETE FROM speech_attempts")
    suspend fun clearAll()
}

@Dao
interface SessionLogDao {
    @Query("SELECT * FROM session_logs WHERE dateYmd = :dateYmd")
    fun observeByDate(dateYmd: String): Flow<SessionLogEntity?>

    @Query("SELECT * FROM session_logs WHERE dateYmd = :dateYmd")
    suspend fun getByDate(dateYmd: String): SessionLogEntity?

    @Query("SELECT * FROM session_logs ORDER BY dateYmd DESC")
    suspend fun getAll(): List<SessionLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(log: SessionLogEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(logs: List<SessionLogEntity>)

    @Query("DELETE FROM session_logs")
    suspend fun clearAll()
}
