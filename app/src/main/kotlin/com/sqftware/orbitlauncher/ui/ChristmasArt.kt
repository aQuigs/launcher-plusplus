package com.sqftware.orbitlauncher.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.sqftware.orbitlauncher.domain.FolderLook
import com.sqftware.orbitlauncher.domain.RingItem
import com.sqftware.orbitlauncher.ui.theme.FairyLights
import com.sqftware.orbitlauncher.ui.theme.FairyWire
import com.sqftware.orbitlauncher.ui.theme.FirTrunk
import com.sqftware.orbitlauncher.ui.theme.GiftPaper
import com.sqftware.orbitlauncher.ui.theme.GiftShade
import com.sqftware.orbitlauncher.ui.theme.GlobeGlass
import com.sqftware.orbitlauncher.ui.theme.GlobeSky
import com.sqftware.orbitlauncher.ui.theme.Gilt
import com.sqftware.orbitlauncher.ui.theme.GiltShade
import com.sqftware.orbitlauncher.ui.theme.MintRed
import com.sqftware.orbitlauncher.ui.theme.MintWhite
import com.sqftware.orbitlauncher.ui.theme.MintWrapper
import com.sqftware.orbitlauncher.ui.theme.NeedleDark
import com.sqftware.orbitlauncher.ui.theme.Needle
import com.sqftware.orbitlauncher.ui.theme.NeedleLight
import com.sqftware.orbitlauncher.ui.theme.OrnamentEdge
import com.sqftware.orbitlauncher.ui.theme.OrnamentGlass
import com.sqftware.orbitlauncher.ui.theme.OrnamentShine
import com.sqftware.orbitlauncher.ui.theme.RingColors
import com.sqftware.orbitlauncher.ui.theme.SnowGround
import com.sqftware.orbitlauncher.ui.theme.SnowShade
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/** How many times a minute the lights on the snow globe's tree swell and dim. */
private const val TWINKLES_PER_TURN = 18

/** How many flakes fall in the snow globe, and how many times a minute the slowest crosses it. */
private const val GLOBE_FLAKES = 26
private const val GLOBE_FALLS = 5

/** How many needles the garland round the ring is made of, and how many lights are strung on it. */
private const val GARLAND_NEEDLES = 480
private const val GARLAND_LIGHTS = 32

/** How many swags the lights over the clock hang in, and how many lights each holds. */
private const val SWAGS = 3
private const val SWAG_LIGHTS = 6

/** How much of a folder's square the disc of previews takes on each look, which shows round it. */
private const val ORNAMENT_DISC = 0.74f
private const val GIFT_DISC = 0.7f
private const val PEPPERMINT_DISC = 0.64f

private const val PEPPERMINT_STRIPES = 8

/** How many times a peppermint turns round in the hour the folders' sky takes to turn once. */
private const val PEPPERMINT_TURNS_PER_HOUR = 20

/** Where the snow globe's tree wears its lights, in unit lengths about its middle, in the order they are strung. */
private val TreeLights = listOf(
    Offset(-0.09f, -0.36f), Offset(0.08f, -0.27f), Offset(-0.17f, -0.13f), Offset(0.02f, -0.08f), Offset(0.19f, -0.02f),
    Offset(-0.27f, 0.13f), Offset(-0.09f, 0.18f), Offset(0.11f, 0.15f), Offset(0.28f, 0.2f), Offset(-0.18f, 0.3f), Offset(0.05f, 0.31f),
)

/**
 * Christmas Eve: the emblem is a snow globe, snow falling in it on a tree whose lights twinkle, the ring an evergreen
 * garland strung with lights, more of them hung over the clock, folders are glass ornaments, wrapped gifts or turning
 * peppermints, snow falls over the launcher, the drawer is scattered with snowflakes, and a snowed-in village is a scene
 * the launcher's menu offers as the wallpaper.
 */
object ChristmasArt : ThemeArt {
    override val scene = SnowyVillage

    // The globe is lit the same in either scheme.
    override val hintInk: Color
        @Composable get() = SnowGround

