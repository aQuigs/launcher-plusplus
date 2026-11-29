package com.sqftware.orbitlauncher.domain

/** The inks of a sunset postcard, from what is darkest on an icon through its middle and light to its lightest. */
internal val DARK_INK = 0xFF2A0E4A.toInt()
private val MIDDLE_INK = 0xFFD63C7E.toInt()
private val LIGHT_INK = 0xFFFF9A4D.toInt()
internal val PALE_INK = 0xFFFFEBC8.toInt()

/** The least range of light, of 255, that shades an icon: less is one flat color, shown by its mark's shape alone. */
private const val LEAST_RANGE = 13

/**
 * An app's icon printed as a sunset postcard: violet where it is dark, through pink and orange, to cream where it is
 * light, its own range of light stretched to the whole of the inks'.
 */
fun postcardIcon(icon: IconLayers): Pixels {
    val fore = if (icon.background == null) icon.foreground else safeZone(icon.foreground)
    val back = icon.background?.let(::safeZone)
    val light = IntArray(fore.argb.size) { luma(over(fore.argb[it], if (back == null) WHITE else over(back.argb[it], WHITE))) }

    // Only what shows sets the range, as what is clear counts as white in the corners a disc leaves out.
    var darkest = 255
    var lightest = 0
    light.forEachIndexed { i, shade ->
        if (inDisc(i, fore)) {
            darkest = minOf(darkest, shade)
            lightest = maxOf(lightest, shade)
        }
    }
    val range = lightest - darkest

    return Pixels(fore.width, fore.height, IntArray(light.size) { i ->
        ink(if (range < LEAST_RANGE) alpha(fore.argb[i]) / 255.0 else ((light[i] - darkest) / range.toDouble()).coerceIn(0.0, 1.0))
    })
}

private fun inDisc(i: Int, image: Pixels): Boolean {
    val x = (i % image.width + 0.5) / image.width - 0.5
    val y = (i / image.width + 0.5) / image.height - 0.5
    return x * x + y * y <= 0.25
}

/** The ink for [light], from 0 at the darkest to 1 at the lightest. */
private fun ink(light: Double): Int = when {
    light < 0.5 -> lerpRgb(DARK_INK, MIDDLE_INK, light * 2)
    light < 0.75 -> lerpRgb(MIDDLE_INK, LIGHT_INK, light * 4 - 2)
    else -> lerpRgb(LIGHT_INK, PALE_INK, light * 4 - 3)
}
