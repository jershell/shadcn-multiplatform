package com.github.jershell.shadcn.components.treetable

import com.github.jershell.shadcn.components.table.TableDropPosition
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class TreeTableTest {
    private val tree = mapOf(1 to listOf(2, 3), 2 to listOf(4, 5))

    private fun rows(vararg expanded: Int) = visibleTreeRows(
        roots = listOf(1, 6),
        nodeKey = { it },
        children = { tree[it].orEmpty() },
        expandedKeys = expanded.toSet(),
    )

    @Test
    fun expansionKeepsNestedRowsInOrderAndHidesDescendantsOfCollapsedGroups() {
        assertEquals(listOf(1, 6), rows(2).map { it.key })
        assertEquals(listOf(1, 2, 3, 6), rows(1).map { it.key })
        assertEquals(listOf(1, 2, 4, 5, 3, 6), rows(1, 2).map { it.key })
        assertEquals(listOf(0, 1, 2, 2, 1, 0), rows(1, 2).map { it.depth })
        assertEquals(listOf(1, 2), rows(1, 2).filter { it.branch }.map { it.key })
    }

    @Test
    fun explicitBranchesNeedNoChildrenUntilExpandedAndCanStayEmpty() {
        val reads = mutableListOf<Int>()
        fun lazyRows(expanded: Set<Int>) = visibleTreeRows(
            roots = listOf(1, 2),
            nodeKey = { it },
            children = { reads += it; emptyList() },
            expandedKeys = expanded,
            isExpandable = { it == 1 },
        )
        assertEquals(listOf(true, false), lazyRows(emptySet()).map { it.branch })
        assertEquals(emptyList(), reads)
        assertEquals(listOf(true, false), lazyRows(setOf(1, 2)).map { it.branch })
        assertEquals(listOf(1), reads)
    }

    @Test
    fun groupEdgesInsertBesideTheSubtreeAndLeafHalvesInsertBesideTheLeaf() {
        val moves = mutableListOf<Triple<Int, Int, TableDropPosition>>()
        val targets = treeDropTargets(rows(1, 2), { _, _, _ -> true }) { source, target, position ->
            moves += Triple(source, target, position)
        }
        assertEquals(1, targets.target(5, 1, 0.05f)?.indicatorIndex)
        assertEquals(3, targets.target(5, 1, 0.95f)?.indicatorIndex)
        assertEquals(TableDropPosition.Before, targets.target(5, 1, 0.05f)?.position)
        assertEquals(TableDropPosition.After, targets.target(5, 1, 0.95f)?.position)
        assertEquals(TableDropPosition.Inside, targets.target(5, 1, 0.2f)?.position)
        assertEquals(TableDropPosition.Before, targets.target(5, 2, 0.49f)?.position)
        assertEquals(TableDropPosition.After, targets.target(5, 2, 0.51f)?.position)
        assertEquals(emptyList(), moves)
        targets.target(5, 1, 0.8f)?.commit?.invoke()
        assertEquals(listOf(Triple(6, 2, TableDropPosition.Inside)), moves)
    }

    @Test
    fun customGroupEdgesDoNotChangeLeafHalves() {
        val targets = treeDropTargets(rows(1), { _, _, _ -> true }, 0.25f) { _, _, _ -> }
        assertEquals(TableDropPosition.Before, targets.target(3, 0, 0.2f)?.position)
        assertEquals(TableDropPosition.After, targets.target(3, 0, 0.8f)?.position)
        assertEquals(TableDropPosition.Before, targets.target(3, 2, 0.4f)?.position)
    }

    @Test
    fun rejectsSelfDescendantsAndForbiddenDestinations() {
        val targets = treeDropTargets(rows(1, 2), { _, _, p -> p != TableDropPosition.Inside }) { _, _, _ ->
            error("Must not move")
        }
        for (index in 0..4) assertNull(targets.target(0, index, 0f))
        assertNull(targets.target(5, 0, 0.5f))
        assertEquals(TableDropPosition.After, targets.target(0, 5, 1f)?.position)
    }

    @Test
    fun invalidTreeCannotCreateDuplicateLazyKeysOrRecurseIndefinitely() {
        assertFailsWith<IllegalArgumentException> {
            visibleTreeRows(listOf(1), { it }, { listOf(it) }, setOf(1))
        }
    }
}
