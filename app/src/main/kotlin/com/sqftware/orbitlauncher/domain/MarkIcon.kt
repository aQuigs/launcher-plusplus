package com.sqftware.orbitlauncher.domain

import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sqrt

/** How much of its bounds a shape must fill to be a tile or a disc, which fills 0.79 of them, behind a mark. */
private const val SOLID_SHARE = 0.72

/** How far in from a shape's end its edge reaches, as a share of the icon. */
private const val EDGE_SHARE = 0.04

/** The color difference, of 765 from black to white, within which a pixel is its ground's color, and how much of a tile's edge must be. */
private const val GROUND_DIFFERENCE = 60
private const val GROUND_SHARE = 0.85

/** How far in a mark's soft edge, which takes some of the ground's color, reaches, as a share of the icon. */
private const val SOFT_SHARE = 0.015

/** The alpha, of 255, up to which a pixel is a gloss or a shadow over the icon's own ground, not mark; it fades in over as much again. */
private const val FAINT_ALPHA = 51

/** How far from the middle a mark reaches, as a share of the icon, and how far it may be shrunk and grown to. */
private const val MARK_REACH = 0.335
private val MARK_ZOOM = 0.5..1.8

/**
 * An app's icon as its mark alone, in its own colors and clear round it, for a theme to lay on a ground of its own. The
 * mark is moved to the middle and sized alike for every app.
 */
fun markIcon(icon: IconLayers): Pixels = framed(markOf(icon))

/** An adaptive icon's foreground, or the mark cut out of the layer that draws it on a ground. */
private fun markOf(icon: IconLayers): Pixels {
    val background = icon.background ?: return cutOut(icon.foreground)
    val fore = safeZone(icon.foreground)
    val back = safeZone(background)
    if (isNearlyEmpty(fore)) return cutOut(Pixels(fore.width, fore.height, IntArray(fore.argb.size) { over(fore.argb[it], back.argb[it]) }))
    return if (bringsGround(fore, back)) cutOut(fore) else fore
}

/** Whether [fore] draws its mark on a ground of its own: it reaches the rim, has no [back], or is a tile that would not show on it. */
private fun bringsGround(fore: Pixels, back: Pixels) =
    reachesRim(fore) || back.argb.count(::isOpaque) * 2 < back.argb.size || edgeOf(fore)?.let { isGround(back.argb, fore, it) } == true

/** Whether [image] is the color of the [ground] along most of its [edge]. */
private fun isGround(ground: IntArray, image: Pixels, edge: List<Int>) =
    edge.count { distance(image.argb[it], ground[it]) < GROUND_DIFFERENCE } > edge.size * GROUND_SHARE

/**
 * [image] without the solid tile or disc its mark stands on, as far as that runs in from its edge, so what the mark
 * encloses stays. All of it when there is no tile or nothing on it; one whose edge is no plain color or gradient, as a
 * photo's or a logo of many colors' is not, is no tile.
 */
private fun cutOut(image: Pixels): Pixels {
    val edge = edgeOf(image) ?: return image
    val ground = groundFrom(image, edge)
    if (!isGround(ground, image, edge)) return image

    val side = image.width
    val dropped = reached(image, ground, edge)
    val reach = (side * SOFT_SHARE).toInt().coerceAtLeast(1)
    val mark = Pixels(side, side, IntArray(image.argb.size) { i ->
        if (dropped[i]) return@IntArray 0
        var byGround = false
        var most = 0
        for (y in (i / side - reach).coerceAtLeast(0)..(i / side + reach).coerceAtMost(side - 1)) {
            for (x in (i % side - reach).coerceAtLeast(0)..(i % side + reach).coerceAtMost(side - 1)) {
                val near = y * side + x
                if (dropped[near]) byGround = true else most = maxOf(most, distance(image.argb[near], ground[near]))
            }
        }
        if (byGround) unmixed(image.argb[i], ground[i], distance(image.argb[i], ground[i]) / most.toDouble()) else image.argb[i]
    })
    return if (isNearlyEmpty(mark)) image else mark
}

