package com.sqftware.orbitlauncher.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.sqftware.orbitlauncher.domain.AppEntry
import com.sqftware.orbitlauncher.domain.DrawerLayout
import com.sqftware.orbitlauncher.domain.DrawerStyle
import com.sqftware.orbitlauncher.domain.IconStyle
import com.sqftware.orbitlauncher.domain.Theme
import com.sqftware.orbitlauncher.ui.theme.IconSea
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.math.abs

/** Every icon's mark is clear here, so an icon shows only the sky, or in the dock the sea, behind it. */
@RunWith(AndroidJUnit4::class)
class GtaIconSkyTest {
    @get:Rule
    val compose = createComposeRule()

    private val icon: IconLoader = { _, _ -> DrawnIcon(ImageBitmap(8, 8), IconStyle.Mark) }

    private fun show(content: @Composable () -> Unit) = compose.setContent {
        Themed(Theme.Gta, Theme.Gta.colourways.first(), lightWallpaper = false, content)
    }

    private fun SemanticsNodeInteraction.color(down: Float = 0.5f): Color =
        captureToImage().toPixelMap().let { it[it.width / 2, (it.height * down).toInt()] }

    private fun apart(one: Color, other: Color) =
        maxOf(abs(one.red - other.red), abs(one.green - other.green), abs(one.blue - other.blue))

    private fun assertKept(before: Color, after: Color) = assertTrue("$before became $after", apart(before, after) < 0.03f)

    @Test
    fun anAppKeepsItsColorAsTheRingSpins() {
        val apps = alphabet.take(6)
        show {
            val spin = rememberRingSpin()
            Box(Modifier.spinsRing(spin)) {
                HomeRing(apps.asRingItems(), hint = null, icon, onLaunch = {}, onOpenFolder = {}, onCloseFolder = {}, onEdit = {}, onSearch = {}, spin = spin)
            }
        }
        val top = compose.ringSlot(apps[0])
        val color = top.color()
        assertTrue("the top and bottom of the ring differ", apart(color, compose.ringSlot(apps[3]).color()) > 0.1f)
        val from = top.getUnclippedBoundsInRoot().top

        // Not let go, so the ring stays turned while it is looked at.
        compose.onRoot().performTouchInput {
            val reach = minOf(width, height) * 0.36f
            down(center + Offset(reach, -reach / 2))
            repeat(10) { moveBy(Offset(0f, reach / 10)) }
        }

        assertTrue("the ring turned", top.getUnclippedBoundsInRoot().top > from + 20.dp)
        assertKept(color, top.color())
    }

    @Test
    fun theDockIsASeaFromTealToViolet() {
        val apps = alphabet.take(4)
        show { Dock(apps.asRingItems(), icon, onLaunch = {}, onOpenFolder = {}) }

        fun ends(app: AppEntry) = compose.onNodeWithTag(DockTags.slot(app)).captureToImage().toPixelMap().let { it[4, it.height / 2] to it[it.width - 5, it.height / 2] }
        val (first, last) = ends(apps.first()).first to ends(apps.last()).second
        assertKept(IconSea.first(), first)
        assertKept(IconSea.last(), last)
        assertKept(ends(apps[0]).second, ends(apps[1]).first)
    }

    @Test
    fun anAppKeepsItsColorAsTheDrawerScrolls() {
        val grid = LazyGridState()
        show {
            AppDrawer(
                alphabet,
                icon,
                onLaunch = {},
                gridState = grid,
                query = "",
                onQueryChange = {},
                controls = DrawerControls(DrawerStyle(DrawerLayout.Grid), onStyleChange = {}, sorting = false, onSortingChange = {}),
            )
        }
        // The whole cell, whose icon is over its name.
        val app = compose.onNodeWithText("G1")
        val color = app.color(down = 0.35f)

        compose.runOnIdle { grid.dispatchRawDelta(400f) }

        assertKept(color, app.color(down = 0.35f))
    }

    @Test
    fun anAppKeepsItsColorAsAPageScrolls() {
        val scroll = ScrollState(0)
        show {
            Column(Modifier.verticalPageScroll(scroll)) {
                alphabet.take(40).forEach { AppImage(it, icon, Modifier.size(60.dp).testTag(it.label)) }
            }
        }
        val app = compose.onNodeWithTag("C1")
        val color = app.color()

        compose.runOnIdle { scroll.dispatchRawDelta(300f) }

        assertKept(color, app.color())
    }
}
