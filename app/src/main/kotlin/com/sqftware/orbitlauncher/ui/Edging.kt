package com.sqftware.orbitlauncher.ui

import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.sqftware.orbitlauncher.ui.theme.DiscEdge

/** The two lines of an [edge] a folder's shape is drawn in, so it shows on any patch of the wallpaper. */
internal class Edging(density: Density, val edge: DiscEdge) {
    val outer = Stroke(with(density) { 3.dp.toPx() })
    val inner = Stroke(with(density) { 1.dp.toPx() })
}

internal fun DrawScope.edged(shape: Path, edging: Edging) {
    drawPath(shape, edging.edge.outer, style = edging.outer)
    drawPath(shape, edging.edge.inner, style = edging.inner)
}
