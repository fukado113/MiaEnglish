package com.mia.sunnyenglish.data.content

import kotlin.random.Random

/**
 * Smart session question mixer:
 * - Correctly answered words enter a 10–15 turn cooldown before being asked again.
 * - Incorrectly answered words are prioritized to reappear after 2–3 turns for gentle reinforcement.
 */
class SmartQuestionMixer(
    private val allItems: List<LessonItem>,
    private val minCooldownTurns: Int = 10,
    private val maxCooldownTurns: Int = 15,
    private val retryDelayTurns: Int = 2,
    private val random: Random = Random.Default
) {
    private var currentTurn = 0
    private val cooldownUntilTurn = mutableMapOf<String, Int>()
    private val retryAtTurn = mutableMapOf<String, Int>()
    private var lastAskedId: String? = null

    fun nextQuestion(): LessonItem {
        require(allItems.isNotEmpty()) { "Lesson items cannot be empty" }
        currentTurn++

        // 1. Any missed word whose retry delay has elapsed?
        val dueRetries = allItems.filter { item ->
            val retryTurn = retryAtTurn[item.id]
            retryTurn != null && currentTurn >= retryTurn && item.id != lastAskedId
        }
        if (dueRetries.isNotEmpty()) {
            val chosen = dueRetries.first()
            retryAtTurn.remove(chosen.id)
            lastAskedId = chosen.id
            return chosen
        }

        // 2. Eligible words not on cooldown
        val eligible = allItems.filter { item ->
            val until = cooldownUntilTurn[item.id] ?: 0
            currentTurn >= until && item.id != lastAskedId
        }
        if (eligible.isNotEmpty()) {
            val chosen = eligible[random.nextInt(eligible.size)]
            lastAskedId = chosen.id
            return chosen
        }

        // 3. Fallback: pick the item with earliest cooldown expiry
        val fallback = allItems
            .filter { it.id != lastAskedId }
            .minByOrNull { cooldownUntilTurn[it.id] ?: 0 }
            ?: allItems.first()
        lastAskedId = fallback.id
        return fallback
    }

    fun recordCorrect(itemId: String) {
        retryAtTurn.remove(itemId)
        val cooldown = random.nextInt(minCooldownTurns, maxCooldownTurns + 1)
        cooldownUntilTurn[itemId] = currentTurn + cooldown
    }

    fun recordIncorrect(itemId: String) {
        cooldownUntilTurn.remove(itemId)
        retryAtTurn[itemId] = currentTurn + retryDelayTurns
    }

    fun getCooldownRemaining(itemId: String): Int {
        val until = cooldownUntilTurn[itemId] ?: return 0
        return (until - currentTurn).coerceAtLeast(0)
    }
}
