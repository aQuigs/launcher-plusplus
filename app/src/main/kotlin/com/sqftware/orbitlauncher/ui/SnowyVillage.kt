package com.sqftware.orbitlauncher.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.sqftware.orbitlauncher.ui.theme.CabinGlow
import com.sqftware.orbitlauncher.ui.theme.CabinWall
import com.sqftware.orbitlauncher.ui.theme.CabinWallShade
import com.sqftware.orbitlauncher.ui.theme.CabinWindow
import com.sqftware.orbitlauncher.ui.theme.ChimneySmoke
import com.sqftware.orbitlauncher.ui.theme.SnowGround
import com.sqftware.orbitlauncher.ui.theme.SnowShade
import com.sqftware.orbitlauncher.ui.theme.VillageCrest
import com.sqftware.orbitlauncher.ui.theme.VillageHills
import com.sqftware.orbitlauncher.ui.theme.VillageMoon
import com.sqftware.orbitlauncher.ui.theme.VillageMoonGlow
import com.sqftware.orbitlauncher.ui.theme.VillageSky
import com.sqftware.orbitlauncher.ui.theme.VillageStar
import com.sqftware.orbitlauncher.ui.theme.VillageWoods
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.sin
import kotlin.random.Random

/** A hill whose crest lies [down] the screen and rolls by [roll] either way, both shares of its height, from [start]. */
private class SnowyHill(val down: Float, val roll: Float, val start: Float) {
    /** How far down a screen of [size] the crest lies at each place across it. */
    fun crest(size: Size): (Float) -> Float = { x ->
        val across = x / size.width * 2 * PI.toFloat()
        size.height * (down + roll * (0.7f * sin(across + start) + 0.3f * sin(across * 2.3f + start * 2)))
    }
}

/** The hills from far to near, as their colors and their woods' are listed. */
private val SnowyHills = listOf(SnowyHill(0.6f, 0.02f, 0.4f), SnowyHill(0.67f, 0.022f, 2.6f), SnowyHill(0.75f, 0.02f, 4.4f), SnowyHill(0.86f, 0.018f, 1.2f))

/** The hill the cabins stand on, where each stands across it, and its width as a share of the screen's. */
private const val CABIN_HILL = 2
private val Cabins = listOf(0.2f to 0.13f, 0.44f to 0.1f, 0.72f to 0.15f)

/** The corners of a cabin's front wall and of the snow on its roof, a unit wide about the middle of its foot. */
private val CabinGable = listOf(Offset(-0.5f, 0f), Offset(-0.5f, -0.42f), Offset(0f, -0.82f), Offset(0.5f, -0.42f), Offset(0.5f, 0f))
private val CabinRoof = listOf(
    Offset(0f, -0.9f), Offset(0.6f, -0.36f), Offset(0.53f, -0.32f), Offset(0f, -0.76f), Offset(-0.53f, -0.32f), Offset(-0.6f, -0.36f),
)

/**
 * A village snowed in on Christmas Eve, which the launcher's menu can set as the wallpaper: a moonlit sky, wooded hills
 * coming nearer, cabins with their windows lit and their chimneys smoking, and snow-laden firs in front.
 */
internal val SnowyVillage = ThemeScene("snowy village") { village() }

private fun DrawScope.village() {
    val random = Random(1224)
    val fir = FirTree()
    drawRect(Brush.verticalGradient(VillageSky, 0f, size.height * 0.66f))
    repeat(110) {
        val at = Offset(random.nextFloat() * size.width, random.nextFloat().pow(1.4f) * size.height * 0.52f)
        drawCircle(VillageStar, 0.5.dp.toPx() + random.nextFloat() * 1.dp.toPx(), at, alpha = 0.35f + 0.6f * random.nextFloat())
    }
    // Small, and between the last white glyph of a collection card's header and the edge the system crops a wallpaper to.
    drawMoon(Offset(size.width * 0.92f, size.height * 0.335f), size.minDimension * 0.03f)

    SnowyHills.forEachIndexed { index, hill ->
        val crest = hill.crest(size)
        // Before the hill in front of them, so it hides the trunks' feet.
        drawWoods(random, fir, crest, VillageWoods[index], tall = size.height * (0.035f + 0.018f * index))
        drawHill(crest, VillageHills[index])
        if (index == CABIN_HILL) Cabins.forEach { (across, wide) -> drawCabin(across * size.width, wide * size.width, crest) }
    }
    listOf(Offset(0.07f, 0.97f) to 0.15f, Offset(0.24f, 0.99f) to 0.09f, Offset(0.94f, 0.975f) to 0.17f, Offset(0.77f, 0.995f) to 0.1f).forEach { (at, tall) ->
        fir.draw(this, Offset(at.x * size.width, at.y * size.height), tall * size.height)
    }
}

