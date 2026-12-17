package com.sqftware.orbitlauncher.domain

/** The shape of each ring page's ring, by page id, and [others], the shape of a ring with none of its own. */
data class RingShapes(val byPage: Map<String, RingShape> = emptyMap(), val others: RingShape = RingShape.Circle) {
    fun of(page: String): RingShape = byPage[page] ?: others

    fun with(page: String, shape: RingShape): RingShapes = copy(byPage = byPage + (page to shape))

    /** These shapes for the pages in [ids] alone. */
    fun keepingPages(ids: Set<String>): RingShapes = copy(byPage = byPage.filterKeys { it in ids })
}
