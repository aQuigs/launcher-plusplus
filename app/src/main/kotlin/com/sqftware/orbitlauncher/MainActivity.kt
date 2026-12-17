package com.sqftware.orbitlauncher

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.sqftware.orbitlauncher.apps.GeocoderPlaceFinder
import com.sqftware.orbitlauncher.apps.PhotonPlaceFinder
import com.sqftware.orbitlauncher.apps.SystemPlaceSearch
import com.sqftware.orbitlauncher.apps.LauncherAppsRepository
import com.sqftware.orbitlauncher.apps.AppLinkFinder
import com.sqftware.orbitlauncher.apps.LiveMinimap
import com.sqftware.orbitlauncher.apps.QuestRoutes
import com.sqftware.orbitlauncher.apps.NotificationBadges
import com.sqftware.orbitlauncher.apps.OpenFreeMapTiles
import com.sqftware.orbitlauncher.apps.OpenStreetMapLicence
import com.sqftware.orbitlauncher.apps.PlatformLocationSource
import com.sqftware.orbitlauncher.apps.PlayAppUpdates
import com.sqftware.orbitlauncher.apps.ResourceMinimapArt
import com.sqftware.orbitlauncher.apps.RoleManagerHomeRole
import com.sqftware.orbitlauncher.apps.SensorHeadingSource
import com.sqftware.orbitlauncher.apps.SharedPreferencesAmbientMotionStore
import com.sqftware.orbitlauncher.apps.SharedPreferencesAppNamesStore
import com.sqftware.orbitlauncher.apps.SharedPreferencesAppSettingsStore
import com.sqftware.orbitlauncher.apps.SharedPreferencesCollectionsStore
import com.sqftware.orbitlauncher.apps.SharedPreferencesDrawerStyleStore
import com.sqftware.orbitlauncher.apps.SharedPreferencesGridPagesStore
import com.sqftware.orbitlauncher.apps.SharedPreferencesHomeOnReturnStore
import com.sqftware.orbitlauncher.apps.SharedPreferencesHourStyleStore
import com.sqftware.orbitlauncher.apps.SharedPreferencesJournalStore
import com.sqftware.orbitlauncher.apps.SharedPreferencesPageLayoutStore
import com.sqftware.orbitlauncher.apps.SharedPreferencesPickTipStore
import com.sqftware.orbitlauncher.apps.SharedPreferencesReorderModeStore
import com.sqftware.orbitlauncher.apps.SharedPreferencesRingPagesStore
import com.sqftware.orbitlauncher.apps.SharedPreferencesRingShapeStore
import com.sqftware.orbitlauncher.apps.SharedPreferencesRingSpinStore
import com.sqftware.orbitlauncher.apps.SharedPreferencesSpinStatsStore
import com.sqftware.orbitlauncher.apps.SharedPreferencesThemeStore
import com.sqftware.orbitlauncher.apps.SharedPreferencesUpdateCheckStore
import com.sqftware.orbitlauncher.apps.SharedPreferencesWhereIAmStore
import com.sqftware.orbitlauncher.apps.SharedPreferencesWidgetPageStore
import com.sqftware.orbitlauncher.apps.StatusBarNotificationShade
import com.sqftware.orbitlauncher.apps.SystemAppUsage
import com.sqftware.orbitlauncher.apps.SystemClipboard
import com.sqftware.orbitlauncher.apps.SystemDefaultAppFinder
import com.sqftware.orbitlauncher.apps.SystemRelauncher
import com.sqftware.orbitlauncher.apps.SystemRinger
import com.sqftware.orbitlauncher.apps.SystemToasts
import com.sqftware.orbitlauncher.apps.SystemWallClock
import com.sqftware.orbitlauncher.apps.SystemWallpaper
import com.sqftware.orbitlauncher.apps.SystemWidgetHost
import com.sqftware.orbitlauncher.apps.TiledWorldMap
import com.sqftware.orbitlauncher.apps.WanderingMinimap
import com.sqftware.orbitlauncher.apps.WebSlackWorkspaces
import com.sqftware.orbitlauncher.apps.WindowSystemBars
import com.sqftware.orbitlauncher.apps.WindowWallpaperBlur
import com.sqftware.orbitlauncher.apps.linksStore
import com.sqftware.orbitlauncher.apps.appIconsStore
import com.sqftware.orbitlauncher.apps.colourwayStore
import com.sqftware.orbitlauncher.apps.folderLookStore
import com.sqftware.orbitlauncher.apps.placesStore
import com.sqftware.orbitlauncher.domain.AppEntry
import com.sqftware.orbitlauncher.domain.LinkApp
import com.sqftware.orbitlauncher.domain.CollectionPages
import com.sqftware.orbitlauncher.domain.CollectionsPage
import com.sqftware.orbitlauncher.domain.ForegroundTime
import com.sqftware.orbitlauncher.domain.GridPages
import com.sqftware.orbitlauncher.domain.IconPlace
import com.sqftware.orbitlauncher.domain.LauncherPage
import com.sqftware.orbitlauncher.domain.PageKind
import com.sqftware.orbitlauncher.domain.PageLayout
import com.sqftware.orbitlauncher.domain.RingPages
import com.sqftware.orbitlauncher.domain.RingShapes
import com.sqftware.orbitlauncher.domain.Theme
import com.sqftware.orbitlauncher.domain.UnreadCounts
import com.sqftware.orbitlauncher.domain.WhereIAm
import com.sqftware.orbitlauncher.domain.easeHeading
import com.sqftware.orbitlauncher.domain.feats
import com.sqftware.orbitlauncher.domain.minimap.MADE_UP_TOUR
import com.sqftware.orbitlauncher.domain.minimap.LatLon
import com.sqftware.orbitlauncher.domain.minimap.PaintedMap
import com.sqftware.orbitlauncher.domain.suggestSetup
import com.sqftware.orbitlauncher.domain.turnedPast
import com.sqftware.orbitlauncher.ui.AppActions
import com.sqftware.orbitlauncher.ui.DrawnIcon
import com.sqftware.orbitlauncher.ui.HomePress
import com.sqftware.orbitlauncher.ui.LauncherScreen
import com.sqftware.orbitlauncher.ui.PinRequest
import com.sqftware.orbitlauncher.ui.Themed
import com.sqftware.orbitlauncher.ui.WidgetActions
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.runningReduce
import kotlinx.coroutines.flow.withIndex
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

