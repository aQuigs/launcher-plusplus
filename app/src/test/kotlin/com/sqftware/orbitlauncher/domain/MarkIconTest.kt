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

    private fun assertMarkAlone(color: Int, icon: Pixels) {
        assertEquals(color, icon.middle())
        assertEquals(0, alpha(icon[icon.width / 2, 2]))
    }

    @Test
    fun anAdaptiveIconsMarkKeepsItsColorsEvenItsGrounds() {
        val fore = image(108) { x, y -> hypot(x - 53.5, y - 53.5).let { if (it < 6) WHITE else if (it < 20) red else 0 } }
        val icon = markIcon(IconLayers(fore, image(108) { _, _ -> WHITE }))
        assertMarkAlone(WHITE, icon)
        assertEquals(red, icon[36, 20])
    }

    @Test
    fun marksAreCenteredAndSizedAlike() {
        fun reach(icon: Pixels) = (36 until 72).last { alpha(icon[it, 36]) >= 128 }
        val small = markIcon(IconLayers(image(72) { x, y -> if (hypot(x - 20.5, y - 24.5) < 14) red else 0 }))
        val large = markIcon(adaptive(red, WHITE))
        assertEquals(red, small.middle())
        assertTrue(reach(small) - reach(large) in -1..1)
    }

    @Test
    fun aMarkTheColorOfItsGroundStillShows() = assertMarkAlone(blue, markIcon(adaptive(blue, blue)))

    @Test
    fun aBareMarkKeepsItsColor() = assertMarkAlone(red, markIcon(IconLayers(spot(72, 14, red))))

    @Test
    fun aMarkDrawnInTheBackgroundIsCutOut() = assertMarkAlone(red, markIcon(IconLayers(Pixels(108, 108), spot(108, 16, red) { _, _ -> blue })))

    @Test
    fun aForegroundsTileTheColorOfItsGroundIsNoPartOfTheMark() {
        val fore = image(108) { x, y -> if (x !in 27..80 || y !in 27..80) 0 else if (hypot(x - 53.5, y - 53.5) < 12) red else WHITE }
        val icon = markIcon(IconLayers(fore, image(108) { _, _ -> WHITE }))
        assertMarkAlone(red, icon)
        assertEquals(0, alpha(icon[14, 14]))
    }

    @Test
    fun aTileThatDoesNotFillTheDiscIsGroundForItsMark() {
        val inset = image(72) { x, y -> if (x !in 11..60 || y !in 11..60) 0 else if (hypot(x - 35.5, y - 35.5) < 10) red else WHITE }
        val icon = markIcon(IconLayers(inset))
        assertMarkAlone(red, icon)
        assertEquals(0, alpha(icon[36, 14]))
    }

    @Test
    fun aMarksSoftEdgeTakesLittleOfItsTilesColor() {
        val icon = markIcon(IconLayers(spot(72, 14, red) { _, _ -> WHITE }))
        assertTrue(icon.argb.filter { alpha(it) > 0 }.all { distance(it, red) < distance(WHITE, red) / 2 })
    }

    @Test
    fun aDiscOfManyColorsIsAllMark() {
        val parts = listOf(red, blue, 0xFF1E8E3E.toInt(), 0xFFFBBC04.toInt())
        val disc = image(72) { x, y -> if (hypot(x - 35.5, y - 35.5) > 34) 0 else parts[(if (x < 36) 0 else 1) + (if (y < 36) 0 else 2)] }
        val icon = markIcon(IconLayers(disc))
        assertEquals(parts, listOf(icon[26, 26], icon[46, 26], icon[26, 46], icon[46, 46]))
    }

    @Test
    fun aGlossOverTheGroundIsNoPartOfTheMark() {
        val fore = image(108) { x, y -> hypot(x - 53.5, y - 53.5).let { if (it < 16) red else if (it < 34) 0x2AFFFFFF else 0 } }
        val icon = markIcon(IconLayers(fore, image(108) { _, _ -> blue }))
        assertEquals(red, icon.middle())
        assertEquals(0, alpha(icon[36, 6]))
    }

    @Test
    fun whatAMarkEnclosesStaysAndItsPalePartsAreSolid() {
        val yellow = 0xFFFBBC04.toInt()
        val tile = image(72) { x, y -> hypot(x - 35.5, y - 35.5).let { if (it < 6) WHITE else if (it >= 18) WHITE else if (x < 36) BLACK else yellow } }
        val icon = markIcon(IconLayers(tile))
        assertMarkAlone(WHITE, icon)
        assertEquals(yellow, icon[52, 36])
    }

    @Test
    fun aMarkOnAGradientTileIsAlone() {
        val tile = spot(72, 4, WHITE) { x, y -> if (hypot(x - 35.5, y - 35.5) > 36) 0 else lerpRgb(0xFF833AB4.toInt(), 0xFFFCB045.toInt(), y / 71.0) }
        assertMarkAlone(WHITE, markIcon(IconLayers(tile)))
    }

    @Test
    fun aShadowRoundATileIsNoPartOfTheMark() {
        val tile = image(72) { x, y ->
            when {
                hypot(x - 35.5, y - 35.5) < 10 -> red
                hypot(x - 35.5, y - 33.5) < 32 -> WHITE
                hypot(x - 35.5, y - 36.5) < 33 -> 0x60000000
                else -> 0
            }
        }
        assertMarkAlone(red, markIcon(IconLayers(tile)))
    }

    @Test
    fun aPlainDiscOnAClearBackgroundShows() = assertEquals(red, markIcon(IconLayers(spot(108, 28, red), Pixels(108, 108))).middle())

    @Test
    fun anEmptyIconHasNoMark() = assertTrue(markIcon(IconLayers(Pixels(72, 72))).argb.all { alpha(it) == 0 })
}
