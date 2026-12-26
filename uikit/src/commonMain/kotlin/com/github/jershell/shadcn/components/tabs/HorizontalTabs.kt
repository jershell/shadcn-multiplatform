package com.github.jershell.shadcn.components.tabs

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.composeunstyled.ThumbVisibility
import com.github.jershell.shadcn.components.scroll.HorizontalScrollbar
import com.github.jershell.shadcn.components.scroll.rememberCoalescedScrollbarState
import com.github.jershell.shadcn.theme.TwDimensions
import kotlin.math.roundToInt

enum class TabsLayout {
    /** Each trigger uses only the space needed by its content and padding. */
    WrapContent,

    /** Share spare width equally on top of each trigger's natural width. */
    Fill,
}

@Composable
internal fun HorizontalTabs(
    layout: TabsLayout,
    scroll: ScrollState,
    showScrollbar: Boolean,
    selectedKey: Int,
    selectedBounds: Rect?,
    surface: Modifier,
    indicator: Modifier,
    content: @Composable () -> Unit,
) {
    BoxWithConstraints {
        val bounded = constraints.hasBoundedWidth
        val fill = bounded && layout == TabsLayout.Fill
        val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
        val scrolling = if (bounded) {
            Modifier.tabMouseWheel(scroll).tabMouseDrag(scroll, rtl).horizontalScroll(scroll)
        } else Modifier
        val gap = TwDimensions.gapGapToken1
        Column {
            Layout(
                modifier = (if (fill) Modifier.fillMaxWidth() else Modifier)
                    .then(surface)
                    .then(scrolling)
                    .then(indicator),
                content = content,
            ) { measurables, constraints ->
                val gapPx = gap.roundToPx()
                val loose = constraints.copy(minWidth = 0, minHeight = 0)
                val widths = if (fill) {
                    val natural = IntArray(measurables.size) { measurables[it].maxIntrinsicWidth(loose.maxHeight) }
                    distributeTabSpace(natural, gapPx, constraints.minWidth)
                } else null
                val tabs = measurables.mapIndexed { index, measurable ->
                    val width = widths?.get(index)
                    measurable.measure(if (width == null) loose else loose.copy(minWidth = width, maxWidth = width))
                }
                val width = tabs.sumOf { it.width } + gapPx * (tabs.size - 1).coerceAtLeast(0)
                val height = tabs.maxOfOrNull { it.height } ?: 0
                layout(width, height) {
                    var x = 0
                    tabs.forEach { tab ->
                        tab.placeRelative(x, (height - tab.height) / 2)
                        x += tab.width + gapPx
                    }
                }
            }
            if (bounded) {
                val viewport = scroll.viewportSize
                val maxScroll = scroll.maxValue
                LaunchedEffect(scroll, selectedKey, selectedBounds, viewport, maxScroll, rtl) {
                    if (selectedBounds == null || viewport <= 0 || maxScroll <= 0) return@LaunchedEffect
                    val start = if (rtl) viewport + maxScroll - selectedBounds.right else selectedBounds.left
                    val target = visibleTabOffset(
                        current = scroll.value,
                        viewport = viewport,
                        start = start.roundToInt(),
                        width = selectedBounds.width.roundToInt(),
                    )
                    if (target != scroll.value) scroll.scrollTo(target)
                }
                if (showScrollbar && viewport > 0 && maxScroll > 0) {
                    HorizontalScrollbar(
                        scrollbarState = rememberCoalescedScrollbarState(scroll),
                        thumbVisibility = ThumbVisibility.AlwaysVisible,
                    )
                }
            }
        }
    }
}

internal fun distributeTabSpace(natural: IntArray, gap: Int, available: Int): IntArray {
    if (natural.isEmpty()) return natural
    val spare = available - natural.sum() - gap * (natural.size - 1)
    if (spare <= 0) return natural
    val extra = spare / natural.size
    val remainder = spare % natural.size
    return IntArray(natural.size) { natural[it] + extra + if (it < remainder) 1 else 0 }
}

internal fun visibleTabOffset(current: Int, viewport: Int, start: Int, width: Int): Int = when {
    width >= viewport || start < current -> start
    start + width > current + viewport -> start + width - viewport
    else -> current
}

private fun Modifier.tabMouseDrag(scroll: ScrollState, rtl: Boolean): Modifier = pointerInput(scroll, rtl) {
    val direction = if (rtl) 1f else -1f
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        if (down.type != PointerType.Mouse || !currentEvent.buttons.isPrimaryPressed || scroll.maxValue == 0) {
            return@awaitEachGesture
        }
        val drag = awaitHorizontalTouchSlopOrCancellation(down.id) { change, overSlop ->
            change.consume()
            scroll.dispatchRawDelta(direction * overSlop)
        } ?: return@awaitEachGesture
        horizontalDrag(drag.id) { change ->
            scroll.dispatchRawDelta(direction * change.positionChange().x)
            change.consume()
        }
    }
}

private fun Modifier.tabMouseWheel(scroll: ScrollState) = pointerInput(scroll) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent()
            if (event.type != PointerEventType.Scroll) continue
            for (change in event.changes) {
                if (change.isConsumed || change.type != PointerType.Mouse || change.scrollDelta.x != 0f) continue
                val delta = change.scrollDelta.y * size.height
                if (delta != 0f && scroll.dispatchRawDelta(delta) != 0f) change.consume()
            }
        }
    }
}
