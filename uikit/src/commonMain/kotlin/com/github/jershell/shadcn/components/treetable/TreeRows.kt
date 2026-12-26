package com.github.jershell.shadcn.components.treetable

import com.github.jershell.shadcn.components.table.TableDropPosition
import com.github.jershell.shadcn.components.table.TableDropTarget
import com.github.jershell.shadcn.components.table.TableDropTargets

internal data class TreeRow<T, K>(
    val item: T,
    val key: K,
    val depth: Int,
    val branch: Boolean,
    val subtreeLastIndex: Int,
)

internal fun <T : Any, K : Any> visibleTreeRows(
    roots: List<T>,
    nodeKey: (T) -> K,
    children: (T) -> List<T>,
    expandedKeys: Set<K>,
    isExpandable: ((T) -> Boolean)? = null,
): List<TreeRow<T, K>> = buildList {
    val seen = mutableSetOf<K>()
    fun visit(item: T, depth: Int) {
        val key = nodeKey(item)
        require(seen.add(key)) { "Duplicate tree key: $key" }
        val expandable = isExpandable?.invoke(item)
        val expanded = key in expandedKeys
        val nested = if (expandable == null || (expandable && expanded)) children(item) else emptyList()
        val index = size
        add(TreeRow(item, key, depth, expandable ?: nested.isNotEmpty(), index))
        if (expanded && nested.isNotEmpty()) {
            nested.forEach { visit(it, depth + 1) }
            this[index] = this[index].copy(subtreeLastIndex = lastIndex)
        }
    }
    roots.forEach { visit(it, 0) }
}

internal const val DefaultGroupDropEdgeFraction = 0.15f

internal fun <T : Any, K : Any> treeDropTargets(
    rows: List<TreeRow<T, K>>,
    canDrop: (T, T, TableDropPosition) -> Boolean,
    groupDropEdgeFraction: Float = DefaultGroupDropEdgeFraction,
    onNodeDrop: (T, T, TableDropPosition) -> Unit,
): TableDropTargets = TableDropTargets(rows.map { it.key }) { from, to, fraction ->
    val source = rows.getOrNull(from) ?: return@TableDropTargets null
    val target = rows.getOrNull(to) ?: return@TableDropTargets null
    if (to in from..source.subtreeLastIndex) return@TableDropTargets null
    val position = when {
        !target.branch -> if (fraction < 0.5f) TableDropPosition.Before else TableDropPosition.After
        fraction < groupDropEdgeFraction -> TableDropPosition.Before
        fraction >= 1f - groupDropEdgeFraction -> TableDropPosition.After
        else -> TableDropPosition.Inside
    }
    if (!canDrop(source.item, target.item, position)) return@TableDropTargets null
    val indicator = if (position == TableDropPosition.After) target.subtreeLastIndex else to
    TableDropTarget(to, indicator, position) { onNodeDrop(source.item, target.item, position) }
}
