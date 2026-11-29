package com.sqftware.orbitlauncher.domain

import kotlin.math.roundToInt

/** An image as packed ARGB pixels, non-premultiplied, row by row: [width] across and [height] down. */
class Pixels(val width: Int, val height: Int, val argb: IntArray = IntArray(width * height)) {
    init {
        require(argb.size == width * height)
    }

    operator fun get(x: Int, y: Int) = argb[y * width + x]
}

internal const val BLACK = 0xFF000000.toInt()
internal const val WHITE = 0xFFFFFFFF.toInt()

internal fun alpha(c: Int) = c ushr 24
internal fun red(c: Int) = c shr 16 and 0xFF
internal fun green(c: Int) = c shr 8 and 0xFF
internal fun blue(c: Int) = c and 0xFF
/** Whether [c] is more there than not. */
internal fun isOpaque(c: Int) = alpha(c) >= 128
internal fun argb(a: Int, r: Int, g: Int, b: Int) = a shl 24 or (r shl 16) or (g shl 8) or b
internal fun rgb(r: Int, g: Int, b: Int) = argb(0xFF, r, g, b)
internal fun opaque(c: Int) = c or BLACK
internal fun luma(c: Int) = (red(c) + green(c) + blue(c)) / 3

internal fun mean(cs: List<Int>) = rgb(cs.sumOf { red(it) } / cs.size, cs.sumOf { green(it) } / cs.size, cs.sumOf { blue(it) } / cs.size)

/** [top] laid over [under] by its alpha. */
internal fun over(top: Int, under: Int): Int {
    val a = alpha(top) / 255f
    return argb(
        maxOf(alpha(top), alpha(under)),
        blend(red(top), red(under), a),
        blend(green(top), green(under), a),
        blend(blue(top), blue(under), a),
    )
}

private fun blend(top: Int, under: Int, a: Float) = (top * a + under * (1 - a)).roundToInt()

/** The opaque colour [f] of the way from [from] to [to], channel by channel. */
internal fun lerpRgb(from: Int, to: Int, f: Double): Int {
    return rgb(lerp(red(from), red(to), f), lerp(green(from), green(to), f), lerp(blue(from), blue(to), f))
}

private fun lerp(from: Int, to: Int, f: Double) = (from + (to - from) * f).roundToInt()
