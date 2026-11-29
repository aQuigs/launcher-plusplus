package com.sqftware.orbitlauncher.ui

import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.sqftware.orbitlauncher.domain.AppEntry
import com.sqftware.orbitlauncher.domain.EntryKind
import com.sqftware.orbitlauncher.domain.NameRoom
import com.sqftware.orbitlauncher.domain.NameWidths
import com.sqftware.orbitlauncher.domain.Unread
import com.sqftware.orbitlauncher.ui.theme.legible
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * One app as a round icon, named by its label for screen readers, with a badge for its [unread] notifications. A tap
 * launches it, a double tap [clears][onClearBadge] what its badge holds of the notifications dismissed unread, a long
 * press opens its [menu], and a long press that goes on becomes a [drag]; its parent decides the size. Given a
 * [nameRoom], its name hangs under that size, outside it, so the slot keeps its place and the name moves and fades
 * with it. Its face, not its badge or name, is drawn through [face].
 */
@Composable
fun AppIcon(
    app: AppEntry,
    icon: IconLoader,
    onLaunch: (AppEntry) -> Unit,
    modifier: Modifier = Modifier,
    menu: AppMenu? = null,
    unread: Unread = Unread.None,
    drag: AppDrag? = null,
    onClearBadge: ((AppEntry) -> Unit)? = null,
    nameRoom: (() -> NameRoom?)? = null,
    face: Modifier = Modifier,
) {
    val presses = remember { MutableInteractionSource() }

    Box(
        modifier
            .launchable(app, onLaunch, menu, presses, onClearBadge.clearing(unread))
            .itemDrag(app, drag)
            .semantics { contentDescription = app.label.withUnread(unread.count) },
    ) {
        AppFace(app, icon, Modifier.fillMaxSize().then(face), presses)
        menu?.content?.invoke(app)
        UnreadBadge(unread)
        nameRoom?.let { HangingName(app.label, it) }
    }
}

/** How far an app's name sits under its icon. */
internal val APP_LABEL_GAP = 4.dp

/** How tall each line of a hanging name is. */
internal val hangingNameLine: Dp
    @Composable get() = with(LocalDensity.current) { appLabelStyle.lineHeight.toDp() }

/**
 * Measures names as [HangingName] shows them, in pixels: on one line, and broken onto two at the word that leaves the
 * longer line shortest. Each label is measured once.
 */
@Composable
internal fun rememberNameWidths(): (String) -> NameWidths {
    val measurer = rememberTextMeasurer()
    val style = appLabelStyle
    return remember(measurer, style) {
        val known = HashMap<String, NameWidths>()
        val widths: (String) -> NameWidths = { label -> known.getOrPut(label) { nameWidths(label, measurer, style) } }
        widths
    }
}

private fun nameWidths(label: String, measurer: TextMeasurer, style: TextStyle): NameWidths {
    fun width(text: String) = measurer.measure(text, style, maxLines = 1, softWrap = false).size.width.toFloat()
    val words = label.split(' ').filter(String::isNotEmpty)
    val twoLines = (1 until words.size).minOfOrNull { at ->
        maxOf(width(words.take(at).joinToString(" ")), width(words.drop(at).joinToString(" ")))
    }
    return NameWidths(width(label), twoLines ?: Float.POSITIVE_INFINITY)
}

/**
 * [label] as an [AppLabel] in the [room] its slot gives it, centred under its parent and outside it, taking no height;
 * nothing until the slot has measured its room. Not a target, and hidden from screen readers, which hear the icon's own
 * name.
 */
@Composable
internal fun HangingName(label: String, room: () -> NameRoom?) {
    val given = room() ?: return
    AppLabel(
        label,
        Modifier
            .layout { measurable, constraints ->
                val name = measurable.measure(Constraints(maxWidth = given.width.toInt()))
                // As wide as its parent, so it starts where the parent does either way round and centres the same.
                layout(constraints.maxWidth, 0) { name.place((constraints.maxWidth - name.width) / 2, constraints.maxHeight) }
            }
            .semantics { hideFromAccessibility() },
        maxLines = given.lines,
    )
}

/**
 * The face of an icon: [content] filling it over the theme's [ground][ThemeArt.iconGround], [disc] of it across, and
 * rippling for the presses in [presses] when it has any. The theme only draws the ground, so an icon is the same size
 * and in the same place in every theme. The press handling, the badge and the name stay on the icon's own node outside,
 * so the badge can overhang the disc while a screen reader still meets one icon, and the ripple keeps to the disc all
 * the same. The whole square is the target, badge included, as on other launchers.
 */
@Composable
fun IconDisc(
    presses: InteractionSource? = null,
    modifier: Modifier = Modifier,
    disc: Float = 1f,
    content: @Composable BoxScope.() -> Unit,
) {
    val art = LocalThemeArt.current
    val shape = art.iconShape
    Box(modifier, contentAlignment = Alignment.Center) {
        Spacer(Modifier.fillMaxSize(disc).then(art.iconGround()))
        content()
        // Over the content, so a press shows on the icon; an icon of no shape keeps its own outline, which a ripple
        // bounded to its square would cut across.
        Spacer(Modifier.fillMaxSize(disc).then(shape?.let { Modifier.clip(it) } ?: Modifier).ripples(presses, bounded = shape != null))
    }
}