    @Composable
    override fun EmblemFace(marked: Boolean, slowTurn: () -> Float, fastTurn: () -> Float, minuteOfDay: () -> Int, modifier: Modifier) {
        Spacer(
            modifier.graphicsLayer().drawWithCache {
                val radius = size.emblemRadius
                val center = size.center
                val globe = Path().apply { addOval(Rect(center, radius)) }
                val sky = Brush.verticalGradient(GlobeSky, center.y - radius, center.y + radius)
                val shine = Stroke(2.dp.toPx(), cap = StrokeCap.Round)
                val tree = FirTree()
                val star = starPath(radius * 0.13f)
                onDrawBehind {
                    drawCircle(sky, radius)
                    val turn = fastTurn()
                    clipPath(globe) {
                        drawOval(SnowShade, center + Offset(-radius * 1.3f, radius * 0.36f), Size(radius * 2f, radius * 1.2f))
                        drawOval(SnowGround, center + Offset(-radius * 0.9f, radius * 0.44f), Size(radius * 2.4f, radius * 1.2f))
                        if (marked) {
                            tree.draw(this, center + Offset(0f, radius * 0.45f), radius * 1.12f)
                            translate(center.x, center.y - radius * 0.66f) { drawPath(star, Gilt) }
                            TreeLights.forEachIndexed { index, at ->
                                // Each a little behind the one before it, so the light runs along the string.
                                val lit = 0.5f + 0.5f * sin(2 * PI.toFloat() * (cycles(turn, TWINKLES_PER_TURN) + index * 0.37f))
                                drawLight(index, center + at * radius, radius * 0.045f, lit)
                            }
                        }
                        GlobeFlakes.forEach { flake ->
                            val fallen = (flake.start + cycles(turn, flake.falls)).mod(1f)
                            val swayed = 0.05f * sin(2 * PI.toFloat() * (fallen * 2 + flake.start))
                            drawCircle(SnowGround, radius * flake.reach, center + Offset(flake.across + swayed, fallen * 2 - 1) * radius, alpha = 0.85f)
                        }
                    }
                    drawArc(GlobeGlass, 195f, 50f, false, center - Offset(radius, radius) * 0.86f, Size(radius, radius) * 1.72f, style = shine)
                }
            },
        )
    }

    /** An evergreen garland along the track, its needles brushed one way round and tipped in the mark's color, strung with lights. */
    override fun CacheDrawScope.ringMarks(track: RingTrack, iconSize: Float, colours: RingColors): DrawScope.(glow: Float, alpha: Float) -> Unit {
        val bushy = 9.dp.toPx()
        val stem = track.path()
        val thick = Stroke(bushy)
        // As long as the garland is bushy, as a share of the way round.
        val sprig = bushy / (2 * PI.toFloat() * track.radius)
        val needle = Stroke(1.5.dp.toPx(), cap = StrokeCap.Round)
        val thin = Stroke(1.dp.toPx(), cap = StrokeCap.Round)
        val shades = listOf(NeedleDark, Needle, NeedleLight).map { it to Path() }
        val tips = Path()
        val random = Random(24)
        repeat(GARLAND_NEEDLES) { index ->
            val along = (index + random.nextFloat()) / GARLAND_NEEDLES
            val out = (random.nextFloat() * 2 - 1) * bushy
            val root = track.at(along, out * 0.2f)
            val tip = track.at(along + sprig, out)
            shades[index % shades.size].second.apply { moveTo(root.x, root.y); lineTo(tip.x, tip.y) }
            if (index % 5 == 0) tips.apply { (root + (tip - root) * 0.6f).let { moveTo(it.x, it.y) }; lineTo(tip.x, tip.y) }
        }
        val lights = List(GARLAND_LIGHTS) { track.at((it + 0.5f) / GARLAND_LIGHTS, bushy * if (it % 2 == 0) 0.35f else -0.35f) }
        val bulb = 3.dp.toPx()
        val discs = Path().apply { track.slots.forEach { addOval(Rect(it, iconSize / 2 + 2.dp.toPx())) } }
        return { glow, alpha ->
            if (alpha > 0f) {
                clipPath(discs, ClipOp.Difference) {
                    drawPath(stem, NeedleDark, alpha, thick)
                    shades.forEach { (shade, needles) -> drawPath(needles, shade, alpha, needle) }
                    drawPath(tips, colours.mark, 0.5f * alpha, thin)
                    lights.forEachIndexed { index, at -> drawLight(index, at, bulb, 0.55f + 0.45f * glow, alpha) }
                }
            }
        }
    }

