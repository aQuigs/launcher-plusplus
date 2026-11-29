package com.sqftware.orbitlauncher.domain

import kotlin.math.floor
import kotlin.math.sqrt

/** What the lightest of a mark is drawn in, and its darkest. */
internal val MARK_LIGHT = 0xFFFFF8EE.toInt()
internal val MARK_DARK = 0xFFF5B8A7.toInt()

/** The share of the strongest difference from the ground below which a pixel is taken for the ground. */
private const val GROUND_SHARE = 0.18

/** The least color difference, of 1 from black to white, that tells a mark from its ground at all. */
private const val LEAST_DIFFERENCE = 0.03

/** How much of its bounds a shape must fill to be a tile or a disc, which fills 0.79 of them, behind a mark. */
private const val SOLID_SHARE = 0.72

/** How far in from a shape's end its edge reaches, as a share of the icon. */
private const val EDGE_SHARE = 0.04

/** How much ink a pixel takes to count toward a mark's bounds, and it and its neighbors to count toward its range of light. */
private const val BOUNDS_INK = 0.3
private const val SHADED_INK = 0.6

/** How far in from a mark's soft edge its own light starts, as a share of the icon. */
private const val SOFT_SHARE = 0.015

/** The ink a pixel starts to show at, and the ink it is solid from. */
private const val FAINT_INK = 0.12
private const val SOLID_INK = 0.5

/** How far from the middle a mark reaches, as a share of the icon, and how far it may be shrunk and grown to. */
private const val MARK_REACH = 0.335
private val MARK_ZOOM = 0.5..1.8

/** The least range of light, of 255, that shades a mark. */
private const val LEAST_RANGE = 13

/**
 * An app's icon as its mark alone, cream shading to peach by the mark's own light, and clear round it, for a theme to
 * lay on a ground of its own. The mark is whatever differs from the icon's ground, moved to the middle and sized alike
 * for every app.
 */
fun markIcon(icon: IconLayers): Pixels {
    val art = artOf(icon)
    val side = art.image.width
    val ink = art.ink()
    val light = DoubleArray(ink.size) { luma(over(art.image.argb[it], WHITE)).toDouble() }

    val frame = frameOf(ink, side)
    // Clear of the mark's soft edge, which takes some of the ground's light.
    val shown = light.filterIndexed { i, _ -> ink[i] > SHADED_INK && allAround(i, side, SOFT_SHARE) { ink[it] > SHADED_INK } }
    val darkest = shown.minOrNull() ?: 0.0
    val range = (shown.maxOrNull() ?: 0.0) - darkest

    val inks = Layer(side, ink)
    val lights = Layer(side, light)
    return Pixels(side, side, IntArray(ink.size) { i ->
        val x = (i % side + 0.5 - side / 2.0) * frame.zoom + frame.x
        val y = (i / side + 0.5 - side / 2.0) * frame.zoom + frame.y
        val there = smoothStep((inks.at(x, y) - FAINT_INK) / (SOLID_INK - FAINT_INK))
        if (there == 0.0) return@IntArray 0
        val shade = if (range < LEAST_RANGE) 1.0 else ((lights.at(x, y) - darkest) / range).coerceIn(0.0, 1.0)
        val color = lerpRgb(MARK_DARK, MARK_LIGHT, shade)
        argb((there * 255).toInt(), red(color), green(color), blue(color))
    })
}

/** Whether [holds] is true of the four pixels [share] of an image [side] across away from pixel [i], none of them past its edge. */
private inline fun allAround(i: Int, side: Int, share: Double, holds: (Int) -> Boolean): Boolean {
    val reach = (side * share).toInt().coerceAtLeast(1)
    val x = i % side
    val y = i / side
    return x >= reach && x + reach < side && y >= reach && y + reach < side &&
        holds(i - reach) && holds(i + reach) && holds(i - reach * side) && holds(i + reach * side)
}

private fun smoothStep(t: Double): Double = t.coerceIn(0.0, 1.0).let { it * it * (3 - 2 * it) }

/** Where a mark's middle is, in pixels, and how many of the icon's pixels one of the drawn icon's takes. */
private class Frame(val x: Double, val y: Double, val zoom: Double)

private fun frameOf(ink: DoubleArray, side: Int): Frame {
    val marked = ink.indices.filter { ink[it] > BOUNDS_INK }
    if (marked.isEmpty()) return Frame(side / 2.0, side / 2.0, 1.0)

    val x = (marked.minOf { it % side } + marked.maxOf { it % side } + 1) / 2.0
    val y = (marked.first() / side + marked.last() / side + 1) / 2.0
    val reach = sqrt(marked.maxOf { (it % side + 0.5 - x).squared() + (it / side + 0.5 - y).squared() })
    return Frame(x, y, (reach / side / MARK_REACH).coerceIn(MARK_ZOOM))
}

private fun Double.squared() = this * this

/** A square of [values], [side] across, read between its pixels. */
private class Layer(private val side: Int, private val values: DoubleArray) {
    fun at(x: Double, y: Double): Double {
        val left = floor(x - 0.5).toInt()
        val top = floor(y - 0.5).toInt()
        val across = x - 0.5 - left
        val down = y - 0.5 - top
        val above = value(left, top) * (1 - across) + value(left + 1, top) * across
        val below = value(left, top + 1) * (1 - across) + value(left + 1, top + 1) * across
        return above * (1 - down) + below * down
    }

