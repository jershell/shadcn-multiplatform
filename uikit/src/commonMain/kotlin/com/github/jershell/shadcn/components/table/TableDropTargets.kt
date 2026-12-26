package com.github.jershell.shadcn.components.table

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import com.composeunstyled.theme.Theme
import com.github.jershell.shadcn.theme.BaseTokens
import com.github.jershell.shadcn.theme.ColorProps
import com.github.jershell.shadcn.theme.ColorTokens

enum class TableDropPosition { Before, Inside, After }

internal class TableDropTarget(
    val anchorIndex: Int,
    val indicatorIndex: Int,
    val position: TableDropPosition,
    val commit: () -> Unit,
)

internal class TableDropTargets(
    val keys: List<Any>,
    val target: (from: Int, to: Int, fraction: Float) -> TableDropTarget?,
) {
    fun resolve(state: LazyListState, from: Int, y: Float): TableDropTarget? {
        val items = state.visibleRowItems(keys.size)
        val item = items.firstOrNull { y < it.offset + it.size } ?: items.lastOrNull() ?: return null
        val to = item.index - state.leadingItems(keys.size)
        return target(from, to, ((y - item.offset) / item.size).coerceIn(0f, 1f))
    }
}

@Composable
internal fun TableDropIndicator(
    targets: TableDropTargets,
    state: LazyListState,
    drag: TableRowDragState,
    modifier: Modifier,
) {
    val color = Theme[ColorProps][ColorTokens.primary]
    Canvas(modifier) {
        val target = targets.resolve(state, drag.fromIndex, drag.pointerY) ?: return@Canvas
        val lead = state.leadingItems(targets.keys.size)
        val visible = state.layoutInfo.visibleItemsInfo
        val item = visible.firstOrNull {
            it.index == target.indicatorIndex + lead && it.offset + it.size <= size.height
        } ?: visible.firstOrNull { it.index == target.anchorIndex + lead } ?: return@Canvas
        val stroke = BaseTokens.token2.toPx()
        val top = item.offset.toFloat()
        val bottom = top + item.size
        if (target.position == TableDropPosition.Inside) {
            drawRect(
                color = color,
                topLeft = Offset(stroke / 2, top + stroke / 2),
                size = Size(size.width - stroke, item.size - stroke),
                style = Stroke(stroke),
            )
        } else {
            val y = if (target.position == TableDropPosition.Before) top + stroke / 2 else bottom - stroke / 2
            drawLine(color, Offset(0f, y), Offset(size.width, y), strokeWidth = stroke)
        }
    }
}
