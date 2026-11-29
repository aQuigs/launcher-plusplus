package com.sqftware.orbitlauncher.domain

/** A neon icon's ground, from its top through its middle to its bottom. */
private class NeonGround(private val top: Int, private val middle: Int, private val bottom: Int) {
    fun at(down: Double): Int = if (down < 0.5) lerpRgb(top, middle, down * 2) else lerpRgb(middle, bottom, down * 2 - 1)
}

/** The coast's sky as the sun goes down, for warm icons; its sea by neon, for cool ones; and its dusk, for the rest. */
private val SunsetGround = NeonGround(0xFF4A1462.toInt(), 0xFFD63C7E.toInt(), 0xFFFF9A4D.toInt())
private val SeaGround = NeonGround(0xFF12082E.toInt(), 0xFF0E6E8F.toInt(), 0xFF3FE0C5.toInt())
private val DuskGround = NeonGround(0xFF12082E.toInt(), 0xFF5B1A78.toInt(), 0xFFD63C7E.toInt())

/** What the mark is drawn in, a warm white. */
internal val NEON_INK = 0xFFFFF1E6.toInt()

/** The share of the strongest difference from the ground below which a pixel is taken for the ground. */
private const val GROUND_SHARE = 0.18

/** The least color difference, of 1 from black to white, that tells a mark from its ground at all. */
private const val LEAST_DIFFERENCE = 0.03

/** How much of its bounds a shape must fill to be a tile or a disc, which fills 0.79 of them, behind a mark. */
private const val SOLID_SHARE = 0.72

/** How far in from a shape's end its edge reaches, as a share of the icon. */
private const val EDGE_SHARE = 0.04

/** How strong, of all an icon's pixels, its warm or cool color must be for the icon to count as either. */
private const val COLORED_SHARE = 0.03

/**
 * An app's icon in the colors of a sunset over a neon coast: its mark in warm white on a gradient of the sunset, the sea
 * or the dusk, by whether its own colors are warm, cool or neither, so it still tells apart from the rest. The mark is
 * whatever differs from the icon's ground, drawn as strongly as it differs, so a mark's own shading stays.
 */
fun neonIcon(icon: IconLayers): Pixels {
    val art = artOf(icon)
    val side = art.image.width
    val ground = groundOf(art.image)
    val ink = art.ink()
    val out = Pixels(side, side)
    for (y in 0 until side) {
        val row = ground.at((y + 0.5) / side)
        for (x in 0 until side) out.argb[y * side + x] = lerpRgb(row, NEON_INK, ink[y * side + x])
    }
    return out
}

/** An icon's square [image], the color of the [ground] behind each pixel where it has one, and the layer that is certainly its [mark]. */
private class NeonArt(val image: Pixels, val mark: Pixels, val ground: (Int) -> Int?) {
    /** How much of the ink each pixel takes, from 0 on the ground to 1 in the mark. */
    fun ink(): DoubleArray {
        val differences = DoubleArray(image.argb.size) { i ->
            val color = image.argb[i]
            if (!inDisc(i, image.width)) 0.0 else alpha(color) / 255.0 * (ground(i)?.let { distance(color, it) / 765.0 } ?: 1.0)
        }
        // Short of the very strongest, which may be a stray pixel.
        val told = differences.copyOf().apply { sort() }
        val first = told.indexOfFirst { it >= LEAST_DIFFERENCE }
        if (first < 0) return DoubleArray(image.argb.size) { if (isOpaque(mark.argb[it])) 1.0 else 0.0 }
        val full = told[first + ((told.size - first) * 0.9).toInt()]
        return DoubleArray(differences.size) { ((differences[it] / full - GROUND_SHARE) / (1 - GROUND_SHARE)).coerceIn(0.0, 1.0) }
    }
}

private fun artOf(icon: IconLayers): NeonArt {
    val background = icon.background ?: return flatArt(icon.foreground)
    val fore = safeZone(icon.foreground)
    val back = safeZone(background)
    val image = Pixels(fore.width, fore.width, IntArray(fore.argb.size) { over(fore.argb[it], back.argb[it]) })
    // A foreground that reaches the rim brings its own ground, an empty one leaves the mark to the background, and a
    // clear background is no ground.
    val clear = back.argb.count(::isOpaque) * 2 < back.argb.size
    return if (reachesRim(fore) || clear || isNearlyEmpty(fore)) flatArt(image) else NeonArt(image, fore) { back.argb[it] }
}

/** The art of an icon made of one [image], on the ground of the color along its edge if it is a solid tile or disc. */
private fun flatArt(image: Pixels): NeonArt {
    val ground = edgeColor(image)
    return NeonArt(image, image) { ground }
}

/** Whether [layer] is opaque around most of the rim of the disc an icon shows as. */
private fun reachesRim(layer: Pixels): Boolean {
    var on = 0
    var opaque = 0
    layer.argb.forEachIndexed { i, color ->
        val d = fromMiddleSquared(i, layer.width)
        if (d in 0.42 * 0.42..0.48 * 0.48) {
            on++
            if (isOpaque(color)) opaque++
        }
    }
    return opaque * 2 > on
}

/** The mean color of the edge of [image]'s opaque shape inside the disc, if that fills enough of its bounds to be a backing tile or disc, not a bare mark. */
private fun edgeColor(image: Pixels): Int? {
    val side = image.width
    val inside = BooleanArray(image.argb.size) { inDisc(it, side) && isOpaque(image.argb[it]) }
    var count = 0
    var left = side
    var right = -1
    var top = side
    var bottom = -1
    for (y in 0 until side) for (x in 0 until side) {
        if (!inside[y * side + x]) continue
        count++
        left = minOf(left, x)
        right = maxOf(right, x)
        top = minOf(top, y)
        bottom = maxOf(bottom, y)
    }
    if (count == 0 || count < (right - left + 1) * (bottom - top + 1) * SOLID_SHARE) return null

    val reach = (side * EDGE_SHARE).toInt().coerceAtLeast(1)
    fun ends(x: Int, y: Int) = x !in 0 until side || y !in 0 until side || !inside[y * side + x]
    val edge = mutableListOf<Int>()
    for (y in top..bottom) for (x in left..right) {
        if (inside[y * side + x] && (ends(x - reach, y) || ends(x + reach, y) || ends(x, y - reach) || ends(x, y + reach))) edge += image[x, y]
    }
    return mean(edge)
}

private fun groundOf(image: Pixels): NeonGround {
    var warm = 0.0
    var cool = 0.0
    var opaque = 0
    for (c in image.argb) {
        if (!isOpaque(c)) continue
        val colored = (maxOf(red(c), green(c), blue(c)) - minOf(red(c), green(c), blue(c))) / 255.0
        opaque++
        if (red(c) >= maxOf(green(c), blue(c))) warm += colored else cool += colored
    }

    return when {
        maxOf(warm, cool) <= opaque * COLORED_SHARE -> DuskGround
        warm >= cool -> SunsetGround
        else -> SeaGround
    }
}

private fun inDisc(i: Int, side: Int) = fromMiddleSquared(i, side) <= 0.25

/** The square of how far pixel [i] of an image [side] across is from its middle, as a share of [side]. */
private fun fromMiddleSquared(i: Int, side: Int): Double {
    val x = (i % side + 0.5) / side - 0.5
    val y = (i / side + 0.5) / side - 0.5
    return x * x + y * y
}