/** The line of a [crest] from one side of the screen to the other. */
private fun DrawScope.crestLine(crest: (Float) -> Float): Path = Path().apply {
    val step = 4.dp.toPx()
    moveTo(0f, crest(0f))
    var x = step
    while (x < size.width + step) {
        lineTo(x, crest(x))
        x += step
    }
}

/** A hill filled below its [crest], the moon catching the snow along it. */
private fun DrawScope.drawHill(crest: (Float) -> Float, snow: Color) {
    val line = crestLine(crest)
    val hill = Path().apply {
        addPath(line)
        lineTo(size.width, size.height)
        lineTo(0f, size.height)
        close()
    }
    drawPath(hill, snow)
    drawPath(line, VillageCrest, style = Stroke(1.5.dp.toPx()))
}

/** A crescent moon of [radius] round [center], in a wide halo. */
private fun DrawScope.drawMoon(center: Offset, radius: Float) {
    drawCircle(Brush.radialGradient(listOf(VillageMoonGlow, Color.Transparent), center, radius * 4), radius * 4, center)
    val disc = Path().apply { addOval(Rect(center, radius)) }
    val dark = Path().apply { addOval(Rect(center + Offset(-radius * 0.45f, -radius * 0.2f), radius * 0.9f)) }
    drawPath(Path.combine(PathOperation.Difference, disc, dark), VillageMoon)
}

/** Copies of [fir] too far off to be more than its outline, up to [tall], standing close along a [crest] with clearings between. */
private fun DrawScope.drawWoods(random: Random, fir: FirTree, crest: (Float) -> Float, color: Color, tall: Float) {
    var x = -tall * random.nextFloat()
    while (x < size.width + tall) {
        val height = tall * (0.6f + 0.4f * random.nextFloat())
        standing(Offset(x, crest(x) + height * 0.12f), height) { drawPath(fir.boughs, color) }
        x += height * if (random.nextFloat() < 0.12f) 1.6f else 0.45f
    }
}

/** A cabin [wide] across standing at [x] on a [crest]: snow on its roof, its windows lit, its chimney smoking. */
private fun DrawScope.drawCabin(x: Float, wide: Float, crest: (Float) -> Float) {
    // Sunk to the lower of its corners, so neither hangs over the slope.
    val ground = maxOf(crest(x - wide / 2), crest(x + wide / 2)) + wide * 0.04f
    standing(Offset(x, ground), wide) {
        val glow = Offset(0f, 0.05f)
        drawCircle(Brush.radialGradient(listOf(CabinGlow, Color.Transparent), glow, 1f), 1f, glow)

        repeat(5) { puff ->
            drawCircle(ChimneySmoke, 0.05f + 0.025f * puff, Offset(0.26f + 0.05f * puff * (1 + 0.3f * puff), -0.865f - 0.13f * puff))
        }
        drawRect(CabinWallShade, Offset(0.2f, -0.8f), Size(0.12f, 0.38f))
        drawRect(SnowGround, Offset(0.19f, -0.83f), Size(0.14f, 0.04f))

        drawPath(polygon(Offset.Zero, 1f, CabinGable), CabinWall)
        drawPath(polygon(Offset.Zero, 1f, CabinRoof), SnowGround)

        for (left in listOf(-0.4f, 0.23f)) {
            drawRect(CabinWindow, Offset(left, -0.29f), Size(0.17f, 0.17f))
            drawRect(CabinWallShade, Offset(left + 0.075f, -0.29f), Size(0.02f, 0.17f))
            drawRect(CabinWallShade, Offset(left, -0.215f), Size(0.17f, 0.02f))
        }
        drawCircle(CabinWindow, 0.05f, Offset(0f, -0.52f))
        drawRect(CabinWallShade, Offset(-0.08f, -0.28f), Size(0.16f, 0.28f))
        drawOval(SnowShade, Offset(-0.6f, -0.03f), Size(1.2f, 0.1f))
    }
}
