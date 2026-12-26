package com.github.jershell.shadcn.components.treetable

import androidx.compose.ui.state.ToggleableState
import com.github.jershell.shadcn.components.table.selectionState

/**
 * Selection for TreeTable's custom header and row cells. Pass all known children, including
 * collapsed branches. A key with no children represents a leaf or a group awaiting data.
 * Selecting that key also selects its children when they arrive.
 *
 * Store the result of [toggle] or [toggleAll] as [selectedKeys]. Read [checkedKeys] for
 * all checked rows including the groups whose descendants are fully selected.
 */
class TreeTableSelection<K : Any>(
    roots: List<K>,
    selectedKeys: Set<K>,
    children: (K) -> List<K>,
) {
    private val leaves = mutableListOf<K>()
    private val ranges = mutableMapOf<K, IntRange>()
    private val selectedLeaves = mutableSetOf<K>()
    private val states = mutableMapOf<K, ToggleableState>()
    val state: ToggleableState
    val checkedKeys: Set<K>

    init {
        val seen = mutableSetOf<K>()
        fun visit(key: K, inherited: Boolean) {
            require(seen.add(key)) { "Duplicate tree key: $key" }
            val start = leaves.size
            val before = selectedLeaves.size
            val selected = inherited || key in selectedKeys
            val nested = children(key)
            if (nested.isEmpty()) {
                leaves.add(key)
                if (selected) selectedLeaves.add(key)
            } else {
                nested.forEach { visit(it, selected) }
            }
            ranges[key] = start until leaves.size
            states[key] = selectionState(selectedLeaves.size - before, leaves.size - start)
        }
        roots.forEach { visit(it, false) }
        state = selectionState(selectedLeaves.size, leaves.size)
        checkedKeys = states.filterValues { it == ToggleableState.On }.keys
    }

    fun stateOf(key: K): ToggleableState = states.getValue(key)

    fun toggle(key: K): Set<K> {
        val select = stateOf(key) != ToggleableState.On
        return selectedLeaves.toMutableSet().apply {
            for (index in ranges.getValue(key)) {
                if (select) add(leaves[index]) else remove(leaves[index])
            }
        }
    }

    fun toggleAll(): Set<K> = if (state == ToggleableState.On) emptySet() else leaves.toSet()
}
