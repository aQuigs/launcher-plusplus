package com.sqftware.orbitlauncher.apps

import android.content.Context
import androidx.core.content.edit
import com.sqftware.orbitlauncher.domain.RingShape

interface RingShapeStore {
    /** The shape the ring's icons go round, a circle until the user picks another. */
    fun load(): RingShape

    fun save(shape: RingShape)
}

class SharedPreferencesRingShapeStore(context: Context) : RingShapeStore {
    private val prefs = context.getSharedPreferences("ring_shape", Context.MODE_PRIVATE)

    override fun load() = RingShape.entries.find { it.name == prefs.getString(KEY, null) } ?: RingShape.Circle

    override fun save(shape: RingShape) = prefs.edit { putString(KEY, shape.name) }

    private companion object {
        const val KEY = "shape"
    }
}
