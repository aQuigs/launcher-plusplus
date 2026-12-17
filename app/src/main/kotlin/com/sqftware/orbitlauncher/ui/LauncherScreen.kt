package com.sqftware.orbitlauncher.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsIgnoringVisibility
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsIgnoringVisibility
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.sqftware.orbitlauncher.apps.WorldMap
import com.sqftware.orbitlauncher.domain.AppEntry
import com.sqftware.orbitlauncher.domain.AppIconPicks
import com.sqftware.orbitlauncher.domain.AppIcons
import com.sqftware.orbitlauncher.domain.AppOption
import com.sqftware.orbitlauncher.domain.AppSettings
import com.sqftware.orbitlauncher.domain.AppShortcut
import com.sqftware.orbitlauncher.domain.AppSpot
import com.sqftware.orbitlauncher.domain.AppsByKey
import com.sqftware.orbitlauncher.domain.InputKind
import com.sqftware.orbitlauncher.domain.InputQuestion
import com.sqftware.orbitlauncher.domain.InputValue
import com.sqftware.orbitlauncher.domain.OpenChoice
import com.sqftware.orbitlauncher.domain.KeptInputs
import com.sqftware.orbitlauncher.domain.PlaceValue
import com.sqftware.orbitlauncher.domain.answered
import com.sqftware.orbitlauncher.domain.asks
import com.sqftware.orbitlauncher.domain.openedAs
import com.sqftware.orbitlauncher.domain.placeQueryFromShare
import com.sqftware.orbitlauncher.domain.withMember
import com.sqftware.orbitlauncher.domain.Bounds
import com.sqftware.orbitlauncher.domain.Cell
import com.sqftware.orbitlauncher.domain.LinkApp
import com.sqftware.orbitlauncher.domain.LinkValue
import com.sqftware.orbitlauncher.domain.ClockFace
import com.sqftware.orbitlauncher.domain.CollectionCard
import com.sqftware.orbitlauncher.domain.CollectionKind
import com.sqftware.orbitlauncher.domain.CollectionPages
import com.sqftware.orbitlauncher.domain.CollectionsPage
import com.sqftware.orbitlauncher.domain.Colourways
import com.sqftware.orbitlauncher.domain.DrawerStyle
import com.sqftware.orbitlauncher.domain.DropZones
import com.sqftware.orbitlauncher.domain.EMBLEM_FRACTION
import com.sqftware.orbitlauncher.domain.EntryKind
import com.sqftware.orbitlauncher.domain.FolderLook
import com.sqftware.orbitlauncher.domain.FolderLooks
import com.sqftware.orbitlauncher.domain.ForegroundTime
import com.sqftware.orbitlauncher.domain.Grid
import com.sqftware.orbitlauncher.domain.GridItem
import com.sqftware.orbitlauncher.domain.GridPages
import com.sqftware.orbitlauncher.domain.HomeApps
import com.sqftware.orbitlauncher.domain.HomePlace
import com.sqftware.orbitlauncher.domain.Landing
import com.sqftware.orbitlauncher.domain.LauncherPage
import com.sqftware.orbitlauncher.domain.PageKind
import com.sqftware.orbitlauncher.domain.PageLayout
import com.sqftware.orbitlauncher.domain.Planet
import com.sqftware.orbitlauncher.domain.PlanetPick
import com.sqftware.orbitlauncher.domain.RING_ID
import com.sqftware.orbitlauncher.domain.ReorderMode
import com.sqftware.orbitlauncher.domain.RingItem
import com.sqftware.orbitlauncher.domain.RingPages
import com.sqftware.orbitlauncher.domain.RingShape
import com.sqftware.orbitlauncher.domain.RingShapes
import com.sqftware.orbitlauncher.domain.RingSlot
import com.sqftware.orbitlauncher.domain.RingerMode
import com.sqftware.orbitlauncher.domain.Spin
import com.sqftware.orbitlauncher.domain.SpinFeats
import com.sqftware.orbitlauncher.domain.SpinStats
import com.sqftware.orbitlauncher.domain.Theme
import com.sqftware.orbitlauncher.domain.UnreadCounts
import com.sqftware.orbitlauncher.domain.WhereIAm
import com.sqftware.orbitlauncher.domain.WidgetPages
import com.sqftware.orbitlauncher.domain.appOptions
import com.sqftware.orbitlauncher.domain.canPair
import com.sqftware.orbitlauncher.domain.contentsOf
import com.sqftware.orbitlauncher.domain.edgePull
import com.sqftware.orbitlauncher.domain.flipped
import com.sqftware.orbitlauncher.domain.minimap.Journal
import com.sqftware.orbitlauncher.domain.minimap.LatLon
import com.sqftware.orbitlauncher.domain.minimap.MapStyle
import com.sqftware.orbitlauncher.domain.minimap.PaintedMap
import com.sqftware.orbitlauncher.domain.moves
import com.sqftware.orbitlauncher.domain.pairOf
import com.sqftware.orbitlauncher.domain.partnerOf
import com.sqftware.orbitlauncher.domain.planetsOf
import com.sqftware.orbitlauncher.domain.seedCategory
import com.sqftware.orbitlauncher.domain.title
import com.sqftware.orbitlauncher.ui.theme.Spacing
import java.io.Serializable
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

object LauncherTags {
    const val PAGER = "launcher_pager"
    const val PICK_APPS = "pick_apps"
    const val WALLPAPER = "launcher_wallpaper"

    fun page(page: LauncherPage) = "page_${page.id}"
}

const val AUTO_SET_UP = "Auto set up"
const val THEMED_ICONS = "Themed icons"
const val SHOW_WHERE_I_AM = "Show where I am"
const val MAP_DATA_CREDIT = "Map data © OpenStreetMap"

/** How long a place the user discovers is named before it fades. */
private const val DISCOVERY_MILLIS = 4_500L
const val PICK_TIP = "Long-press the center to choose the ring's apps"

/** What the emblem's offer on an empty home does, and the way to fill it by hand instead. */
@Composable
private fun SetUpChoice(onPickApps: () -> Unit, modifier: Modifier = Modifier) {
    EmptyNote("$AUTO_SET_UP fills your home with the apps you use most", modifier) {
        LauncherButton(onClick = onPickApps, modifier = Modifier.testTag(LauncherTags.PICK_APPS)) { Text("Pick apps myself") }
    }
}

/** How far above the drawer's strip the shade along the bottom edge starts. */
private val BOTTOM_SHADE_FADE = 32.dp
private val DRAWER_PEEK = 48.dp

/**
 * How near either side of the screen what is dragged turns the pages, how long it rests there before the first turn, and
 * before each turn after, which is longer so the page that came can be seen before the next one comes.
 */
private val PAGE_TURN_EDGE = 24.dp
const val PAGE_TURN_MILLIS = 600L
private const val PAGE_TURN_AGAIN_MILLIS = 1_000L

/** A HOME press. [launcherInFront] is false when the press brought the launcher back from another app. */
data class HomePress(val launcherInFront: Boolean)

