package com.sqftware.orbitlauncher.domain

import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sqrt

/** The share of the strongest difference from the ground below which a pixel is taken for the ground. */
private const val GROUND_SHARE = 0.18

/** The least color difference, of 1 from black to white, that tells a mark from its ground at all. */
private const val LEAST_DIFFERENCE = 0.03

/** How much of its bounds a shape must fill to be a tile or a disc, which fills 0.79 of them, behind a mark. */
private const val SOLID_SHARE = 0.72

/** How far in from a shape's end its edge reaches, as a share of the icon. */
private const val EDGE_SHARE = 0.04

/** The color difference, of 765 from black to white, within which a tile's edge is its ground's color, and how much of the edge must be. */
private const val TILE_DIFFERENCE = 60
private const val TILE_SHARE = 0.85

/** The ink a pixel starts to show at, the ink it is solid from, and the ink past which its color is the mark's own. */
private const val FAINT_INK = 0.12
private const val SOLID_INK = 0.5
private const val PURE_INK = 0.6

/** How far a pixel on a mark's soft edge, which takes some of the ground's color, looks for the mark's own, as a share of the icon. */
private const val SOFT_SHARE = 0.03

/** The least alpha, of 255, that counts toward a mark's bounds. */
private const val BOUNDS_ALPHA = 77

/** How far from the middle a mark reaches, as a share of the icon, and how far it may be shrunk and grown to. */
private const val MARK_REACH = 0.335
private val MARK_ZOOM = 0.5..1.8

/**
 * An app's icon as its mark alone, in its own colors and clear round it, for a theme to lay on a ground of its own. The
 * mark is moved to the middle and sized alike for every app.
 */
fun markIcon(icon: IconLayers): Pixels = framed(markOf(icon))

/** An adaptive icon's foreground, or the mark cut out of an icon that draws it on its ground. */
private fun markOf(icon: IconLayers): Pixels {
    val background = icon.background ?: return cutOut(icon.foreground)
    val fore = safeZone(icon.foreground)
    val back = safeZone(background)
    // A clear background is no ground, and an empty foreground leaves the mark to the background.
    val clear = back.argb.count(::isOpaque) * 2 < back.argb.size
    if (!clear && !isNearlyEmpty(fore) && !bringsGround(fore, back)) return fore
    val image = Pixels(fore.width, fore.height, IntArray(fore.argb.size) { if (alpha(back.argb[it]) == 0) fore.argb[it] else over(fore.argb[it], back.argb[it]) })
    return cutOut(image, whole = if (isNearlyEmpty(fore)) image else fore)
}

/** [mark], as far as the disc an icon shows as lets it show, moved to the middle and sized to [MARK_REACH]. */
private fun framed(mark: Pixels): Pixels {
    val side = mark.width
    val marked = mark.argb.indices.filter { alpha(mark.argb[it]) > BOUNDS_ALPHA && inDisc(it, side) }
    if (marked.isEmpty()) return mark

    val middleX = (marked.minOf { it % side } + marked.maxOf { it % side } + 1) / 2.0
    val middleY = (marked.first() / side + marked.last() / side + 1) / 2.0
    val reach = sqrt(marked.maxOf { (it % side + 0.5 - middleX).squared() + (it / side + 0.5 - middleY).squared() })
    val zoom = (reach / side / MARK_REACH).coerceIn(MARK_ZOOM)
    return Pixels(side, side, IntArray(mark.argb.size) { i ->
        mark.between((i % side + 0.5 - side / 2.0) * zoom + middleX, (i / side + 0.5 - side / 2.0) * zoom + middleY)
    })
}

/** The color at [x], [y], read between the pixels round it, each counting by its alpha so a clear one does not tint the rest. */
private fun Pixels.between(x: Double, y: Double): Int {
    val left = floor(x - 0.5).toInt()
    val top = floor(y - 0.5).toInt()
    var a = 0.0
    var r = 0.0
    var g = 0.0
    var b = 0.0
    for (py in top..top + 1) for (px in left..left + 1) {
        if (px !in 0 until width || py !in 0 until height || !inDisc(py * width + px, width)) continue
        val color = this[px, py]
        val share = alpha(color) * (1 - abs(x - 0.5 - px)) * (1 - abs(y - 0.5 - py))
        a += share
        r += red(color) * share
        g += green(color) * share
        b += blue(color) * share
    }
    return if (a < 0.5) 0 else argb(a.roundToInt(), (r / a).roundToInt(), (g / a).roundToInt(), (b / a).roundToInt())
}

/** Whether [fore] has a ground of its own behind its mark: it reaches the rim, or is a tile the color of [back]. */
private fun bringsGround(fore: Pixels, back: Pixels): Boolean {
    if (reachesRim(fore)) return true
    val edge = edgeOf(fore) ?: return false
    return isGround(back.argb, fore, edge)
}

/** Whether [image] is the color of the [ground] along most of its [edge]. */
private fun isGround(ground: IntArray, image: Pixels, edge: List<Int>) =
    edge.count { distance(image.argb[it], ground[it]) < TILE_DIFFERENCE } > edge.size * TILE_SHARE

/**
 * [image] without the solid tile or disc its mark stands on, or [whole] when there is none, or nothing on it. One whose
 * edge is no plain color or gradient, as a photo's or a logo of many colors' is not, is no tile.
 */
private fun cutOut(image: Pixels, whole: Pixels = image): Pixels {
    val edge = edgeOf(image) ?: return whole
    val ground = groundFrom(image, edge)
    if (!isGround(ground, image, edge)) return whole
    val ink = inkOn(image, ground) ?: return whole
    return Pixels(image.width, image.height, IntArray(ink.size) { i ->
        val there = smoothStep((ink[i] - FAINT_INK) / (SOLID_INK - FAINT_INK))
        if (there == 0.0) return@IntArray 0
        val color = image.argb[if (ink[i] > PURE_INK) i else pureNear(i, image.width, ink)]
        argb((there * 255).toInt(), red(color), green(color), blue(color))
    })
}

/** How much each pixel of [image] is mark, from 0 on its [ground] to 1, or null if nothing stands out from it. */
private fun inkOn(image: Pixels, ground: IntArray): DoubleArray? {
    val differences = DoubleArray(image.argb.size) { i ->
        val color = image.argb[i]
        // A shadow round a tile is neither its ground nor its mark.
        if (!inDisc(i, image.width) || !isOpaque(color)) 0.0 else alpha(color) / 255.0 * distance(color, ground[i]) / 765.0
    }
    // Short of the very strongest, which may be a stray pixel.
    val told = differences.filter { it >= LEAST_DIFFERENCE }.sorted()
    if (told.isEmpty()) return null
    val full = told[(told.size * 0.9).toInt()]
    return DoubleArray(differences.size) { ((differences[it] / full - GROUND_SHARE) / (1 - GROUND_SHARE)).coerceIn(0.0, 1.0) }
}

/** The nearest pixel to [i] that takes none of the ground's color, or [i] itself where the mark is faint all over. */
private fun pureNear(i: Int, side: Int, ink: DoubleArray): Int {
    val reach = (side * SOFT_SHARE).toInt().coerceAtLeast(1)
    var nearest = i
    var least = Int.MAX_VALUE
    for (dy in -reach..reach) for (dx in -reach..reach) {
        val x = i % side + dx
        val y = i / side + dy
        val far = dx * dx + dy * dy
        if (far >= least || x !in 0 until side || y !in 0 until side || ink[y * side + x] <= PURE_INK) continue
        nearest = y * side + x
        least = far
    }
    return nearest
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

private fun Double.squared() = this * this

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