    private fun value(x: Int, y: Int) = if (x in 0 until side && y in 0 until side) values[y * side + x] else 0.0
}

/** An icon's square [image], the color of the [ground] behind each pixel if it has one, and the layer that is certainly its [mark]. */
private class MarkArt(val image: Pixels, val mark: Pixels, val ground: IntArray?) {
    /** How much of the ink each pixel takes, from 0 on the ground to 1 in the mark. */
    fun ink(): DoubleArray {
        val differences = DoubleArray(image.argb.size) { i ->
            val color = image.argb[i]
            when {
                !inDisc(i, image.width) -> 0.0
                ground == null -> alpha(color) / 255.0
                // A shadow round a tile is neither its ground nor its mark.
                !isOpaque(color) -> 0.0
                else -> alpha(color) / 255.0 * distance(color, ground[i]) / 765.0
            }
        }
        // Short of the very strongest, which may be a stray pixel.
        val told = differences.copyOf().apply { sort() }
        val first = told.indexOfFirst { it >= LEAST_DIFFERENCE }
        if (first < 0) return DoubleArray(image.argb.size) { if (isOpaque(mark.argb[it])) 1.0 else 0.0 }
        val full = told[first + ((told.size - first) * 0.9).toInt()]
        return DoubleArray(differences.size) { ((differences[it] / full - GROUND_SHARE) / (1 - GROUND_SHARE)).coerceIn(0.0, 1.0) }
    }
}

private fun artOf(icon: IconLayers): MarkArt {
    val background = icon.background ?: return flatArt(icon.foreground)
    val fore = safeZone(icon.foreground)
    val back = safeZone(background)
    val image = Pixels(fore.width, fore.width, IntArray(fore.argb.size) { if (alpha(back.argb[it]) == 0) fore.argb[it] else over(fore.argb[it], back.argb[it]) })
    // A foreground that reaches the rim brings its own ground, an empty one leaves the mark to the background, and a
    // clear background is no ground.
    val clear = back.argb.count(::isOpaque) * 2 < back.argb.size
    return if (reachesRim(fore) || clear || isNearlyEmpty(fore)) flatArt(image) else MarkArt(image, fore, back.argb)
}

/** The art of an icon made of one [image], on the ground its edge shows if it is a solid tile or disc. */
private fun flatArt(image: Pixels) = MarkArt(image, image, edgeOf(image)?.let { groundFrom(image, it) })

/** Whether [layer] is opaque around most of the rim of the disc an icon shows as. */
private fun reachesRim(layer: Pixels): Boolean {
    val rim = layer.argb.filterIndexed { i, _ -> fromMiddleSquared(i, layer.width) in 0.42 * 0.42..0.48 * 0.48 }
    return rim.count(::isOpaque) * 2 > rim.size
}

/** The plain color or straight gradient of a tile, carried across all of [image] from the pixels along its [edge]. */
private fun groundFrom(image: Pixels, edge: List<Int>): IntArray {
    val side = image.width
    val middleX = edge.sumOf { it % side } / edge.size.toDouble()
    val middleY = edge.sumOf { it / side } / edge.size.toDouble()
    val spreadX = edge.sumOf { (it % side - middleX).squared() }.coerceAtLeast(1.0)
    val spreadY = edge.sumOf { (it / side - middleY).squared() }.coerceAtLeast(1.0)

    // The edge goes all the way round, so how the color changes across tells apart from how it changes down.
    val planes = CHANNELS.map { channel ->
        val mean = edge.sumOf { channel(image.argb[it]) } / edge.size.toDouble()
        val across = edge.sumOf { (it % side - middleX) * (channel(image.argb[it]) - mean) } / spreadX
        val down = edge.sumOf { (it / side - middleY) * (channel(image.argb[it]) - mean) } / spreadY
        IntArray(image.argb.size) { (mean + across * (it % side - middleX) + down * (it / side - middleY)).toInt().coerceIn(0, 255) }
    }
    return IntArray(image.argb.size) { rgb(planes[0][it], planes[1][it], planes[2][it]) }
}

/** The pixels along the edge of [image]'s opaque shape inside the disc, if that fills enough of its bounds to be a backing tile or disc, not a bare mark. */
private fun edgeOf(image: Pixels): List<Int>? {
    val side = image.width
    val inside = BooleanArray(image.argb.size) { inDisc(it, side) && isOpaque(image.argb[it]) }
    val shape = inside.indices.filter { inside[it] }
    if (shape.isEmpty()) return null

    val wide = shape.maxOf { it % side } - shape.minOf { it % side } + 1
    val tall = shape.last() / side - shape.first() / side + 1
    if (shape.size < wide * tall * SOLID_SHARE) return null
    return shape.filter { i -> !allAround(i, side, EDGE_SHARE) { inside[it] } }
}

private fun inDisc(i: Int, side: Int) = fromMiddleSquared(i, side) <= 0.25

/** The square of how far pixel [i] of an image [side] across is from its middle, as a share of [side]. */
private fun fromMiddleSquared(i: Int, side: Int): Double {
    val x = (i % side + 0.5) / side - 0.5
    val y = (i / side + 0.5) / side - 0.5
    return x * x + y * y
}
