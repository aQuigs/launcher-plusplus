package com.sqftware.orbitlauncher.ui

import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sqftware.orbitlauncher.ui.theme.RingColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** The unit offset [degrees] round from the top, clockwise, in screen axes. */
internal fun direction(degrees: Float): Offset {
    val angle = degrees / 180f * PI.toFloat()
    return Offset(sin(angle), -cos(angle))
}

/** Radial marks round [centre] from [from] to [to] out, at those of [count] even steps [kept] by their index. */
internal fun ticks(centre: Offset, count: Int, from: Float, to: Float, kept: (Int) -> Boolean): Path = Path().apply {
    for (index in 0 until count) {
        if (!kept(index)) continue
        val along = direction(index * 360f / count)
        (centre + along * from).let { moveTo(it.x, it.y) }
        (centre + along * to).let { lineTo(it.x, it.y) }
    }
}

/** A cog's outline round [centre], or a crimped edge's: [teeth] flat-topped teeth out to [outer], from a rim at [root]. */
internal fun cogPath(centre: Offset, outer: Float, root: Float, teeth: Int): Path = Path().apply {
    val step = 360f / teeth
    repeat(teeth) { tooth ->
        val start = tooth * step
        listOf(
            start to root,
            start + step * 0.12f to outer,
            start + step * 0.42f to outer,
            start + step * 0.54f to root,
        ).forEachIndexed { index, (degrees, reach) ->
            val at = centre + direction(degrees) * reach
            if (tooth == 0 && index == 0) moveTo(at.x, at.y) else lineTo(at.x, at.y)
        }
    }
    close()
}

/** A closed path through [corners], given in unit lengths about [centre] and scaled by [reach]. */
internal fun polygon(centre: Offset, reach: Float, corners: List<Offset>): Path = Path().apply { addPolygon(centre, reach, corners) }

/** Adds a [polygon] to this path, for one redrawn each frame into the same path. */
internal fun Path.addPolygon(centre: Offset, reach: Float, corners: List<Offset>) {
    corners.forEachIndexed { index, corner ->
        val at = centre + corner * reach
        if (index == 0) moveTo(at.x, at.y) else lineTo(at.x, at.y)
    }
    close()
}

/** A five-pointed star of [radius] round the origin, a point up. */
internal fun starPath(radius: Float): Path = Path().apply {
    for (point in 0 until 10) {
        val at = direction(point * 36f) * if (point % 2 == 0) radius else radius * 0.45f
        if (point == 0) moveTo(at.x, at.y) else lineTo(at.x, at.y)
    }
    close()
}

/**
 * A ring's marks for a theme whose ring is a dial's scale: its [track], crossed by [minor] and [major] marks, all kept
 * clear of the slots' discs [iconSize] across. They brighten as the ring glows, as [ThemeArt.ringMarks] asks.
 */
internal fun CacheDrawScope.tickedTrack(
    track: RingTrack,
    iconSize: Float,
    colours: RingColors,
    minor: Path,
    major: Path,
    majorWidth: Dp,
): DrawScope.(glow: Float, alpha: Float) -> Unit {
    val thin = Stroke(1.dp.toPx())
    val thick = Stroke(majorWidth.toPx())
    val line = track.path()
    val discs = Path().apply { track.slots.forEach { addOval(Rect(it, iconSize / 2 + 3.dp.toPx())) } }
    return { glow, alpha ->
        if (alpha > 0f) {
            clipPath(discs, ClipOp.Difference) {
                drawPath(line, colours.mark.copy(alpha = (0.3f + 0.45f * glow) * alpha), style = thin)
                val tick = colours.starLine.copy(alpha = (colours.starLine.alpha + 0.3f * glow) * alpha)
                drawPath(minor, tick.copy(alpha = tick.alpha * 0.6f), style = thin)
                drawPath(major, tick, style = thick)
            }
        }
    }
}

/**
 * A closed wavering line round [centre], like a coast or a stone: a circle rippled [lobes] and two more times round, the
 * ripples set at [first] and [second]. It is drawn at [reach] times each of [steps], so one path holds a coast or all of
 * a hill's contours.
 */
private val Once = listOf(1f)

internal fun wavering(
    first: Float,
    second: Float,
    centre: Offset = Offset.Zero,
    reach: Float = 1f,
    steps: List<Float> = Once,
    lobes: Int = 3,
) = Path().apply { addWavering(first, second, centre, reach, steps, lobes) }

/** Adds a [wavering] line to this path, for one redrawn each frame into the same path. */
internal fun Path.addWavering(
    first: Float,
    second: Float,
    centre: Offset = Offset.Zero,
    reach: Float = 1f,
    steps: List<Float> = Once,
    lobes: Int = 3,
) {
    val points = 64
    steps.forEach { step ->
        repeat(points) { index ->
            val angle = index * 2 * PI.toFloat() / points
            val wave = 0.9f + 0.07f * sin(lobes * angle + first) + 0.04f * sin((lobes + 2) * angle + second)
            val at = centre + Offset(sin(angle), -cos(angle)) * (reach * step * wave)
            if (index == 0) moveTo(at.x, at.y) else lineTo(at.x, at.y)
        }
        close()
    }
}
