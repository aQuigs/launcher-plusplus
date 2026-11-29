package com.sqftware.orbitlauncher.domain

import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class TomatoTurnsTest {
    private fun spins(count: Int, apps: Int) = TomatoTurns(Random(1)).let { turns -> List(count) { turns.spun(List(apps) { it }) } }

    @Test
    fun aTomatoComesARandomNumberOfSpinsApart() {
        val hits = spins(500, apps = 6).withIndex().filter { it.value != null }.map { it.index }
        val gaps = hits.zipWithNext { a, b -> b - a }
        assertTrue(gaps.all { it in 4..14 })
        assertTrue(gaps.toSet().size > 3)
    }

    @Test
    fun aRingWithNoAppsHasNone() = assertTrue(spins(100, apps = 0).all { it == null })
}
