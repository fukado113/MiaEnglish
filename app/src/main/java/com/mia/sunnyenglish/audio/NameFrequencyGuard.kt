package com.mia.sunnyenglish.audio

import java.util.concurrent.atomic.AtomicInteger

/**
 * Enforces the anti-repetition rule for MiA's name:
 * Never say "MiA" on every turn; only allow calling her name at most once every 3-4 correct answers.
 */
class NameFrequencyGuard(
    private val minTurnsBetweenName: Int = 3
) {
    private val turnsSinceLastName = AtomicInteger(minTurnsBetweenName)

    fun shouldIncludeName(): Boolean {
        val current = turnsSinceLastName.incrementAndGet()
        return if (current >= minTurnsBetweenName) {
            turnsSinceLastName.set(0)
            true
        } else {
            false
        }
    }

    fun reset() {
        turnsSinceLastName.set(minTurnsBetweenName)
    }
}
