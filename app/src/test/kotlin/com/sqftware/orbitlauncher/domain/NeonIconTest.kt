package com.sqftware.orbitlauncher.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import kotlin.math.hypot

class NeonIconTest {
    private val red = 0xFFE01010.toInt()
    private val blue = 0xFF1A73E8.toInt()
    private val gray = 0xFF808080.toInt()

    private fun image(side: Int, color: (Int, Int) -> Int) = Pixels(side, side, IntArray(side * side) { color(it % side, it / side) })

    private fun spot(side: Int, radius: Int, mark: Int) =
        image(side) { x, y -> if (hypot(x - side / 2 + 0.5, y - side / 2 + 0.5) < radius) mark else 0 }

    /** An adaptive icon's two layers, a [mark] in the middle of the [ground]. */
    private fun adaptive(mark: Int, ground: Int) = IconLayers(spot(108, 16, mark), image(108) { _, _ -> ground })

    private fun Pixels.middle() = this[width / 2, height / 2]

    private fun Pixels.rim() = this[width / 2, 2]

    @Test
    fun theMarkIsInkOnAGradient() {
        val icon = neonIcon(adaptive(WHITE, blue))
        assertEquals(NEON_INK, icon.middle())
        assertNotEquals(icon[36, 2], icon[36, 69])
    }

    @Test
    fun aMarkOnAPaleGroundIsInkToo() {
        val icon = neonIcon(adaptive(red, WHITE))
        assertEquals(NEON_INK, icon.middle())
        assertNotEquals(NEON_INK, icon.rim())
    }

    @Test
    fun warmCoolAndGrayIconsTakeDifferentGrounds() {
        assertEquals(3, listOf(red, blue, gray).map { neonIcon(adaptive(WHITE, it))[36, 69] }.toSet().size)
    }

    @Test
    fun aMarkOnNoGroundIsInk() {
        val icon = neonIcon(IconLayers(spot(72, 14, BLACK)))
        assertEquals(NEON_INK, icon.middle())
        assertNotEquals(NEON_INK, icon.rim())
    }

    @Test
    fun aMarkTheColorOfItsGroundStillShows() = assertEquals(NEON_INK, neonIcon(adaptive(blue, blue)).middle())

    @Test
    fun aMarkDrawnInTheBackgroundShows() {
        val background = image(108) { x, y -> if (hypot(x - 53.5, y - 53.5) < 16) WHITE else blue }
        val icon = neonIcon(IconLayers(Pixels(108, 108), background))
        assertEquals(NEON_INK, icon.middle())
        assertNotEquals(NEON_INK, icon[36, 10])
    }

    @Test
    fun aTileThatDoesNotFillTheDiscIsGroundForItsMark() {
        val inset = image(72) { x, y -> if (x !in 11..60 || y !in 11..60) 0 else if (hypot(x - 35.5, y - 35.5) < 10) red else WHITE }
        val icon = neonIcon(IconLayers(inset))
        assertEquals(NEON_INK, icon.middle())
        assertNotEquals(NEON_INK, icon[14, 36])
    }

    @Test
    fun anAdaptiveIconWithAClearBackgroundKeepsItsDarkMark() {
        val dark = 0xFF222222.toInt()
        val fore = image(108) { x, y -> if (hypot(x - 53.5, y - 53.5) >= 20) 0 else if (x > 60) red else dark }
        val icon = neonIcon(IconLayers(fore, Pixels(108, 108)))
        assertEquals(72, icon.width)
        // The dark half's ink is there, as the red half's is, against the ground's at the same height.
        assertNotEquals(icon[2, 36], icon[28, 36])
    }

    @Test
    fun aFaintMarkOnADarkTileShows() {
        val tile = image(72) { x, y -> if (hypot(x - 35.5, y - 35.5) < 12) 0xFF161616.toInt() else BLACK }
        val icon = neonIcon(IconLayers(tile))
        assertEquals(NEON_INK, icon.middle())
        assertNotEquals(NEON_INK, icon[36, 10])
    }
}