/**
 * The whole launcher: a horizontal pager over [layout] and the app drawer peeking below as a chevron. Each page shows
 * what [ringPages], [collectionPages] or [widgetPages] hold for its id. The home page shows the [clock] over its ring,
 * with the dock at its foot; another ring page shows its ring alone: the time and the date open the clock app
 * and the calendar, and a tap on the emblem opens the drawer to search, a long press to pick the apps on the ring or in the dock; while
 * [pickTip], the tap also notes that a long press picks, until a long press does ([onPickTipLearned]). Under the date, a tap on
 * the [ringerMode] calls [onRingerTap], which steps the ringer on or asks for the access that needs; beside it, while
 * [updateAvailable], a button calls [onOpenUpdate]. While the ring and the dock are both empty, the emblem offers to
 * fill them with a guess ([onSetUpHome]), and a link under the ring to pick them by hand. Until [isHomeApp],
 * a strip over the dock says so and offers [onBecomeHomeApp]. From anywhere on the home page, dock included, a swipe down
 * pulls down the notification shade ([onOpenNotifications]) and a swipe up opens the drawer. Long-pressing an app
 * anywhere opens its menu of shortcuts and
 * options; the menu of an app on the ring or in the dock can start a folder in its slot. A folder, on the ring or in the
 * dock, opens in place on the ring, as in Arc: its apps take the ring's slots and the emblem makes way for a target that
 * closes it, and a long press on that target fills it from the drawer; its own menu does too, or removes it. A long
 * press in the drawer or on a built-in card that moves on drags the app out: the drawer closes, a ghost of the icon
 * follows the finger over the ring page, or the collections page the drawer was opened over, and letting go over the
 * ring, the dock or a hand-picked card that lacks it adds it there. Whatever is dragged, resting it at either side of the
 * screen turns the pages that way, and an app from anywhere goes onto a hand-picked card too, leaving the ring, the dock,
 * the folder or the hand-picked card it came from. A widget page shows its widgets through the
 * [widgets] for its id; a long press puts a widget in edit mode, to move, resize or remove it, until a tap elsewhere or the page goes
 * out of view. A grid page is a plain launcher's: its apps and folders, each in a cell of its own, among its widgets
 * and the clock, which take cells of [widgetPages] as the widgets do while [gridPages] says what each app or folder is
 * ([onGridPagesChange]). A tap launches an app or opens a folder in a dialog, a long press opens its menu, and one
 * that goes on drags it to an empty cell, onto an app to make a folder of the two, into a folder, or to another page;
 * an app from the drawer, a card or another page lands on a cell the same way. The launcher's menu there adds a widget
 * or the clock. A collections page shows its cards, the built-in ones filled from the app list and
 * [foregroundTime] (null until usage access is granted, which [onOpenUsageSettings] asks for); a hand-picked card's
 * pencil opens the drawer to pick its apps, as a long press on the ring's emblem does, and the button under the cards opens the picker that
 * adds and removes cards, whose last tile opens a dialog naming a new custom collection. An app on a card opens its menu at
 * a long press, as anywhere else; lifted off a hand-picked card, dropping it on the bin takes it off the card. A long
 * press that moves on picks up an app or a folder on the ring, an app in the open folder, the dock or a hand-picked
 * card, to move it among its neighbours: they make way where the finger rests, and letting go over another's place puts
 * it there, inserting it or swapping the two as [reorderMode] says, which a switch at the top flips ([onReorderModeChange]) while an item is on
 * the move, at a second finger's tap or when the item rests on its other half. Letting go anywhere else leaves the order
 * as it was. An app goes between the ring and the dock the same way, and one held over the middle of its open folder
 * closes it and goes on to either, where the others make way for it too, on the ring even between slots set far apart. An app, from the drawer too, resting on the middle of an app or folder on the ring or
 * in the dock lights it, and letting go there folds it in; a folder whose last app leaves goes. Apps everywhere wear
 * their [unread] counts. An app's menu turns its badge off or on, leaves it off the built-in collection cards or puts
 * it back, as the [appSettings] say ([onAppSettingsChange]), opens its Play Store page, and in the drawer or on a card
 * adds it to the ring or the dock; on a hand-picked card it also takes the app off the card. It also splits the app with
 * another, which the drawer then picks: the pair, one icon that opens both in split screen, goes at the end of the ring,
 * dock, folder or hand-picked card the app was pressed on, or else of the ring. An app with intents in the catalog, or
 * a pair's app, can be set to open straight to one: the icon changes where it was pressed, or a new one goes on the
 * ring. One whose intent asks for an input, such as a place, prompts for it as it opens, once for both apps of a pair if one shares the other's,
 * offering the [places] kept ([onPlacesChange]) or the app's [links] ([onLinksChange]); a place shared to the launcher ([sharedPlaces]) fills the open
 * prompt, else is kept as one picked in it. A card's gear opens its settings in a
 * dialog: how many rows it shows while compact, how many apps a built-in card works out, and when it names its apps,
 * each the card's own or the page's default. A long press on the home
 * page's empty space opens the launcher's own menu. Its first row shows the wallpaper alone: the launcher fades away and
 * the system bars hide ([onSystemBarsShownChange]) until the next touch, Back or HOME brings them back. A theme's backdrop to an open folder blurs the wallpaper ([onWallpaperBlurChange]). Its other rows show whether the badges are enabled
 * ([badgesEnabled]) and open the system screen that decides it ([onOpenBadgeSettings]), show whether the clock is in 24
 * hours and flip it ([onTwentyFourHourChange]), show the [theme] shown, the one in use unless one is being tried on the
 * home page ([previewing]), and try others there ([onPreviewThemeChange]) until one is used ([onThemeChange]) or the try is
 * closed, show the theme's own pick of the [folderLooks] and choose another of its looks ([onFolderLooksChange]), and
 * while trying it pick among its [colourways] ([onColourwaysChange]), show whether a theme that draws apps' icons its own
 * way does and flip it ([appIcons], [onAppIconsChange]),
 * show whether what the theme moves on its own (the planets and the emblem, the gears, the weather) moves and flip it ([ambientMotion],
 * [onAmbientMotionChange]) and tell whether it moves in sight ([onAmbientInSightChange]), show whether the ring names its apps and flip it ([appNames], [onAppNamesChange]), show whether a drag round the ring spins it and flip it ([ringSpin], [onRingSpinChange]), show the shape each ring page's apps go round and choose another in the page editor ([ringShapes], [onRingShapesChange]), show the [spinStats] that every spin of the ring or a folder adds to ([onSpin], which says what records it beat and milestones it passed, each told in a toast, [onToast]), show whether the launcher comes back on the home page and flip it ([homeOnReturn], [onHomeOnReturnChange]), show whether the launcher checks for its own updates and flip it ([onCheckForUpdatesChange]), show whether the minimap shows where the user is and flip it ([whereIAm], [onShowWhereIAmChange]) and open the licence of its data ([onOpenMapLicence]), with the [minimap], the [madeUpMap] shown without one, and the phone's [heading] read where they are drawn, keep the [journal] of the user's travels ([onJournalChange]),
 * offer the theme's scene, if it has one, and hand over how to draw it as the wallpaper ([onSetWallpaper]) once a dialog has asked,
 * restart the launcher ([onRestart]), and reset it ([onReset]) once a dialog has asked. The ring, the dock and folders
 * hold [pinnedShortcuts] as they hold apps; a [PinRequest] closes all that is open, as HOME in front does, and asks on
 * [LauncherPage.Home] whether to add its shortcut, which goes at the end of its ring once the system has pinned it. The
 * launcher starts, and HOME and Back return, on the layout's home, which the page editor chooses. [apps] and
 * [pinnedShortcuts] are null until they have loaded. The drawer lays out and orders the apps as the [drawerStyle] says, which its own buttons and sort menu change
 * ([onDrawerStyleChange]). Every [HomePress] cancels a drag, ends widget editing and closes the menu, the dialogs, the
 * drawer, the collection picker, the folder and a theme's try; one made while the launcher was in front also scrolls to the home page. With [homeOnReturn],
 * going out of sight does both, unless the launcher left on an errand of its own: adding a widget, app info, a store page, usage access. Back undoes what is on top:
 * it brings the launcher back over the wallpaper, else cancels a drag, else closes the menu or a dialog, then the drawer, then the collection picker,
 * then ends widget editing, then returns to the home page, then closes the folder, then leaves a theme's try. The launcher lays itself out clear of the system bars.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LauncherScreen(
    layout: PageLayout,
    onLayoutChange: (PageLayout) -> Unit,
    homePresses: Flow<HomePress>,
    pinRequests: Flow<PinRequest>,
    sharedPlaces: Flow<String>,
    apps: List<AppEntry>?,
    pinnedShortcuts: List<AppEntry>?,
    ringPages: RingPages,
    onRingPagesChange: (RingPages) -> Unit,
    onSetUpHome: () -> Unit,
    actions: AppActions,
    reorderMode: ReorderMode,
    onReorderModeChange: (ReorderMode) -> Unit,
    clock: ClockFace,
    onTwentyFourHourChange: (Boolean) -> Unit,
    theme: Theme,
    onThemeChange: (Theme) -> Unit,
    previewing: Boolean,
    onPreviewThemeChange: (Theme?) -> Unit,
    folderLooks: FolderLooks,
    onFolderLooksChange: (FolderLooks) -> Unit,
    colourways: Colourways,
    onColourwaysChange: (Colourways) -> Unit,
    appIcons: AppIconPicks,
    onAppIconsChange: (AppIconPicks) -> Unit,
    ambientMotion: Boolean,
    onAmbientMotionChange: (Boolean) -> Unit,
    appNames: Boolean,
    onAppNamesChange: (Boolean) -> Unit,
    ringSpin: Boolean,
    onRingSpinChange: (Boolean) -> Unit,
    ringShapes: RingShapes,
    onRingShapesChange: (RingShapes) -> Unit,
    spinStats: SpinStats,
    onSpin: (Spin) -> SpinFeats,
    onToast: (String) -> Unit,
    homeOnReturn: Boolean,
    onHomeOnReturnChange: (Boolean) -> Unit,
    pickTip: Boolean,
    onPickTipLearned: () -> Unit,
    drawerStyle: DrawerStyle,
    onDrawerStyleChange: (DrawerStyle) -> Unit,
    onOpenClock: () -> Unit,
    onOpenCalendar: () -> Unit,
    ringerMode: RingerMode,
    onRingerTap: () -> Unit,
    updateAvailable: Boolean,
    onOpenUpdate: () -> Unit,
    checkForUpdates: Boolean,
    onCheckForUpdatesChange: (Boolean) -> Unit,
    whereIAm: WhereIAm,
    onShowWhereIAmChange: (Boolean) -> Unit,
    onOpenMapLicence: () -> Unit,
    minimap: () -> PaintedMap<ImageBitmap>?,
    route: () -> List<LatLon>?,
    madeUpMap: () -> PaintedMap<ImageBitmap>?,
    heading: () -> Float?,
    journal: Journal,
    onJournalChange: (Journal) -> Unit,
    worldMaps: (MapStyle) -> WorldMap,
    isHomeApp: Boolean,
    onBecomeHomeApp: () -> Unit,
    widgetPages: WidgetPages,
    widgets: (page: String) -> WidgetActions,
    gridPages: GridPages,
    onGridPagesChange: (GridPages) -> Unit,
    collectionPages: CollectionPages,
    onCollectionPagesChange: (CollectionPages) -> Unit,
    foregroundTime: ForegroundTime?,
    onOpenUsageSettings: () -> Unit,
    unread: UnreadCounts,
    badgesEnabled: Boolean,
    onOpenBadgeSettings: () -> Unit,
    appSettings: AppSettings,
    onAppSettingsChange: (AppSettings) -> Unit,
    places: KeptInputs<PlaceValue>,
    onPlacesChange: (KeptInputs<PlaceValue>) -> Unit,
    links: Map<LinkApp, KeptInputs<LinkValue>>,
    onLinksChange: (LinkApp, KeptInputs<LinkValue>) -> Unit,
    onOpenNotifications: () -> Unit,
    onSystemBarsShownChange: (Boolean) -> Unit,
    onWallpaperBlurChange: (Int) -> Unit,
    onAmbientInSightChange: (Boolean) -> Unit,
    onSetWallpaper: (draw: () -> ImageBitmap) -> Unit,
    onRestart: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
    pagerState: PagerState = rememberPagerState(initialPage = layout.homeIndex) { layout.pages.size },
) {
    val scope = rememberCoroutineScope()
    // An app on its way out of the drawer, or an item on the move, and the page it was picked up on, if any.
    var dragged by remember { mutableStateOf<Drag?>(null) }
    var draggedFrom by remember { mutableStateOf<LauncherPage?>(null) }
    // The ring page and the collections page the screen works on: the one settled in view, else the clock's ring page and
    // the first collections page, which an app dragged from the drawer or a pinned shortcut goes to. The page an item was
    // picked up on stays the one of its kind while the item turns the pages, so the gesture holding it and the place it
    // left last until it is let go. Only they take part in menus, drags and open folders; the others are drawn as they
    // are, though any page in view takes a drop.
    val settled = layout.pageAt(pagerState.settledPage)
    val held = draggedFrom.takeIf { dragged != null }
    fun working(kind: PageKind) = held?.takeIf { it.kind == kind } ?: settled.takeIf { it.kind == kind }
    val ringPage = working(PageKind.Ring) ?: LauncherPage.Home
    val cardsPage = working(PageKind.Collections) ?: layout.first(PageKind.Collections)
    val homeApps = remember(ringPages, ringPage) { ringPages.on(ringPage.id) }
    val collections = remember(collectionPages, cardsPage) { cardsPage?.let { collectionPages.on(it.id) } ?: CollectionsPage(emptyList()) }
    val drawerState = rememberStandardBottomSheetState(skipHiddenState = true)
    val drawerOpen = drawerState.targetValue == SheetValue.Expanded
    // The drawer, search and the collections list the installed apps alone, where home and hand-picked cards also resolve
    // pairs of them; home keeps shortcuts too. It waits for both, so the ring does not space itself out again when the
    // shortcuts join.
    val onHome = remember(apps, pinnedShortcuts) { if (apps != null && pinnedShortcuts != null) apps + pinnedShortcuts else null }
    val ring = remember(homeApps.ring, onHome) { homeApps.ring.resolve(onHome.orEmpty(), HomePlace.Ring) }
    val dock = remember(homeApps.dock, onHome) { homeApps.dock.resolve(onHome.orEmpty(), HomePlace.Dock) }
    // The dock shows on the home page alone.
    val shownDock = if (ringPage == LauncherPage.Home) dock else emptyList()
    // The keys on home that show something, a pair's among them.
    val shown = remember(onHome, homeApps) {
        onHome?.let(::AppsByKey)?.let { lookup -> homeApps.keys.filterTo(HashSet()) { lookup[it] != null } }
    }
    val latestLayout by rememberUpdatedState(layout)
    val latestOnHome by rememberUpdatedState(onHome)
    val latestRingPage by rememberUpdatedState(ringPage)
    val latestRingPages by rememberUpdatedState(ringPages)
    val latestHomeApps by rememberUpdatedState(homeApps)
    val latestApps by rememberUpdatedState(apps)
    val latestShown by rememberUpdatedState(shown)
    val latestRing by rememberUpdatedState(ring)
    val latestDock by rememberUpdatedState(dock)
    val latestReorderMode by rememberUpdatedState(reorderMode)
    val latestOnRingPagesChange by rememberUpdatedState(onRingPagesChange)
    val latestCardsPage by rememberUpdatedState(cardsPage)
    val latestCollectionPages by rememberUpdatedState(collectionPages)
    val latestCollections by rememberUpdatedState(collections)
    val latestOnCollectionPagesChange by rememberUpdatedState(onCollectionPagesChange)
    val latestBadgesEnabled by rememberUpdatedState(badgesEnabled)
    val latestOnOpenBadgeSettings by rememberUpdatedState(onOpenBadgeSettings)
    val latestAppSettings by rememberUpdatedState(appSettings)
    val latestOnAppSettingsChange by rememberUpdatedState(onAppSettingsChange)
    val builtInApps = remember(apps, appSettings.offBuiltInCards) { apps.orEmpty().filterNot(appSettings::isOffBuiltInCards) }
    val latestTwentyFourHour by rememberUpdatedState(clock.twentyFourHour)
    val latestMinuteOfDay by rememberUpdatedState(clock.minuteOfDay)
    val latestOnTwentyFourHourChange by rememberUpdatedState(onTwentyFourHourChange)
    val latestTheme by rememberUpdatedState(theme)
    val latestOnPreviewThemeChange by rememberUpdatedState(onPreviewThemeChange)
    val folderLook = folderLooks.of(theme)
    val latestFolderLook by rememberUpdatedState(folderLook)
    fun changeFolderLook(look: FolderLook) = onFolderLooksChange(folderLooks.with(theme, look))
    val latestAppIcons by rememberUpdatedState(appIcons)
    val latestOnAppIconsChange by rememberUpdatedState(onAppIconsChange)
    val latestAmbientMotion by rememberUpdatedState(ambientMotion)
    val latestOnAmbientMotionChange by rememberUpdatedState(onAmbientMotionChange)
    val latestAppNames by rememberUpdatedState(appNames)
    val latestOnAppNamesChange by rememberUpdatedState(onAppNamesChange)
    val latestRingSpin by rememberUpdatedState(ringSpin)
    val latestOnRingSpinChange by rememberUpdatedState(onRingSpinChange)
    val latestSpinStats by rememberUpdatedState(spinStats)
    val latestHomeOnReturn by rememberUpdatedState(homeOnReturn)
    val latestOnHomeOnReturnChange by rememberUpdatedState(onHomeOnReturnChange)
    val latestOnRestart by rememberUpdatedState(onRestart)
    val latestCheckForUpdates by rememberUpdatedState(checkForUpdates)
    val latestOnCheckForUpdatesChange by rememberUpdatedState(onCheckForUpdatesChange)
    val latestWhereIAm by rememberUpdatedState(whereIAm)
    val latestOnShowWhereIAmChange by rememberUpdatedState(onShowWhereIAmChange)
    val latestOnOpenMapLicence by rememberUpdatedState(onOpenMapLicence)
    val latestJournal by rememberUpdatedState(journal)
    val latestOnJournalChange by rememberUpdatedState(onJournalChange)

    // The open folder takes the ring over wherever it is kept, and is named by its place and slot, so Back reaches it
    // through this screen's BackHandler.
    var openFolder by remember { mutableStateOf<PageFolder?>(null) }
    // A dock folder stays in the dock while open, so a second tap on it closes it.
    fun tapFolder(page: String, at: HomePlace.Folder) {
        openFolder = PageFolder(page, at).takeIf { it != openFolder }
    }

    // Callbacks built once read the home apps through the latest state, so what they change is always the current ring.
    // The open folder is named by its slot, so it closes once another folder may show there: a dock folder's neighbours
    // stay live while it is open, and one of them going or moving shifts the slots.
    fun changeRingPages(change: RingPages.() -> RingPages) {
        val pages = latestRingPages
        val after = pages.change()
        if (after == pages) return
        if (openFolder?.let { pages.on(it.page).keeps(it.at, after.on(it.page)) } == false) openFolder = null
        latestOnRingPagesChange(after)
    }

    fun changeHomeApps(page: LauncherPage = latestRingPage, change: HomeApps.() -> HomeApps) = changeRingPages {
        val before = on(page.id)
        val changed = before.change()
        if (changed == before) this else with(page.id, changed)
    }

    fun changeCollectionPages(change: CollectionPages.() -> CollectionPages) {
        val pages = latestCollectionPages
        val after = pages.change()
        if (after != pages) latestOnCollectionPagesChange(after)
    }

    fun changeCollections(page: LauncherPage? = latestCardsPage, change: CollectionsPage.() -> CollectionsPage) = changeCollectionPages {
        val before = on((page ?: return@changeCollectionPages this).id)
        val changed = before.change()
        if (changed == before) this else with(page.id, changed)
    }

    val latestGridPages by rememberUpdatedState(gridPages)
    val latestWidgetPages by rememberUpdatedState(widgetPages)
    val latestWidgets by rememberUpdatedState(widgets)
    val latestOnGridPagesChange by rememberUpdatedState(onGridPagesChange)

    fun gridOf(page: String) = latestGridPages.grid(page, latestWidgetPages)

    // What each app is and where it sits are kept apart, the places with the page's widgets, so both are saved at once.
    fun saveGrids(changed: Map<String, Grid>) {
        if (changed.isEmpty()) return
        latestOnGridPagesChange(changed.entries.fold(latestGridPages) { pages, (page, grid) -> pages.with(page, grid) })
        changed.forEach { (page, grid) -> latestWidgets(page).arrange(grid.cells) }
    }

    fun changeGrid(page: String, change: Grid.() -> Grid?) {
        gridOf(page).change()?.let { saveGrids(mapOf(page to it)) }
    }

    // The folder of a grid page open in its dialog, and the one being renamed.
    var openGridFolder by rememberSaveable { mutableStateOf<AppSpot.Grid?>(null) }
    var renamingGridFolder by rememberSaveable { mutableStateOf<AppSpot.Grid?>(null) }
    // Each grid page's cells, so what is dragged over one can be let go into a cell.
    val gridCells = remember { mutableMapOf<String, GridCells>() }

    // The finger holding what is dragged and where it could land, in root coordinates. The finger moves every frame, so
    // only the ghost reads it; the targets under it are derived, so the ring, the dock, the cards and the bin recompose
    // when the finger changes zone or position, not whenever it moves. The targets are those of the page the pager is on
    // or on its way to. The ring and the dock are measured on the home page and judged where it settles, at the pager's
    // origin: a drag from another page goes home under the finger, and a drop must not miss because the page has not
    // arrived yet. A page scrolling under a still finger moves the targets instead, and says so through [targetsMoved].
    var finger by remember { mutableStateOf(Offset.Zero) }
    var targetsMoved by remember { mutableIntStateOf(0) }
    val inView by remember { derivedStateOf { latestLayout.pageAt(pagerState.targetPage) } }
    val ringPageCoordinates = remember { mutableMapOf<String, LayoutCoordinates>() }
    var pagerOrigin by remember { mutableStateOf(Offset.Zero) }
    // Each ring page's, so the page coming into view brings its own and none of another's: only home has the dock.
    var pageZones by remember { mutableStateOf(emptyMap<String, DropZones>()) }
    var binBounds by remember { mutableStateOf<Bounds?>(null) }
    // Where an app lands on the ring page in view, whose ring or dock takes it whole: one that only adds, with no home place
    // to leave, or one taken from its own ring page to another.
    val dropPlace by remember {
        derivedStateOf {
            val drag = dragged
            val page = inView
            if (drag?.app != null && page.kind == PageKind.Ring && (drag.adds || page != latestRingPage)) {
                (finger - pagerOrigin).let { pageZones[page.id]?.placeAt(it.x, it.y) }
            } else {
                null
            }
        }
    }

    fun Modifier.dropZone(page: LauncherPage, place: DropZones.(Bounds) -> DropZones) =
        onGloballyPositioned { target ->
            ringPageCoordinates[page.id]?.let { pageZones = pageZones + (page.id to (pageZones[page.id] ?: DropZones()).place(target.boundsIn(it))) }
        }
    val binShown by remember { derivedStateOf { (dragged as? Drag.Within)?.remove != null } }
    val overBin by remember { derivedStateOf { binShown && binBounds?.discContains(finger.x, finger.y) == true } }
    // The halves of the reorder switch, and the one the item on the move is over: a rest there flips the mode. The
    // switch overlaps what is under it, the first card's apps among them, so while the item is over it nothing moves.
    // Only an app from the drawer or a built-in card, which only adds, has no switch.
    val switchShown by remember { derivedStateOf { dragged.let { it != null && it !is Drag.Copy && it !is Drag.OnGrid } } }
    var switchHalves by remember { mutableStateOf(emptyMap<ReorderMode, Bounds>()) }
    // The switch takes the clock's place at the top while it shows, rather than covering half its digits.
    val clockShade by animateFloatAsState(if (switchShown) 0f else 1f, label = "clock")
    val overSwitch by remember {
        derivedStateOf {
            if (switchShown) switchHalves.entries.find { it.value.contains(finger.x, finger.y) }?.key else null
        }
    }
    val heldOverCards = remember { HeldApp(finger = { finger - pagerOrigin }, onScrolled = { targetsMoved++ }) }
    val latestOnReorderModeChange by rememberUpdatedState(onReorderModeChange)
    LaunchedEffect(overSwitch) {
        val mode = overSwitch ?: return@LaunchedEffect
        if (mode != latestReorderMode) {
            delay(SWITCH_HOVER_MILLIS)
            latestOnReorderModeChange(mode)
        }
    }
    // A place's positions hold only while it lists what it did at the press: an app updating or going mid-drag would
    // shift them under the finger, so that ends the drag.
    val placeChanged by remember { derivedStateOf { dragged?.current?.invoke() == false } }
    LaunchedEffect(placeChanged) { if (placeChanged) dragged = null }

    // Resting what is dragged at either side of the screen turns the pages that way, one more at each rest, so it can be
    // taken to any page. Only once it has been away from the sides: a drag that starts at one, as from the dock's end,
    // must not turn the page while it is still finding its place. Keyed on the drag too, so one that starts away from the
    // sides is armed at once.
    var pagerWidth by remember { mutableIntStateOf(0) }
    var pageTurnArmed by remember { mutableStateOf(false) }
    val edge = with(LocalDensity.current) { PAGE_TURN_EDGE.toPx() }
    val ltr = LocalLayoutDirection.current == LayoutDirection.Ltr
    val pageTurn by remember(edge, ltr) {
        derivedStateOf {
            if (dragged == null) 0 else sign(edgePull(finger.x - pagerOrigin.x, pagerWidth.toFloat(), edge)).toInt() * if (ltr) 1 else -1
        }
    }
    LaunchedEffect(pageTurn, dragged != null) {
        if (pageTurn == 0) pageTurnArmed = true
        if (pageTurn == 0 || !pageTurnArmed) return@LaunchedEffect
        var wait = PAGE_TURN_MILLIS
        while (true) {
            delay(wait)
            wait = PAGE_TURN_AGAIN_MILLIS
            val next = pagerState.targetPage + pageTurn
            if (next !in latestLayout.pages.indices) break
            // In a job of its own, so the finger leaving the edge does not stop the pages between two.
            scope.launch { pagerState.animateScrollToPage(next) }.join()
        }
    }

    // Picking and searching are modes of the drawer, so they end however the drawer closes: chevron, drag, Back or HOME.
    // They wait for the drawer to settle closed: a drag moves the target back and forth, and the drawer may still end up
    // open. Dropping focus takes the keyboard down with the drawer. An app dragged out of a search waits too: ending the
    // search would take away the row it left, and the gesture with it, while the finger is still down.
    var picking by rememberSaveable { mutableStateOf<DrawerPick?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val splittingKey = (picking as? DrawerPick.Partner)?.app
    // Resolved as a stored key is, as the app to split may be one opened to an intent, which the app list does not hold.
    val splitting = remember(apps, splittingKey) { splittingKey?.let { key -> apps?.let(::AppsByKey)?.get(key) } }
    val drawerSettledClosed = drawerState.currentValue == SheetValue.PartiallyExpanded && !drawerOpen && dragged == null
    LaunchedEffect(drawerSettledClosed) {
        if (drawerSettledClosed) {
            // A folder left empty goes once its pick is over, not while toggling apps off and on again. Not before the apps
            // load, as until then it shows none of them.
            ((picking as? DrawerPick.Apps)?.place as? HomePlace.Folder)?.let { folder ->
                latestShown?.let { shown -> changeHomeApps { change(folder.holder) { removeIfEmpty(folder.index, shown) } } }
            }
            picking = null
            query = ""
            focusManager.clearFocus()
        }
    }
    // The collection picker covers the whole screen until Back or HOME. Its surface is translucent so the wallpaper shows
    // through, as it does through the drawer; the pages and the drawer's chevron must not, so they go while it is up. Not
    // animated: it comes and goes in a frame, and pages fading back in would be tappable before they could be seen.
    var pickingCollection by rememberSaveable { mutableStateOf(false) }
    // The page editor covers the whole screen the same way, until Back, HOME or a tap on a page.
    var editingPages by rememberSaveable { mutableStateOf(false) }
    // The world map covers the whole screen the same way, until Back or HOME.
    var showingWorldMap by rememberSaveable { mutableStateOf(false) }
    // The system bars go with the launcher while the wallpaper shows alone.
    var showingWallpaper by rememberSaveable { mutableStateOf(false) }
    val latestOnSystemBarsShownChange by rememberUpdatedState(onSystemBarsShownChange)
    val worldMapArt = LocalThemeArt.current.worldMap
    val worldMapShown = showingWorldMap && worldMapArt != null && theme.mapStyle != null
    val barsHidden = showingWallpaper || worldMapShown
    LaunchedEffect(barsHidden) { latestOnSystemBarsShownChange(!barsHidden) }
    // Every page stays composed, so the ring page must be told when nobody can see it.
    // A screen of its own over the pages, which go while it is up.
    val covered = pickingCollection || editingPages || worldMapShown
    val ringInSight = settled.kind == PageKind.Ring && !drawerOpen && !covered && !showingWallpaper
    // The first frame holds only the page in view, so the others' widgets and cards do not delay it.
    val firstFrameDrawn by produceState(false) {
        withFrameNanos {}
        value = true
    }
    // The planets turn like the emblem's sky, only while there are some to see move, an hour to a turn: every orbit goes
    // round a whole number of times in it, so none jumps as the turn starts over.
    val planets = remember(ring, shownDock) { planetsOf(ring, shownDock) }
    val ambient = ambientMotion && ringInSight
    val latestOnAmbientInSightChange by rememberUpdatedState(onAmbientInSightChange)
    LaunchedEffect(ambient) { latestOnAmbientInSightChange(ambient) }
    val skyTurns = ambient && folderLook.moves(folders = (ring + shownDock).any { it is RingItem.Folder }, planets = planets.values)
    val sky = rememberUpdatedState(turnAngle(skyTurns, FOLDER_SKY_TURN_MILLIS))
    // The weather moves where the rest of the theme does, and in the open drawer. One clock drives both its copies.
    val weather = rememberUpdatedState(turnAngle(ambient || (ambientMotion && drawerOpen && !covered), WEATHER_CYCLE_S * 1_000))
    val readWeather = remember { { weather.value.value } }
    // A place the journal has not got is named over the home page while the user can see it, and kept only once it has
    // been shown, so a place reached with the drawer open or on another page waits until home is back in sight.
    val place by remember { derivedStateOf { minimap()?.place } }
    val discovering = theme.keepsJournal && ringInSight && settled == LauncherPage.Home && !previewing && !switchShown
    var discovery by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(place, discovering) {
        val found = place?.takeIf { discovering && latestJournal.discovering(it) != null } ?: return@LaunchedEffect
        discovery = found.name
        try {
            delay(DISCOVERY_MILLIS)
            latestJournal.discovering(found)?.let(latestOnJournalChange)
        } finally {
            discovery = null
        }
    }
    // The menu is a focusable popup window, so Back reaches its onDismissRequest before this screen's BackHandler.
    var openMenu by remember { mutableStateOf<OpenMenu?>(null) }
    var openingMenu by remember { mutableStateOf<Job?>(null) }
    // Only on its own page: another ring page may have a folder in the same slot.
    val open = openFolder?.takeIf { it.page == ringPage.id }?.let { (_, at) ->
        (if (at.holder == HomePlace.Ring) ring else dock).filterIsInstance<RingItem.Folder>().find { it.at == at }
    }
    // A slot number outliving its folder would open a folder made later in that slot by itself.
    LaunchedEffect(open == null) { if (open == null) openFolder = null }
    // What lies behind an open folder, as the theme has it: the page's things blurred under a veil, the wallpaper with them.
    val folderBackdrop = LocalThemeArt.current.folderBackdrop
    val backdropShown = remember { Animatable(0f) }
    LaunchedEffect(folderBackdrop != null && open != null && ringInSight) {
        backdropShown.animateTo(if (folderBackdrop != null && open != null && ringInSight) 1f else 0f)
    }
    val latestOnWallpaperBlurChange by rememberUpdatedState(onWallpaperBlurChange)
    val density = LocalDensity.current
    LaunchedEffect(folderBackdrop, density) {
        val blur = with(density) { folderBackdrop?.blur?.toPx() ?: 0f }
        snapshotFlow { (blur * backdropShown.value).roundToInt() }.collect { latestOnWallpaperBlurChange(it) }
    }

    // The ring's and the dock's positions, so an app can be dragged from one home place to another. Each is registered as
    // it is built, below, with the drag handling that needs these.
    val homePlaces = remember { mutableMapOf<HomePlace.Slots, Rearrange>() }
    // The hand-picked cards' positions on each collections page, so an app can be dropped on one.
    val cardDrops = remember { mutableMapOf<String, CardDrops>() }

    fun itemsOf(holder: HomePlace.Slots) = if (holder == HomePlace.Ring) latestRing else latestDock
    // What resting the finger has done. A pause off the middle of anything the dragged app could fold into makes its own
    // place, or the ring or the dock it arrives in from another home place, make way for it there, and over the middle
    // of an open folder closes the folder; a longer one on such a middle lights that item, and letting go folds the app
    // into it. A quick sweep changes nothing.
    var makingWay by remember { mutableStateOf<Over.Slot?>(null) }
    var lit by remember { mutableStateOf<Over.Slot?>(null) }

    fun arrives(drag: Drag, place: Rearrange) = drag.app != null && drag.home != null && place !== (drag as? Drag.Within)?.place

    // The app from another home place that [holder]'s [place] makes way for, where the finger rests.
    fun arrivalIn(holder: HomePlace.Slots, place: Rearrange): Arriving? {
        val way = makingWay?.takeIf { it.place === place } ?: return null
        val app = dragged?.takeIf { arrives(it, place) }?.app ?: return null
        return Arriving(app, way.index, latestReorderMode).takeIf { it.showsAmong(itemsOf(holder)) }
    }

    // Folding an app dragged onto the middle of position [hit] of [holder], the ring or the dock, into the item that shows
    // there as the place makes way, if the app lands there; nothing for a folder dragged, as folders do not nest.
    fun foldInto(drag: Drag, holder: HomePlace.Slots, place: Rearrange, hit: Rearrange.Hit): Landing.Into? {
        if (!hit.onMiddle) return null
        val app = drag.app ?: return null
        val items = itemsOf(holder)
        val source = place.arriving?.let { it.sourceOf(items, hit.index) ?: return null }
            ?: place.moving?.sourceOf(items, hit.index) ?: hit.index
        val item = items.getOrNull(source) ?: return null
        return Landing.Into(holder, item).takeIf { latestHomeApps.lands(app, drag.home, it) }
    }

    // A card's apps move among themselves on their card; any app goes onto a card of [page] that takes it.
    fun overCards(drag: Drag, page: LauncherPage): Over? {
        val card = (drag as? Drag.Within)?.place?.takeIf { drag.home == null && page == latestCardsPage }
        card?.at(finger)?.let { return Over.Slot(card, it) }
        val app = drag.app ?: return null
        val kind = cardDrops[page.id]?.at(finger) ?: return null
        return Over.Card(page, kind).takeIf { latestCollectionPages.on(page.id).takes(kind, app) }
    }

    fun overHome(drag: Drag): Over? {
        val own = (drag as? Drag.Within)?.place?.takeIf { drag.home != null }
        val zones = pageZones[latestRingPage.id] ?: DropZones()
        val onHome = finger - pagerOrigin
        val onEmblem = zones.ring?.discContains(onHome.x, onHome.y, EMBLEM_FRACTION) == true
        if (drag.home is HomePlace.Folder && own != null && onEmblem) return Over.FolderCentre
        val place = zones.placeAt(onHome.x, onHome.y)
        // The dock's row first, for an app or one of the dock's own folders: the ring's lowest slot reaches down towards it.
        val dockPlace = homePlaces[HomePlace.Dock]
        if (dockPlace != null && place == HomePlace.Dock && (drag.app != null || own === dockPlace)) {
            return dockPlace.hit(finger)?.let { Over.Slot(dockPlace, it.index, foldInto(drag, HomePlace.Dock, dockPlace, it)) }
                ?: Over.DockEnd.takeIf { drag.app != null }
        }
        val ringPlace = homePlaces[HomePlace.Ring]
        // An app arriving from another place can go between slots however far apart a short ring spaces them, so off the
        // emblem the nearest one counts.
        val reach = if (ringPlace != null && place == HomePlace.Ring && !onEmblem && arrives(drag, ringPlace)) Float.POSITIVE_INFINITY else 1f
        ringPlace?.hit(finger, reach)?.let { return Over.Slot(ringPlace, it.index, foldInto(drag, HomePlace.Ring, ringPlace, it)) }
        if (own !== ringPlace) own?.at(finger)?.let { return Over.Slot(own, it) }
        // Off every slot, as all of an empty ring is.
        return Over.RingEnd.takeIf { drag.app != null && place == HomePlace.Ring }
    }

    // The grid pages [target]'s cell is on, and the one a grid item came from, as they would be with what is dragged let go
    // there; null where it does not land. A pinned shortcut stays where it is pinned, which only a ring page keeps.
    fun gridLanding(drag: Drag, target: Over.GridCell): Map<String, Grid>? {
        val grid = gridOf(target.page.id)
        // A cell whose app is not installed shows nothing, so it takes what is let go there in its place.
        val hidden = grid.slots.keys - grid.resolve(latestOnHome.orEmpty()).keys
        if (drag is Drag.OnGrid) {
            if (drag.page == target.page) return grid.move(drag.block, target.cell, hidden)?.let { mapOf(target.page.id to it) }
            val from = gridOf(drag.page.id)
            val slot = from.slots[drag.block] ?: return null
            return grid.drop(slot, target.cell, hidden)?.let { mapOf(drag.page.id to from.remove(drag.block), target.page.id to it) }
        }
        val app = drag.app?.takeUnless { it.kind is EntryKind.Shortcut } ?: return null
        return grid.drop(RingSlot.App(app.key), target.cell, hidden)?.let { mapOf(target.page.id to it) }
    }

    // Apart, so whether what is dragged lands is worked out as the finger crosses into a cell, not each time it moves.
    val gridCell by remember { derivedStateOf { gridCells[inView.id]?.at(finger) } }

    fun overGrid(drag: Drag, page: LauncherPage): Over? {
        val cell = gridCell ?: return null
        return Over.GridCell(page, cell).takeIf { gridLanding(drag, it) != null }
    }

    fun overFor(drag: Drag): Over? = when {
        overBin || overSwitch != null -> null
        inView.kind == PageKind.Collections -> overCards(drag, inView)
        inView.kind == PageKind.Grid -> overGrid(drag, inView)
        inView == latestRingPage -> overHome(drag)
        else -> null
    }

    val over by remember {
        derivedStateOf {
            targetsMoved
            dragged?.let(::overFor)
        }
    }
    // Apart, so a card's page recomposes only as the finger comes onto a card or leaves it.
    val cardTarget by remember { derivedStateOf { over as? Over.Card } }

    // The folder closes, so the ring comes back under the finger, and the app goes on as one dragged out of it. The folder
    // is named by its slot, so the drag holds only while the ring and the dock do.
    fun leaveFolder() {
        val within = dragged as? Drag.Within ?: return
        val app = within.app ?: return
        val folder = within.home as? HomePlace.Folder ?: return
        val left = latestRing to latestDock
        dragged = Drag.OutOfFolder(app, folder, current = { (latestRing to latestDock) == left })
        makingWay = null
        openFolder = null
    }

    // Collected rather than read here, so the screen does not recompose each time the finger crosses into another slot.
    LaunchedEffect(Unit) {
        snapshotFlow { over }.collectLatest { now ->
            // One the finger leaves must be rested on again, not just swept back to.
            lit = null
            if (now is Over.Slot && now.foldInto != null) {
                delay(FOLD_MILLIS)
                lit = now
            } else {
                delay(MAKE_WAY_MILLIS)
                if (now == Over.FolderCentre) {
                    leaveFolder()
                } else {
                    makingWay = (now as? Over.Slot)?.takeIf { slot ->
                        dragged.let { it != null && (slot.place === (it as? Drag.Within)?.place || arrives(it, slot.place)) }
                    }
                }
            }
        }
    }
    // Lit only while the finger is still where it rested, as it may have left before the collector hears of it.
    val litSlot by remember { derivedStateOf { lit?.takeIf { it == over } } }

    // The dialogs are windows of their own too, so like the menu they take Back before this screen's BackHandler.
    var confirmingReset by rememberSaveable { mutableStateOf(false) }
    var confirmingScene by rememberSaveable { mutableStateOf(false) }
    var confirmingPin by remember { mutableStateOf<PinRequest?>(null) }
    var choosingOpen by remember { mutableStateOf<ChoosingOpen?>(null) }
    var asking by remember { mutableStateOf<Asking?>(null) }
    var choosingLook by rememberSaveable { mutableStateOf(false) }
    var choosingFolderShape by rememberSaveable { mutableStateOf<HomePlace.Folder?>(null) }
    var showingSpinStats by rememberSaveable { mutableStateOf(false) }
    var choosingPlanet by rememberSaveable { mutableStateOf<HomePlace.Folder?>(null) }
    var renamingFolder by rememberSaveable { mutableStateOf<HomePlace.Folder?>(null) }
    // By the card's stored name, which survives the activity being recreated.
    var settingCard by rememberSaveable { mutableStateOf<String?>(null) }
    // The widget in edit mode counts only while it is on the page and the page is in view: one gone with its provider, or
    // a long press that fired as the page left, must not leave an unseen mode taking taps and Back, nor come back with
    // the page. So whatever does not count is let go, as the mode ends when the page goes out of view.
    var editingWidget by remember { mutableStateOf<Int?>(null) }
    val shownPage = layout.pageAt(pagerState.currentPage)
    val editedWidget = editingWidget?.takeIf { id -> widgetPages[shownPage.id].widgets.any { it.id == id } }
    LaunchedEffect(editingWidget, editedWidget) { if (editedWidget == null) editingWidget = null }
    // Every ring page but home holds a ring, so the page another is swiped to would otherwise take its ring's edit mode.
    LaunchedEffect(shownPage.id) { editingWidget = null }
    // A ring page's grid alone knows the cells a widget asked for there would take, so the menu asks it by page id.
    val widgetAdds = remember { MutableSharedFlow<String>(extraBufferCapacity = 1) }

    // Each animation gets its own job: a drag in progress cancels it, and that must not stop the collector.
    fun openDrawer() = scope.launch { drawerState.expand() }
    fun closeDrawer() = scope.launch { drawerState.partialExpand() }
    // The latest layout, as these are called from callbacks remembered once.
    fun show(page: LauncherPage) = scope.launch { pagerState.animateScrollToPage(latestLayout.pages.indexOf(page)) }
    fun goHome() = show(latestLayout.home)
    fun showClockRing() = show(LauncherPage.Home)
    fun showRingPage() = show(latestRingPage)
    // Ends when the launcher is next in sight, not in front: the widget picker is drawn over the launcher and hands on to
    // the widget's own setup, which only then takes the launcher out of sight.
    var onErrand by remember { mutableStateOf(false) }
    fun errand(go: () -> Unit) {
        onErrand = true
        go()
    }
    val openUsageSettings = { errand(onOpenUsageSettings) }

    // A search left over from the drawer, or the menu was opened from, would hide the other apps: the drawer may be
    // reopened before it settles closed, which is what ends a search.
    fun pick(pick: DrawerPick?) {
        picking = pick
        query = ""
        openDrawer()
    }

    val searchFocus = remember { FocusRequester() }
    fun search() {
        pick(null)
        searchFocus.requestFocus()
    }

    fun pickFor(place: HomePlace) = pick(DrawerPick.Apps(place))

    fun pickPartner(app: AppEntry, spot: AppSpot) = pick(DrawerPick.Partner(app.key, spot))

    // Puts [with] in [app]'s place where it was pressed, and says whether it could: in a slot, a folder or a hand-picked card.
    fun replaceAt(spot: AppSpot, app: AppEntry, with: AppEntry): Boolean {
        val card = (spot as? AppSpot.Card)?.kind as? CollectionKind.HandPicked
        when {
            spot is AppSpot.Home -> latestShown?.let { shown -> changeHomeApps { replace(spot.place, app, with, shown) } }
            card != null -> changeCollections { replaceApp(card, app, with) }
            else -> return false
        }
        return true
    }

    // An icon made from a pick, such as a pair, is seen landing: the drawer it was picked in closes over the ring page.
    fun landOnHome(place: HomePlace, app: AppEntry) {
        changeHomeApps { add(place, app) }
        showRingPage()
        closeDrawer()
    }

    // Where the first app was pressed, if the user fills that place, else at the end of the ring: the apps in the drawer
    // and on the built-in cards are the system's. The pair is seen landing, as a pinned shortcut is; a card is on the page
    // the pick was made from.
    fun makePair(first: AppEntry, second: AppEntry, spot: AppSpot) {
        val pair = pairOf(first, second) ?: return
        val card = (spot as? AppSpot.Card)?.kind as? CollectionKind.HandPicked
        if (card != null) {
            changeCollections { addApp(card, pair) }
            closeDrawer()
        } else {
            landOnHome((spot as? AppSpot.Home)?.place ?: HomePlace.Ring, pair)
        }
    }

    // Asks each of [questions] in turn, then hands all the answers to [then].
    fun ask(
        questions: List<InputQuestion>,
        answers: Map<InputQuestion, InputValue> = emptyMap(),
        then: (Map<InputQuestion, InputValue>) -> Unit,
    ) {
        val question = questions.firstOrNull() ?: return then(answers)
        asking = Asking(question) { value -> ask(questions.drop(1), answers + (question to value), then) }
    }

    val launch: (AppEntry) -> Unit = remember(actions) {
        { app ->
            openGridFolder = null
            ask(app.asks) { app.answered(it)?.let(actions.launch) }
        }
    }

    // Where the icon was pressed it changes; from the drawer or a card the system fills, the new one goes on the ring, as
    // a pair does.
    fun openAs(choosing: ChoosingOpen, choice: OpenChoice) {
        fun put(saved: InputValue?) {
            val replacement = openedAs(choosing.member, choice, saved) ?: return
            val changed = choosing.app.withMember(choosing.member, replacement)?.takeIf { it != choosing.app } ?: return
            if (!replaceAt(choosing.spot, choosing.app, changed)) landOnHome(HomePlace.Ring, changed)
        }

        val question = (choice as? OpenChoice.Intent)?.takeUnless { it.asks }?.intent?.input?.let { InputQuestion(it, listOf(choosing.member)) }
        ask(listOfNotNull(question)) { put(question?.let(it::get)) }
    }

    // A menu still loading its shortcuts is cancelled too, or HOME pressed meanwhile would not stop it opening afterwards.
    fun closeMenu() {
        openingMenu?.cancel()
        openMenu = openMenu?.closed()
    }

    // A second finger long-pressing while the first drags must not open a menu: nothing would close it on the drop.
    fun openMenuUnlessDragging(open: () -> Unit) {
        if (dragged != null) return
        openingMenu?.cancel()
        open()
    }

    fun appMenu(spot: AppSpot) = AppMenu(
        onOpen = { app ->
            openMenuUnlessDragging {
                openingMenu = scope.launch {
                    val shortcuts = actions.shortcuts(app)
                    val hasStorePage = actions.hasStorePage(app)
                    val options = appOptions(app, spot, latestHomeApps, latestAppSettings, latestBadgesEnabled, hasStorePage)
                    openMenu = OpenMenu.App(app, spot, shortcuts, options)
                }
            }
        },
        content = { app ->
            (openMenu as? OpenMenu.App)?.takeIf { it.isFor(app, spot) }?.let { shown ->
                // An app that leaves the screen takes its popup away undismissed; without closing here the menu would reopen
                // by itself when the app returns, as after an update.
                DisposableEffect(Unit) {
                    onDispose { if ((openMenu as? OpenMenu.App)?.isFor(app, spot) == true) closeMenu() }
                }
                AppOptionsMenu(
                    expanded = shown.expanded,
                    shortcuts = shown.shortcuts,
                    options = shown.options,
                    icon = actions.icon,
                    shortcutIcon = actions.shortcutIcon,
                    onShortcut = actions.startShortcut,
                    onOption = { option ->
                        when (option) {
                            is AppOption.OpenAlone -> launch(option.target)
                            is AppOption.Remove -> latestShown?.let { shown -> changeHomeApps { remove(option.place, app, shown) } }
                            is AppOption.RemoveFromCard -> changeCollections { removeApp(option.kind, app) }
                            is AppOption.RemoveFromGrid -> (spot as? AppSpot.Grid)?.let { at ->
                                changeGrid(at.page) { if (option.inFolder) removeFromFolder(at.block, app.key) else remove(at.block) }
                            }
                            AppOption.NewFolder -> ((spot as? AppSpot.Home)?.place as? HomePlace.Slots)?.let { holder ->
                                val slot = latestHomeApps.slots(holder).indexOf(app)
                                if (slot >= 0) {
                                    changeHomeApps { change(holder) { newFolder(app) } }
                                    pickFor(HomePlace.Folder(holder, slot))
                                }
                            }
                            is AppOption.AddTo -> changeHomeApps { add(option.place, app) }
                            AppOption.SplitWith -> pickPartner(app, spot)
                            is AppOption.OpenWith -> choosingOpen = ChoosingOpen(app, option.member ?: app, spot)
                            AppOption.Flip -> app.flipped()?.let { replaceAt(spot, app, it) }
                            is AppOption.Badge -> latestOnAppSettingsChange(latestAppSettings.toggleBadge(option.member ?: app))
                            is AppOption.BuiltInCards -> latestOnAppSettingsChange(latestAppSettings.toggleBuiltInCards(app))
                            AppOption.PlayStore -> errand { actions.openStorePage(app) }
                            AppOption.AppInfo -> errand { actions.openAppInfo(app) }
                            AppOption.Uninstall -> actions.uninstall(app)
                        }
                    },
                    onDismiss = ::closeMenu,
                )
            }
        },
    )
    // Built once, so the ring, the dock and the drawer can skip recomposing while only the page or the drawer moves.
    val drawerMenu = remember(actions) { appMenu(AppSpot.Drawer) }
    val mostUsedMenu = remember(actions) { appMenu(AppSpot.MostUsedRow) }
    val ringMenu = remember(actions) { appMenu(AppSpot.Home(HomePlace.Ring)) }
    val dockMenu = remember(actions) { appMenu(AppSpot.Home(HomePlace.Dock)) }
    val folderAppMenu = remember(actions, open?.at) { open?.let { appMenu(AppSpot.Home(it.at)) } }
    // Built once for each card, as the others are.
    val cardMenus = remember(actions) { mutableMapOf<CollectionKind, AppMenu>() }
    // And for each app and folder of a grid page, by its block, built again as the grid pages change so none outlives its block.
    val gridMenus = remember(actions, gridPages) { mutableMapOf<AppSpot.Grid, AppMenu>() }
    fun gridMenu(spot: AppSpot.Grid) = gridMenus.getOrPut(spot) { appMenu(spot) }
    val gridFolderMenus = remember(gridPages) { mutableMapOf<AppSpot.Grid, FolderMenu>() }
    fun gridFolderMenu(spot: AppSpot.Grid) = gridFolderMenus.getOrPut(spot) {
        FolderMenu(
            onOpen = { openMenuUnlessDragging { openMenu = OpenMenu.GridFolder(spot) } },
            content = {
                (openMenu as? OpenMenu.GridFolder)?.takeIf { it.spot == spot }?.let { shown ->
                    DisposableEffect(Unit) {
                        onDispose { if ((openMenu as? OpenMenu.GridFolder)?.spot == spot) closeMenu() }
                    }
                    FolderOptionsMenu(
                        expanded = shown.expanded,
                        options = listOf(FolderOption.Rename, FolderOption.Remove),
                        onOption = { option ->
                            when (option) {
                                FolderOption.Rename -> renamingGridFolder = spot
                                FolderOption.Remove -> changeGrid(spot.page) { remove(spot.block) }
                                FolderOption.AddApps, FolderOption.Planet, FolderOption.Shape -> Unit
                            }
                        },
                        onDismiss = ::closeMenu,
                    )
                }
            },
        )
    }
    val folderMenu = remember {
        FolderMenu(
            onOpen = { folder -> openMenuUnlessDragging { openMenu = OpenMenu.Folder(folder.at) } },
            content = { folder ->
                (openMenu as? OpenMenu.Folder)?.takeIf { it.at == folder.at }?.let { shown ->
                    DisposableEffect(Unit) {
                        onDispose { if ((openMenu as? OpenMenu.Folder)?.at == folder.at) closeMenu() }
                    }
                    FolderOptionsMenu(
                        expanded = shown.expanded,
                        options = FolderOption.entries.filter { option ->
                            when (option) {
                                // Only the Solar system gives each folder a planet of its own.
                                FolderOption.Planet -> latestFolderLook == FolderLook.SolarSystem
                                // Only the ring shows names.
                                FolderOption.Rename -> folder.at.holder == HomePlace.Ring
                                else -> true
                            }
                        },
                        onOption = { option ->
                            when (option) {
                                FolderOption.AddApps -> pickFor(folder.at)
                                FolderOption.Rename -> renamingFolder = folder.at
                                FolderOption.Planet -> choosingPlanet = folder.at
                                FolderOption.Shape -> choosingFolderShape = folder.at
                                FolderOption.Remove -> {
                                    // The next folder along inherits this slot's number, and would inherit the fading menu too.
                                    openMenu = null
                                    changeHomeApps { change(folder.at.holder) { remove(folder.at.index) } }
                                }
                            }
                        },
                        onDismiss = ::closeMenu,
                    )
                }
            },
        )
    }

    // One drag at a time: a second finger reaching for the reorder switch may long-press another item on its way.
    // [fromPage] when it is picked up on a page, rather than in the drawer.
    fun beginDrag(drag: Drag, position: Offset, fromPage: Boolean = true): Boolean {
        if (dragged != null) return false
        closeMenu()
        dragged = drag
        draggedFrom = if (fromPage) latestLayout.pageAt(pagerState.settledPage) else null
        pageTurnArmed = false
        finger = position
        makingWay = null
        lit = null
        return true
    }

    // Where an app let go over [target] in another home place lands, if it [lands][HomeApps.lands] there: the position under
    // the finger, which is past the last item where the place made way for it at its end.
    fun landing(target: Over?): Landing? {
        val mode = latestReorderMode
        return when (target) {
            Over.DockEnd -> Landing.At(HomePlace.Dock, null, mode)
            Over.RingEnd -> Landing.At(HomePlace.Ring, null, mode)
            is Over.Slot -> homePlaces.entries.find { it.value === target.place }?.key?.let { holder ->
                Landing.At(holder, itemsOf(holder).getOrNull(target.index), mode)
            }
            else -> null
        }
    }

    fun drop() {
        val drag = dragged ?: return
        val target = over
        val app = drag.app
        val foldInto = litSlot?.foldInto
        val shown = latestShown
        val place = dropPlace
        val home = drag.home
        val card = drag.card
        // An app from a card leaves it for the ring or the dock, as one from there leaves for a card, and one from a grid
        // page leaves that.
        fun leaveCard() = card?.let { from -> app?.let { changeCollections(from.page) { removeApp(from.kind, it) } } }
        fun leave() {
            leaveCard()
            (drag as? Drag.OnGrid)?.let { from -> changeGrid(from.page.id) { remove(from.block) } }
        }
        when {
            drag is Drag.Within && overBin -> drag.remove?.invoke()
            placeChanged -> Unit
            target is Over.GridCell -> gridLanding(drag, target)?.let { landed ->
                saveGrids(landed)
                if (app != null && home != null) shown?.let { changeHomeApps { remove(home, app, it) } }
                leaveCard()
            }
            app != null && target is Over.Card && card != null ->
                changeCollectionPages { moveApp(app, card.page.id, card.kind, target.page.id, target.kind) }
            app != null && target is Over.Card -> {
                changeCollections(target.page) { addApp(target.kind, app) }
                if (home != null) shown?.let { changeHomeApps { remove(home, app, it) } }
                leave()
            }
            app != null && foldInto != null -> shown?.let {
                changeHomeApps { move(app, drag.home, foldInto, it) }
                leave()
            }
            drag is Drag.Within && target is Over.Slot && target.place === drag.place -> drag.move(target.index, latestReorderMode)
            app != null && drag.adds -> place?.let {
                changeHomeApps(inView) { add(it, app) }
                leave()
            }
            app != null && home != null && place != null && shown != null ->
                changeRingPages { move(app, latestRingPage.id, home, inView.id, place, shown) }
            app != null && shown != null -> landing(target)?.let { to -> changeHomeApps { move(app, drag.home, to, shown) } }
        }
        dragged = null
    }

    fun copyDrag(fromPage: Boolean, started: (AppEntry) -> Unit = {}) = AppDrag(
        onStart = { app, position -> beginDrag(Drag.Copy(app), position, fromPage).also { if (it) started(app) } },
        onMove = { finger = it },
        onDrop = ::drop,
        onCancel = { dragged = null },
    )
    // Onto a card of the collections page the drawer was opened over, if one takes it, else onto the ring page. The keyboard
    // goes too, as it would hide the dock and the lower cards, and its coming and going moves what is under the finger.
    val dragFromDrawer = remember {
        copyDrag(fromPage = false) { app ->
            closeDrawer()
            focusManager.clearFocus()
            val over = latestLayout.pageAt(pagerState.settledPage).kind
            val onCards = over == PageKind.Collections && latestCollections.takesAnywhere(app)
            if (!onCards && over != PageKind.Grid) showRingPage()
        }
    }
    val dragFromBuiltInCard = remember { copyDrag(fromPage = true) }
    val gridDrags = remember(gridPages) { mutableMapOf<AppSpot.Grid, ItemDrag<Any?>>() }
    fun gridDrag(page: LauncherPage, block: Int) = gridDrags.getOrPut(AppSpot.Grid(page.id, block)) {
        ItemDrag(
            onStart = { item, position ->
                when (item) {
                    is AppEntry -> beginDrag(Drag.OnGrid(page, block, GridItem.App(item)), position)
                    is RingItem.Folder -> beginDrag(Drag.OnGrid(page, block, GridItem.Folder(item.apps, item.name)), position)
                    else -> false
                }
            },
            onMove = { finger = it },
            onDrop = ::drop,
            onCancel = { dragged = null },
        )
    }

    /**
     * Moving what [items] lists at the press among itself: [move] puts one where another is, as the mode says, and a place
     * with a bin [remove]s one dropped there. [look] is how an item shows under the finger, with its [label] if given. A
     * [home] place's apps can also be dragged to the others.
     */
    fun <T> rearrange(
        home: HomePlace?,
        card: CollectionKind.HandPicked? = null,
        items: () -> List<T>,
        look: (T) -> RingItem,
        move: (T, T, ReorderMode) -> Unit,
        remove: ((T) -> Unit)? = null,
        label: ((T) -> String)? = null,
        arrivingIn: (Rearrange) -> Arriving? = { null },
    ): Rearrange = Rearrange(
            onStart = { index, position ->
                val listed = items()
                val item = listed.getOrNull(index)
                val within = item?.let {
                    Drag.Within(
                        place = this,
                        from = index,
                        item = look(it),
                        label = label?.invoke(it),
                        home = home,
                        card = card?.let { kind -> latestCardsPage?.let { Over.Card(it, kind) } },
                        move = { to, mode -> move(it, listed[to], mode) },
                        remove = remove?.let { r -> { r(it) } },
                        current = { items() == listed },
                    )
                }
                within != null && beginDrag(within, position)
            },
            onMove = { finger = it },
            onDrop = ::drop,
            onCancel = { dragged = null },
            arrivingIn = arrivingIn,
            movingIn = { place ->
                (dragged as? Drag.Within)?.takeIf { it.place === place }?.let {
                    Moving(it.from, makingWay?.takeIf { way -> way.place === place }?.index, latestReorderMode)
                }
            },
        )

    fun slotsRearrange(holder: HomePlace.Slots) =
        rearrange(
            holder,
            items = { itemsOf(holder) },
            look = { it },
            move = { item, target, mode -> changeHomeApps { change(holder) { move(item, target, mode) } } },
            arrivingIn = { arrivalIn(holder, it) },
        ).also { homePlaces[holder] = it }

    val ringRearrange = remember { slotsRearrange(HomePlace.Ring) }
    val dockRearrange = remember { slotsRearrange(HomePlace.Dock) }
    val latestOpen by rememberUpdatedState(open)
    val folderRearrange = remember(open?.at) {
        open?.let { folder ->
            val place = folder.at
            rearrange(place, items = { latestOpen?.apps.orEmpty() }, look = RingItem::App, move = { app, target, mode ->
                changeHomeApps { change(place.holder) { move(place.index, app, target, mode) } }
            })
        }
    }
    val cardRearrange = remember {
        val byKind = mutableMapOf<CollectionKind.HandPicked, Rearrange>()
        val rearrangeFor: (CollectionKind.HandPicked) -> Rearrange = { kind ->
            byKind.getOrPut(kind) {
                rearrange(
                    home = null,
                    card = kind,
                    items = { latestCollections.card(kind)?.apps?.resolve(latestApps.orEmpty()).orEmpty() },
                    look = RingItem::App,
                    move = { app, target, mode -> changeCollections { moveApp(kind, app, target, mode) } },
                    remove = { app -> changeCollections { removeApp(kind, app) } },
                    label = AppEntry::label,
                )
            }
        }
        rearrangeFor
    }

    // A page's widgets, the picker for a new one being an errand.
    fun errandWidgets(page: LauncherPage) = widgets(page.id).run { copy(add = { rows, lengthens, width, height -> errand { add(rows, lengthens, width, height) } }) }

    // In the first free cells that hold it, which the page knows once it is laid out.
    fun addClock(page: LauncherPage) {
        val rows = gridCells[page.id]?.pageRows ?: return
        val grid = gridOf(page.id)
        val added = grid.addClock(rows)
        if (added == grid) onToast("No room for the clock here") else saveGrids(mapOf(page.id to added))
    }

    val launcherMenu = remember {
        LauncherMenu(
            onOpen = { at -> openMenuUnlessDragging { openMenu = OpenMenu.Launcher(at) } },
            content = { origin ->
                (openMenu as? OpenMenu.Launcher)?.let { shown ->
                    val widgetsPage = latestRingPage.takeIf { it != LauncherPage.Home }
                    val gridPage = latestLayout.pageAt(pagerState.settledPage).takeIf { it.kind == PageKind.Grid }
                    LauncherOptionsMenu(
                        expanded = shown.expanded,
                        at = { shown.at - origin() },
                        // What this page holds, how the launcher looks, the ring, the rest, then the launcher itself.
                        groups = listOf(
                            listOfNotNull(
                                (widgetsPage ?: gridPage)?.let { MenuRow("Add widget") { widgetAdds.tryEmit(it.id) } },
                                gridPage?.takeIf { !gridOf(it.id).hasClock }?.let { MenuRow("Add clock") { addClock(it) } },
                                widgetsPage?.let { MenuRow("Move ring") { editingWidget = RING_ID } },
                            ),
                            listOfNotNull(
                                MenuRow("Edit pages", end = RowEnd.Value(counted(latestLayout.pages.size, "page"))) { editingPages = true },
                                MenuRow("Theme", end = RowEnd.Value(latestTheme.label)) {
                                    // Its bar takes the clock's place, which may be on another page than the menu's.
                                    showClockRing()
                                    latestOnPreviewThemeChange(latestTheme)
                                },
                                MenuRow("Folder look", end = RowEnd.Value(latestFolderLook.label)) { choosingLook = true }
                                    .takeIf { latestTheme.choosesFolderLook },
                                toggleRow(THEMED_ICONS, latestAppIcons.of(latestTheme) == AppIcons.Themed) {
                                    latestOnAppIconsChange(latestAppIcons.with(latestTheme, if (it) AppIcons.Themed else AppIcons.Own))
                                }.takeIf { latestTheme.drawsIcons },
                                MenuRow("Showcase wallpaper") { showingWallpaper = true },
                                LocalThemeArt.current.scene?.let { MenuRow("Use the ${it.name} as wallpaper") { confirmingScene = true } },
                            ),
                            listOf(
                                toggleRow("Names on the ring", latestAppNames) { latestOnAppNamesChange(it) },
                                toggleRow("Spin the ring", latestRingSpin) { latestOnRingSpinChange(it) },
                                MenuRow("Spin stats", end = RowEnd.Value(counted(latestSpinStats.spins, "spin"))) { showingSpinStats = true },
                            ),
                            listOfNotNull(
                                toggleRow("24-hour clock", latestTwentyFourHour) { latestOnTwentyFourHourChange(it) },
                                MenuRow("Unread badges", end = RowEnd.Toggle(latestBadgesEnabled, flips = false)) { latestOnOpenBadgeSettings() },
                                toggleRow("Open on home page", latestHomeOnReturn) { latestOnHomeOnReturnChange(it) },
                                toggleRow("Ambient motion", latestAmbientMotion) { latestOnAmbientMotionChange(it) },
                                toggleRow(SHOW_WHERE_I_AM, latestWhereIAm == WhereIAm.Shown) { latestOnShowWhereIAmChange(it) }.takeIf { latestTheme.mapsWhereIAm },
                                // The map shows its credit only for a moment, so the licence is always a tap away here.
                                MenuRow(MAP_DATA_CREDIT) { latestOnOpenMapLicence() }.takeIf { latestTheme.mapsWhereIAm },
                                toggleRow("Check for updates", latestCheckForUpdates) { latestOnCheckForUpdatesChange(it) },
                            ),
                            listOf(
                                MenuRow("Restart launcher") { latestOnRestart() },
                                MenuRow("Reset launcher", destructive = true) { confirmingReset = true },
                            ),
                        ),
                        onDismiss = ::closeMenu,
                    )
                }
            },
        )
    }

    fun closeAll() {
        showingWallpaper = false
        dragged = null
        closeMenu()
        openFolder = null
        openGridFolder = null
        renamingGridFolder = null
        editingWidget = null
        closeDrawer()
        pickingCollection = false
        editingPages = false
        showingWorldMap = false
        confirmingReset = false
        confirmingScene = false
        confirmingPin = null
        choosingOpen = null
        asking = null
        latestOnPreviewThemeChange(null)
        choosingLook = false
        showingSpinStats = false
        choosingPlanet = null
        choosingFolderShape = null
        renamingFolder = null
        settingCard = null
    }

    // What is open names a slot or a card of the page in view, so it closes first, as for HOME. The page moves at once
    // rather than in a coroutine, which would run after the activity saved the page it left.
    LifecycleEventEffect(Lifecycle.Event.ON_START) { onErrand = false }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        if (homeOnReturn && !onErrand) {
            closeAll()
            // Gone now, while no frame runs, rather than fading out over the closed folder on the way back.
            scope.launch { backdropShown.snapTo(0f) }
            pagerState.requestScrollToPage(layout.homeIndex)
        }
    }

    val locale = LocalLocale.current.platformLocale
    val spun: (Spin) -> Unit = { spin -> spinFeatTexts(onSpin(spin), locale).forEach(onToast) }
    LaunchedEffect(homePresses, pagerState, drawerState) {
        homePresses.collect { press ->
            closeAll()
            // Coming back from an app keeps the page you left, like the stock launcher.
            if (press.launcherInFront) goHome()
        }
    }
    // On the page whose ring takes it, so the shortcut is seen landing there.
    LaunchedEffect(pinRequests, pagerState, drawerState) {
        pinRequests.collect { request ->
            closeAll()
            showClockRing()
            confirmingPin = request
        }
    }
    // A place found in a maps app comes back shared: into the prompt waiting for one, else kept as one picked.
    val latestActions by rememberUpdatedState(actions)
    val latestPlaces by rememberUpdatedState(places)
    val latestOnPlacesChange by rememberUpdatedState(onPlacesChange)
    val latestOnToast by rememberUpdatedState(onToast)
    LaunchedEffect(sharedPlaces) {
        sharedPlaces.collect { text ->
            val query = placeQueryFromShare(text.take(MAX_SHARED_PLACE)) ?: return@collect
            if (asking?.question?.kind == InputKind.Place) {
                asking = asking?.copy(query = query)
            } else {
                val place = latestActions.findPlaces(query).firstOrNull() ?: PlaceValue(query, query)
                latestOnPlacesChange(latestPlaces.picked(place))
                latestOnToast("${place.label} is in your ${if (latestPlaces.isFavorite(place)) "favorite" else "recent"} places")
            }
        }
    }
    // One handler with the order spelled out, instead of one per dismissable relying on composition order. A search is
    // not a rung of its own: the keyboard takes the first Back, and closing the drawer ends the search.
    // The open folder closes only while its page is in view, as the drawer and the other pages hide it and a press should
    // undo something in view; on another page, Back goes home first, and on a home that is not that ring, closes it from
    // there. With nothing left, the home app still takes Back:
    // left to the system, it would finish the home activity, which the system then starts afresh, reloading everything on
    // screen. Opened as an app instead, Back leaves it.
    BackHandler(
        enabled = isHomeApp || showingWallpaper || dragged != null || drawerOpen || covered ||
            editedWidget != null || pagerState.currentPage != layout.homeIndex || open != null || previewing,
    ) {
        when {
            showingWallpaper -> showingWallpaper = false
            dragged != null -> dragged = null
            drawerOpen -> closeDrawer()
            editingPages -> editingPages = false
            showingWorldMap -> showingWorldMap = false
            pickingCollection -> pickingCollection = false
            editedWidget != null -> editingWidget = null
            open != null && settled == ringPage -> openFolder = null
            // Before going home, which may scroll away from the theme preview's bar on the clock's ring.
            previewing -> onPreviewThemeChange(null)
            pagerState.currentPage != layout.homeIndex -> goHome()
            open != null -> openFolder = null
        }
    }

    // The ghost is drawn over the sheet too, so it is a sibling of the scaffold rather than in its body. It gets the
    // finger in root coordinates, which this box may not start at: the origin is measured after the padding clear of
    // the system bars, so it is the padded content's, where the ghost is placed.
    var origin by remember { mutableStateOf(Offset.Zero) }
    val ground = panelGround()
    var screenHeight by remember { mutableIntStateOf(0) }
    fun Density.drawerRaised(): Float {
        val travel = screenHeight - DRAWER_PEEK.toPx()
        // Down until the screen is measured, as the drawer starts.
        return if (travel > 0f) 1f - (drawerState.requireOffset() / travel).coerceIn(0f, 1f) else 0f
    }
    // How far the drawer's list has been dragged and flung, for the stars to follow. A jump by the letter rail is a cut,
    // after which no one could tell where the stars ought to be, so it need not count.
    val drawerScrolled = remember { mutableFloatStateOf(0f) }
    val drawerScroll = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                drawerScrolled.floatValue -= consumed.y
                return Offset.Zero
            }
        }
    }
    val scrim = MaterialTheme.colorScheme.scrim
    // A faint shade from above the chevron down through the navigation bar, in place of the system's darker backing, whose
    // edge lines up with nothing of ours. It is in the scrim, the opposite of the navigation icons' ink, only to lift them
    // off the wallpaper, so it carries on below this box, which stops at the navigation bar. The drawer's panel fills in the navigation bar as
    // the drawer rises, so the open drawer reaches the bottom edge instead of stopping short of it, and fills in under the
    // drawer's bottom edge whenever that rises above the box's.
    val navigationBar = WindowInsets.navigationBarsIgnoringVisibility.asPaddingValues().calculateBottomPadding()
    // Held whether or not the bars show, so the launcher does not move as they hide for the wallpaper and come back. The
    // keyboard is left to the drawer, the one place here that types: a dialog's keyboard must not reflow the pages behind it.
    val insets = WindowInsets.systemBarsIgnoringVisibility.union(WindowInsets.displayCutout)
    val openWorldMap = remember { { showingWorldMap = true } }
    val markQuest = remember { { at: LatLon? -> latestOnJournalChange(latestJournal.copy(quest = at)) } }
    CompositionLocalProvider(
        LocalMinimap provides minimap,
        LocalMadeUpMap provides madeUpMap,
        LocalHeading provides heading,
        LocalQuest provides journal.quest,
        LocalRoute provides route,
        LocalOpenWorldMap provides openWorldMap,
        LocalUnread provides remember(unread, apps) { unread.among(apps.orEmpty()) },
    ) {
        WallpaperShowcase(showing = showingWallpaper, onDone = { showingWallpaper = false }, modifier = modifier.fillMaxSize()) {
            Box(
                Modifier
                    // Under the system bars too, as the wallpaper's blur reaches them.
                    .veiledBehindFolder(folderBackdrop) { backdropShown.value }
                    .windowInsetsPadding(insets)
                    .onGloballyPositioned {
                        origin = it.positionInRoot()
                        screenHeight = it.size.height
                    }
                    .drawBehind {
                        val top = size.height - (DRAWER_PEEK + BOTTOM_SHADE_FADE).toPx()
                        val bottom = size.height + navigationBar.toPx()
                        val shade = Brush.verticalGradient(
                            0f to Color.Transparent,
                            0.45f to scrim.copy(alpha = 0.06f),
                            1f to scrim.copy(alpha = 0.22f),
                            startY = top,
                            endY = bottom,
                        )
                        drawRect(shade, Offset(0f, top), Size(size.width, bottom - top))

                        val offset = drawerState.requireOffset()
                        val open = drawerRaised()
                        // Opened with a tap, the sheet springs a little past the top. It is placed at its rounded offset, so the gap
                        // is rounded too, or the join shows a seam.
                        val lifted = (-offset.roundToInt()).coerceAtLeast(0)
                        with(ground) { drawVeil(open, Offset(0f, size.height - lifted), Size(size.width, bottom - size.height + lifted)) }
                    },
            ) {
                BottomSheetScaffold(
                    scaffoldState = rememberBottomSheetScaffoldState(drawerState),
                    sheetPeekHeight = DRAWER_PEEK,
                    sheetShape = BottomSheetDefaults.ExpandedShape,
                    // The handle is the drawer's own, not the sheet's, so the panel can fill in the strip behind it: clear while the
                    // drawer is down, so only the chevron shows over the wallpaper, and solid once it is open, so the open drawer
                    // reaches the top as Arc's does. The panel is translucent so the wallpaper still shows through.
                    sheetDragHandle = null,
                    sheetContainerColor = Color.Transparent,
                    sheetShadowElevation = 0.dp,
                    containerColor = Color.Transparent,
                    sheetContent = {
                        Box(
                            Modifier.drawBehind {
                                val strip = DRAWER_PEEK.toPx()
                                val open = drawerRaised()
                                with(ground) {
                                    drawVeil(open, size = Size(size.width, strip))
                                    drawVeil(topLeft = Offset(0f, strip), size = Size(size.width, size.height - strip))
                                    // Faded in with the drawer, so none are left over the wallpaper behind the peeking handle.
                                    drawMarks(open, drawerScrolled.floatValue)
                                }
                            }.nestedScroll(drawerScroll),
                        ) {
                            // Faded in with the drawer as the home page's fades out under it, each flake in the same place in both.
                            LocalThemeArt.current.Weather(
                                turn = readWeather,
                                modifier = Modifier.matchParentSize().graphicsLayer { alpha = drawerRaised() },
                            )
                            Column {
                                DrawerHandle(
                                    open = drawerOpen,
                                    onClick = { if (drawerOpen) closeDrawer() else openDrawer() },
                                    modifier = Modifier.align(Alignment.CenterHorizontally),
                                )
                                AppDrawer(
                                    apps = apps.orEmpty(),
                                    icon = actions.icon,
                                    onLaunch = launch,
                                    menu = drawerMenu,
                                    mostUsedMenu = mostUsedMenu,
                                    drag = dragFromDrawer,
                                    query = query,
                                    onQueryChange = { query = it },
                                    searchFocus = searchFocus,
                                    unread = unread,
                                    onClearBadge = actions.clearBadge,
                                    controls = DrawerControls(
                                        style = drawerStyle,
                                        onStyleChange = onDrawerStyleChange,
                                        sorting = (openMenu as? OpenMenu.DrawerSort)?.expanded == true,
                                        onSortingChange = { open ->
                                            if (open) openMenuUnlessDragging { openMenu = OpenMenu.DrawerSort() } else closeMenu()
                                        },
                                    ),
                                    foregroundTime = foregroundTime,
                                    onOpenUsageSettings = openUsageSettings,
                                    picking = when (val pick = picking) {
                                        is DrawerPick.Apps -> {
                                            val place = pick.place
                                            val picked = homeApps[place]
                                            Picking(
                                                header = {
                                                    when (place) {
                                                        is HomePlace.Folder -> AddingPicker("folder")
                                                        HomePlace.Ring, HomePlace.Dock ->
                                                            PlacePicker(place = place, onPlaceChange = { picking = DrawerPick.Apps(it) })
                                                    }
                                                },
                                                isPicked = { it in picked },
                                                onToggle = { app -> changeHomeApps { toggle(place, app) } },
                                            )
                                        }
                                        is DrawerPick.Card -> collections.card(pick.kind)?.let { card ->
                                            Picking(
                                                header = { AddingPicker(pick.kind.title) },
                                                isPicked = { it in card.apps },
                                                onToggle = { changeCollections { toggleApp(pick.kind, it) } },
                                            )
                                        }
                                        // Only an app it makes a pair with can be its partner.
                                        is DrawerPick.Partner -> splitting?.let { first ->
                                            Picking(
                                                header = { PartnerPicker(first) },
                                                isPicked = { it.key == first.key },
                                                onToggle = { makePair(first, it, pick.spot) },
                                                mark = PickMark.Dot,
                                                isPickable = { canPair(first, it) },
                                            )
                                        }
                                        null -> null
                                    },
                                )
                            }
                        }
                    },
                    // The collapsed sheet is full height and continues below the scaffold, where the list would show through the
                    // navigation-bar inset.
                    // Hidden from TalkBack and key focus too, which alpha alone leaves reaching the launcher under the picker or
                    // the page editor.
                    modifier = Modifier
                        .clipToBounds()
                        .then(if (covered) Modifier.alpha(0f).clearAndSetSemantics {}.focusProperties { canFocus = false } else Modifier),
                ) { padding ->
                    LocalThemeArt.current.Weather(
                        turn = readWeather,
                        modifier = Modifier.fillMaxSize().graphicsLayer { alpha = 1f - drawerRaised() },
                    )
                    HorizontalPager(
                        state = pagerState,
                        key = { layout.pages[it].id },
                        // Every page stays composed, so swiping back does not rebuild the ring and reload its icons.
                        beyondViewportPageCount = if (firstFrameDrawn) layout.pages.size - 1 else 0,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = padding.calculateTopPadding())
                            // The pages fade as the drawer rises, so only the wallpaper shows through the translucent drawer.
                            .graphicsLayer {
                                alpha = 1f - drawerRaised()
                            }
                            .onGloballyPositioned {
                                pagerOrigin = it.positionInRoot()
                                pagerWidth = it.size.width
                            }
                            .testTag(LauncherTags.PAGER),
                    ) { index ->
                        val page = layout.pages[index]
                        Box(Modifier.fillMaxSize().padding(bottom = DRAWER_PEEK).testTag(LauncherTags.page(page))) {
                            when (page.kind) {
                                PageKind.Ring -> {
                                    val active = page == ringPage
                                    val isHome = page == LauncherPage.Home
                                    val pageApps = remember(ringPages, page) { ringPages.on(page.id) }
                                    val pageRing = remember(pageApps.ring, onHome) { pageApps.ring.resolve(onHome.orEmpty(), HomePlace.Ring) }
                                    val pageDock = if (isHome) dock else emptyList()
                                    val pageStyle = remember(folderLook, pageRing, pageDock) {
                                        FolderStyle(folderLook, planetsOf(pageRing, pageDock)) { sky.value.value / 360f * 60f }
                                    }
                                    val spin = rememberRingSpin(spun)
                                    CompositionLocalProvider(LocalFolderStyle provides pageStyle) {
                                        val behindFolder = { if (active) backdropShown.value else 0f }
                                        Column(
                                            Modifier
                                                .fillMaxSize()
                                                .onPlaced { ringPageCoordinates[page.id] = it }
                                                .verticalSwipe(onDown = onOpenNotifications, onUp = { openDrawer() }),
                                        ) {
                                            Box(Modifier.weight(1f).then(if (ringSpin) Modifier.spinsRing(spin) else Modifier)) {
                                                // First, so it lies behind the clock, the ring and the card and gets only the touches they
                                                // leave. A tap anywhere there closes an open folder, not only one on the ring's centre.
                                                EmptySpace(
                                                    // Only on the page in view, which the menu was opened on: home is active behind another kind of page too.
                                                    menu = launcherMenu.takeIf { active && page == settled },
                                                    onTap = {
                                                        if (active) openFolder = null
                                                        editingWidget = null
                                                    },
                                                )
                                                val pageRingView: @Composable (Modifier) -> Unit = { ringModifier ->
                                                    // Slots stored for the ring hold the hint back until the apps and shortcuts can say none of
                                                    // theirs is there, so neither the hint nor the mark flashes while they load.
                                                    // A home with nothing stored is known before the first frame, so its offer never flashes.
                                                    val hint = when {
                                                        isHome && pageApps.isEmpty -> RingHint(AUTO_SET_UP) { if (active) onSetUpHome() }
                                                        // The tap that picks teaches nothing of the long press, so the pick tip stays.
                                                        pageApps.ring.isEmpty || (onHome != null && pageRing.isEmpty()) ->
                                                            RingHint("Add apps") { if (active) pickFor(HomePlace.Ring) }
                                                        theme.mapsWhereIAm && whereIAm == WhereIAm.Refused ->
                                                            RingHint(SHOW_WHERE_I_AM) { if (active) onShowWhereIAmChange(true) }
                                                        else -> null
                                                    }
                                                    HomeRing(
                                                        ring = pageRing,
                                                        hint = hint,
                                                        icon = actions.icon,
                                                        onLaunch = launch,
                                                        onOpenFolder = { if (active) tapFolder(page.id, it.at) },
                                                        onCloseFolder = { if (active) openFolder = null },
                                                        onEdit = {
                                                            if (active) {
                                                                pickFor(HomePlace.Ring)
                                                                if (pickTip) onPickTipLearned()
                                                            }
                                                        },
                                                        onSearch = {
                                                            if (active) {
                                                                search()
                                                                if (pickTip) onToast(PICK_TIP)
                                                            }
                                                        },
                                                        modifier = ringModifier.dropZone(page) { copy(ring = it) },
                                                        highlighted = page == inView && dropPlace == HomePlace.Ring,
                                                        openFolder = open.takeIf { active },
                                                        // Not mid-drag: a second finger would open the drawer over the app still held.
                                                        onAddToFolder = if (active && dragged == null) ({ open?.let { pickFor(it.at) } }) else null,
                                                        menu = ringMenu.takeIf { active },
                                                        folderMenu = folderMenu.takeIf { active },
                                                        folderAppMenu = folderAppMenu.takeIf { active },
                                                        unread = unread,
                                                        onClearBadge = actions.clearBadge,
                                                        rearrange = (if (open != null) folderRearrange else ringRearrange).takeIf { active },
                                                        foldTarget = litSlot?.takeIf { active && it.foldInto?.holder == HomePlace.Ring }?.index,
                                                        held = (dragged as? Drag.OutOfFolder)?.app.takeIf { active },
                                                        inSight = active && ringInSight,
                                                        turns = active && ambient,
                                                        names = appNames,
                                                        spin = spin,
                                                        shape = ringShapes.of(page.id),
                                                        minuteOfDay = { latestMinuteOfDay },
                                                        dock = pageDock,
                                                        dockSlot = { dockRearrange.boundsOf(it, dock) },
                                                    )
                                                }
                                                if (isHome) {
                                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                        ClockOrThemePreview(
                                                            bar = if (previewing) ({
                                                                ThemePreviewBar(
                                                                    shown = theme,
                                                                    onShow = onPreviewThemeChange,
                                                                    folderLook = folderLook,
                                                                    onFolderLookChange = ::changeFolderLook,
                                                                    colourway = colourways.of(theme),
                                                                    onColourwayChange = { onColourwaysChange(colourways.with(theme, it)) },
                                                                    onUse = {
                                                                        onPreviewThemeChange(null)
                                                                        onThemeChange(theme)
                                                                    },
                                                                    onClose = { onPreviewThemeChange(null) },
                                                                )
                                                            }) else null,
                                                        ) {
                                                            Column(
                                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                                modifier = Modifier.graphicsLayer { alpha = clockShade }.blurredBehindFolder(folderBackdrop, behindFolder),
                                                            ) {
                                                                // In the clock's room, so the preview bar and the reorder switch take its place as they take the clock's.
                                                                LocalThemeArt.current.HomeHeader(discovery, Modifier.padding(top = 12.dp))
                                                                HomeClock(
                                                                    face = clock,
                                                                    onTimeClick = onOpenClock,
                                                                    onDateClick = onOpenCalendar,
                                                                    modifier = Modifier.padding(top = 24.dp),
                                                                )
                                                                Row {
                                                                    RingerSwitch(mode = ringerMode, onClick = onRingerTap)
                                                                    if (updateAvailable) UpdateButton(onClick = onOpenUpdate)
                                                                }
                                                            }
                                                        }
                                                        pageRingView(Modifier.weight(1f))
                                                        // The emblem offers the automatic setup, so picking by hand, which it offers otherwise, moves here.
                                                        if (pageApps.isEmpty) {
                                                            SetUpChoice(onPickApps = { pickFor(HomePlace.Ring) }, modifier = Modifier.padding(top = 8.dp))
                                                        }
                                                        // Nothing dismisses the card: a launcher that is not the home app is not doing its job.
                                                        // Under the ring, which sizes itself to the room left, so the two can never overlap.
                                                        if (!isHomeApp) {
                                                            HomeAppCard(
                                                                onBecomeHomeApp = onBecomeHomeApp,
                                                                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                                                            )
                                                        }
                                                    }
                                                } else {
                                                    WidgetGrid(
                                                        page = widgetPages[page.id],
                                                        actions = remember(widgets, page) { widgets(page.id) },
                                                        editing = editedWidget,
                                                        onEditingChange = { editingWidget = it },
                                                        ring = pageRingView,
                                                        addRequests = remember(page) { widgetAdds.filter { it == page.id }.map {} },
                                                    )
                                                }
                                            }
                                            // Only on the home page, as in Arc, so it slides away with the page and the others reach down
                                            // to the drawer handle. Stored dock apps hold its row until the apps and shortcuts load, so the
                                            // ring does not move when they arrive. An empty dock shows while an app is dragged from the
                                            // drawer or another home place, as a place to drop it, and slides in and out so the ring above
                                            // moves rather than jumps.
                                            if (isHome) {
                                                val dockShown = dock.isNotEmpty() || (onHome == null && !pageApps.dock.isEmpty) ||
                                                    (active || page == inView) && dragged?.app != null
                                                AnimatedVisibility(visible = dockShown) {
                                                    Dock(
                                                        items = dock,
                                                        icon = actions.icon,
                                                        onLaunch = launch,
                                                        onOpenFolder = { if (active) tapFolder(page.id, it.at) },
                                                        modifier = Modifier.dropZone(page) { copy(dock = it) }
                                                            .blurredBehindFolder(folderBackdrop, behindFolder),
                                                        highlighted = page == inView && dropPlace == HomePlace.Dock,
                                                        menu = dockMenu.takeIf { active },
                                                        folderMenu = folderMenu.takeIf { active },
                                                        unread = unread,
                                                        onClearBadge = actions.clearBadge,
                                                        rearrange = dockRearrange.takeIf { active },
                                                        foldTarget = litSlot?.takeIf { active && it.foldInto?.holder == HomePlace.Dock }?.index,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                PageKind.Widgets -> {
                                    WidgetGrid(
                                        page = widgetPages[page.id],
                                        actions = remember(widgets, page) { errandWidgets(page) },
                                        editing = editedWidget,
                                        onEditingChange = { editingWidget = it },
                                    )
                                }
                                PageKind.Grid -> {
                                    // The page an item was picked up on stays active while the item turns the pages, so its
                                    // gesture lasts until it is let go.
                                    val active = page == working(PageKind.Grid)
                                    val grid = remember(gridPages, widgetPages, page) { gridPages.grid(page.id, widgetPages) }
                                    val items = remember(grid, onHome) { grid.resolve(onHome.orEmpty()) }
                                    val target = (over as? Over.GridCell)?.takeIf { it.page == page }
                                    val targetBlock = target?.let { grid.at(it.cell)?.id }?.takeIf { it in items }
                                    Box(Modifier.fillMaxSize().verticalSwipe(onDown = onOpenNotifications, onUp = { openDrawer() })) {
                                        EmptySpace(menu = launcherMenu.takeIf { active }, onTap = { editingWidget = null })
                                        if (grid.cells.widgets.isEmpty()) {
                                            EmptyNote("Drag apps here from the drawer.\nLong-press for widgets and the clock.", Modifier.align(Alignment.Center))
                                        }
                                        WidgetGrid(
                                            page = grid.cells,
                                            actions = remember(widgets, page) { errandWidgets(page) },
                                            editing = editedWidget,
                                            onEditingChange = { editingWidget = it },
                                            addRequests = remember(page) { widgetAdds.filter { it == page.id }.map {} },
                                            fixed = true,
                                            clock = { clockModifier ->
                                                HomeClock(face = clock, onTimeClick = onOpenClock, onDateClick = onOpenCalendar, modifier = clockModifier.graphicsLayer { alpha = clockShade })
                                            },
                                            item = { block, itemModifier ->
                                                items[block]?.let { item ->
                                                    val spot = AppSpot.Grid(page.id, block)
                                                    GridBlock(
                                                        block = block,
                                                        item = item,
                                                        icon = actions.icon,
                                                        onLaunch = launch,
                                                        onOpen = { openGridFolder = spot },
                                                        menu = gridMenu(spot).takeIf { active },
                                                        folderMenu = gridFolderMenu(spot).takeIf { active },
                                                        unread = unread,
                                                        onClearBadge = actions.clearBadge,
                                                        drag = gridDrag(page, block).takeIf { active },
                                                        lifted = (dragged as? Drag.OnGrid)?.let { it.page == page && it.block == block } == true,
                                                        foldTarget = targetBlock == block,
                                                        modifier = itemModifier,
                                                    )
                                                }
                                            },
                                            cells = remember(page) { gridCells.getOrPut(page.id) { GridCells() } },
                                            landing = target?.cell?.takeIf { targetBlock == null },
                                        )
                                    }
                                }
                                PageKind.Collections -> {
                                    val active = page == cardsPage
                                    CollectionsColumn(
                                        page = remember(collectionPages, page) { collectionPages.on(page.id) },
                                        apps = apps.orEmpty(),
                                        builtInApps = builtInApps,
                                        foregroundTime = foregroundTime,
                                        icon = actions.icon,
                                        onLaunch = launch,
                                        onToggleExpanded = { kind -> changeCollections(page) { toggleExpanded(kind) } },
                                        onSettings = { settingCard = it.name },
                                        onMove = { from, to -> changeCollections(page) { move(from, to) } },
                                        onEdit = { pick(DrawerPick.Card(it)) },
                                        onAdd = { pickingCollection = true },
                                        onOpenUsageSettings = openUsageSettings,
                                        rearrange = { kind -> cardRearrange(kind).takeIf { active } },
                                        menu = { kind -> if (active) cardMenus.getOrPut(kind) { appMenu(AppSpot.Card(kind)) } else null },
                                        drag = dragFromBuiltInCard.takeIf { active },
                                        drops = cardDrops.getOrPut(page.id) { CardDrops() },
                                        dropTarget = cardTarget?.takeIf { it.page == page }?.kind,
                                        bin = if (active && binShown) BinTarget(overBin, onPositioned = { binBounds = it }) else null,
                                        // Not over the bin or the switch, which float over the page's bottom and top, so resting there
                                        // does not scroll it.
                                        held = heldOverCards.takeIf { page == inView && dragged?.app != null && !overBin && overSwitch == null },
                                        unread = unread,
                                        onClearBadge = actions.clearBadge,
                                    )
                                }
                            }
                        }
                    }
                }
                if (layout.showsDots && !drawerOpen) {
                    PageDots(layout, pagerState, Modifier.align(Alignment.BottomCenter).padding(bottom = DRAWER_PEEK - 8.dp))
                }
                if (editingPages) {
                    PageEditor(
                        layout = layout,
                        contentsOf = { contentsOf(it, ringPages, ringShapes, collectionPages, gridPages, widgetPages) },
                        onLayoutChange = onLayoutChange,
                        onShapeChange = { page, shape -> onRingShapesChange(ringShapes.with(page.id, shape)) },
                        onOpen = { page ->
                            editingPages = false
                            scope.launch { pagerState.scrollToPage(layout.pages.indexOf(page)) }
                        },
                        onClose = { editingPages = false },
                    )
                }
                // Over the hidden scaffold, drawer strip included: a screen of its own until Back or HOME.
                if (pickingCollection) {
                    // Both last as long as this visit to the picker. The custom cards it has listed keep a tile tapped off where
                    // it was, with its apps, so a second tap cannot land on its neighbour and puts it back whole.
                    var listedCustoms by remember { mutableStateOf(emptyList<CollectionCard>()) }
                    var creatingCollection by rememberSaveable { mutableStateOf(false) }
                    val customs = collections.customTiles(listedCustoms)
                    CollectionPicker(
                        page = collections,
                        customs = customs.map { it.kind },
                        onToggle = { kind ->
                            listedCustoms = customs
                            onToast(if (kind in collections) "Collection removed" else "Collection added")
                            changeCollections {
                                when {
                                    kind in this -> remove(kind)
                                    kind is CollectionKind.Category -> add(kind, seedCategory(kind.category, apps.orEmpty()))
                                    else -> add(customs.find { it.kind == kind } ?: CollectionCard(kind))
                                }
                            }
                        },
                        onCreate = { creatingCollection = true },
                        onClose = { pickingCollection = false },
                    )
                    if (creatingCollection) {
                        CreateCollectionDialog(
                            page = collections,
                            onCreate = { kind ->
                                creatingCollection = false
                                changeCollections { add(kind) }
                            },
                            onDismiss = { creatingCollection = false },
                        )
                    }
                }
                if (choosingLook) {
                    ChoiceDialog(
                        title = "Folder look",
                        choices = theme.folderLooks,
                        chosen = folderLook,
                        label = FolderLook::label,
                        onChoose = {
                            choosingLook = false
                            changeFolderLook(it)
                        },
                        onDismiss = { choosingLook = false },
                        modifier = Modifier.testTag(LauncherMenuTags.LOOK_DIALOG),
                    )
                }
                choosingPlanet?.let { folder ->
                    ChoiceDialog(
                        title = "Planet",
                        choices = Planet.entries.map(PlanetPick::Of) + PlanetPick.Plain,
                        chosen = planets[folder]?.let(PlanetPick::Of) ?: PlanetPick.Plain,
                        label = { if (it is PlanetPick.Of) it.planet.name else "Plain folder" },
                        onChoose = { pick ->
                            choosingPlanet = null
                            changeHomeApps { pick(folder, pick) }
                        },
                        onDismiss = { choosingPlanet = null },
                        modifier = Modifier.testTag(FolderTags.PLANET_DIALOG),
                    )
                }
                choosingFolderShape?.let { folder ->
                    ChoiceDialog(
                        title = "Folder shape",
                        choices = RingShape.entries,
                        chosen = homeApps.folder(folder)?.shape ?: RingShape.Circle,
                        label = RingShape::label,
                        onChoose = { shape ->
                            choosingFolderShape = null
                            changeHomeApps { reshape(folder, shape) }
                        },
                        onDismiss = { choosingFolderShape = null },
                        modifier = Modifier.testTag(FolderTags.SHAPE_DIALOG),
                    )
                }
                renamingFolder?.let { folder ->
                    FolderNameDialog(
                        name = homeApps.folder(folder)?.name.orEmpty(),
                        onRename = { name ->
                            renamingFolder = null
                            changeHomeApps { rename(folder, name) }
                        },
                        onDismiss = { renamingFolder = null },
                    )
                }
                openGridFolder?.let { spot ->
                    val folder = remember(gridPages, widgetPages, onHome, spot) {
                        gridPages.grid(spot.page, widgetPages).resolve(onHome.orEmpty())[spot.block] as? GridItem.Folder
                    }
                    // One that went, as its last app left, closes; one whose apps are all uninstalled stays, as on the ring.
                    if (folder == null) {
                        LaunchedEffect(Unit) { openGridFolder = null }
                    } else {
                        GridFolderDialog(
                            folder = folder,
                            icon = actions.icon,
                            onLaunch = launch,
                            menu = gridMenu(spot.copy(inFolder = true)),
                            unread = unread,
                            onClearBadge = actions.clearBadge,
                            onDismiss = { openGridFolder = null },
                        )
                    }
                }
                renamingGridFolder?.let { spot ->
                    FolderNameDialog(
                        name = (gridPages[spot.page].slots[spot.block] as? RingSlot.Folder)?.name.orEmpty(),
                        onRename = { name ->
                            renamingGridFolder = null
                            changeGrid(spot.page) { rename(spot.block, name) }
                        },
                        onDismiss = { renamingGridFolder = null },
                    )
                }
                settingCard?.let(CollectionKind::named)?.let { kind ->
                    CollectionSettingsDialog(
                        page = collections,
                        kind = kind,
                        onChange = { change -> changeCollections(change = change) },
                        onRemove = {
                            settingCard = null
                            changeCollections { remove(kind) }
                        },
                        onDismiss = { settingCard = null },
                    )
                }
                val scene = LocalThemeArt.current.scene
                if (confirmingScene && scene != null) {
                    val screen = LocalWindowInfo.current.containerSize
                    val density = LocalDensity.current
                    SceneDialog(
                        scene = scene,
                        onSet = {
                            confirmingScene = false
                            onSetWallpaper { scene.image(screen, density) }
                        },
                        onDismiss = { confirmingScene = false },
                    )
                }
                if (showingSpinStats) {
                    SpinStatsDialog(spinStats, onDismiss = { showingSpinStats = false })
                }
                if (confirmingReset) {
                    ResetDialog(
                        onReset = {
                            confirmingReset = false
                            onReset()
                        },
                        onDismiss = { confirmingReset = false },
                    )
                }
                choosingOpen?.let { choosing ->
                    OpenWithDialog(
                        app = choosing.member,
                        partner = choosing.app.partnerOf(choosing.member),
                        onChoose = { choice ->
                            choosingOpen = null
                            openAs(choosing, choice)
                        },
                        onDismiss = { choosingOpen = null },
                    )
                }
                asking?.let { prompt ->
                    InputPrompt(
                        question = prompt.question,
                        query = prompt.query,
                        onQueryChange = { asking = prompt.copy(query = it) },
                        sources = InputSources(
                            places = places,
                            onPlacesChange = onPlacesChange,
                            findPlaces = actions.findPlaces,
                            openMaps = { if (actions.openMaps()) onErrand = true },
                            links = links,
                            onLinksChange = onLinksChange,
                            findLink = actions.findLink,
                            pasted = actions.pasted,
                        ),
                        onAnswer = { value ->
                            asking = null
                            prompt.then(value)
                        },
                        onDismiss = { asking = null },
                    )
                }
                confirmingPin?.let { request ->
                    PinDialog(
                        request = request,
                        onAdd = {
                            confirmingPin = null
                            // Only once it is pinned, and in the same handler: whatever runs next sees it pinned and on the ring.
                            if (request.accept()) changeHomeApps(LauncherPage.Home) { add(HomePlace.Ring, request.shortcut) }
                        },
                        onDismiss = { confirmingPin = null },
                    )
                }
                // Over the pages, and reachable by a second finger while the first holds the item.
                if (switchShown) {
                    ReorderModeSwitch(
                        mode = reorderMode,
                        onModeChange = onReorderModeChange,
                        onPlaced = { mode, bounds -> if (switchHalves[mode] != bounds) switchHalves = switchHalves + (mode to bounds) },
                        hovered = overSwitch != null,
                        modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp),
                    )
                }
                dragged?.let { drag ->
                    DragGhost(position = { finger - origin }, label = drag.label) {
                        val app = drag.app
                        if (app != null) AppImage(app, actions.icon, Modifier.fillMaxSize()) else FolderPreviews(drag.folderApps.orEmpty(), actions.icon)
                    }
                }
            }
            // The whole window, through the bars, which hide while it is up.
            val worldMapStyle = theme.mapStyleAt(clock.minuteOfDay)
            if (worldMapShown && worldMapArt != null && worldMapStyle != null) {
                // One visit's map, so the tiles it decoded go with it.
                val worldMap = remember(worldMapStyle) { worldMaps(worldMapStyle) }
                WorldMapScreen(
                    here = { minimap()?.centre },
                    map = worldMap,
                    art = worldMapArt,
                    moving = ambientMotion,
                    pick = MapPick(
                        hint = if (journal.quest == null) "Tap the map to mark your ${theme.goal}" else "Tap the map to move your ${theme.goal}, hold to clear it",
                        pickLabel = "Mark ${theme.goal} here",
                        clearLabel = "Clear ${theme.goal} marker".takeIf { journal.quest != null },
                        onPick = markQuest,
                    ).takeIf { theme.keepsJournal },
                    onClose = { showingWorldMap = false },
                )
            }
        }
    }
}

/** What is being dragged, and where from: how it shows under the finger, with its [label] if it has one. */
private sealed interface Drag {
    val label: String? get() = null

    /** The home place it leaves if it lands in another or on a card; none for one from the drawer or a card. */
    val home: HomePlace? get() = null

    /** The hand-picked card, and its page, it leaves if it lands on another or on the ring or the dock. */
    val card: Over.Card? get() = null

    /** The app dragged, unless it is a folder. */
    val app: AppEntry?

    /** The apps of the folder dragged, which show under the finger, unless it is an app. */
    val folderApps: List<AppEntry>? get() = null

    /** Whether it is an app with no home place to leave, which the ring and the dock add: from the drawer or a card. */
    val adds: Boolean get() = app != null && home == null

    /** Whether the place it came from still lists what it did, so the positions found there hold; none from the drawer. */
    val current: (() -> Boolean)? get() = null

    /** Out of a list the system fills, the drawer or a built-in card, to a ring, the dock or a hand-picked card. */
    data class Copy(override val app: AppEntry) : Drag

    /**
     * The item at [from] in [place], one of the [home] places or a [card]: to another of its positions, which [move] takes
     * it to, or, for a place with a bin, onto the bin, which [remove]s it.
     */
    class Within(
        val place: Rearrange,
        val from: Int,
        val item: RingItem,
        override val label: String?,
        override val home: HomePlace?,
        override val card: Over.Card?,
        val move: (to: Int, ReorderMode) -> Unit,
        val remove: (() -> Unit)?,
        override val current: () -> Boolean,
    ) : Drag {
        override val app: AppEntry? get() = (item as? RingItem.App)?.app

        override val folderApps: List<AppEntry>? get() = (item as? RingItem.Folder)?.apps
    }

    /** An app dragged out of the open folder at [home] over its middle, which closed it, to the ring or the dock. */
    class OutOfFolder(override val app: AppEntry, override val home: HomePlace.Folder, override val current: () -> Boolean) : Drag

    /**
     * The app or folder [block] of the grid page [page], to another cell there or on another grid page, or an app to a
     * ring page or a hand-picked card, which it then leaves the grid for.
     */
    class OnGrid(val page: LauncherPage, val block: Int, val item: GridItem) : Drag {
        override val app: AppEntry? get() = (item as? GridItem.App)?.app

        override val folderApps: List<AppEntry>? get() = (item as? GridItem.Folder)?.apps
    }
}

/** The most of a shared text read for a place: any app can share text, and a place's name and address are short. */
private const val MAX_SHARED_PLACE = 500

/** The icon [app], pressed at [spot], whose way of opening is being chosen: for a pair, its app [member]'s. */
private class ChoosingOpen(val app: AppEntry, val member: AppEntry, val spot: AppSpot)

/** A prompt showing [question], searching for the [query] typed, and what is done with the answer. */
private data class Asking(val question: InputQuestion, val query: String = "", val then: (InputValue) -> Unit)

/** The folder open [at] its place and slot on the ring page [page]. */
private data class PageFolder(val page: String, val at: HomePlace.Folder)

/** What the drawer is picking apps for. Serializable, so the screen can save it. */
private sealed interface DrawerPick : Serializable {
    /** The apps at [place], which a tap puts there or takes off. */
    data class Apps(val place: HomePlace) : DrawerPick

    /** The apps on the collection card of [kind], which a tap puts there or takes off. */
    data class Card(val kind: CollectionKind.HandPicked) : DrawerPick

    /** The app to pair the one keyed [app] with, which was long-pressed at [spot]. */
    data class Partner(val app: String, val spot: AppSpot) : DrawerPick
}

/** What the finger holding a dragged item is over, as far as letting it go there goes. */
private sealed interface Over {
    /** Position [index] of [place], on the middle of the item a dragged app would fold into, as [foldInto] says if given. */
    data class Slot(val place: Rearrange, val index: Int, val foldInto: Landing.Into? = null) : Over

    /** The dock's row away from its apps, whose end an app goes to. */
    data object DockEnd : Over

    /** The ring away from its slots, whose end an app goes to. */
    data object RingEnd : Over

    /** The middle of the ring while a folder is open there, which is the way out of the folder. */
    data object FolderCentre : Over

    /** A hand-picked card on [page] the app dragged is not on, which it is added to. */
    data class Card(val page: LauncherPage, val kind: CollectionKind.HandPicked) : Over

    /** A [cell] of the grid page [page] where what is dragged lands. */
    data class GridCell(val page: LauncherPage, val cell: Cell) : Over
}

/** The long-press menu that is showing. It keeps what it shows while [expanded] turns false, so it animates away whole. */
private sealed interface OpenMenu {
    val expanded: Boolean

    fun closed(): OpenMenu

    /**
     * [app]'s menu, the [spot] it was pressed at, its shortcuts and its options. The options are set as it opens, as the one chosen changes what they would be, and the menu keeps what
     * it shows while it fades out.
     */
    data class App(
        val app: AppEntry,
        val spot: AppSpot,
        val shortcuts: List<AppShortcut>,
        val options: List<AppOption>,
        override val expanded: Boolean = true,
    ) : OpenMenu {
        // By key, so a reload that relabels the app keeps its menu.
        fun isFor(app: AppEntry, spot: AppSpot) = app.key == this.app.key && spot == this.spot

        override fun closed() = copy(expanded = false)
    }

    /** The menu of the folder [at] its place and slot. */
    data class Folder(val at: HomePlace.Folder, override val expanded: Boolean = true) : OpenMenu {
        override fun closed() = copy(expanded = false)
    }

    /** The menu of the folder at [spot] on a grid page. */
    data class GridFolder(val spot: AppSpot.Grid, override val expanded: Boolean = true) : OpenMenu {
        override fun closed() = copy(expanded = false)
    }

    /** The launcher's own menu, opened [at] a spot in root coordinates on the home page's empty space or the ring's emblem. */
    data class Launcher(val at: Offset, override val expanded: Boolean = true) : OpenMenu {
        override fun closed() = copy(expanded = false)
    }

    /** The drawer's menu of the orders it can list the apps in. */
    data class DrawerSort(override val expanded: Boolean = true) : OpenMenu {
        override fun closed() = copy(expanded = false)
    }
}

internal fun LayoutCoordinates.rootBounds(): Bounds = boundsIn(findRootCoordinates())

// Unclipped, so a target scrolled off the page keeps its true bounds instead of collapsing onto the edge it left by.
private fun LayoutCoordinates.boundsIn(ancestor: LayoutCoordinates): Bounds {
    val box = ancestor.localBoundingBoxOf(this, clipBounds = false)
    return Bounds(box.left, box.top, box.right, box.bottom)
}

private const val FOLDER_SKY_TURN_MILLIS = 3_600_000

/** A menu row that flips a setting [on] in place, handing the new value to [onChange]. */