    /** Lights strung over the clock in swags from side to side. */
    @Composable
    override fun HomeHeader(discovery: String?, modifier: Modifier) = Spacer(
        modifier.fillMaxWidth().height(30.dp).drawWithCache {
            val span = size.width / SWAGS
            val dip = size.height * 0.6f
            val bulb = 3.4.dp.toPx()
            val wire = Path().apply {
                moveTo(0f, 0f)
                repeat(SWAGS) { quadraticTo((it + 0.5f) * span, dip * 2, (it + 1) * span, 0f) }
            }
            val lights = List(SWAGS * SWAG_LIGHTS) {
                val along = (it % SWAG_LIGHTS + 0.5f) / SWAG_LIGHTS
                Offset((it / SWAG_LIGHTS + along) * span, 4 * dip * along * (1 - along) + bulb * 1.4f)
            }
            val line = Stroke(1.5.dp.toPx())
            onDrawBehind {
                drawPath(wire, FairyWire, style = line)
                lights.forEachIndexed { index, at -> drawLight(index, at, bulb, 0.8f) }
            }
        },
    )

    @Composable
    override fun folderWear(folder: RingItem.Folder): FolderWear {
        val style = LocalFolderStyle.current
        return when (style.look) {
            FolderLook.Gift -> FolderWear(GIFT_DISC, Modifier.gift())
            FolderLook.Peppermint -> FolderWear(PEPPERMINT_DISC, Modifier.peppermint { style.minutes() })
            // Ornaments, and a look of another theme's met before the theme's own is picked.
            else -> FolderWear(ORNAMENT_DISC, Modifier.ornament())
        }
    }

    @Composable
    override fun Weather(turn: () -> Float, modifier: Modifier) = DriftingWeather(Snowfall, turn, modifier)

    private val snowflakes = DrawerTileArt { Snowflakes(this, it) }

    override fun DrawScope.drawBackdrop(colour: Color, scrolled: Float) {
        if (colour.alpha <= 0f) return
        val faint = colour.copy(alpha = colour.alpha * 0.3f)
        forEachDrawerTile(scrolled) { origin, tile ->
            val built = with(snowflakes) { of(tile) }
            translate(origin.x, origin.y) { drawPath(built.arms, faint, style = built.line) }
        }
    }
}

/** A flake in the snow globe: where it starts down it and across it, how large it is, all in shares, and its falls a minute. */
private class GlobeFlake(val start: Float, val across: Float, val reach: Float, val falls: Int)

private val GlobeFlakes = Random(25).let { random ->
    List(GLOBE_FLAKES) {
        GlobeFlake(random.nextFloat(), random.nextFloat() * 2 - 1, 0.012f + 0.016f * random.nextFloat(), GLOBE_FALLS + random.nextInt(4))
    }
}

/** The [index]th light of a string, of [radius] at [at], [lit] from 0 to 1 in a halo of its own color. */
private fun DrawScope.drawLight(index: Int, at: Offset, radius: Float, lit: Float, alpha: Float = 1f) {
    val color = FairyLights[index % FairyLights.size]
    drawCircle(color, radius * 2.2f, at, alpha = 0.35f * lit * alpha)
    drawCircle(color, radius, at, alpha = (0.55f + 0.45f * lit) * alpha)
    drawCircle(SnowGround, radius * 0.4f, at - Offset(radius, radius) * 0.3f, alpha = 0.7f * lit * alpha)
}

/** A fir's three skirts of boughs, from its top down: how high each starts and its hem hangs, and half its width there. */
private val FirSkirts = listOf(Triple(1f, 0.62f, 0.2f), Triple(0.78f, 0.36f, 0.3f), Triple(0.55f, 0.1f, 0.4f))

/** A fir a unit tall standing on the origin: its [boughs], one shape, their right side shaded, snow lying on them, and its trunk. */
internal class FirTree {
    val boughs = Path()
    private val shade = Path()
    private val snow = Path()
    private val trunk = Rect(-0.035f, -0.14f, 0.035f, 0f)