/** A ripple for [presses] on an icon's ground, kept inside its bounds unless not [bounded]; none without presses. */
internal fun Modifier.ripples(presses: InteractionSource?, bounded: Boolean = true) =
    if (presses == null) this else indication(presses, ripple(bounded = bounded))

/**
 * An app's image on its [IconDisc], rippling for [presses], and over the disc's corner the [WorkMark] of a work app or the
 * [IntentMark] of one opened to an intent.
 */
@Composable
fun AppFace(app: AppEntry, icon: IconLoader, modifier: Modifier = Modifier, presses: InteractionSource? = null) {
    Box(modifier) {
        IconDisc(presses, Modifier.fillMaxSize()) { AppImage(app, icon, Modifier.fillMaxSize()) }
        WorkMark(app)
        IntentMark(app)
    }
}

private val appLabelStyle @Composable get() = MaterialTheme.typography.labelMedium

/** An app's name under its icon, on one line or up to [maxLines]. */
@Composable
fun AppLabel(label: String, modifier: Modifier = Modifier, maxLines: Int = 1) {
    Text(
        text = label,
        style = appLabelStyle.legible(),
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
        modifier = modifier.padding(top = APP_LABEL_GAP),
    )
}

/** An app's icon alone, with no name and nothing to tap, or a pair's; blank until it has loaded. */
@Composable
fun AppImage(app: AppEntry, icon: IconLoader, modifier: Modifier = Modifier) {
    val kind = app.kind
    val shaped = LocalThemeArt.current.iconShape?.let { modifier.clip(it) } ?: modifier
    if (kind is EntryKind.AppPair) PairImage(kind, icon, shaped) else OwnImage(app, icon, shaped)
}

/** How much of a pair's square each of its apps' icons takes. */
private const val PAIR_ICON_FRACTION = 0.58f

/** How far the second of a pair's icons sits from the first, of the room the square leaves them, as far as keeps both in the disc. */
private const val PAIR_ICON_BIAS = 0.7f

/** How far the first of a pair's icons is cut back round the second, which parts them where they overlap. */
private val PAIR_GAP = 1.5.dp

/** How far, across and down, the second of a pair's icons, [side] wide, sits from the first. */
private fun secondIconOffset(side: Int): Int = ((side / PAIR_ICON_FRACTION - side) * PAIR_ICON_BIAS).roundToInt()

/**
 * A pair's two icons in one square, the first towards the top start and the second, over it, towards the bottom end. The
 * gap between them is cut out of the first, so whatever is behind shows through it, a disc or the sky of a folder.
 */
@Composable
private fun PairImage(pair: EntryKind.AppPair, icon: IconLoader, modifier: Modifier) {
    Layout(
        content = {
            OwnImage(pair.first, icon, Modifier.clip(CircleShape).cutAroundSecond())
            OwnImage(pair.second, icon, Modifier.clip(CircleShape))
        },
        modifier = modifier,
    ) { measurables, constraints ->
        val side = min(constraints.maxWidth, constraints.maxHeight)
        val iconSide = (side * PAIR_ICON_FRACTION).roundToInt()
        val (first, second) = measurables.map { it.measure(Constraints.fixed(iconSide, iconSide)) }
        val apart = secondIconOffset(iconSide)
        val inset = (side - iconSide - apart) / 2
        layout(side, side) {
            first.placeRelative(inset, inset)
            second.placeRelative(inset + apart, inset + apart)
        }
    }
}

// The icons are placed relative to the layout direction, so right to left the second is to the left of the first.
private fun Modifier.cutAroundSecond() = drawWithCache {
    val apart = secondIconOffset(size.width.roundToInt()).toFloat()
    val across = if (layoutDirection == LayoutDirection.Ltr) apart else -apart
    val cut = Path().apply { addOval(Rect(size.center + Offset(across, apart), size.width / 2 + PAIR_GAP.toPx())) }
    onDrawWithContent { clipPath(cut, ClipOp.Difference) { this@onDrawWithContent.drawContent() } }
}

@Composable
private fun OwnImage(app: AppEntry, icon: IconLoader, modifier: Modifier) {
    // Handed another app, as a folder's preview is when an app leaves it, the cell must not keep showing the old one; asked
    // again for the same app, it keeps showing the icon it has until the new one is drawn.
    val place = LocalIconPlace.current
    val bitmap by key(app.key) {
        produceState<ImageBitmap?>(null, icon, place) { value = icon(app, place) ?: value }
    }

    Box(modifier) {
        bitmap?.let { LocalThemeArt.current.IconImage(it, Modifier.fillMaxSize()) }
    }
}
