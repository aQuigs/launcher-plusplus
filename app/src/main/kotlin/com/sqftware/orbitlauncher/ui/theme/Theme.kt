package com.sqftware.orbitlauncher.ui.theme

import androidx.compose.material3.Shapes
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTonalElevationEnabled
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import com.sqftware.orbitlauncher.domain.CardColour
import com.sqftware.orbitlauncher.domain.Colourway

// Only this package names a colour, and the rest of the app reaches them through the scheme's roles or the tokens here.

/**
 * The few colours a theme is made of, from which both its schemes are drawn: the [deep] ground of what floats, ink by
 * day; its [accent] and [warm] second accent; the [pale] of text by night; the [spark] of what is lit on the ring and
 * the [ringMark] of its track by night; the [alarm] of errors; and the [frost] that frosts the day's glass.
 */
internal class Palette(
    val deep: Color,
    val accent: Color,
    val pale: Color,
    val spark: Color,
    val warm: Color,
    val alarm: Color,
    val frost: Color = Color.White,
    val ringMark: Color = frost,
    // Cards on a ground of the theme's own, the same whatever the wallpaper, rather than the scheme's tinted glass.
    val cards: CardTints? = null,
) {
    val glass = frost.copy(alpha = 0.1f)
    val dayGlass = frost.copy(alpha = 0.35f)
    val dayWarm = lerp(warm, deep, 0.5f)
    val mist = lerp(pale, deep, 0.28f)
    val dayAccent = lerp(deep, accent, 0.4f)
}

/**
 * The home ring's marks that lie on the wallpaper (its track and the lines between its slots, the emblem's edge, the ring
 * round a fold target), inked for the wallpaper like the scheme.
 */
class RingColors(val mark: Color, val starLine: Color, val lit: Color)

/**
 * The edge of a folder's glass disc: a dark line round a light one, the same in both schemes. The scheme follows the
 * wallpaper as a whole, but a disc sits on one patch of it, which may be light under the night scheme or dark under the
 * day's, so one of the two lines has to stand out on whatever is there.
 */
class DiscEdge(val outer: Color, val inner: Color)

/**
 * The background of a collection card of each [CardColour], over the [ground] it is seen on, and the [text] colours a
 * card's text comes in.
 */
class CardTints private constructor(private val tints: List<Color>, ground: Color, val text: List<Color>) {
    private val swatches = tints.map { it.compositeOver(ground) }

    fun of(colour: CardColour): Color = tints[colour.ordinal]

    /** [colour] made opaque as a card shows it on the wallpaper its scheme is for, so a swatch on any ground looks like the card. */
    fun swatch(colour: CardColour): Color = swatches[colour.ordinal]

    companion object {
        /**
         * Cards of the scheme's [glass] for [CardColour.Plain], and for the rest their hue drawn into the glass at [alpha],
         * deep by night and frosted by day as the [wallpaper] the scheme is for, so the text reads as it does on glass.
         */
        internal fun glass(glass: Color, wallpaper: Color, alpha: Float, text: List<Color>) =
            CardTints(CardColour.entries.map { colour -> colour.hue?.let { lerp(wallpaper, it, 0.35f).copy(alpha = alpha) } ?: glass }, wallpaper, text)

        /** Cards on an opaque [ground] of the theme's own, whatever the wallpaper: each hue washed over it at [alpha], a plain card bare. */
        internal fun ground(ground: Color, alpha: Float, text: List<Color>) =
            CardTints(CardColour.entries.map { it.hue?.copy(alpha = alpha) ?: Color.Transparent }, ground, text)
    }
}

// Every colour named here, so a new one does not compile until it has its hue.
internal val CardColour.hue: Color?
    get() = when (this) {
        CardColour.Plain -> null
        CardColour.Red -> Color(0xFFE53935)
        CardColour.Orange -> Color(0xFFFB8C00)
        CardColour.Yellow -> Color(0xFFD4B000)
        CardColour.Green -> Color(0xFF43A047)
        CardColour.Teal -> Color(0xFF00ACC1)
        CardColour.Blue -> Color(0xFF1E88E5)
        CardColour.Purple -> Color(0xFF8E24AA)
        CardColour.Pink -> Color(0xFFEC407A)
    }

/**
 * Everything a theme sets for one kind of wallpaper, a dark or a light one. A card's tint is its hue drawn into the
 * scheme's scrim, the deep by night and frost by day as the wallpaper is, at [cardAlpha]; a plain card is the card glass.
 */
internal class LauncherLook(
    val colors: ColorScheme,
    val ring: RingColors,
    val panelMark: Color,
    val tonalEdge: Color,
    // Picked from the finished scheme's roles, so a box follows a role's tweak.
    boxes: ColorScheme.() -> BoxColors,
    cardAlpha: Float,
    cards: CardTints?,
) {
    val boxes = colors.boxes()
    val cardTints = cards ?: CardTints.glass(colors.surfaceVariant, colors.scrim, cardAlpha, listOf(colors.onSurface, colors.onSurfaceVariant))
}

