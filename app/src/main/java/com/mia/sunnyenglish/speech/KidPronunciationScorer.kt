package com.mia.sunnyenglish.speech

import com.mia.sunnyenglish.domain.AgeStage
import kotlin.math.max

enum class GradeOutcome {
    GREAT,
    TRY_AGAIN,
    EFFORT_STAR
}

data class GradeResult(
    val score: Int,
    val passed: Boolean,
    val outcome: GradeOutcome
)

/**
 * Child-friendly pronunciation scorer supporting 3 developmental stages
 * and the Effort Star rule (never discourages the child).
 */
object KidPronunciationScorer {

    fun normalizeForStage(raw: String, stage: AgeStage): String {
        val cleaned = raw.lowercase()
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

        if (stage != AgeStage.STAGE_4_5) return cleaned

        return cleaned.split(" ")
            .filter { it.isNotEmpty() }
            .joinToString(" ") { word ->
                var w = word.replace("th", "t")
                if (w.length > 3 && w.last() in charArrayOf('s', 't', 'd', 'k', 'p')) {
                    w = w.dropLast(1)
                }
                w
            }
    }

    fun computeSimilarityPercent(target: String, recognized: String, stage: AgeStage): Int {
        val normTarget = normalizeForStage(target, stage)
        val normRec = normalizeForStage(recognized, stage)
        if (normTarget.isEmpty() || normRec.isEmpty()) return 0

        if (normRec == normTarget || normRec.contains(normTarget)) {
            return 100
        }

        val dist = levenshtein(normTarget, normRec)
        val maxLen = max(normTarget.length, normRec.length)
        return (((maxLen - dist).toFloat() / maxLen) * 100f).toInt().coerceIn(0, 100)
    }

    fun evaluate(
        target: String,
        recognized: String,
        stage: AgeStage,
        consecutiveMissesOnWord: Int
    ): GradeResult {
        val score = computeSimilarityPercent(target, recognized, stage)
        val passed = score >= stage.passThreshold
        val outcome = when {
            passed -> GradeOutcome.GREAT
            consecutiveMissesOnWord >= 1 -> GradeOutcome.EFFORT_STAR
            else -> GradeOutcome.TRY_AGAIN
        }
        return GradeResult(score = score, passed = passed, outcome = outcome)
    }

    fun levenshtein(a: String, b: String): Int {
        val m = a.length
        val n = b.length
        val dp = Array(m + 1) { IntArray(n + 1) }
        for (i in 0..m) dp[i][0] = i
        for (j in 0..n) dp[0][j] = j
        for (i in 1..m) {
            for (j in 1..n) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[i][j] = minOf(
                    dp[i - 1][j] + 1,
                    dp[i][j - 1] + 1,
                    dp[i - 1][j - 1] + cost
                )
            }
        }
        return dp[m][n]
    }
}
