package com.sqftware.orbitlauncher.domain

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * The outline the ring's icons are laid round: a polygon of [sides] with its corners rounded by [corner], a share of
 * the ring's radius, and a corner on top if [pointUp], else the middle of a side. A circle is a polygon whose corners
 * are all the rounding. Every shape's corners reach the circle of the ring's radius and no farther, so a shape stays in
 * the circle the rest of the launcher takes the ring to fill: inside the page, the drop zone and the spin's reach.
 */
enum class RingShape(val label: String, private val sides: Int, private val corner: Double, private val pointUp: Boolean) {
    Circle("Circle", 4, 1.0, false),
    Square("Square", 4, 0.1, false),

    // Rounded well past the others: a triangle round the emblem is otherwise so large its icons would have to shrink.
    Triangle("Triangle", 3, 0.45, true),
    Hexagon("Hexagon", 6, 0.1, true),
    ;

    private val step = 2 * PI / sides

    /** How many sides round from the top the first corner is: none, or half of one. */
    private val shift = if (pointUp) 0.0 else 0.5

    /** How far the polygon's corners are from the centre before rounding. */
    private val core = 1 - corner
    private val side = 2 * core * sin(step / 2)
    private val arc = corner * step

    /** A side and the corner after it, the outline's repeating piece, from the middle of one side to the middle of the next. */
    private val piece = side + arc
    private val perimeter = sides * piece

    /** How far round from the middle of the side before the first corner the top is. */
    private val top = if (pointUp) piece / 2 else 0.0

    /** The nearest the outline comes to the centre, per unit of the ring's radius: the middle of a side. */
    val nearest: Float = (core * cos(step / 2) + corner).toFloat()

    /**
     * Where the outline is [along] of the way round from its top, clockwise, [out] beyond it in units of the ring's
     * radius, as a unit offset from the centre in screen axes (x right, y down).
     */
    fun at(along: Double, out: Double = 0.0): Pair<Float, Float> {
        if (this == Circle) {
            val angle = 2 * PI * along
            return ((1 + out) * sin(angle)).toFloat() to (-(1 + out) * cos(angle)).toFloat()
        }

        val travelled = (along * perimeter + top).mod(perimeter)
        val index = (travelled / piece).toInt().coerceAtMost(sides - 1)
        val into = travelled - index * piece
        val vertex = (index + shift) * step
        // The outward normal where the point is, and how far it is along the side from where the corner's arc meets it.
        val normal: Double
        val slide: Double
        when {
            into < side / 2 -> {
                normal = vertex - step / 2
                slide = into - side / 2
            }
            into < side / 2 + arc -> {
                normal = vertex - step / 2 + (into - side / 2) / corner
                slide = 0.0
            }
            else -> {
                normal = vertex + step / 2
                slide = into - side / 2 - arc
            }
        }
        val outX = sin(normal)
        val outY = -cos(normal)
        val reach = corner + out
        val x = core * sin(vertex) + reach * outX - slide * outY
        val y = -core * cos(vertex) + reach * outY + slide * outX
        return x.toFloat() to y.toFloat()
    }

    // Worked out once for each count, as a ring is laid out over and over at the same few.
    private val plans = HashMap<Int, RingSlots>()
    private val spacings = HashMap<Int, Float>()
    private val spinSpacings = HashMap<Int, Float>()

    /**
     * The ring's [count] slots round this shape. With a slot for every corner, every corner has one, so the icons alone
     * show the shape, and the rest go evenly along the sides, as many on each as can be and the odd ones out mirrored
     * left and right where they can be. Fewer go evenly round, as on a circle, the first on top.
     */
    fun slots(count: Int): RingSlots = plans.getOrPut(count) { RingSlots(this, slotAlongs(count)) }

    private fun slotAlongs(count: Int): List<Double> {
        if (this == Circle || count < sides) return List(count) { it.toDouble() / count }

        // Side i runs clockwise from corner i, i + shift sides round from the top, to the next corner.
        fun middle(i: Int) = ((i + shift + 0.5) / sides).mod(1.0)
        fun mirror(i: Int) = (sides - 1 - i - if (pointUp) 0 else 1).mod(sides)
        // A side on the top or the bottom is its own mirror, the top's first. Of the pairs, the one nearest halfway down
        // goes first, so the ring stays balanced top to bottom too, and the upper of two as near.
        val own = (0 until sides).filter { mirror(it) == it }.sortedBy(::middle)
        val rights = (0 until sides).filter { mirror(it) != it && middle(it) < 0.5 }.sortedBy { abs(4 * (it + shift + 0.5) - sides) }
        val odd = (count - sides) % sides
        // As many odd ones out go on sides of their own as leaves an even number for pairs of sides.
        val alone = (minOf(own.size, odd) downTo 0).first { (odd - it) % 2 == 0 || it == 0 }
        val extra = (own.take(alone) + rights.flatMap { listOf(it, mirror(it)) }).take(odd)

        return (0 until sides).flatMap { i ->
            val onSide = (count - sides) / sides + if (i in extra) 1 else 0
            List(onSide + 1) { (i + shift + it / (onSide + 1.0)) / sides }
        }.map { it.mod(1.0) }.sorted()
    }

    /**
     * How far apart the nearest two slots are, per unit of the ring's radius, on the most crowded ring of up to [count]
     * slots: round corners, a slot more can spread them out, so taking the fewer too keeps an app added from growing the
     * icons. A lone slot is as far from the next as two are.
     */
    fun spacing(count: Int): Float = spacings.getOrPut(maxOf(count, 2)) { (2..maxOf(count, 2)).minOf { closest(slots(it)) } }

    /**
     * How near the nearest two slots come, per unit of the ring's radius, on the most crowded ring of up to [count] slots
     * as a spin carries them along the outline: round a corner, nearer than along a side.
     */
    fun spinSpacing(count: Int): Float = if (this == Circle) spacing(count) else spinSpacings.getOrPut(maxOf(count, 2)) {
        // The outline repeats itself every side, so carried a side's length, the slots have come as near as they will.
        (2..maxOf(count, 2)).minOf { n -> (0 until GLIDE_STEPS).minOf { closest(slots(n).glided(it * step / GLIDE_STEPS)) } }
    }

    private fun closest(plan: RingSlots): Float = (0 until plan.count).minOf { index ->
        val (x0, y0) = plan.offset(index)
        val (x1, y1) = plan.offset(index + 1)
        hypot(x1 - x0, y1 - y0)
    }
}

/** How many places along a side a spin's slots are looked at in, for how near they come: a few hundredths of a side apart. */
private const val GLIDE_STEPS = 32
