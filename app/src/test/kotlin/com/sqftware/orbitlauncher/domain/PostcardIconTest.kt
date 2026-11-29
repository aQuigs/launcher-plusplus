package com.sqftware.orbitlauncher.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot

class PostcardIconTest {
    private val blue = 0xFF1A73E8.toInt()

    private fun image(side: Int, color: (Int, Int) -> Int) = Pixels(side, side, IntArray(side * side) { color(it % side, it / side) })

    private fun spot(side: Int, mark: Int, ground: Int = 0) = image(side) { x, y -> if (hypot(x - side / 2 + 0.5, y - side / 2 + 0.5) < side / 6) mark else ground }

    private fun Pixels.middle() = this[width / 2, height / 2]

    private fun Pixels.rim() = this[width / 2, 2]

    @Test
    fun theDarkestIsVioletAndTheLightestCream() {
        val icon = postcardIcon(IconLayers(spot(108, WHITE), image(108) { _, _ -> blue }))
        assertEquals(72, icon.width)
        assertEquals(PALE_INK, icon.middle())
        assertEquals(DARK_INK, icon.rim())
    }

    @Test
    fun aMarkOnClearGroundPrintsOnCream() {
        val icon = postcardIcon(IconLayers(spot(72, BLACK)))
        assertEquals(DARK_INK, icon.middle())
        assertEquals(PALE_INK, icon.rim())
    }

    @Test
    fun aWhiteMarkOnClearGroundStillShows() {
        val icon = postcardIcon(IconLayers(spot(72, WHITE)))
        assertEquals(PALE_INK, icon.middle())
        assertEquals(DARK_INK, icon.rim())
    }

    @Test
    fun aMarkTheColorOfItsGroundStillShows() {
        val icon = postcardIcon(IconLayers(spot(108, blue), image(108) { _, _ -> blue }))
        assertEquals(PALE_INK, icon.middle())
        assertEquals(DARK_INK, icon.rim())
    }

    @Test
    fun aMarkDrawnInTheBackgroundShows() {
        val icon = postcardIcon(IconLayers(Pixels(108, 108), spot(108, WHITE, blue)))
        assertEquals(PALE_INK, icon.middle())
        assertEquals(DARK_INK, icon.rim())
    }

    @Test
    fun aSoftEdgeOnAClearBackgroundStaysLight() {
        val soft = image(108) { x, y -> hypot(x - 53.5, y - 53.5).let { if (it < 16) WHITE else if (it < 20) 0x80FFFFFF.toInt() else 0 } }
        val icon = postcardIcon(IconLayers(soft, Pixels(108, 108)))
        assertEquals(PALE_INK, icon.middle())
        assertEquals(DARK_INK, icon.rim())
    }

    @Test
    fun aFaintMarkOnADarkDiscShows() {
        val disc = image(72) { x, y -> hypot(x - 35.5, y - 35.5).let { if (it < 12) 0xFF161616.toInt() else if (it <= 36) BLACK else 0 } }
        val icon = postcardIcon(IconLayers(disc))
        assertEquals(PALE_INK, icon.middle())
        assertEquals(DARK_INK, icon.rim())
    }

    @Test
    fun lighterIsNeverDarkerInk() {
        val ramp = postcardIcon(IconLayers(image(72) { x, _ -> (x * 255 / 71).let { rgb(it, it, it) } }))
        val lights = (0 until 72).map { luma(ramp[it, 36]) }
        assertTrue(lights.zipWithNext().all { (a, b) -> a <= b })
    }
}
