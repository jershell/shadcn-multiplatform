package com.github.jershell.shadcn.components.treetable

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import com.composables.icons.lucide.ChevronDown
import com.composables.icons.lucide.ChevronRight
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.RotateCw
import com.github.jershell.shadcn.components.button.Button
import com.github.jershell.shadcn.components.button.ButtonIcon
import com.github.jershell.shadcn.components.button.ButtonSize
import com.github.jershell.shadcn.components.button.ButtonVariant
import com.github.jershell.shadcn.components.spinner.Spinner
import com.github.jershell.shadcn.components.table.DataTableColumn
import com.github.jershell.shadcn.components.table.Table
import com.github.jershell.shadcn.components.table.TableConfig
import com.github.jershell.shadcn.components.table.TableDropPosition
import com.github.jershell.shadcn.components.table.TableImpl
import com.github.jershell.shadcn.components.typography.TypographyText
import com.github.jershell.shadcn.generated.resources.Res
import com.github.jershell.shadcn.generated.resources.tree_collapse
import com.github.jershell.shadcn.generated.resources.tree_expand
import com.github.jershell.shadcn.generated.resources.tree_loading
import com.github.jershell.shadcn.generated.resources.tree_retry
import com.github.jershell.shadcn.theme.BaseTokens
import com.github.jershell.shadcn.theme.TypographyStyles
import org.jetbrains.compose.resources.stringResource

sealed interface TreeChildrenState {
    data object Ready : TreeChildrenState
    data object Loading : TreeChildrenState
    class Failed(val onRetry: () -> Unit) : TreeChildrenState
}

/**
 * A [Table] of arbitrary nested rows with stable, unique keys. The caller owns [expandedKeys].
 * Supply [isExpandable] for lazy branches. Start loading in [onExpandedKeysChange] and
 * report [childrenState] for the inline spinner or retry button. By default a row expands
 * if it has children. Collapsing a branch preserves its descendants' expansion.
 * Use [TreeTableSelection] in [headerContent] and [cellContent] for cascading checkboxes.
 *
 * Return true from [onCellClick] to consume the click, false to fall through to [onRowClick].
 * With [TableConfig.reorderRows], [onNodeDrop] reports the source subtree, target and position.
 * [groupDropEdgeFraction] sets the fraction of a group's height reserved at each edge
 * for insertion before or after its subtree. The middle drops inside.
 * [canDrop] filters destinations for both the preview and the drop. The caller updates the tree.
 * [onRowMoved] retains flat reordering for callers that do not supply [onNodeDrop].
 */