internal fun lookOf(colourway: Colourway, lightWallpaper: Boolean): LauncherLook {
    val palette = paletteOf(colourway)
    return if (lightWallpaper) palette.dayLook() else palette.nightLook()
}

// Every colourway named here, so a new one does not compile until it has its colours.
private fun paletteOf(colourway: Colourway): Palette = when (colourway) {
    Colourway.Midnight -> SpacePalette
    Colourway.Nebula -> SpaceNebula
    Colourway.Aurora -> SpaceAurora
    Colourway.Mars -> SpaceMars
    Colourway.Brass -> ClockworkPalette
    Colourway.Steel -> ClockworkSteel
    Colourway.RoseGold -> ClockworkRoseGold
    Colourway.Emerald -> ClockworkEmerald
    Colourway.Parchment -> AtlasPalette
    Colourway.Nautical -> AtlasNautical
    Colourway.Desert -> AtlasDesert
    Colourway.Forest -> AtlasForest
    Colourway.Sand -> ZenPalette
    Colourway.Fern -> ZenFern
    Colourway.Slate -> ZenSlate
    Colourway.Sakura -> ZenSakura
    Colourway.Sumi -> InkPalette
    Colourway.Indigo -> InkIndigo
    Colourway.Sepia -> InkSepia
    Colourway.Lime -> GermPalette
    Colourway.Coral -> PaperPalette
    Colourway.Ice -> CrystalPalette
    Colourway.Green -> GreenCorePalette
    Colourway.Classic -> OldSchoolPalette
    Colourway.Nord -> SkyrimPalette
    Colourway.Phosphor -> FalloutPalette
    Colourway.Vice -> GtaPalette
    Colourway.Evergreen -> ChristmasPalette
    Colourway.WinterNight -> ChristmasWinterNight
    Colourway.CandyCane -> ChristmasCandyCane
}

val LocalRingColors = staticCompositionLocalOf { lookOf(Colourway.Midnight, lightWallpaper = false).ring }

/**
 * The faint marks the theme scatters over a full-screen panel's veil, at their brightest; each is dimmer by its own
 * share. Pale on the night's dark veil, and on the day's frosted one the accent inked towards the deep, so they show
 * without turning a panel busy.
 */
val LocalPanelMark = staticCompositionLocalOf { lookOf(Colourway.Midnight, lightWallpaper = false).panelMark }

/** The rim of a tonal button, whose tint is too faint to hold its edge on a light wallpaper. */
val LocalTonalEdge = staticCompositionLocalOf { lookOf(Colourway.Midnight, lightWallpaper = false).tonalEdge }

val LocalCardTints = staticCompositionLocalOf { lookOf(Colourway.Midnight, lightWallpaper = false).cardTints }

/** What a glyph is drawn in before `Icon` tints it, as Material's own icons are. */
val GlyphFill = Color.Black

/**
 * Built with the full constructor, so no role is left on Material's stock greys. The surfaces come in two tiers of the
 * deep. What lies behind a page's content lets the wallpaper through: pages are clear, `surface` (every default
 * container) and cards are faint glass, and full-screen panels (the drawer, and every `Panel`) take the veil of
 * `surfaceDim` from their one `PanelGround`, so a container on one never stacks a second veil. Menus and dialogs float
 * on the same ground made opaque, so they read as the drawer does. A box on each of those grounds, and anything that
 * floats over other content (a bin, edit handles), takes its fill from the look's `BoxColors`, which picks it from the
 * opaque `surfaceContainer` tiers so the icons beneath do not show through. A tonal button's `secondaryContainer` is a faint tint, of the deep by night
 * and frost by day, rimmed by the tonal edge, so it shows on a light wallpaper without drawing the eye. Content colours
 * are all opaque, so their contrast does not hang on the wallpaper.
 */