private const val LEAVE_FOR_SETTINGS_MILLIS = 2_000L

// The share of the way a heading moves to each reading of the compass, so the map settles rather than shivers, and the
// least turn worth redrawing for: under one of the map's pixels at its edge, so the sensor's jitter at rest draws nothing.
private const val HEADING_EASE = 0.25f
private const val HEADING_STEP = 0.5f

class MainActivity : ComponentActivity() {
    private val homePresses = MutableSharedFlow<HomePress>(extraBufferCapacity = 1)
    // A channel, so a widget's answer that reaches a recreated activity before the screen collects is kept until it does.

    // A channel, unlike the presses, keeps a request that starts the activity until the screen is there to collect it.
    private val pinRequestChannel = Channel<PinRequest>(Channel.CONFLATED)
    private val pinRequests = pinRequestChannel.receiveAsFlow()
    private val sharedPlaceChannel = Channel<String>(Channel.CONFLATED)
    private val sharedPlaces = sharedPlaceChannel.receiveAsFlow()
    private lateinit var repository: LauncherAppsRepository
    private lateinit var widgetHost: SystemWidgetHost
    private var barsLight: Boolean? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val wallpaper = SystemWallpaper(this)
        val lightAtStart = wallpaper.isLight()
        showBarsFor(lightAtStart)
        repository = LauncherAppsRepository(this)
        val ringPagesStore = SharedPreferencesRingPagesStore(this)
        val pageLayoutStore = SharedPreferencesPageLayoutStore(this)
        val wallClock = SystemWallClock(this)
        val hourStyleStore = SharedPreferencesHourStyleStore(this)
        val themeStore = SharedPreferencesThemeStore(this)
        val folderLookStore = folderLookStore(this)
        val colourwayStore = colourwayStore(this)
        val appIconsStore = appIconsStore(this)
        val reorderModeStore = SharedPreferencesReorderModeStore(this)
        val drawerStyleStore = SharedPreferencesDrawerStyleStore(this)
        val ambientMotionStore = SharedPreferencesAmbientMotionStore(this)
        val appNamesStore = SharedPreferencesAppNamesStore(this)
        val ringSpinStore = SharedPreferencesRingSpinStore(this)
        val ringShapeStore = SharedPreferencesRingShapeStore(this)
        val spinStatsStore = SharedPreferencesSpinStatsStore(this)
        val homeOnReturnStore = SharedPreferencesHomeOnReturnStore(this)
        val pickTipStore = SharedPreferencesPickTipStore(this)
        val ringer = SystemRinger(this)
        val appUpdates = PlayAppUpdates(this)
        val updateCheckStore = SharedPreferencesUpdateCheckStore(this)
        val homeRole = RoleManagerHomeRole(this, activityResultRegistry)
        val badges = NotificationBadges(this)
        val collectionsStore = SharedPreferencesCollectionsStore(this)
        val gridPagesStore = SharedPreferencesGridPagesStore(this)
        val appSettingsStore = SharedPreferencesAppSettingsStore(this)
        val placesStore = placesStore(this)
        val linkStores = LinkApp.entries.associateWith { app -> linksStore(this, app) }
        val clipboard = SystemClipboard(this)
        val appUsage = SystemAppUsage(this)
        val defaultApps = SystemDefaultAppFinder(this)
        val shade = StatusBarNotificationShade(this)
        val toasts = SystemToasts(this)
        val linkFinder = AppLinkFinder(WebSlackWorkspaces(), onNoWorkspace = { toasts.show("Cannot look up the Slack workspace $it") })
        val systemBars = WindowSystemBars(window)
        val wallpaperBlur = WindowWallpaperBlur(window)
        val relauncher = SystemRelauncher(this)
        val whereIAmStore = SharedPreferencesWhereIAmStore(this)
        val journalStore = SharedPreferencesJournalStore(this)
        val mapLicence = OpenStreetMapLicence(this)
        val location = PlatformLocationSource(this, activityResultRegistry)
        val placeSearch = SystemPlaceSearch(this, byName = PhotonPlaceFinder(location::lastFix), byAddress = GeocoderPlaceFinder(this))
        val headingSource = SensorHeadingSource(this, location)
        val mapTiles = OpenFreeMapTiles(this)
        val minimapArt = ResourceMinimapArt(this)
        val liveMinimap = LiveMinimap(location, mapTiles, minimapArt)
        val wanderingMinimap = WanderingMinimap(MADE_UP_TOUR, minimapArt)
        val questRoutes = QuestRoutes(mapTiles)
        widgetHost = SystemWidgetHost(this, SharedPreferencesWidgetPageStore(this), onNoRoom = { toasts.show("No room for that widget here") })
        val widgetActions = { page: String ->
            WidgetActions(
                view = widgetHost::view,
                add = { pageRows, lengthens, columnWidthDp, rowHeightDp -> widgetHost.add(page, pageRows, lengthens, columnWidthDp, rowHeightDp) },
                remove = widgetHost::remove,
                arrange = { widgetHost.arrange(page, it) },
                sizing = widgetHost::sizing,
            )
        }
        val clearBadge = { app: AppEntry -> app.opens.forEach { badges.opened(it.packageKey) } }

