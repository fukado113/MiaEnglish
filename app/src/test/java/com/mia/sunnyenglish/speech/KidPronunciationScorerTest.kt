package com.mia.sunnyenglish.speech

import com.mia.sunnyenglish.domain.AgeStage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KidPronunciationScorerTest {

    @Test
    fun `stage 4-5 normalizes th to t and strips swallowed final consonants`() {
        val norm = KidPronunciationScorer.normalizeForStage("That cat!", AgeStage.STAGE_4_5)
        assertEquals("tat cat", norm)
    }

    @Test
    fun `exact containment scores 100 percent`() {
        val result = KidPronunciationScorer.evaluate(
            target = "Cat",
            recognized = "a cute cat",
            stage = AgeStage.STAGE_4_5,
            consecutiveMissesOnWord = 0
        )
        assertEquals(100, result.score)
        assertTrue(result.passed)
        assertEquals(GradeOutcome.GREAT, result.outcome)
    }

    @Test
    fun `first miss returns TRY_AGAIN and second miss returns EFFORT_STAR`() {
        val first = KidPronunciationScorer.evaluate(
            target = "Elephant",
            recognized = "dog",
            stage = AgeStage.STAGE_6_7,
            consecutiveMissesOnWord = 0
        )
        assertFalse(first.passed)
        assertEquals(GradeOutcome.TRY_AGAIN, first.outcome)

        val second = KidPronunciationScorer.evaluate(
            target = "Elephant",
            recognized = "dog",
            stage = AgeStage.STAGE_6_7,
            consecutiveMissesOnWord = 1
        )
        assertFalse(second.passed)
        assertEquals(GradeOutcome.EFFORT_STAR, second.outcome)
    }
}