private fun Palette.nightLook() = LauncherLook(
    colors = ColorScheme(
        primary = accent,
        onPrimary = deep,
        primaryContainer = lerp(deep, accent, 0.5f),
        onPrimaryContainer = pale,
        inversePrimary = lerp(accent, deep, 0.5f),
        secondary = mist,
        onSecondary = deep,
        secondaryContainer = deep.copy(alpha = 0.25f),
        onSecondaryContainer = pale,
        tertiary = warm,
        onTertiary = deep,
        tertiaryContainer = lerp(deep, warm, 0.5f),
        onTertiaryContainer = pale,
        background = Color.Transparent,
        onBackground = pale,
        surface = glass,
        onSurface = pale,
        surfaceVariant = glass,
        onSurfaceVariant = mist,
        surfaceTint = accent,
        inverseSurface = pale,
        inverseOnSurface = deep,
        error = alarm,
        onError = deep,
        errorContainer = lerp(deep, alarm, 0.5f),
        onErrorContainer = pale,
        outline = lerp(pale, deep, 0.4f),
        outlineVariant = frost.copy(alpha = 0.16f),
        scrim = deep,
        surfaceBright = lerp(deep, frost, 0.22f),
        // Dense enough that text on the drawer still reads over a white wallpaper.
        surfaceDim = deep.copy(alpha = 0.85f),
        surfaceContainerLowest = deep.copy(alpha = 0.6f),
        surfaceContainerLow = lerp(deep, frost, 0.1f),
        surfaceContainer = lerp(deep, frost, 0.14f),
        surfaceContainerHigh = lerp(deep, frost, 0.18f),
        surfaceContainerHighest = lerp(deep, frost, 0.22f),
        primaryFixed = accent,
        primaryFixedDim = lerp(accent, deep, 0.2f),
        onPrimaryFixed = deep,
        onPrimaryFixedVariant = lerp(deep, accent, 0.3f),
        secondaryFixed = pale,
        secondaryFixedDim = lerp(pale, deep, 0.2f),
        onSecondaryFixed = deep,
        onSecondaryFixedVariant = lerp(deep, pale, 0.3f),
        tertiaryFixed = warm,
        tertiaryFixedDim = lerp(warm, deep, 0.2f),
        onTertiaryFixed = deep,
        onTertiaryFixedVariant = lerp(deep, warm, 0.3f),
    ),
    ring = RingColors(mark = ringMark, starLine = accent.copy(alpha = 0.7f), lit = spark),
    panelMark = pale.copy(alpha = 0.5f),
    tonalEdge = deep.copy(alpha = 0.5f),
    boxes = {
        BoxColors(surfaceVariant, surfaceContainer, floating = surfaceContainerHigh, lit = primaryContainer, onLit = onPrimaryContainer)
    },
    cardAlpha = 0.7f,
    cards = cards,
)

/**
 * The night's look turned over for a light wallpaper, which the system says wants dark text: the same two tiers, with the
 * glass and the veil frosted instead of deep, what floats opaque lit frost, and deep ink for content. The scrim turns to
 * frost too, so the shades that lift the chevron and the navigation icons off the wallpaper stay light behind dark marks.
 * The fixed roles, the clear background and the tint stay the night's.
 */
private fun Palette.dayLook() = nightLook().let { night ->
    LauncherLook(
        colors = night.colors.copy(
            primary = lerp(deep, accent, 0.3f),
            onPrimary = pale,
            primaryContainer = lerp(frost, accent, 0.5f),
            onPrimaryContainer = deep,
            inversePrimary = accent,
            secondary = lerp(deep, pale, 0.3f),
            onSecondary = pale,
            secondaryContainer = dayGlass,
            onSecondaryContainer = deep,
            tertiary = dayWarm,
            onTertiary = pale,
            tertiaryContainer = lerp(frost, warm, 0.5f),
            onTertiaryContainer = deep,
            onBackground = deep,
            surface = dayGlass,
            onSurface = deep,
            surfaceVariant = dayGlass,
            onSurfaceVariant = lerp(deep, pale, 0.25f),
            inverseSurface = deep,
            inverseOnSurface = pale,
            error = lerp(alarm, deep, 0.5f),
            onError = pale,
            errorContainer = lerp(frost, alarm, 0.4f),
            onErrorContainer = deep,
            outline = lerp(deep, pale, 0.5f),
            outlineVariant = deep.copy(alpha = 0.16f),
            scrim = frost,
            surfaceBright = frost,
            // Dense enough that text on the drawer still reads over a dark patch of the wallpaper.
            surfaceDim = pale.copy(alpha = 0.92f),
            surfaceContainerLowest = pale.copy(alpha = 0.6f),
            surfaceContainerLow = lerp(frost, pale, 0.4f),
            surfaceContainer = lerp(frost, pale, 0.6f),
            surfaceContainerHigh = lerp(frost, pale, 0.8f),
            surfaceContainerHighest = pale,
        ),
        ring = RingColors(mark = deep, starLine = dayAccent.copy(alpha = 0.7f), lit = dayWarm),
        panelMark = dayAccent.copy(alpha = 0.4f),
        tonalEdge = night.tonalEdge,
        // The day's grounds are near the frost its tiers climb to, so a box on one is inked a step towards the deep instead.
        boxes = {
            val inked = lerp(surfaceContainerHighest, onSurface, 0.1f)
            BoxColors(surfaceVariant, inked, floating = inked, lit = primaryContainer, onLit = onPrimaryContainer)
        },
        cardAlpha = 0.75f,
        cards = cards,
    )
}

@Composable
fun LauncherTheme(colourway: Colourway, lightWallpaper: Boolean, typography: Typography, shapes: Shapes, content: @Composable () -> Unit) {
    val look = remember(colourway, lightWallpaper) { lookOf(colourway, lightWallpaper) }
    MaterialTheme(colorScheme = look.colors, typography = typography, shapes = shapes) {
        CompositionLocalProvider(
            // Pages sit straight on the wallpaper, so text defaults to the on-background colour; surfaces set their own.
            LocalContentColor provides look.colors.onBackground,
            LocalRingColors provides look.ring,
            LocalPanelMark provides look.panelMark,
            LocalTonalEdge provides look.tonalEdge,
            LocalCardTints provides look.cardTints,
            LocalBoxColors provides look.boxes,
            // Elevation would tint a pane on top of the container ladder, which already sets how lit each tier is.
            LocalTonalElevationEnabled provides false,
            content = content,
        )
    }
}
