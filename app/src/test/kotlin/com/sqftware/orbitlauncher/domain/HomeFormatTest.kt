package com.sqftware.orbitlauncher.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeFormatTest {
    private val clock = app("Clock")
    private val mail = app("Mail")
    private val maps = app("Maps")

    @Test
    fun `a ring of apps and folders comes back as it went`() {
        val ring = Ring(listOf(RingSlot.App(clock.key), folder(mail, maps), folder(clock), folder()))

        assertEquals(ring, decodeRing(ring.encode()))
    }

    @Test
    fun `a ring stored before folders is one app per line`() {
        assertEquals(ringOf(clock, mail), decodeRing("pkg.Clock/pkg.Clock.Main\npkg.Mail/pkg.Mail.Main"))
        assertEquals(Ring(), decodeRing(""))
    }

    @Test
    fun `a folder line is a tab and then its keys, so a folder of one or none is still a folder`() {
        val ring = ringOf(clock, mail).newFolder(mail).toggle(1, maps)

        assertEquals("pkg.Clock/pkg.Clock.Main\n\tpkg.Mail/pkg.Mail.Main\tpkg.Maps/pkg.Maps.Main", ring.encode())
        assertEquals("\tpkg.Mail/pkg.Mail.Main", Ring(listOf(folder(mail))).encode())
        assertEquals("\t", Ring(listOf(folder())).encode())
        assertEquals(Ring(listOf(folder(mail))), decodeRing("\tpkg.Mail/pkg.Mail.Main"))
        assertEquals(Ring(listOf(folder())), decodeRing("\t"))
    }

    @Test
    fun `a folder line stored with a name loses the name and keeps the apps`() {
        val named = "Work\tpkg.Mail/pkg.Mail.Main\tpkg.Maps/pkg.Maps.Main\nEmpty\t"

        assertEquals(Ring(listOf(folder(mail, maps), folder())), decodeRing(named))
    }

    @Test
    fun `a folder's planet pick stands before its first tab and stays through edits`() {
        val ring = ringOf(clock, mail).newFolder(mail).pick(1, PlanetPick.Of(Planet.Saturn)).toggle(1, maps)
        val plain = Ring(listOf(folder(clock))).pick(0, PlanetPick.Plain)

        assertEquals("pkg.Clock/pkg.Clock.Main\nSaturn\tpkg.Mail/pkg.Mail.Main\tpkg.Maps/pkg.Maps.Main", ring.encode())
        assertEquals(ring, decodeRing(ring.encode()))
        assertEquals("Plain\tpkg.Clock/pkg.Clock.Main", plain.encode())
        assertEquals(plain, decodeRing(plain.encode()))
    }

    @Test
    fun `a folder's name follows its pick, comes back, and goes when blanked`() {
        val named = ringOf(clock, mail).newFolder(mail).pick(1, PlanetPick.Of(Planet.Saturn)).rename(1, "  Work\tstuff\n")
        val unpicked = Ring(listOf(folder(clock))).rename(0, "Mars")

        assertEquals("pkg.Clock/pkg.Clock.Main\nSaturn\u001FWork stuff\tpkg.Mail/pkg.Mail.Main", named.encode())
        assertEquals(named, decodeRing(named.encode()))
        assertEquals(unpicked, decodeRing(unpicked.encode()))
        assertEquals(PlanetPick.Auto, decodeRing(unpicked.encode()).folder(0)?.pick)
        assertEquals("\tpkg.Clock/pkg.Clock.Main", unpicked.rename(0, " \n ").encode())
    }

    @Test
    fun `a folder's shape follows its pick, before its name, comes back, and a circle or an old line stores none`() {
        val shaped = ringOf(clock, mail).newFolder(mail).pick(1, PlanetPick.Of(Planet.Saturn)).reshape(1, RingShape.Square).rename(1, "Work")
        val unpicked = Ring(listOf(folder(clock))).reshape(0, RingShape.Triangle)

        assertEquals("pkg.Clock/pkg.Clock.Main\nSaturn\u001ESquare\u001FWork\tpkg.Mail/pkg.Mail.Main", shaped.encode())
        assertEquals(shaped, decodeRing(shaped.encode()))
        assertEquals(unpicked, decodeRing(unpicked.encode()))
        assertEquals("\tpkg.Clock/pkg.Clock.Main", unpicked.reshape(0, RingShape.Circle).encode())
        assertEquals(RingShape.Circle, decodeRing("Saturn\u001FWork\tpkg.Mail/pkg.Mail.Main").folder(0)?.shape)
    }

    @Test
    fun `a shortcut whose id holds a line break or a tab cannot be stored`() {
        assertTrue(isStorable(shortcutKey("web", "da8ed822-1ea0")))
        assertFalse(isStorable(shortcutKey("web", "two\nlines")))
        assertFalse(isStorable(shortcutKey("web", "tab\tbed")))
    }
}
