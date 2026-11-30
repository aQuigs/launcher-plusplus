package com.sqftware.orbitlauncher.domain

import java.io.Serializable

/** One of an app's shortcuts, declared in its manifest or published while it runs, in the app's [workProfile], if any. */
data class AppShortcut(val packageName: String, val id: String, val label: String, val workProfile: Long? = null) {
    /** Its app's [AppEntry.packageKey]. */
    val packageKey: String get() = inProfile(packageName, workProfile)
}

/** Where an app was long-pressed. Serializable so the screen can save a pick that started there. */
sealed interface AppSpot : Serializable {
    data object Drawer : AppSpot

    /** The drawer's row of the most used apps, whose apps are in the drawer's list too and offer the same. */
    data object MostUsedRow : AppSpot

    data class Home(val place: HomePlace) : AppSpot

    data class Card(val kind: CollectionKind) : AppSpot

    /** The app or folder [block] of the grid page [page]; [inFolder] when the app is in that folder. */
    data class Grid(val page: String, val block: Int, val inFolder: Boolean = false) : AppSpot
}

/** Something an app's long-press menu offers besides its shortcuts. */
sealed interface AppOption {
    /** Opens [target] by itself: a pair's app as the pair opens it, or the plain app of an icon that opens to an intent. */
    data class OpenAlone(val target: AppEntry) : AppOption

    data class Remove(val place: HomePlace) : AppOption

    data object NewFolder : AppOption

    data class RemoveFromCard(val kind: CollectionKind.HandPicked) : AppOption

    /** Takes the app off its grid page, or out of the folder it is in there when [inFolder]. */
    data class RemoveFromGrid(val inFolder: Boolean) : AppOption

    data class AddTo(val place: HomePlace.Slots) : AppOption

    /** Picks a second app to pair the app with in split screen. */
    data object SplitWith : AppOption

    /**
     * Chooses how the app opens, as usual or straight to one of its intents, which changes the icon where it is, or adds
     * one to the ring from the drawer; on a pair, how its app [member] opens.
     */
    data class OpenWith(val member: AppEntry? = null) : AppOption

    /** Swaps which of a pair's apps opens on top. */
    data object Flip : AppOption

    /** Turns the app's unread badge off, or back on when it [isOff]; on a pair, its [member]'s, wherever that app is. */
    data class Badge(val isOff: Boolean, val member: AppEntry? = null) : AppOption

    /** Leaves the app off the New Apps and Most Used cards, or puts it back when it [isOff]. */
    data class BuiltInCards(val isOff: Boolean) : AppOption

    data object PlayStore : AppOption

    data object AppInfo : AppOption

    data object Uninstall : AppOption
}

/**
 * The options for [app] long-pressed at [spot], in menu order, given the [home] apps, the [settings] made for apps,
 * whether the badges are enabled and whether the app [hasStorePage]. A home place takes the app off it, and the ring and
 * the dock start a folder in its slot; a hand-picked card or a grid page takes it off. Anywhere but home, the menu adds the app
 * to the ring or the dock where it has no slot of its own yet. An app of the user's own can be split with another, and one
 * with intents in the catalog opened straight to one, anywhere but a grid page, which keeps its apps as they are. One that
 * opens to an intent offers its plain app too, wherever it is, also as one of a pair. A pinned shortcut
 * wears no badge and is on no card, so offers neither setting. A pair belongs to no one app, so offers only each of its
 * apps alone, where it is, flipping its order there and how each of its apps opens, and each of its apps' badge, which the
 * pair's own adds up.
 */
fun appOptions(
    app: AppEntry,
    spot: AppSpot,
    home: HomeApps,
    settings: AppSettings,
    badgesEnabled: Boolean,
    hasStorePage: Boolean,
): List<AppOption> = buildList {
    val place = (spot as? AppSpot.Home)?.place
    val card = (spot as? AppSpot.Card)?.kind
    openAlone(app).forEach { add(AppOption.OpenAlone(it)) }
    if (place != null) add(AppOption.Remove(place))
    if (place is HomePlace.Slots) add(AppOption.NewFolder)
    if (card is CollectionKind.HandPicked) add(AppOption.RemoveFromCard(card))
    if (spot is AppSpot.Grid) add(AppOption.RemoveFromGrid(spot.inFolder))
    if (place == null) listOf(HomePlace.Ring, HomePlace.Dock).filter { app !in home[it] }.forEach { add(AppOption.AddTo(it)) }
    val inPlace = place != null || card is CollectionKind.HandPicked
    if (app.isPairable && spot !is AppSpot.Grid) add(AppOption.SplitWith)
    if (spot !is AppSpot.Grid && openChoices(app).isNotEmpty()) add(AppOption.OpenWith())
    if (app.ownApp != null) {
        if (badgesEnabled) add(AppOption.Badge(settings.isBadgeOff(app)))
        add(AppOption.BuiltInCards(settings.isOffBuiltInCards(app)))
    }
    if (app.kind is EntryKind.AppPair) {
        if (inPlace) {
            add(AppOption.Flip)
            app.opens.filter { openChoices(it).isNotEmpty() }.forEach { add(AppOption.OpenWith(it)) }
        }
        if (badgesEnabled) app.opens.forEach { add(AppOption.Badge(settings.isBadgeOff(it), it)) }
    } else {
        if (hasStorePage) add(AppOption.PlayStore)
        add(AppOption.AppInfo)
    }
    if (app.canUninstall) add(AppOption.Uninstall)
}

/** What [app]'s menu opens that a tap does not: each of a pair's apps, and the plain app of each that opens to an intent. */
private fun openAlone(app: AppEntry): List<AppEntry> =
    app.opens.flatMap { listOfNotNull(it, it.ownApp) }.distinct() - app
