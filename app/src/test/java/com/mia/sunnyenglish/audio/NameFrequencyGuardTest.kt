package com.mia.sunnyenglish.audio

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NameFrequencyGuardTest {

    @Test
    fun `name is allowed at most once every 3 turns`() {
        val guard = NameFrequencyGuard(minTurnsBetweenName = 3)
        // Initial state allows calling name once, then blocks for next 2 turns
        assertTrue(guard.shouldIncludeName())
        assertFalse(guard.shouldIncludeName())
        assertFalse(guard.shouldIncludeName())
        assertTrue(guard.shouldIncludeName())
    }
}