        // A rotation must not ask again.
        if (savedInstanceState == null) takeHandedOn(intent)

        setContent {
            // Read before the first frame, so the launcher never flashes the other look. A new wallpaper is set from
            // elsewhere, so it is followed while the launcher is visible and read again on each return.
            val lightWallpaper by produceState(lightAtStart) {
                repeatOnLifecycle(Lifecycle.State.STARTED) { wallpaper.lightness().collect { value = it } }
            }
            LaunchedEffect(lightWallpaper) { showBarsFor(lightWallpaper) }
            var theme by remember { mutableStateOf(themeStore.load()) }
            var previewTheme by rememberSaveable { mutableStateOf<Theme?>(null) }
            val shownTheme = previewTheme ?: theme
            var colourways by remember { mutableStateOf(colourwayStore.load()) }
            var appIcons by remember { mutableStateOf(appIconsStore.load()) }
            Themed(shownTheme, colourways.of(shownTheme), lightWallpaper) {
                val appLists by produceState<IndexedValue<List<AppEntry>>?>(null) {
                    repository.installedApps().withIndex().collect { value = it }
                }
                val apps = appLists?.value
                // Each app list after the first follows a package change, which may bring an app a new icon, so every icon
                // shown is handed a new way to ask, a new lambda rather than a reference equal to the last, and asks again.
                // Counted, not compared: an update leaves the app's entry as it was.
                // By value, so a theme that draws icons as another does keeps the icons shown.
                val iconStyles = IconPlace.entries.associateWith { shownTheme.iconStyle(it, appIcons.of(shownTheme)) }
                val actions = remember(appLists?.index ?: 0, iconStyles) {
                    AppActions(
                        icon = { app, place ->
                            val style = iconStyles.getValue(place)
                            repository.icon(app, style)?.let { DrawnIcon(it, style) }
                        },
                        launch = {
                            clearBadge(it)
                            repository.launch(it)
                        },
                        clearBadge = clearBadge,
                        shortcuts = repository::shortcuts,
                        shortcutIcon = repository::shortcutIcon,
                        startShortcut = {
                            badges.opened(it.packageKey)
                            repository.startShortcut(it)
                        },
                        openAppInfo = repository::openAppInfo,
                        hasStorePage = repository::hasStorePage,
                        openStorePage = repository::openStorePage,
                        uninstall = repository::uninstall,
                        findPlaces = placeSearch::find,
                        openMaps = placeSearch::openMaps,
                        findLink = linkFinder::find,
                        pasted = clipboard::text,
                    )
                }
                // Read before the first frame, unlike the app list, so the ring never flashes its empty-ring hint. The
                // file holds a few keys. Each folder keeps the planet it shows, loaded or changed, so none takes another's
                // as folders come and go.
                var layout by remember { mutableStateOf(pageLayoutStore.load()) }
                var ringPages by remember { mutableStateOf(ringPagesStore.load().withPlanetsKept()) }
                var twentyFourHour by remember { mutableStateOf(hourStyleStore.load()) }
                var folderLooks by remember { mutableStateOf(folderLookStore.load()) }
                var reorderMode by remember { mutableStateOf(reorderModeStore.load()) }
                var drawerStyle by remember { mutableStateOf(drawerStyleStore.load()) }
                var ambientMotion by remember { mutableStateOf(ambientMotionStore.load()) }
                var appNames by remember { mutableStateOf(appNamesStore.load()) }
                var places by remember { mutableStateOf(placesStore.load()) }
                var links by remember { mutableStateOf(linkStores.mapValues { (_, store) -> store.load() }) }
                var ringSpin by remember { mutableStateOf(ringSpinStore.load()) }
                var ringShapes by remember { mutableStateOf(ringShapeStore.load()) }
                var spinStats by remember { mutableStateOf(spinStatsStore.load()) }
                var journal by remember { mutableStateOf(journalStore.load()) }
                var homeOnReturn by remember { mutableStateOf(homeOnReturnStore.load()) }
                var pickTip by remember { mutableStateOf(pickTipStore.load()) }
                // The first face is read before the first frame too, so the ring does not move down when the clock arrives.
                // The clock ticks only while the launcher is visible, and each return reads it afresh.
                val clock by produceState(remember { wallClock.face(twentyFourHour) }, twentyFourHour) {
                    repeatOnLifecycle(Lifecycle.State.STARTED) { wallClock.faces(twentyFourHour).collect { value = it } }
                }
                // Read before the first frame too, so the switch never shows another mode first. It follows the ringer while
                // the launcher is visible, like the clock.
                val ringerMode by produceState(remember { ringer.mode() }) {
                    repeatOnLifecycle(Lifecycle.State.STARTED) { ringer.modes().collect { value = it } }
                }
                var checkForUpdates by remember { mutableStateOf(updateCheckStore.load()) }
                // Play tells no one of a new release, so it is asked, only while the launcher is visible, like the clock.
                val updateAvailable by produceState(false, checkForUpdates) {
                    if (checkForUpdates) repeatOnLifecycle(Lifecycle.State.STARTED) { appUpdates.available().collect { value = it } }
                }
                // Read again on each return to the front, since the user may have picked another home app in Settings.
                val isHomeApp by produceState(remember { homeRole.isHeld() }) {
                    repeatOnLifecycle(Lifecycle.State.STARTED) { homeRole.held().collect { value = it } }
                }
                // Only the home app may read its pins, and hears of their changes, so each return to the front and each
                // change of role reads them again.
                val pinnedShortcuts by produceState<List<AppEntry>?>(null, isHomeApp) {
                    repeatOnLifecycle(Lifecycle.State.STARTED) { repository.pinnedShortcuts().collect { value = it } }
                }
                LaunchedEffect(ringPages, isHomeApp) { repository.unpinAllBut(ringPages) }
                // The widgets only draw their updates while the launcher is visible, like the clock. A change reaches the
                // page at once rather than a dispatch later, so a widget let go is drawn where it landed in that frame.
                val widgetPages by produceState(remember { widgetHost.pages() }) {
                    repeatOnLifecycle(Lifecycle.State.STARTED) {
                        withContext(Dispatchers.Main.immediate) { widgetHost.updates().collect { value = it } }
                    }
                }
                // Notification access is granted and revoked in Settings, so each return reads it again; the counts follow
                // the notifications only while the launcher is visible, like the clock.
                val badgesEnabled by produceState(remember { badges.isEnabled() }) {
                    repeatOnLifecycle(Lifecycle.State.STARTED) { badges.enabled().collect { value = it } }
                }
                val unread by produceState(UnreadCounts()) {
                    repeatOnLifecycle(Lifecycle.State.STARTED) { badges.counts().collect { value = it } }
                }
                // On by default. Only picking a theme that maps, or the user's own tap, asks for the grant: a refusal, or a
                // grant lost since, such as one allowed only once, leaves the emblem offering to ask again.
                var whereIAm by remember {
                    mutableStateOf(whereIAmStore.load().withGrant(location.isGranted()))
                }
                fun changeWhereIAm(to: WhereIAm) {
                    whereIAm = to
                    whereIAmStore.save(to)
                }
                fun showWhereIAm() {
                    if (location.isGranted()) changeWhereIAm(WhereIAm.Shown) else location.request()
                }
                LaunchedEffect(Unit) {
                    location.answers().collect { granted ->
                        changeWhereIAm(WhereIAm.answered(granted))
                        if (!granted) toasts.show("The map needs location access, which Settings can allow")
                    }
                }
                // Each return reads the grant again, so one given in Settings, or lost while away, shows at once.
                LaunchedEffect(Unit) {
                    repeatOnLifecycle(Lifecycle.State.STARTED) { changeWhereIAm(whereIAm.withGrant(location.isGranted())) }
                }
                // The map follows the user only while the launcher is visible, like the clock. The state outlives a change
                // of key, so turning it off must drop the last map. A theme whose map darkens with the sky is painted
                // again as night falls and as it ends.
                val mapStyle = shownTheme.mapStyleAt(clock.minuteOfDay)
                val liveStyle = mapStyle.takeIf { whereIAm == WhereIAm.Shown }
                val mapping = liveStyle != null
                val minimap = produceState<PaintedMap<ImageBitmap>?>(null, liveStyle) {
                    value = null
                    liveStyle?.let { style ->
                        repeatOnLifecycle(Lifecycle.State.STARTED) {
                            if (location.isGranted()) liveMinimap.maps(style).collect { value = it }
                        }
                    }
                }
                // Without where the user is, the map wanders made-up places instead, walking only while the screen's
                // ambient motion moves in sight.
                val wanderingStyle = mapStyle.takeIf { whereIAm != WhereIAm.Shown }
                var ambientInSight by remember { mutableStateOf(false) }
                val madeUpMap = produceState<PaintedMap<ImageBitmap>?>(null, wanderingStyle) {
                    value = null
                    wanderingStyle?.let { style ->
                        repeatOnLifecycle(Lifecycle.State.STARTED) {
                            snapshotFlow { ambientInSight }.collectLatest { walking -> wanderingMinimap.maps(walking, style).collect { value = it } }
                        }
                    }
                }
                // The map turns with the phone only while it shows, as the map follows the user. Both are read where
                // they are drawn, so a new map or a turn redraws the emblem alone.
                val heading = remember { mutableStateOf<Float?>(null) }
                // Found again each time the minimap moves on with the user. The state outlives a change of key, so the
                // route to a quest cleared, or in a theme that has none, is dropped.
                val guidedQuest = journal.quest.takeIf { shownTheme.guidesToQuest }
                val route = produceState<List<LatLon>?>(null, guidedQuest) {
                    value = null
                    guidedQuest?.let { quest ->
                        val at = snapshotFlow { minimap.value?.centre }.filterNotNull().distinctUntilChanged()
                        questRoutes.routes(at, quest).collect { value = it }
                    }
                }
                // The quest clears once the user gets there. Where they stood as it was set does not count, so one set
                // close by stays until they move.
                LaunchedEffect(guidedQuest) {
                    if (guidedQuest == null) return@LaunchedEffect
                    snapshotFlow { minimap.value?.centre }.filterNotNull().distinctUntilChanged().drop(1).collect { at ->
                        journal.arriving(at)?.let {
                            journal = it
                            journalStore.save(it)
                        }
                    }
                }
                val readRoute = remember { { route.value } }
                val readMinimap = remember { { minimap.value } }
                val readMadeUpMap = remember { { madeUpMap.value } }
                val readHeading = remember { { heading.value } }
                LaunchedEffect(mapping) {
                    heading.value = null
                    if (mapping) {
                        repeatOnLifecycle(Lifecycle.State.STARTED) {
                            headingSource.headings().runningReduce { from, to -> easeHeading(from, to, HEADING_EASE) }.collect { eased ->
                                if (heading.value?.let { turnedPast(it, eased, HEADING_STEP) } != false) heading.value = eased
                            }
                        }
                    }
                }
                var collectionPages by remember { mutableStateOf(collectionsStore.load()) }
                var gridPages by remember { mutableStateOf(gridPagesStore.load()) }
                var appSettings by remember { mutableStateOf(appSettingsStore.load()) }
                // Usage access is granted in Settings, so each return to the front reads the grant and the week's usage
                // again. The grant is read before the first frame, so a granted card does not ask for it while the usage
                // loads.
                val foregroundTime by produceState(remember { if (appUsage.isUsageAccessGranted()) ForegroundTime() else null }) {
                    repeatOnLifecycle(Lifecycle.State.STARTED) { appUsage.foregroundTime().collect { value = it } }
                }
                fun changeRingPages(changed: RingPages) {
                    ringPages = changed.withPlanetsKept()
                    ringPagesStore.save(ringPages)
                }
                fun changeCollectionPages(changed: CollectionPages) {
                    collectionPages = changed
                    collectionsStore.save(changed)
                }
                fun changeGridPages(changed: GridPages) {
                    gridPages = changed
                    gridPagesStore.save(changed)
                }
                fun changeRingShapes(changed: RingShapes) {
                    ringShapes = changed
                    ringShapeStore.save(changed)
                }
                // What a page no longer in the layout held goes, so no widget stays bound and no shortcut pinned for it.
                fun keepPagesOf(layout: PageLayout) {
                    ringPages.keepingPages(layout.ids).let { if (it != ringPages) changeRingPages(it) }
                    collectionPages.keepingPages(layout.ids).let { if (it != collectionPages) changeCollectionPages(it) }
                    gridPages.keepingPages(layout.ids).let { if (it != gridPages) changeGridPages(it) }
                    ringShapes.keepingPages(layout.ids).let { if (it != ringShapes) changeRingShapes(it) }
                    widgetHost.keepPages(layout.ids)
                }
                fun changeLayout(changed: PageLayout) {
                    layout = changed
                    pageLayoutStore.save(changed)
                    keepPagesOf(changed)
                }
                LaunchedEffect(Unit) { keepPagesOf(layout) }

                val scope = rememberCoroutineScope()
                // Usage is read afresh rather than from foregroundTime, which may not have caught up yet with access just
                // granted in Settings.
                fun setUpHome() = scope.launch {
                    val defaults = async { defaultApps.find() }
                    val time = async { appUsage.foregroundTime().first() }
                    val (found, used) = defaults.await() to time.await()
                    // Read after the wait, so apps picked by hand meanwhile, or a second tap, keep what is there.
                    val home = LauncherPage.Home.id
                    val cards = layout.first(PageKind.Collections)?.id
                    val collections = cards?.let(collectionPages::on) ?: CollectionsPage(emptyList())
                    val setup = suggestSetup(ringPages.on(home), collections, apps ?: return@launch, found, used) ?: return@launch
                    changeRingPages(ringPages.with(home, setup.home))
                    if (cards != null) changeCollectionPages(collectionPages.with(cards, setup.collections))
                }
                // Asks for usage access first, which the guess leans on, then sets up once back from Settings, granted or
                // not, or at once should Settings never open.
                var askingUsage by rememberSaveable { mutableStateOf(false) }
                LaunchedEffect(askingUsage) {
                    if (!askingUsage) return@LaunchedEffect
                    withTimeoutOrNull(LEAVE_FOR_SETTINGS_MILLIS) { lifecycle.currentStateFlow.first { !it.isAtLeast(Lifecycle.State.RESUMED) } }
                    lifecycle.currentStateFlow.first { it.isAtLeast(Lifecycle.State.RESUMED) }
                    askingUsage = false
                    setUpHome()
                }

                LauncherScreen(
                    layout = layout,
                    onLayoutChange = ::changeLayout,
                    homePresses = homePresses,
                    pinRequests = pinRequests,
                    sharedPlaces = sharedPlaces,
                    apps = apps,
                    pinnedShortcuts = pinnedShortcuts,
                    ringPages = ringPages,
                    onRingPagesChange = ::changeRingPages,
                    onSetUpHome = {
                        if (appUsage.isUsageAccessGranted()) {
                            setUpHome()
                        } else {
                            askingUsage = true
                            appUsage.openUsageSettings()
                        }
                    },
                    actions = actions,
                    reorderMode = reorderMode,
                    onReorderModeChange = {
                        reorderMode = it
                        reorderModeStore.save(it)
                    },
                    clock = clock,
                    onTwentyFourHourChange = {
                        twentyFourHour = it
                        hourStyleStore.save(it)
                    },
                    theme = shownTheme,
                    onThemeChange = {
                        theme = it
                        themeStore.save(it)
                        if (it.mapsWhereIAm && whereIAm.asksOnPick) showWhereIAm()
                    },
                    previewing = previewTheme != null,
                    onPreviewThemeChange = { previewTheme = it },
                    folderLooks = folderLooks,
                    onFolderLooksChange = {
                        folderLooks = it
                        folderLookStore.save(folderLooks)
                    },
                    colourways = colourways,
                    onColourwaysChange = {
                        colourways = it
                        colourwayStore.save(colourways)
                    },
                    appIcons = appIcons,
                    onAppIconsChange = {
                        appIcons = it
                        appIconsStore.save(appIcons)
                    },
                    ambientMotion = ambientMotion,
                    onAmbientMotionChange = {
                        ambientMotion = it
                        ambientMotionStore.save(it)
                    },
                    appNames = appNames,
                    onAppNamesChange = {
                        appNames = it
                        appNamesStore.save(it)
                    },
                    ringSpin = ringSpin,
                    onRingSpinChange = {
                        ringSpin = it
                        ringSpinStore.save(it)
                    },
                    ringShapes = ringShapes,
                    onRingShapesChange = ::changeRingShapes,
                    spinStats = spinStats,
                    onSpin = {
                        val before = spinStats
                        spinStats = before.add(it, on = LocalDate.now())
                        spinStatsStore.save(spinStats)
                        spinStats.feats(before)
                    },
                    onToast = toasts::show,
                    homeOnReturn = homeOnReturn,
                    onHomeOnReturnChange = {
                        homeOnReturn = it
                        homeOnReturnStore.save(it)
                    },
                    pickTip = pickTip,
                    onPickTipLearned = {
                        pickTip = false
                        pickTipStore.save(false)
                    },
                    drawerStyle = drawerStyle,
                    onDrawerStyleChange = {
                        drawerStyle = it
                        drawerStyleStore.save(it)
                    },
                    onOpenClock = wallClock::openClock,
                    onOpenCalendar = wallClock::openCalendar,
                    ringerMode = ringerMode,
                    onRingerTap = ringer::cycle,
                    updateAvailable = updateAvailable,
                    onOpenUpdate = appUpdates::openStorePage,
                    checkForUpdates = checkForUpdates,
                    onCheckForUpdatesChange = {
                        checkForUpdates = it
                        updateCheckStore.save(it)
                    },
                    whereIAm = whereIAm,
                    onShowWhereIAmChange = { on -> if (on) showWhereIAm() else changeWhereIAm(WhereIAm.Hidden) },
                    onOpenMapLicence = mapLicence::open,
                    minimap = readMinimap,
                    route = readRoute,
                    madeUpMap = readMadeUpMap,
                    heading = readHeading,
                    journal = journal,
                    onJournalChange = {
                        journal = it
                        journalStore.save(it)
                    },
                    worldMaps = { style -> TiledWorldMap(mapTiles, minimapArt, style) },
                    isHomeApp = isHomeApp,
                    onBecomeHomeApp = homeRole::request,
                    widgetPages = widgetPages,
                    widgets = widgetActions,
                    gridPages = gridPages,
                    onGridPagesChange = ::changeGridPages,
                    collectionPages = collectionPages,
                    onCollectionPagesChange = ::changeCollectionPages,
                    foregroundTime = foregroundTime,
                    onOpenUsageSettings = appUsage::openUsageSettings,
                    unread = appSettings.badges(unread),
                    badgesEnabled = badgesEnabled,
                    onOpenBadgeSettings = badges::openSettings,
                    appSettings = appSettings,
                    onAppSettingsChange = {
                        appSettings = it
                        appSettingsStore.save(it)
                    },
                    places = places,
                    onPlacesChange = {
                        places = it
                        placesStore.save(it)
                    },
                    links = links,
                    onLinksChange = { app, kept ->
                        links = links + (app to kept)
                        linkStores.getValue(app).save(kept)
                    },
                    onOpenNotifications = shade::open,
                    onSystemBarsShownChange = systemBars::setShown,
                    onWallpaperBlurChange = wallpaperBlur::blur,
                    onAmbientInSightChange = { ambientInSight = it },
                    onSetWallpaper = { draw -> scope.launch(Dispatchers.IO) { wallpaper.set(draw().asAndroidBitmap()) } },
                    onRestart = relauncher::restart,
                    onReset = relauncher::reset,
                )
            }
        }
    }

    // The widget host's configuration step is an activity API that answers here, not through the result registry, which
    // dispatches the registry's own requests first.
    @Suppress("OVERRIDE_DEPRECATION", "DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        widgetHost.onActivityResult(requestCode, resultCode)
    }

    // A HOME press relaunches the home activity, which singleTask delivers here. The lifecycle state cannot say where the
    // press came from: the framework pauses a resumed launcher and starts a stopped one before delivering, so both arrive
    // STARTED. The system does flag the press that brought the launcher's task to the front. getIntent() deliberately
    // stays the launch intent: nothing reads it later, and ActivityScenario identifies the activity by it.
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.hasCategory(Intent.CATEGORY_HOME)) {
            val broughtToFront = intent.flags and Intent.FLAG_ACTIVITY_BROUGHT_TO_FRONT != 0
            homePresses.tryEmit(HomePress(launcherInFront = !broughtToFront))
        } else {
            takeHandedOn(intent)
        }
    }

    // PinShortcutActivity hands on what the system asks it to confirm, and SharePlaceActivity a place shared with the launcher.
    private fun takeHandedOn(intent: Intent) {
        when (intent.component?.className) {
            PIN_REQUESTS -> {
                val pin = repository.pinRequest(intent) ?: return
                pinRequestChannel.trySend(PinRequest(pin.shortcut, pin.appLabel, pin::icon, pin::accept))
            }
            SHARED_PLACES -> intent.getStringExtra(Intent.EXTRA_TEXT)?.let(sharedPlaceChannel::trySend)
        }
    }

    // The bars draw their icons in the same ink as LauncherTheme for the wallpaper, whatever the system theme. A fixed
    // style also drops the backing the system draws behind three-button navigation: LauncherScreen shades the bottom edge
    // itself.
    private fun showBarsFor(lightWallpaper: Boolean) {
        if (lightWallpaper == barsLight) return
        barsLight = lightWallpaper
        val style = if (lightWallpaper) {
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        } else {
            SystemBarStyle.dark(Color.TRANSPARENT)
        }
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    }
}
