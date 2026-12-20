package com.sqftware.orbitlauncher.ui.theme

import androidx.compose.ui.graphics.Color

// Christmas Eve: candle gold and holly red on a deep fir green by night, and the same inked on snow by day.
private val Fir = Color(0xFF0C2118)
private val Candle = Color(0xFFF0CB7E)
private val FreshSnow = Color(0xFFF7F5EE)
private val Holly = Color(0xFFF0796A)

internal val ChristmasPalette = Palette(
    deep = Fir,
    accent = Candle,
    pale = FreshSnow,
    spark = Color(0xFFFFF3D0),
    warm = Holly,
    alarm = Color(0xFFFF8A80),
    ringMark = Color(0xFFE3EDE2),
)

/** The night outside: ice blue on a snowy midnight, its windows lit gold. */
internal val ChristmasWinterNight = Palette(
    deep = Color(0xFF0D1830),
    accent = Color(0xFFA9CCF2),
    pale = Color(0xFFEEF4FC),
    spark = Color(0xFFF6FAFF),
    warm = Candle,
    alarm = Color(0xFFFF8A80),
    ringMark = Color(0xFFD5E4F5),
)

/** A candy cane: its red and white on mulled wine, with a mint leaf. */
internal val ChristmasCandyCane = Palette(
    deep = Color(0xFF2B0B12),
    accent = Color(0xFFF9ABA4),
    pale = Color(0xFFFFF3F0),
    spark = Color(0xFFFFF9F7),
    warm = Color(0xFF93D8B6),
    alarm = Color(0xFFFFB4A0),
    ringMark = Color(0xFFF8DEDA),
)

/** The edge of an ornament, a gift or a peppermint, which like a planet's edge has to show on any patch of the wallpaper. */
val OrnamentEdge = DiscEdge(outer = Fir.copy(alpha = 0.65f), inner = FreshSnow.copy(alpha = 0.85f))

/** A glass ornament from its lit side to its shaded one, the shine on it, and the gold of its cap, a ribbon and a star. */
val OrnamentGlass = listOf(Color(0xFFF26A5A), Color(0xFFC62A2F), Color(0xFF7D1220))
val OrnamentShine = Color.White.copy(alpha = 0.55f)
val Gilt = Color(0xFFF2C75C)
val GiltShade = Color(0xFFBF8A2B)

/** A gift's paper and the shade along its lid. */
val GiftPaper = Color(0xFF2F7D4F)
val GiftShade = Color(0xFF1F5C39)

/** A peppermint's red stripes on its white, and its clear wrapper. */
val MintRed = Color(0xFFD3323A)
val MintWhite = Color(0xFFFDF6F2)
val MintWrapper = MintWhite.copy(alpha = 0.75f)

/** Fir needles in three lights, a garland's and a tree's, and the tree's trunk. */
val NeedleDark = Color(0xFF17492F)
val Needle = Color(0xFF26693F)
val NeedleLight = Color(0xFF4B9560)
val FirTrunk = Color(0xFF5B3D28)

/** Christmas lights in the order they are strung, and the wire they hang on. */
val FairyLights = listOf(Color(0xFFFF5B4F), Color(0xFFFFD15C), Color(0xFF58D68A), Color(0xFF5DB4FF), Color(0xFFFF8AC2))
val FairyWire = Color(0xFF3C7F57)

/** Snow lying on the ground and its blue shade, and the snow globe's night above it. */
val SnowGround = Color(0xFFF1F6FC)
val SnowShade = Color(0xFFB7CBE4)
val GlobeSky = listOf(Color(0xFF14264A), Color(0xFF3B5E8F))
val GlobeGlass = Color.White.copy(alpha = 0.35f)

/**
 * The village scene: its sky from its top to the horizon, its moon and stars, hills from far to near with the moon along
 * their crests, and the woods on them. Its snow is moonlit rather than white, so a collection card's pale text reads
 * over the sky and the hills (held by `LauncherColorsTest`).
 */
val VillageSky = listOf(Color(0xFF070F26), Color(0xFF142650), Color(0xFF263C69), Color(0xFF3A4672))
val VillageMoon = Color(0xFFFFF6DC)
val VillageMoonGlow = Color(0xFFFFF0C8).copy(alpha = 0.28f)
val VillageStar = Color.White
val VillageHills = listOf(Color(0xFF293E67), Color(0xFF2D436C), Color(0xFF314872), Color(0xFF324973))
val VillageCrest = Color(0xFFDCE8F8).copy(alpha = 0.7f)
val VillageWoods = listOf(Color(0xFF1D2F54), Color(0xFF182A48), Color(0xFF12233B), Color(0xFF0C1A2A))

/** The village's cabins: their timber walls and doors, their lit windows, and the light those throw on the snow. */
val CabinWall = Color(0xFF5A3A2C)
val CabinWallShade = Color(0xFF402820)
val CabinWindow = Color(0xFFFFD27A)
val CabinGlow = Color(0xFFFFC46B).copy(alpha = 0.4f)
val ChimneySmoke = Color(0xFFDDE6F3).copy(alpha = 0.22f)
