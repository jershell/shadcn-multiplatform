package com.github.jershell.shadcn.components.tabs

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

class TabsLayoutTest {
    @Test
    fun freePixelsAreSharedAfterSubtractingGaps() {
        val widths = intArrayOf(40, 100, 25)
        assertContentEquals(intArrayOf(51, 111, 35), distributeTabSpace(widths, gap = 4, available = 205))
        assertContentEquals(widths, distributeTabSpace(widths, gap = 4, available = 173))
        assertContentEquals(widths, distributeTabSpace(widths, gap = 4, available = 120))
    }

    @Test
    fun handlesEmptyAndSingleTab() {
        assertContentEquals(intArrayOf(), distributeTabSpace(intArrayOf(), 4, 500))
        assertContentEquals(intArrayOf(500), distributeTabSpace(intArrayOf(80), 4, 500))
    }

    @Test
    fun revealsOnlyTheClippedEdgeAndAlignsOversizedTabsToStart() {
        assertEquals(40, visibleTabOffset(current = 40, viewport = 200, start = 80, width = 60))
        assertEquals(32, visibleTabOffset(current = 40, viewport = 200, start = 32, width = 60))
        assertEquals(45, visibleTabOffset(current = 40, viewport = 200, start = 185, width = 60))
        assertEquals(50, visibleTabOffset(current = 40, viewport = 200, start = 50, width = 240))
    }
}