/** The [color] of a pixel that is [share] mark and the rest [ground], with the ground taken out. */
private fun unmixed(color: Int, ground: Int, share: Double): Int {
    if (share <= 0) return 0
    val (r, g, b) = CHANNELS.map { (it(ground) + (it(color) - it(ground)) / share).roundToInt().coerceIn(0, 255) }
    return argb((alpha(color) * share).roundToInt(), r, g, b)
}

/** Which pixels of [image] are of its [ground] or clear, all the way from its [edge]. */
private fun reached(image: Pixels, ground: IntArray, edge: List<Int>): BooleanArray {
    val side = image.width
    val reached = BooleanArray(image.argb.size)
    val next = ArrayDeque(edge)
    while (next.isNotEmpty()) {
        val i = next.removeLast()
        // A shadow round a tile is no part of the mark.
        if (reached[i] || isOpaque(image.argb[i]) && distance(image.argb[i], ground[i]) >= GROUND_DIFFERENCE) continue
        reached[i] = true
        if (i % side > 0) next += i - 1
        if (i % side < side - 1) next += i + 1
        if (i >= side) next += i - side
        if (i < image.argb.size - side) next += i + side
    }
    return reached
}

/** [mark] without its faint parts, as far as the disc an icon shows as lets it show, moved to the middle and sized to [MARK_REACH]. */
private fun framed(mark: Pixels): Pixels {
    val side = mark.width
    val shown = Pixels(side, side, IntArray(mark.argb.size) { if (inDisc(it, side)) withoutFaint(mark.argb[it]) else 0 })
    val marked = shown.argb.indices.filter { alpha(shown.argb[it]) > FAINT_ALPHA }
    if (marked.isEmpty()) return shown

    val middleX = (marked.minOf { it % side } + marked.maxOf { it % side } + 1) / 2.0
    val middleY = (marked.first() / side + marked.last() / side + 1) / 2.0
    val reach = sqrt(marked.maxOf { (it % side + 0.5 - middleX).squared() + (it / side + 0.5 - middleY).squared() })
    val zoom = (reach / side / MARK_REACH).coerceIn(MARK_ZOOM)
    return Pixels(side, side, IntArray(mark.argb.size) { i ->
        shown.between((i % side + 0.5 - side / 2.0) * zoom + middleX, (i / side + 0.5 - side / 2.0) * zoom + middleY)
    })
}

private fun withoutFaint(color: Int): Int {
    val there = ((alpha(color) - FAINT_ALPHA) / FAINT_ALPHA.toDouble()).coerceIn(0.0, 1.0)
    return argb((alpha(color) * there).roundToInt(), red(color), green(color), blue(color))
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
        if (px !in 0 until width || py !in 0 until height) continue
        val color = this[px, py]
        val share = alpha(color) * (1 - abs(x - 0.5 - px)) * (1 - abs(y - 0.5 - py))
        a += share
        r += red(color) * share
        g += green(color) * share
        b += blue(color) * share
    }
    return if (a < 0.5) 0 else argb(a.roundToInt(), (r / a).roundToInt(), (g / a).roundToInt(), (b / a).roundToInt())
}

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

    val reach = (side * EDGE_SHARE).toInt().coerceAtLeast(1)
    fun isInside(x: Int, y: Int) = x in 0 until side && y in 0 until side && inside[y * side + x]
    return shape.filterNot { i ->
        val x = i % side
        val y = i / side
        isInside(x - reach, y) && isInside(x + reach, y) && isInside(x, y - reach) && isInside(x, y + reach)
    }
}

private fun inDisc(i: Int, side: Int) = fromMiddleSquared(i, side) <= 0.25

/** The square of how far pixel [i] of an image [side] across is from its middle, as a share of [side]. */
private fun fromMiddleSquared(i: Int, side: Int): Double {
    val x = (i % side + 0.5) / side - 0.5
    val y = (i / side + 0.5) / side - 0.5
    return x * x + y * y
}