    init {
        FirSkirts.forEach { (top, hem, half) ->
            boughs.addSkirt(top, hem, -half, half)
            shade.addSkirt(top, hem, half * 0.15f, half)
            fun up(share: Float) = -(hem + (top - hem) * share)
            for (side in listOf(-half, half)) {
                snow.moveTo(0f, -top)
                snow.quadraticTo(side * 0.22f, up(0.55f), side * 0.62f, up(0.34f))
                snow.quadraticTo(side * 0.3f, up(0.52f), 0f, up(0.7f))
                snow.close()
            }
        }
    }

    /** Draws it standing at [foot], [height] tall. */
    fun draw(scope: DrawScope, foot: Offset, height: Float) = scope.standing(foot, height) {
        drawRect(FirTrunk, trunk.topLeft, trunk.size)
        drawPath(boughs, Needle)
        drawPath(shade, NeedleDark)
        drawPath(snow, SnowGround)
    }

    /** A skirt of boughs from its [top] down to its scalloped [hem] between [from] and [to] across. */
    private fun Path.addSkirt(top: Float, hem: Float, from: Float, to: Float) {
        val scallop = (to - from) / 5
        moveTo(0f, -top)
        lineTo(from, -hem)
        repeat(5) { quadraticTo(from + (it + 0.5f) * scallop, 0.05f - hem, from + (it + 1) * scallop, -hem) }
        close()
    }
}

/** Draws something made a unit in size round the origin standing at [foot], [size] times as large. */
internal inline fun DrawScope.standing(foot: Offset, size: Float, draw: DrawScope.() -> Unit) = withTransform(
    {
        translate(foot.x, foot.y)
        scale(size, size, Offset.Zero)
    },
    draw,
)

/** A glass ornament a little larger than the item, lit from its upper left, hung from a gold cap and its loop. */
private fun Modifier.ornament(): Modifier = drawWithCache {
    val half = size.minDimension / 2
    val center = size.center + Offset(0f, half * 0.04f)
    val radius = half * 1.06f
    val glass = Path().apply { addOval(Rect(center, radius)) }
    val lit = center + Offset(-0.4f, -0.45f) * radius
    val shaded = Brush.radialGradient(OrnamentGlass, lit, radius * 1.7f)
    val capCenter = center - Offset(0f, radius)
    val cap = Size(half * 0.44f, half * 0.2f)
    val capCorner = capCenter - Offset(cap.width / 2, cap.height / 2)
    val rounded = CornerRadius(half * 0.05f)
    val loop = Stroke(1.5.dp.toPx())
    val shine = Stroke(half * 0.09f, cap = StrokeCap.Round)
    val edging = Edging(this, OrnamentEdge)
    onDrawBehind {
        drawCircle(GiltShade, half * 0.1f, capCenter - Offset(0f, half * 0.17f), style = loop)
        drawPath(glass, shaded)
        edged(glass, edging)
        drawArc(OrnamentShine, 190f, 55f, false, center - Offset(radius, radius) * 0.87f, Size(radius, radius) * 1.74f, style = shine)
        drawRoundRect(Gilt, capCorner, cap, rounded)
        drawRoundRect(GiltShade, capCorner, cap, rounded, style = loop)
    }
}

/** A gift as wide as the item, its lid a little wider, tied with a gold ribbon that meets in a bow on top. */
private fun Modifier.gift(): Modifier = drawWithCache {
    val half = size.minDimension / 2
    val center = size.center + Offset(0f, half * 0.06f)
    val corner = CornerRadius(half * 0.1f)
    val lidLow = center.y - half * 0.55f
    val box = RoundRect(Rect(center - Offset(half, half * 0.9f), center + Offset(half, half)), corner)
    val lid = RoundRect(Rect(center.x - half * 1.1f, center.y - half * 0.95f, center.x + half * 1.1f, lidLow), corner)
    val wrapped = Path().apply { addRoundRect(box); addRoundRect(lid) }
    val ribbonHalf = half * 0.14f
    val ribbon = Path().apply {
        addRect(Rect(center.x - ribbonHalf, lid.top, center.x + ribbonHalf, box.bottom))
        addRect(Rect(box.left, center.y - ribbonHalf, box.right, center.y + ribbonHalf))
    }
    val knot = Offset(center.x, lid.top)
    val bow = Path().apply {
        for (side in listOf(-1f, 1f)) {
            moveTo(knot.x, knot.y)
            cubicTo(knot.x + side * half * 0.25f, knot.y - half * 0.5f, knot.x + side * half * 0.75f, knot.y - half * 0.35f, knot.x + side * half * 0.5f, knot.y - half * 0.02f)
            close()
        }
    }
    val fold = Stroke(1.dp.toPx())
    val edging = Edging(this, OrnamentEdge)
    onDrawBehind {
        edged(wrapped, edging)
        drawPath(wrapped, GiftPaper)
        drawRect(GiftShade, Offset(box.left, lidLow), Size(box.width, half * 0.09f))
        drawPath(ribbon, Gilt)
        edged(bow, edging)
        drawPath(bow, Gilt)
        drawPath(bow, GiltShade, style = fold)
        drawCircle(GiltShade, half * 0.1f, knot)
    }
}

