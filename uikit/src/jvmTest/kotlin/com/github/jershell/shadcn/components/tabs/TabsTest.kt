package com.github.jershell.shadcn.components.tabs

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.github.jershell.shadcn.containers.ShadcnUI
import com.github.jershell.shadcn.models.DataItem
import com.github.jershell.shadcn.theme.TwDimensions
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class TabsTest {
    private val items = listOf(
        DataItem(18, "Main", 36),
        DataItem(5, "Notifications", 100),
        DataItem(42, "Photos", 50),
        DataItem(2, "Integrations", 90),
    )

    @Test
    fun fillDistributesExtraWidthAcrossWholeTriggersAndCentersCustomContent() = runComposeUiTest {
        var mode by mutableStateOf(TabsLayout.WrapContent)
        val scroll = ScrollState(0)
        setContent {
            ShadcnUI {
                Tabs(
                    items = items,
                    selectedKey = 18,
                    onSelectedChange = {},
                    modifier = Modifier.width(545.dp).testTag("tabs"),
                    layout = mode,
                    horizontalScrollState = scroll,
                    tabContent = { item, _ ->
                        Row(Modifier.testTag(item.title)) {
                            Box(Modifier.size(12.dp))
                            Box(Modifier.width(item.data.dp).height(16.dp))
                        }
                    },
                )
            }
        }
        fun triggers() = onAllNodes(isSelectable()).fetchSemanticsNodes().map { it.boundsInRoot }
        val compact = triggers()
        val outer = onNodeWithTag("tabs").fetchSemanticsNode().boundsInRoot
        assertEquals(items.size, compact.size)
        assertTrue(compact.last().right < outer.right)
        runOnIdle { mode = TabsLayout.Fill }
        val filled = triggers()
        val extras = filled.zip(compact) { wide, narrow -> wide.width - narrow.width }
        assertTrue(extras.min() > 0 && extras.max() - extras.min() <= 1f)
        assertEquals(filled.first().left - outer.left, outer.right - filled.last().right, 1f)
        items.forEachIndexed { index, item ->
            val label = onNodeWithTag(item.title, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
            assertEquals(filled[index].center.x, label.center.x, 1f)
        }
        runOnIdle { assertEquals(0, scroll.maxValue) }
    }

    @Test
    fun selectionAndResizeRevealOnlyTheClippedPartOfATab() = runComposeUiTest {
        var width by mutableStateOf(520.dp)
        var selected by mutableStateOf(42)
        val scroll = ScrollState(0)
        setContent {
            ShadcnUI {
                Tabs(
                    items = items,
                    selectedKey = selected,
                    onSelectedChange = { selected = it },
                    modifier = Modifier.width(width).testTag("tabs"),
                    layout = TabsLayout.Fill,
                    horizontalScrollState = scroll,
                    panelContent = { BasicText("Panel ${it.key}", Modifier.fillMaxWidth()) },
                )
            }
        }
        runOnIdle {
            assertEquals(0, scroll.maxValue)
            width = 185.dp
        }
        val viewport = onNodeWithTag("tabs").fetchSemanticsNode().boundsInRoot
        val inset = with(density) { TwDimensions.paddingPxToken1.roundToPx().toFloat() }
        val photos = onNodeWithText("Photos").assertIsSelected().fetchSemanticsNode().boundsInRoot
        assertEquals(viewport.right - inset, photos.right, 1f)
        val panel = onNodeWithText("Panel 42").fetchSemanticsNode().boundsInRoot
        assertEquals(viewport.width, panel.width)
        val afterResize = runOnIdle { scroll.value }
        assertTrue(afterResize in 1 until scroll.maxValue)
        runOnIdle { width = 195.dp }
        runOnIdle {
            assertEquals(afterResize, scroll.value)
            selected = 2
        }
        onNodeWithText("Integrations").assertIsDisplayed().assertIsSelected()
        runOnIdle {
            assertEquals(scroll.maxValue, scroll.value)
            selected = 18
        }
        onNodeWithText("Main").assertIsDisplayed().assertIsSelected()
        runOnIdle { assertEquals(0, scroll.value) }
    }

    @Test
    fun wheelAndTouchScrollOnlyTheStripWithoutChangingSelection() = runComposeUiTest {
        val scroll = ScrollState(0)
        var version by mutableStateOf(0)
        setContent {
            ShadcnUI {
                Tabs(
                    items = items,
                    selectedKey = 18,
                    onSelectedChange = { error("Unexpected selection $it") },
                    modifier = Modifier.width(170.dp),
                    horizontalScrollState = scroll,
                    panelContent = { BasicText("Panel $version", Modifier.testTag("panel")) },
                )
            }
        }
        val panel = onNodeWithTag("panel").fetchSemanticsNode().boundsInRoot
        onNodeWithText("Main").performMouseInput {
            moveTo(center)
            scroll(1f)
        }
        val moved = runOnIdle { scroll.value }
        assertTrue(moved > 0)
        runOnIdle { version++ }
        onNodeWithText("Panel 1").assertIsDisplayed()
        runOnIdle { assertEquals(moved, scroll.value) }
        onNode(hasScrollAction()).performTouchInput { swipeLeft() }
        runOnIdle { assertTrue(scroll.value > moved) }
        assertEquals(panel, onNodeWithTag("panel").fetchSemanticsNode().boundsInRoot)
    }

    @Test
    fun draggingWithTheMouseRevealsTabsWithoutActivatingThem() = runComposeUiTest {
        val scroll = ScrollState(0)
        val changes = mutableListOf<Int>()
        setContent {
            ShadcnUI {
                Tabs(
                    items = items,
                    selectedKey = 5,
                    onSelectedChange = { changes += it },
                    modifier = Modifier.width(220.dp),
                    horizontalScrollState = scroll,
                )
            }
        }
        val before = runOnIdle { scroll.value }
        onNode(hasScrollAction()).performMouseInput {
            moveTo(centerRight - Offset(10f, 0f))
            press()
            moveTo(center)
            moveTo(centerLeft + Offset(10f, 0f))
            release()
        }
        runOnIdle {
            assertTrue(scroll.value > before)
            assertTrue(changes.isEmpty())
        }
    }

    @Test
    fun clickingAnUnselectedTabInvokesOneCallbackOnRelease() = runComposeUiTest {
        val changes = mutableListOf<Int>()
        setContent {
            ShadcnUI {
                Tabs(
                    items = items,
                    selectedKey = 5,
                    onSelectedChange = { changes += it },
                    layout = TabsLayout.Fill,
                    modifier = Modifier.width(540.dp),
                )
            }
        }
        onNodeWithText("Photos").performMouseInput {
            moveTo(center)
            press()
        }
        runOnIdle { assertTrue(changes.isEmpty()) }
        onNodeWithText("Photos").performMouseInput { release() }
        runOnIdle { assertEquals(listOf(42), changes) }
    }

    @Test
    fun scrollbarIsOptInAndDisappearsWhenAllTabsFit() = runComposeUiTest {
        var show by mutableStateOf(false)
        var wide by mutableStateOf(false)
        setContent {
            ShadcnUI {
                Tabs(
                    items = items,
                    selectedKey = 18,
                    onSelectedChange = {},
                    modifier = Modifier.width(if (wide) 570.dp else 150.dp).testTag("tabs"),
                    showScrollbar = show,
                )
            }
        }
        val tabs = onNodeWithTag("tabs")
        val initial = tabs.fetchSemanticsNode().boundsInRoot.height
        runOnIdle { show = true }
        assertTrue(tabs.fetchSemanticsNode().boundsInRoot.height > initial)
        runOnIdle { wide = true }
        assertEquals(initial, tabs.fetchSemanticsNode().boundsInRoot.height)
    }

    @Test
    fun rtlInitiallyShowsTheLastTabAndTracksReorderedItems() = runComposeUiTest {
        val scroll = ScrollState(0)
        var tabs by mutableStateOf(items)
        setContent {
            ShadcnUI {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Tabs(
                        items = tabs,
                        selectedKey = 2,
                        onSelectedChange = {},
                        modifier = Modifier.width(170.dp),
                        layout = TabsLayout.Fill,
                        horizontalScrollState = scroll,
                    )
                }
            }
        }
        onNodeWithText("Integrations").assertIsDisplayed()
        runOnIdle {
            assertTrue(scroll.maxValue > 0)
            assertEquals(scroll.maxValue, scroll.value)
            tabs = tabs.reversed()
        }
        onNodeWithText("Integrations").assertIsDisplayed()
        runOnIdle { assertEquals(0, scroll.value) }
    }

    @Test
    fun keyboardSelectionRevealsHiddenTabAndDisabledItemsIgnoreClicks() = runComposeUiTest {
        var selection by mutableStateOf(18)
        setContent {
            ShadcnUI {
                Tabs(
                    items = items.map { it.copy(enabled = it.key != 5) },
                    selectedKey = selection,
                    onSelectedChange = { selection = it },
                    modifier = Modifier.width(180.dp),
                )
            }
        }
        onNodeWithText("Notifications").assertIsNotEnabled().performTouchInput { click() }
        runOnIdle { assertEquals(18, selection) }
        onNodeWithText("Main").performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.RequestFocus)
        onRoot().performKeyInput { pressKey(Key.MoveEnd) }
        onNodeWithText("Integrations").assertIsDisplayed().assertIsSelected()
        runOnIdle { assertEquals(2, selection) }
    }

    @Test
    fun verticalAndUnboundedLayoutsWorkWithoutAnInnerScrollbar() = runComposeUiTest {
        setContent {
            ShadcnUI {
                Column(Modifier.width(220.dp)) {
                    Tabs(
                        items = items.take(2),
                        selectedKey = 18,
                        onSelectedChange = {},
                        orientation = Orientation.Vertical,
                        layout = TabsLayout.Fill,
                    )
                    Row(Modifier.horizontalScroll(rememberScrollState())) {
                        Tabs(
                            items = items.drop(2),
                            selectedKey = 42,
                            onSelectedChange = {},
                            layout = TabsLayout.Fill,
                        )
                    }
                }
            }
        }
        val first = onNodeWithText("Main").fetchSemanticsNode().boundsInRoot
        val second = onNodeWithText("Notifications").fetchSemanticsNode().boundsInRoot
        assertEquals(first.width, second.width)
        assertTrue(first.bottom < second.top)
        onNodeWithText("Photos").assertIsDisplayed()
        onAllNodes(hasScrollAction()).assertCountEquals(1)
    }
}
