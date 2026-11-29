package com.sqftware.orbitlauncher.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.hypot

class MarkIconTest {
    private val red = 0xFFE01010.toInt()
    private val blue = 0xFF1A73E8.toInt()

    private fun image(side: Int, color: (Int, Int) -> Int) = Pixels(side, side, IntArray(side * side) { color(it % side, it / side) })

    /** A spot with a soft edge, as real icons' are, on the [ground] or on nothing. */
    private fun spot(side: Int, radius: Int, mark: Int, ground: (Int, Int) -> Int = { _, _ -> 0 }) = image(side) { x, y ->
        val there = (radius - hypot(x - side / 2 + 0.5, y - side / 2 + 0.5) + 0.5).coerceIn(0.0, 1.0)
        val under = ground(x, y)
        if (alpha(under) == 0) argb((there * 255).toInt(), red(mark), green(mark), blue(mark)) else lerpRgb(under, mark, there)
    }

    /** An adaptive icon's two layers, a [mark] in the middle of the [ground]. */
    private fun adaptive(mark: Int, ground: Int) = IconLayers(spot(108, 16, mark), image(108) { _, _ -> ground })

    private fun Pixels.middle() = this[width / 2, height / 2]

    private fun Pixels.rim() = this[width / 2, 2]

    private fun assertMarkAlone(icon: Pixels) {
        assertEquals(MARK_LIGHT, icon.middle())
        assertEquals(0, alpha(icon.rim()))
    }

    @Test
    fun theMarkIsCreamOnNothing() = assertMarkAlone(markIcon(adaptive(WHITE, blue)))

    @Test
    fun aMarkOnAPaleGroundIsCreamToo() = assertMarkAlone(markIcon(adaptive(red, WHITE)))

    @Test
    fun aMarkOnNoGroundIsCream() = assertMarkAlone(markIcon(IconLayers(spot(72, 14, BLACK))))

    @Test
    fun aMarkTheColorOfItsGroundStillShows() = assertMarkAlone(markIcon(adaptive(blue, blue)))

    @Test
    fun aMarkDrawnInTheBackgroundShows() = assertMarkAlone(markIcon(IconLayers(Pixels(108, 108), spot(108, 16, WHITE) { _, _ -> blue })))

    @Test
    fun aTileThatDoesNotFillTheDiscIsGroundForItsMark() {
        val inset = image(72) { x, y -> if (x !in 11..60 || y !in 11..60) 0 else if (hypot(x - 35.5, y - 35.5) < 10) red else WHITE }
        assertMarkAlone(markIcon(IconLayers(inset)))
    }

    @Test
    fun aFaintMarkOnADarkTileShows() = assertMarkAlone(markIcon(IconLayers(spot(72, 12, 0xFF161616.toInt()) { _, _ -> BLACK })))

    @Test
    fun aMarksDarkerPartIsPeach() {
        val fore = image(108) { x, y -> if (hypot(x - 53.5, y - 53.5) >= 16) 0 else if (x < 54) BLACK else WHITE }
        val icon = markIcon(IconLayers(fore, image(108) { _, _ -> blue }))
        assertEquals(MARK_DARK, icon[24, 36])
        assertEquals(MARK_LIGHT, icon[48, 36])
    }

    @Test
    fun marksAreCenteredAndSizedAlike() {
        fun reach(icon: Pixels) = (36 until 72).last { alpha(icon[it, 36]) >= 128 }
        val small = markIcon(IconLayers(image(72) { x, y -> if (hypot(x - 20.5, y - 24.5) < 14) red else 0 }))
        val large = markIcon(adaptive(WHITE, blue))
        assertEquals(MARK_LIGHT, small.middle())
        assertTrue(reach(small) - reach(large) in -1..1)
    }

    @Test
    fun aMarkOnAGradientTileIsAlone() {
        val tile = spot(72, 4, WHITE) { x, y -> if (hypot(x - 35.5, y - 35.5) > 36) 0 else lerpRgb(0xFF833AB4.toInt(), 0xFFFCB045.toInt(), y / 71.0) }
        assertMarkAlone(markIcon(IconLayers(tile)))
    }

    @Test
    fun aShadowRoundATileIsNoPartOfTheMark() {
        val tile = spot(72, 10, red) { x, y -> if (hypot(x - 35.5, y - 33.5) < 32) WHITE else if (hypot(x - 35.5, y - 36.5) < 33) 0x60000000 else 0 }
        assertMarkAlone(markIcon(IconLayers(tile)))
    }

    @Test
    fun aPlainDiscOnAClearBackgroundShows() = assertEquals(MARK_LIGHT, markIcon(IconLayers(spot(108, 28, WHITE), Pixels(108, 108))).middle())

    @Test
    fun anEmptyIconHasNoMark() = assertTrue(markIcon(IconLayers(Pixels(72, 72))).argb.all { alpha(it) == 0 })
}
