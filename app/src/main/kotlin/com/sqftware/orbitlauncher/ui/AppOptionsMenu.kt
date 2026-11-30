package com.sqftware.orbitlauncher.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sqftware.orbitlauncher.domain.AppEntry
import com.sqftware.orbitlauncher.domain.AppOption
import com.sqftware.orbitlauncher.domain.AppShortcut
import com.sqftware.orbitlauncher.domain.HomePlace
import com.sqftware.orbitlauncher.domain.intentBase
import com.sqftware.orbitlauncher.domain.Unread
import com.sqftware.orbitlauncher.domain.title

object AppOptionsTags {
    const val MENU = "app_options"
}

/** A long-press menu: [onOpen] asks for it on one item, and [content], drawn inside each item, shows it while it is open there. */
class LongPressMenu<T>(val onOpen: (T) -> Unit, val content: @Composable (T) -> Unit)

typealias AppMenu = LongPressMenu<AppEntry>

/**
 * [this] while [unread] holds notifications the user dismissed unread, or none: a double tap delays every tap by the wait
 * for a second one, so it is armed only where it has something to clear, which is where the badge is filled.
 */
internal fun ((AppEntry) -> Unit)?.clearing(unread: Unread) = this?.takeIf { unread.dismissed }

/**
 * A tap launches [app]; with a [menu], a long press opens it, and with [onClearBadge], a double tap clears its badge instead
 * of launching. Given [presses], the presses are only recorded there, for a ripple drawn on another node, rather than shown
 * on this one.
 */
fun Modifier.launchable(
    app: AppEntry,
    onLaunch: (AppEntry) -> Unit,
    menu: AppMenu?,
    presses: MutableInteractionSource? = null,
    onClearBadge: ((AppEntry) -> Unit)? = null,
): Modifier {
    val onLongClickLabel = menu?.let { "App options" }
    // A hold is never a tap: with no menu to open it does nothing, rather than launching the app on release.
    val onLongClick = menu?.let { m -> { m.onOpen(app) } } ?: {}
    val onClick = { onLaunch(app) }
    val onDoubleClick = onClearBadge?.let { clear -> { clear(app) } }
    val clicks = if (presses == null) {
        combinedClickable(onLongClickLabel = onLongClickLabel, onLongClick = onLongClick, onDoubleClick = onDoubleClick, onClick = onClick)
    } else {
        combinedClickable(
            interactionSource = presses,
            indication = null,
            onLongClickLabel = onLongClickLabel,
            onLongClick = onLongClick,
            onDoubleClick = onDoubleClick,
            onClick = onClick,
        )
    }
    // A screen reader's double tap is a click, so clearing needs an action of its own.
    return if (onDoubleClick == null) {
        clicks
    } else {
        clicks.semantics { customActions = listOf(CustomAccessibilityAction("Clear badge") { onDoubleClick(); true }) }
    }
}

/**
 * An app's long-press menu: its [shortcuts] first, then the apps it opens alone, then the other [options] for where it was pressed.
 * Choosing an item dismisses the menu, then hands on the choice. It keeps what it shows while [expanded] turns false, so it
 * animates away whole.
 */
@Composable
fun AppOptionsMenu(
    expanded: Boolean,
    shortcuts: List<AppShortcut>,
    options: List<AppOption>,
    icon: IconLoader,
    shortcutIcon: suspend (AppShortcut) -> ImageBitmap?,
    onShortcut: (AppShortcut) -> Unit,
    onOption: (AppOption) -> Unit,
    onDismiss: () -> Unit,
) {
    val (apps, others) = options.partition { it is AppOption.OpenAlone }

    fun row(option: AppOption) = MenuRow(option.label, icon = option.icon(icon), destructive = option == AppOption.Uninstall) { onOption(option) }

    GroundMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        groups = listOf(
            shortcuts.map { shortcut -> MenuRow(shortcut.label, icon = { ShortcutIcon(shortcut, shortcutIcon) }) { onShortcut(shortcut) } },
            apps.map(::row),
            others.map(::row),
        ),
        modifier = Modifier.testTag(AppOptionsTags.MENU),
    )
}

