package com.sqftware.orbitlauncher.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import com.sqftware.orbitlauncher.ui.theme.TomatoGlint
import com.sqftware.orbitlauncher.ui.theme.TomatoLeaf
import com.sqftware.orbitlauncher.ui.theme.TomatoLeafShade
import com.sqftware.orbitlauncher.ui.theme.TomatoSkin

private const val LEAVES = 5

/** Draws a cherry tomato in place of the content, which keeps its touches and its name for screen readers. */
internal fun Modifier.tomato(): Modifier = drawWithCache {
    val radius = size.minDimension * 0.44f
    val middle = size.center + Offset(0f, size.minDimension * 0.04f)
    val skin = Brush.radialGradient(TomatoSkin, middle - Offset(radius * 0.35f, radius * 0.4f), radius * 1.5f)
    val crown = middle - Offset(0f, radius * 0.72f)
    val leaf = Path().apply {
        moveTo(crown.x, crown.y)
        quadraticTo(crown.x + radius * 0.18f, crown.y + radius * 0.12f, crown.x, crown.y + radius * 0.62f)
        quadraticTo(crown.x - radius * 0.18f, crown.y + radius * 0.12f, crown.x, crown.y)
    }
    onDrawWithContent {
        drawCircle(skin, radius, middle)
        rotate(-35f, middle) {
            drawOval(TomatoGlint, middle - Offset(radius * 0.2f, radius * 0.72f), Size(radius * 0.4f, radius * 0.2f))
        }
        drawLine(TomatoLeafShade, crown, crown - Offset(radius * 0.06f, radius * 0.34f), radius * 0.1f, StrokeCap.Round)
        repeat(LEAVES) { rotate((it - LEAVES / 2) * 46f, crown) { drawPath(leaf, if (it % 2 == 0) TomatoLeaf else TomatoLeafShade) } }
    }
}
