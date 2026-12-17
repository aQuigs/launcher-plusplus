package com.sqftware.orbitlauncher.apps

import android.content.Context
import androidx.core.content.edit
import com.sqftware.orbitlauncher.domain.RingShape
import com.sqftware.orbitlauncher.domain.RingShapes

interface RingShapeStore {
    /** The shape of each ring page's ring, a circle until the user picks another. */
    fun load(): RingShapes

    fun save(shapes: RingShapes)
}

/** One entry per ring page, keyed by its id, and the rest's under the key all rings once shared. */
class SharedPreferencesRingShapeStore(context: Context) : RingShapeStore {
    private val prefs = context.getSharedPreferences("ring_shape", Context.MODE_PRIVATE)

    override fun load(): RingShapes {
        val stored = prefs.all.mapNotNull { (key, value) -> RingShape.entries.find { it.name == value }?.let { key to it } }.toMap()
        return RingShapes(stored - OTHERS_KEY, stored[OTHERS_KEY] ?: RingShape.Circle)
    }

    override fun save(shapes: RingShapes) = prefs.edit {
        clear()
        shapes.byPage.forEach { (page, shape) -> putString(page, shape.name) }
        putString(OTHERS_KEY, shapes.others.name)
    }

    private companion object {
        // Before each ring had a shape of its own, the one shape every ring took was kept here, so it stays theirs.
        const val OTHERS_KEY = "shape"
    }
}