private val MENU_ICON_SIZE = 24.dp

@Composable
private fun ShortcutIcon(shortcut: AppShortcut, icon: suspend (AppShortcut) -> ImageBitmap?) {
    val bitmap by produceState<ImageBitmap?>(null, shortcut) { value = icon(shortcut) }

    Box(Modifier.size(MENU_ICON_SIZE)) {
        bitmap?.let { Image(it, contentDescription = null, modifier = Modifier.fillMaxSize()) }
    }
}

private val SplitGlyph = materialGlyph(
    "Splitscreen",
    "M18 4v5H6V4h12m0-2H6c-1.1 0-2 .9-2 2v5c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zm0 13v5H6v-5h12m0-2H6" +
        "c-1.1 0-2 .9-2 2v5c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2v-5c0-1.1-.9-2-2-2z",
)

private val AppOption.label
    get() = when (this) {
        is AppOption.OpenAlone -> "Open ${target.label}"
        is AppOption.Remove -> when (place) {
            HomePlace.Ring -> "Remove from the ring"
            HomePlace.Dock -> "Remove from the dock"
            is HomePlace.Folder -> "Remove from folder"
        }
        AppOption.NewFolder -> "New folder"
        is AppOption.RemoveFromCard -> "Remove from ${kind.title}"
        is AppOption.RemoveFromGrid -> if (inFolder) "Remove from folder" else "Remove"
        is AppOption.AddTo -> when (place) {
            HomePlace.Ring -> "Add to the ring"
            HomePlace.Dock -> "Add to the dock"
        }
        AppOption.SplitWith -> "Split with…"
        is AppOption.OpenWith -> listOfNotNull("Open", member?.intentBase?.label, "with intent…").joinToString(" ")
        AppOption.Flip -> "Flip order"
        is AppOption.Badge -> listOfNotNull(if (isOff) "Show" else "Hide", member?.label, "badge").joinToString(" ")
        is AppOption.BuiltInCards -> if (isOff) "Show in New & Most Used" else "Hide from New & Most Used"
        AppOption.PlayStore -> "Open in Play Store"
        AppOption.AppInfo -> "App info"
        AppOption.Uninstall -> "Uninstall"
    }

private fun AppOption.icon(appIcon: IconLoader): @Composable () -> Unit = when (this) {
    // Without an AppFace's marks, which would cover an icon this small.
    is AppOption.OpenAlone -> ({ IconDisc(modifier = Modifier.size(MENU_ICON_SIZE)) { AppImage(target, appIcon, Modifier.fillMaxSize()) } })
    is AppOption.Remove -> glyph(Icons.Default.Close)
    AppOption.NewFolder -> glyph(FolderGlyph)
    is AppOption.RemoveFromCard, is AppOption.RemoveFromGrid -> glyph(Icons.Default.Close)
    is AppOption.AddTo -> glyph(Icons.Default.Add)
    AppOption.SplitWith -> glyph(SplitGlyph)
    is AppOption.OpenWith -> glyph(IntentGlyph)
    AppOption.Flip -> glyph(SwapGlyph)
    is AppOption.Badge -> glyph(Icons.Default.Notifications)
    is AppOption.BuiltInCards -> glyph(if (isOff) ShownGlyph else HiddenGlyph)
    AppOption.PlayStore -> glyph(Icons.Default.ShoppingCart)
    AppOption.AppInfo -> glyph(Icons.Default.Info)
    AppOption.Uninstall -> glyph(Icons.Default.Delete)
}

private val SwapGlyph = materialGlyph("SwapVert", "M16 17.01V10h-2v7.01h-3L15 21l4-3.99h-3zM9 3L5 6.99h3V14h2V6.99h3L9 3z")
