package com.sqftware.orbitlauncher.domain

import kotlin.random.Random

/** How few and how many spins apart two tomatoes are. */
private val SPINS_BETWEEN = 4..14

/** Decides which spins of the ring turn one of its apps into a cherry tomato: a random app, a random number of spins apart. */
class TomatoTurns(private val random: Random = Random.Default) {
    private var left = wait()

    /** The one of a ring's [apps] that a spin of it turns, or null for none. */
    fun <T> spun(apps: List<T>): T? {
        if (apps.isEmpty() || --left > 0) return null
        left = wait()
        return apps.random(random)
    }

    private fun wait() = SPINS_BETWEEN.random(random)
}
