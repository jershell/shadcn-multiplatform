package com.github.jershell.shadcn.components.treetable

import androidx.compose.ui.state.ToggleableState.Indeterminate
import androidx.compose.ui.state.ToggleableState.Off
import androidx.compose.ui.state.ToggleableState.On
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class TreeTableSelectionTest {
    private val tree = mapOf(1 to listOf(2, 3), 2 to listOf(4, 5))
    private fun selection(keys: Set<Int> = emptySet(), children: Map<Int, List<Int>> = tree) =
        TreeTableSelection(listOf(1, 6), keys) { children[it].orEmpty() }

    @Test
    fun selectingIndividualLeavesChecksEveryCompleteAncestor() {
        val one = selection(setOf(4))
        assertEquals(Indeterminate, one.stateOf(2))
        assertEquals(Indeterminate, one.stateOf(1))
        assertEquals(Off, one.stateOf(6))
        val two = selection(one.toggle(5))
        assertEquals(On, two.stateOf(2))
        assertEquals(Indeterminate, two.stateOf(1))
        val group = selection(two.toggle(3))
        assertEquals(On, group.stateOf(1))
        assertEquals(Indeterminate, group.state)
        assertEquals(setOf(1, 2, 3, 4, 5), group.checkedKeys)
        val all = selection(group.toggle(6))
        assertEquals(On, all.state)
        assertEquals(emptySet(), all.toggleAll())
    }

    @Test
    fun partialClickFillsBranchThenClearsItWithoutChangingSiblings() {
        val partial = selection(setOf(4, 6))
        val full = selection(partial.toggle(1))
        assertEquals(On, full.state)
        assertEquals(setOf(6), full.toggle(1))
        assertEquals(setOf(3, 6), full.toggle(2))
        assertEquals(On, selection(partial.toggleAll()).state)
        val changed = selection(full.toggle(5))
        assertEquals(Indeterminate, changed.stateOf(1))
        assertEquals(Indeterminate, changed.stateOf(2))
        assertEquals(setOf(3, 4, 6), changed.checkedKeys)
    }

    @Test
    fun selectedLazyBranchIncludesChildrenWhenTheyArriveAndCanBePartiallyCleared() {
        val lazy = selection(children = mapOf(1 to listOf(2, 3)))
        val pending = lazy.toggle(2)
        assertEquals(setOf(2), pending)
        val loaded = selection(pending)
        assertEquals(setOf(2, 4, 5), loaded.checkedKeys)
        assertEquals(setOf(4), loaded.toggle(5))
        assertEquals(emptySet(), loaded.toggle(2))
        assertEquals(On, selection(lazy.toggleAll()).state)
    }

    @Test
    fun movingItemsRecomputesBothBranchesFromStableKeys() {
        val checked = selection().toggle(2)
        val moved = selection(checked, mapOf(1 to listOf(2), 2 to listOf(4, 3), 6 to listOf(5)))
        assertEquals(Indeterminate, moved.stateOf(2))
        assertEquals(Indeterminate, moved.stateOf(1))
        assertEquals(On, moved.stateOf(6))
        assertEquals(setOf(4, 5, 6), moved.checkedKeys)
    }

    @Test
    fun emptyTreeIsOffAndCyclicOrDuplicateKeysAreRejected() {
        val empty = TreeTableSelection(emptyList<Int>(), emptySet()) { emptyList() }
        assertEquals(Off, empty.state)
        assertEquals(emptySet(), empty.toggleAll())
        assertFailsWith<IllegalArgumentException> { selection(children = mapOf(1 to listOf(1))) }
        assertFailsWith<IllegalArgumentException> { selection(children = mapOf(1 to listOf(6))) }
    }
}
