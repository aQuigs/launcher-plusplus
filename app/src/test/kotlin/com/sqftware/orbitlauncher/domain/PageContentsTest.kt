package com.sqftware.orbitlauncher.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PageContentsTest {
    private val clock = app("Clock")
    private val mail = app("Mail")
    private val maps = app("Maps")
    private val notes = app("Notes")
    private val other = LauncherPage("ring-2", PageKind.Ring)

    @Test
    fun `a ring page counts the apps in its folders, in its own shape, and home counts the dock too`() {
        val rings = RingPages(rings = mapOf(LauncherPage.Home.id to Ring(listOf(folder(clock, mail))), other.id to ringOf(maps)), dock = ringOf(notes))
        val shapes = RingShapes().with(other.id, RingShape.Square)

        assertEquals(PageContents.Ring(slots = 1, apps = 3, folders = 1, dock = 1), contentsOf(LauncherPage.Home, rings, shapes, CollectionPages(), GridPages(), WidgetPages()))
        assertEquals(
            PageContents.Ring(slots = 1, apps = 1, folders = 0, shape = RingShape.Square),
            contentsOf(other, rings, shapes, CollectionPages(), GridPages(), WidgetPages()),
        )
    }

    @Test
    fun `a ring page counts its widgets, not its ring, and with only widgets is not empty`() {
        val ring = HostedWidget(RING_ID, row = 1, column = 0, rows = 5, columns = WIDGET_COLUMNS)
        val widgets = WidgetPages(mapOf(other.id to WidgetPage(listOf(HostedWidget(7, 0, 0, 1, 4), ring))))

        val held = contentsOf(other, RingPages(), RingShapes(), CollectionPages(), GridPages(), widgets)

        assertEquals(PageContents.Ring(slots = 0, apps = 0, folders = 0, widgets = 1), held)
        assertEquals(false, held.isEmpty)
    }

    @Test
    fun `a page nothing has been kept for is empty, but for the built-in cards of a collections page`() {
        val fresh = LauncherPage("ring-3", PageKind.Ring)
        val widgets = LauncherPage("widgets-2", PageKind.Widgets)

        assertTrue(contentsOf(fresh, RingPages(), RingShapes(), CollectionPages(), GridPages(), WidgetPages()).isEmpty)
        assertTrue(contentsOf(widgets, RingPages(), RingShapes(), CollectionPages(), GridPages(), WidgetPages()).isEmpty)
        assertEquals(PageContents.Cards(CollectionsPage().cards.size), contentsOf(LauncherPage.Collections, RingPages(), RingShapes(), CollectionPages(), GridPages(), WidgetPages()))
    }
}
