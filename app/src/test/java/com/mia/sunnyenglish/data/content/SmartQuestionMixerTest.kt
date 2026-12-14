package com.mia.sunnyenglish.data.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SmartQuestionMixerTest {

    private fun sampleItems(count: Int): List<LessonItem> = (1..count).map { idx ->
        LessonItem(
            id = "word_$idx",
            topicId = "test",
            en = "Word $idx",
            vi = "Từ $idx",
            phonics = "w",
            sentence = "Sentence $idx",
            bgColor = "#FFF8EC",
            iconEmoji = "⭐",
            audioEn = "audio/en/word_$idx.ogg"
        )
    }

    @Test
    fun `correctly answered word is not asked again for 10 to 15 turns`() {
        val items = sampleItems(30)
        val mixer = SmartQuestionMixer(items, minCooldownTurns = 10, maxCooldownTurns = 15, random = Random(42))

        val first = mixer.nextQuestion()
        mixer.recordCorrect(first.id)
        val cooldown = mixer.getCooldownRemaining(first.id)
        assertTrue("Cooldown should be between 10 and 15, got $cooldown", cooldown in 10..15)

        val nextNine = (1..9).map {
            val q = mixer.nextQuestion()
            mixer.recordCorrect(q.id)
            q.id
        }
        assertFalse("Correct word must not reappear within 9 turns", first.id in nextNine)
    }

    @Test
    fun `missed word is re-queued after 2 turns`() {
        val items = sampleItems(20)
        val mixer = SmartQuestionMixer(items, retryDelayTurns = 2, random = Random(7))

        val missed = mixer.nextQuestion()
        mixer.recordIncorrect(missed.id)

        val turn2 = mixer.nextQuestion()
        mixer.recordCorrect(turn2.id)

        val turn3 = mixer.nextQuestion()
        assertEquals("Missed word should reappear after retryDelayTurns=2", missed.id, turn3.id)
    }
}