/** A peppermint in a clear wrapper twisted at either side, its red stripes curling out and turning as the [minutes] go by. */
private fun Modifier.peppermint(minutes: () -> Float): Modifier = drawWithCache {
    val half = size.minDimension / 2
    val center = size.center
    val radius = half * 0.98f
    val candy = Path().apply { addOval(Rect(center, radius)) }
    val stripes = Path().apply {
        val step = 360f / PEPPERMINT_STRIPES
        repeat(PEPPERMINT_STRIPES) { index ->
            val start = index * step
            fun spot(degrees: Float, reach: Float) = center + direction(start + degrees) * (radius * reach)
            val rim = spot(step * 1.1f, 1f)
            val bend = spot(step * 0.2f, 0.6f)
            val back = spot(step * 0.7f, 0.6f)
            moveTo(center.x, center.y)
            quadraticTo(bend.x, bend.y, rim.x, rim.y)
            arcTo(Rect(center, radius), start + step * 1.1f - 90f, step * 0.5f, false)
            quadraticTo(back.x, back.y, center.x, center.y)
            close()
        }
    }
    val wrapper = Path().apply {
        for (side in listOf(-1f, 1f)) {
            moveTo(center.x + side * radius * 0.9f, center.y)
            // Short enough that the edges of two peppermints side by side in the dock never cross.
            lineTo(center.x + side * half * 1.16f, center.y - half * 0.32f)
            lineTo(center.x + side * half * 1.09f, center.y)
            lineTo(center.x + side * half * 1.16f, center.y + half * 0.32f)
            close()
        }
    }
    val edging = Edging(this, OrnamentEdge)
    onDrawBehind {
        edged(wrapper, edging)
        drawPath(wrapper, MintWrapper)
        drawPath(candy, MintWhite)
        rotate(minutes() * 6f * PEPPERMINT_TURNS_PER_HOUR) { drawPath(stripes, MintRed) }
        edged(candy, edging)
    }
}

/** A drawer tile scattered with six-armed snowflakes, the same on every tile and clear of its edges. */
private class Snowflakes(density: Density, size: Size) {
    val line = Stroke(with(density) { 1.dp.toPx() }, cap = StrokeCap.Round)
    val arms = Path().apply {
        val random = Random(12)
        val unit = with(density) { 1.dp.toPx() }
        val margin = unit * 28
        repeat(16) {
            val at = Offset(margin + random.nextFloat() * (size.width - margin * 2), margin + random.nextFloat() * (size.height - margin * 2))
            addSnowflake(at, unit * (8 + random.nextFloat() * 14), random.nextFloat() * 60f)
        }
    }

    private fun Path.addSnowflake(center: Offset, reach: Float, turned: Float) = repeat(6) { arm ->
        val along = turned + arm * 60f
        moveTo(center.x, center.y)
        (center + direction(along) * reach).let { lineTo(it.x, it.y) }
        for (branch in listOf(0.45f, 0.7f)) {
            val fork = center + direction(along) * (reach * branch)
            for (side in listOf(-1f, 1f)) {
                val end = fork + direction(along + side * 55f) * (reach * 0.28f)
                moveTo(fork.x, fork.y)
                lineTo(end.x, end.y)
            }
        }
    }
}
