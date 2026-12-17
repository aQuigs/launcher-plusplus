package com.sqftware.orbitlauncher.domain

import kotlin.math.PI

/**
 * Where a ring's slots go round a [shape]: each [alongs] of the way round from its top, clockwise, in order. The ring's
 * own come from [RingShape.slots], an open folder's from [folder].
 */
class RingSlots internal constructor(val shape: RingShape, val alongs: List<Double>) {
    val count: Int get() = alongs.size

    private val offsets = alongs.map { shape.at(it) }

    /**
     * Where slot [index] sits, as a unit offset from the centre, carried [turn] radians' worth clockwise along the
     * outline, which stays put: round a circle that turns it, and a whole turn brings it back to its place. Past the
     * last, slots go round again: an app arriving is placed one past the ring it has not joined yet.
     */
    fun offset(index: Int, turn: Double = 0.0): Pair<Float, Float> =
        if (turn == 0.0) offsets[index.mod(count)] else shape.at(alongs[index.mod(count)] + turn / (2 * PI))

    /** These slots carried [turn] radians' worth clockwise along the outline, as [offset] carries one. */
    fun glided(turn: Double): RingSlots = RingSlots(shape, alongs.map { it + turn / (2 * PI) })

    /** How far round halfway along the outline from slot [index] to the next is: across the ring from a lone slot. */
    fun between(index: Int): Double {
        val next = alongs[(index + 1) % count].let { if (it <= alongs[index]) it + 1 else it }
        return (alongs[index] + next) / 2
    }

    companion object {
        // Worked out once for each count, as a ring is laid out over and over at the same few.
        private val folders = HashMap<Int, RingSlots>()

        /**
         * An open folder's [count] apps round its [shape]. Round a circle, as its previews show them: the first two either
         * side of the top, or a lone app on top, so two sit side by side, three make a triangle on its point and four a
         * square. Round another shape, as a ring of that shape has them, so the icons alone show it.
         */
        fun folder(count: Int, shape: RingShape = RingShape.Circle): RingSlots =
            if (shape != RingShape.Circle) {
                shape.slots(count)
            } else {
                folders.getOrPut(count) { RingSlots(RingShape.Circle, List(count) { (it - if (count > 1) 0.5 else 0.0) / count }) }
            }
    }
}
