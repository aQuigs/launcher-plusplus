package com.sqftware.orbitlauncher.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import com.sqftware.orbitlauncher.domain.RingShape
import com.sqftware.orbitlauncher.domain.RingSlots
import kotlin.math.abs
import kotlin.math.ceil

/** How many steps a whole way round a track is drawn in: well under a pixel off the true outline on any phone's ring. */
private const val STEPS = 360

/**
 * The outline [plan]'s slots go round, [radius] round [centre]. Places on it are told by how far round from its top they
 * are, as a share of the whole way round, and how far out from it, inward if less than nothing.
 */
class RingTrack(private val plan: RingSlots, val centre: Offset, val radius: Float) {
    private val shape = plan.shape

    /** The slots' centres. */
    val slots: List<Offset> = List(plan.count) { plan.offset(it).let { (x, y) -> centre + Offset(x, y) * radius } }

    /** How far round halfway along the track from slot [index] to the next is: across the ring from a lone slot. */
    fun between(index: Int): Float = plan.between(index).toFloat()

    fun at(along: Float, out: Float = 0f): Offset =
        shape.at(along.toDouble(), (out / radius).toDouble()).let { (x, y) -> centre + Offset(x, y) * radius }

    /**
     * The slots joined in turn, as a constellation joins its stars: straight round a circle, and along the outline round
     * any other shape, so the line keeps to the shape, which holds still as a spin carries the slots along it.
     */
    fun joined(): Path = if (shape != RingShape.Circle) path() else Path().apply {
        slots.forEachIndexed { index, slot -> if (index == 0) moveTo(slot.x, slot.y) else lineTo(slot.x, slot.y) }
        close()
    }

    /** Halfway along the line [joined] draws from slot [index] to the next. */
    fun halfway(index: Int): Offset =
        if (shape == RingShape.Circle) (slots[index] + slots[(index + 1) % slots.size]) / 2f else at(between(index))

    /** Straight out from the track [along] of the way round, a pixel long. */
    fun outward(along: Float): Offset = at(along, 1f) - at(along)

    /** The track [out] from it, the whole way round. */
    fun path(out: Float = 0f): Path =
        if (shape == RingShape.Circle) Path().apply { addOval(Rect(centre, radius + out)) } else stretch(0f, 1f, out).apply { close() }

    /** The track [out] from it, from [start] of the way round to [end]. */
    fun stretch(start: Float, end: Float, out: Float = 0f): Path = Path().apply {
        // From the top, where an arc's angles start from the right.
        if (shape == RingShape.Circle) return@apply addArc(Rect(centre, radius + out), start * 360f - 90f, (end - start) * 360f)

        val steps = ceil(abs(end - start) * STEPS).toInt().coerceAtLeast(1)
        for (step in 0..steps) {
            val point = at(start + (end - start) * step / steps, out)
            if (step == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
        }
    }

    /** Marks across the track from [inner] to [outer] out of it, at those of [count] even steps round from its top [kept] by their index. */
    fun ticks(count: Int, inner: Float, outer: Float, kept: (Int) -> Boolean): Path = Path().apply {
        for (index in 0 until count) {
            if (!kept(index)) continue
            val along = index.toFloat() / count
            at(along, inner).let { moveTo(it.x, it.y) }
            at(along, outer).let { lineTo(it.x, it.y) }
        }
    }
}