@Composable
fun <T : Any, K : Any> TreeTable(
    roots: List<T>,
    columns: List<DataTableColumn<T>>,
    nodeKey: (T) -> K,
    children: (T) -> List<T>,
    expandedKeys: Set<K>,
    onExpandedKeysChange: (Set<K>) -> Unit,
    modifier: Modifier = Modifier,
    treeColumnKey: String = columns.firstOrNull()?.key.orEmpty(),
    indent: Dp = BaseTokens.token16,
    config: TableConfig = TableConfig(),
    onRowClick: ((T) -> Unit)? = null,
    onRowMoved: ((from: T, to: T) -> Unit)? = null,
    rowBackground: (@Composable (T) -> Color)? = null,
    cellContent: (@Composable (column: DataTableColumn<T>, item: T) -> Unit)? = null,
    isExpandable: ((T) -> Boolean)? = null,
    childrenState: (T) -> TreeChildrenState = { TreeChildrenState.Ready },
    headerContent: (@Composable (column: DataTableColumn<T>) -> Unit)? = null,
    onCellClick: ((column: DataTableColumn<T>, item: T) -> Boolean)? = null,
    onNodeDrop: ((source: T, target: T, position: TableDropPosition) -> Unit)? = null,
    canDrop: (source: T, target: T, position: TableDropPosition) -> Boolean = { _, _, _ -> true },
    groupDropEdgeFraction: Float = DefaultGroupDropEdgeFraction,
    emptyContent: (@Composable () -> Unit)? = null,
) {
    if (columns.isEmpty()) return
    require(groupDropEdgeFraction > 0f && groupDropEdgeFraction < 0.5f) {
        "groupDropEdgeFraction must be greater than 0 and less than 0.5"
    }
    require(columns.any { it.key == treeColumnKey }) { "Unknown tree column: $treeColumnKey" }
    val visible by remember(roots, nodeKey, children, expandedKeys, isExpandable) {
        derivedStateOf { visibleTreeRows(roots, nodeKey, children, expandedKeys, isExpandable) }
    }
    val targets = remember(visible, config.reorderRows, canDrop, onNodeDrop, groupDropEdgeFraction) {
        if (config.reorderRows && onNodeDrop != null) {
            treeDropTargets(visible, canDrop, groupDropEdgeFraction, onNodeDrop)
        } else null
    }
    TableImpl(
        rows = remember(visible) { visible.map { it.item } },
        columns = columns,
        modifier = modifier,
        rowKey = { _, row -> nodeKey(row) },
        config = config,
        onClick = if (onRowClick == null && onCellClick == null) null else { _, column, item ->
            if (column == null || onCellClick?.invoke(column, item) != true) onRowClick?.invoke(item)
        },
        dropTargets = targets,
        onRowMoved = onRowMoved?.let { move ->
            { from, to ->
                val source = visible.getOrNull(from)
                val target = visible.getOrNull(to)
                if (source != null && target != null && to !in from..source.subtreeLastIndex) {
                    move(source.item, target.item)
                }
            }
        },
        rowBackground = rowBackground?.let { background -> { row, _ -> background(row) } },
        headerContent = headerContent?.let { header -> { _, column -> header(column) } },
        emptyContent = emptyContent,
        cellContent = { index, column, item ->
            val cell: @Composable () -> Unit = {
                if (cellContent != null) {
                    cellContent(column, item)
                } else {
                    TypographyText(
                        text = column.cell?.invoke(item).orEmpty(),
                        style = TypographyStyles.textSmRegular,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (column.key != treeColumnKey) {
                cell()
            } else {
                val row = visible.getOrNull(index)
                if (row != null && row.key == nodeKey(item)) {
                    val expanded = row.key in expandedKeys
                    TreeCell(
                        label = column.cell?.invoke(item) ?: row.key.toString(),
                        indent = indent * row.depth,
                        branch = row.branch,
                        expanded = expanded,
                        state = if (row.branch && expanded) childrenState(item) else TreeChildrenState.Ready,
                        onToggle = {
                            onExpandedKeysChange(if (expanded) expandedKeys - row.key else expandedKeys + row.key)
                        },
                        content = cell,
                    )
                }
            }
        },
    )
}

@Composable
private fun TreeCell(
    label: String,
    indent: Dp,
    branch: Boolean,
    expanded: Boolean,
    state: TreeChildrenState,
    onToggle: () -> Unit,
    content: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = indent),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (branch) {
            Button(variant = ButtonVariant.Ghost, size = ButtonSize.IconSm, onClick = onToggle) {
                ButtonIcon(
                    imageVector = if (expanded) Lucide.ChevronDown else Lucide.ChevronRight,
                    contentDescription = stringResource(
                        if (expanded) Res.string.tree_collapse else Res.string.tree_expand,
                        label,
                    ),
                )
            }
        } else {
            Spacer(Modifier.width(BaseTokens.token32))
        }
        Box(Modifier.weight(1f, fill = false)) { content() }
        when (state) {
            TreeChildrenState.Ready -> Unit
            TreeChildrenState.Loading -> Spinner(
                modifier = Modifier.padding(start = BaseTokens.token8),
                contentDescription = stringResource(Res.string.tree_loading, label),
            )
            is TreeChildrenState.Failed -> Button(
                variant = ButtonVariant.Ghost,
                size = ButtonSize.IconSm,
                onClick = state.onRetry,
            ) {
                ButtonIcon(Lucide.RotateCw, contentDescription = stringResource(Res.string.tree_retry, label))
            }
        }
    }
}
