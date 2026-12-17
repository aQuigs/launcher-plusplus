package com.sqftware.orbitlauncher.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

class RingShapeTest {
    private val outline = List(3600) { it / 3600.0 }

    private fun distance(a: Pair<Float, Float>, b: Pair<Float, Float>) = hypot(b.first - a.first, b.second - a.second)

    @Test
    fun `a circle puts its slots where a circle of the ring's radius has them`() {
        (1..12).forEach { count ->
            repeat(count) { index ->
                val angle = 2 * PI * index / count + 0.3
                val (x, y) = RingShape.Circle.slots(count).offset(index, turn = 0.3)
                assertEquals(sin(angle).toFloat(), x, 1e-5f)
                assertEquals(-cos(angle).toFloat(), y, 1e-5f)
            }
        }
    }

    @Test
    fun `every shape starts straight up and reaches the circle of its radius and no farther`() {
        RingShape.entries.forEach { shape ->
            val (x, y) = shape.at(0.0)
            assertEquals("$shape top across", 0f, x, 1e-5f)
            assertTrue("$shape top up", y < 0)
            val distances = outline.map { shape.at(it).let { (x, y) -> hypot(x, y) } }
            assertEquals("$shape farthest", 1f, distances.max(), 1e-4f)
            assertEquals("$shape nearest", shape.nearest, distances.min(), 1e-4f)
        }
    }

    @Test
    fun `the outline goes round smoothly, clockwise, without a jump`() {
        RingShape.entries.forEach { shape ->
            val points = outline.map { shape.at(it) }
            val steps = (points + points.first()).zipWithNext()
            val longest = steps.maxOf { (a, b) -> distance(a, b) }
            val shortest = steps.minOf { (a, b) -> distance(a, b) }
            assertEquals("$shape steps even", shortest, longest, 1e-4f)
            // Clockwise on screen: each step turns the same way round the centre.
            assertTrue("$shape clockwise", steps.all { (a, b) -> a.first * b.second - a.second * b.first > 0 })
        }
    }

    @Test
    fun `out moves the outline out along its normal`() {
        RingShape.entries.forEach { shape ->
            outline.filterIndexed { index, _ -> index % 90 == 0 }.forEach { along ->
                val on = shape.at(along)
                val out = shape.at(along, out = 0.1)
                assertEquals("$shape at $along", 0.1f, distance(on, out), 1e-5f)
                assertTrue("$shape at $along outward", hypot(out.first, out.second) > hypot(on.first, on.second))
            }
        }
    }

    @Test
    fun `a spin carries slots along the outline, which stays put, and a whole turn brings them back`() {
        // Eight round a square sit evenly round it, so carried an eighth of a turn's worth, each takes the next one's place.
        val square = RingShape.Square.slots(8)
        repeat(8) { assertEquals("square slot $it", 0f, distance(square.offset(it + 1), square.offset(it, turn = PI / 4)), 1e-5f) }
        RingShape.entries.forEach { shape ->
            val slots = shape.slots(7)
            repeat(7) { index ->
                assertEquals("$shape slot $index", 0f, distance(slots.offset(index), slots.offset(index, turn = 2 * PI)), 1e-5f)
            }
        }
    }

    private val cornered = mapOf(RingShape.Square to 4, RingShape.Triangle to 3, RingShape.Hexagon to 6)

    @Test
    fun `with a slot for every corner every corner has one, so the icons alone show the shape`() {
        cornered.forEach { (shape, corners) ->
            (corners..30).forEach { count ->
                val atCorners = List(count) { shape.slots(count).offset(it) }.count { (x, y) -> abs(hypot(x, y) - 1) < 1e-5f }
                assertEquals("$count round a $shape", corners, atCorners)
            }
        }
    }

    @Test
    fun `slots go clockwise from the top and mirror left and right wherever the odd ones out can`() {
        cornered.forEach { (shape, corners) ->
            (1..30).forEach { count ->
                val alongs = shape.slots(count).alongs
                assertEquals("$count round a $shape", alongs.sorted(), alongs)
                assertTrue("$count round a $shape", alongs.all { it >= 0 && it < 1 })
                // Only a hexagon, whose sides all come in pairs, has an odd one out with no side of its own to go on.
                if (shape == RingShape.Hexagon && count > corners && (count - corners) % 2 == 1) return@forEach
                val slots = List(count) { shape.slots(count).offset(it) }
                slots.forEach { (x, y) ->
                    assertTrue("$count round a $shape: no mirror for ($x, $y)", slots.any { (mx, my) -> abs(mx + x) < 1e-5f && abs(my - y) < 1e-5f })
                }
            }
        }
    }

    @Test
    fun `a slot past the last goes round again, where an arriving app is placed`() {
        RingShape.entries.forEach { shape -> assertEquals("$shape", shape.slots(5).offset(0), shape.slots(5).offset(5)) }
    }

    @Test
    fun `halfway to the next slot is halfway round to it, across the ring from a lone one, and on past the top from the last`() {
        assertEquals(0.5, RingShape.Square.slots(1).between(0), 1e-9)
        assertEquals(0.25, RingShape.Circle.slots(2).between(0), 1e-9)
        assertEquals(0.75, RingShape.Circle.slots(2).between(1), 1e-9)
        assertEquals(0.0, RingSlots.folder(4).between(0), 1e-9)
        assertEquals(0.75, RingSlots.folder(4).between(3), 1e-9)
    }

    @Test
    fun `spin spacing is as near as slots come gliding round a corner, never grows, and is a circle's spacing`() {
        RingShape.entries.forEach { shape ->
            var nearest = Float.MAX_VALUE
            (2..30).forEach { count ->
                val slots = shape.slots(count)
                nearest = minOf(nearest, (0 until 240).minOf { step ->
                    val turn = 2 * PI * step / 240
                    (0 until count).minOf { distance(slots.offset(it, turn), slots.offset(it + 1, turn)) }
                })
                assertEquals("$count round a $shape", nearest, shape.spinSpacing(count), 1e-3f)
            }
        }
        (2..30).forEach { assertEquals(RingShape.Circle.spacing(it), RingShape.Circle.spinSpacing(it), 0f) }
        assertTrue(RingShape.Square.spinSpacing(8) < RingShape.Square.spacing(8))
    }

    @Test
    fun `spacing keeps slots apart and never grows with more of them`() {
        RingShape.entries.forEach { shape ->
            (2..30).forEach { count ->
                val slots = List(count) { shape.slots(count).offset(it) }
                val closest = slots.indices.minOf { distance(slots[it], slots[(it + 1) % count]) }
                assertTrue("$count round a $shape", shape.spacing(count) <= closest + 1e-6f)
                assertTrue("$count round a $shape", shape.spacing(count) <= shape.spacing(count - 1))
            }
            assertEquals("$shape lone slot", shape.spacing(2), shape.spacing(1), 0f)
        }
        (2..30).forEach { count -> assertEquals(2 * sin(PI / count).toFloat(), RingShape.Circle.spacing(count), 1e-5f) }
    }
}
