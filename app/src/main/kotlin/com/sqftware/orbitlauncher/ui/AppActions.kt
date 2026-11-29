package com.sqftware.orbitlauncher.ui

import androidx.compose.ui.graphics.ImageBitmap
import com.sqftware.orbitlauncher.domain.AppEntry
import com.sqftware.orbitlauncher.domain.AppShortcut
import com.sqftware.orbitlauncher.domain.IconPlace
import com.sqftware.orbitlauncher.domain.IconStyle
import com.sqftware.orbitlauncher.domain.LinkApp
import com.sqftware.orbitlauncher.domain.LinkValue
import com.sqftware.orbitlauncher.domain.PlaceValue

/** Draws an app's icon as the theme shows it in a place, off the main thread; null while it has none. */
typealias IconLoader = suspend (AppEntry, IconPlace) -> DrawnIcon?

/** An app's icon as [bitmap], drawn in [style], so a theme never takes another's icon, or an app's own, for its own. */
class DrawnIcon(val bitmap: ImageBitmap, val style: IconStyle)

/**
 * What the screen asks of the system for an app. The suspending calls do their blocking work off the main thread.
 * [findPlaces], [openMaps], [findLink] and [pasted] help answer what an app [asks][com.sqftware.orbitlauncher.domain.asks] for.
 */
class AppActions(
    val icon: IconLoader,
    val launch: (AppEntry) -> Unit,
    val clearBadge: (AppEntry) -> Unit,
    val shortcuts: suspend (AppEntry) -> List<AppShortcut>,
    val shortcutIcon: suspend (AppShortcut) -> ImageBitmap?,
    val startShortcut: (AppShortcut) -> Unit,
    val openAppInfo: (AppEntry) -> Unit,
    val hasStorePage: suspend (AppEntry) -> Boolean,
    val openStorePage: (AppEntry) -> Unit,
    val uninstall: (AppEntry) -> Unit,
    val findPlaces: suspend (String) -> List<PlaceValue>,
    val openMaps: () -> Boolean,
    val findLink: suspend (LinkApp, String) -> LinkValue?,
    val pasted: () -> String?,
)
