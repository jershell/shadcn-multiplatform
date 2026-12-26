package com.github.jershell.shadcn.components.tabs

import androidx.compose.animation.core.animateRectAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.unit.toSize
import com.composeunstyled.Tab
import com.composeunstyled.TabList
import com.composeunstyled.TabListScope
import com.composeunstyled.UnstyledTabGroup
import com.composeunstyled.theme.Theme
import com.github.jershell.shadcn.models.DataItem
import com.github.jershell.shadcn.theme.DimProps
import com.github.jershell.shadcn.theme.DimTokens
import com.github.jershell.shadcn.theme.TwDimensions
import com.github.jershell.shadcn.theme.TypographyStyles

/** Compact tabs with a horizontally scrollable strip. See [TabsLayout] for sizing options. */
@Composable
fun <T> Tabs(
    items: List<DataItem<T>>,
    selectedKey: Int,
    onSelectedChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    orientation: Orientation = Orientation.Horizontal,
    enabled: Boolean = true,
    tabContent: @Composable (item: DataItem<T>, selected: Boolean) -> Unit = { item, selected ->
        DefaultTabTitle(item = item, selected = selected, enabled = enabled && item.enabled)
    },
    panelContent: @Composable (item: DataItem<T>) -> Unit = {},
) {
    Tabs(
        items = items,
        selectedKey = selectedKey,
        onSelectedChange = onSelectedChange,
        modifier = modifier,
        orientation = orientation,
        enabled = enabled,
        layout = TabsLayout.WrapContent,
        tabContent = tabContent,
        panelContent = panelContent,
    )
}

/**
 * Controlled tabs with stable, unique [DataItem.key] values. [panelContent] stays outside
 * the scrolling strip. Omit it to use the tabs as a compact selector.
 *
 * Horizontal tabs retain their natural widths when space runs out. [TabsLayout.Fill] splits
 * the remaining width evenly across triggers. [showScrollbar] only shows a bar on overflow.
 * Pass [horizontalScrollState] to observe or control the strip. Changing the selection or
 * resizing the viewport reveals the selected tab with the smallest necessary movement.
 * Vertical tabs always use the available width.
 */
@Composable
fun <T> Tabs(
    items: List<DataItem<T>>,
    selectedKey: Int,
    onSelectedChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    orientation: Orientation = Orientation.Horizontal,
    enabled: Boolean = true,
    layout: TabsLayout = TabsLayout.WrapContent,
    showScrollbar: Boolean = false,
    horizontalScrollState: ScrollState? = null,
    tabContent: @Composable (item: DataItem<T>, selected: Boolean) -> Unit = { item, selected ->
        DefaultTabTitle(item = item, selected = selected, enabled = enabled && item.enabled)
    },
    panelContent: @Composable (item: DataItem<T>) -> Unit = {},
) {
    if (items.isEmpty()) return
    val keys = items.map { it.key }
    val selectedItem = items.firstOrNull { it.key == selectedKey }
    val colors = resolveTabsColors()
    val listShape = RoundedCornerShape(Theme[DimProps][DimTokens.radiusLg])
    val tabRadius = Theme[DimProps][DimTokens.radiusMd]
    val tabShape = RoundedCornerShape(tabRadius)
    val bounds = remember(keys, orientation) { mutableStateMapOf<Int, Rect>() }
    val selectedBounds = bounds[selectedKey]
    val highlight = selectedBounds?.let {
        animateRectAsState(it, spring(stiffness = 500f, dampingRatio = 0.75f))
    }
    val surface = Modifier.clip(listShape)
        .background(colors.listBackground)
        .padding(TwDimensions.paddingPxToken1)
    val indicator = Modifier.drawBehind {
        val rect = highlight?.value ?: return@drawBehind
        drawRoundRect(colors.activeBackground, rect.topLeft, rect.size, CornerRadius(tabRadius.toPx()))
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(TwDimensions.gapGapToken2),
    ) {
        UnstyledTabGroup<Int?>(
            selectedTab = selectedItem?.key,
            onSelectedTabChange = { if (it != null && it != selectedKey) onSelectedChange(it) },
            tabs = keys,
        ) {
            TabList(orientation = orientation) {
                val triggers: @Composable () -> Unit = {
                    items.forEach { item ->
                        key(item.key) {
                            TabTrigger(
                                item = item,
                                selected = item.key == selectedKey,
                                enabled = enabled && item.enabled,
                                vertical = orientation == Orientation.Vertical,
                                tabShape = tabShape,
                                onKeyboardFocus = { onSelectedChange(item.key) },
                                onBounds = { bounds[item.key] = it },
                                tabContent = tabContent,
                            )
                        }
                    }
                }
                when (orientation) {
                    Orientation.Horizontal -> HorizontalTabs(
                        layout = layout,
                        scroll = horizontalScrollState ?: rememberScrollState(),
                        showScrollbar = showScrollbar,
                        selectedKey = selectedKey,
                        selectedBounds = selectedBounds,
                        surface = surface,
                        indicator = indicator,
                        content = triggers,
                    )
                    Orientation.Vertical -> Column(
                        modifier = Modifier.fillMaxWidth().then(surface).then(indicator),
                        verticalArrangement = Arrangement.spacedBy(TwDimensions.gapGapToken1),
                    ) { triggers() }
                }
            }
        }
        if (selectedItem != null) panelContent(selectedItem)
    }
}

@Composable
private fun <T> TabListScope<Int?>.TabTrigger(
    item: DataItem<T>,
    selected: Boolean,
    enabled: Boolean,
    vertical: Boolean,
    tabShape: RoundedCornerShape,
    onKeyboardFocus: () -> Unit,
    onBounds: (Rect) -> Unit,
    tabContent: @Composable (item: DataItem<T>, selected: Boolean) -> Unit,
) {
    val inputMode = LocalInputModeManager.current
    Tab(
        key = item.key,
        enabled = enabled,
        activateOnFocus = false,
        indication = null,
        contentAlignment = if (vertical) Alignment.CenterStart else Alignment.Center,
        modifier = Modifier
            .alpha(if (enabled) 1f else 0.5f)
            .then(if (vertical) Modifier.fillMaxWidth() else Modifier)
            .clip(tabShape)
            .onFocusChanged {
                if (it.isFocused && enabled && !selected && inputMode.inputMode == InputMode.Keyboard) {
                    onKeyboardFocus()
                }
            }
            .onPlaced { onBounds(Rect(it.positionInParent(), it.size.toSize())) },
    ) {
        Box(
            modifier = Modifier.padding(
                horizontal = TwDimensions.paddingPxToken3,
                vertical = TwDimensions.paddingPxToken1,
            ),
            contentAlignment = Alignment.Center,
        ) {
            tabContent(item, selected)
        }
    }
}

@Composable
private fun DefaultTabTitle(
    item: DataItem<*>,
    selected: Boolean,
    enabled: Boolean,
) {
    val colors = resolveTabsColors()
    val color = when {
        !enabled -> colors.disabledContent
        selected -> colors.activeContent
        else -> colors.inactiveContent
    }

    BasicText(
        text = item.title,
        style = TypographyStyles.textSmMedium.copy(color = color),
    )
}
