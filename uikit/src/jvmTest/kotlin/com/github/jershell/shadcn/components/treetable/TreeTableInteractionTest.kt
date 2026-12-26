package com.github.jershell.shadcn.components.treetable

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runComposeUiTest
import com.github.jershell.shadcn.components.checkbox.Checkbox
import com.github.jershell.shadcn.components.table.DataTableColumn
import com.github.jershell.shadcn.components.table.Table
import com.github.jershell.shadcn.components.table.TableConfig
import com.github.jershell.shadcn.components.table.TableDropPosition
import com.github.jershell.shadcn.components.table.TableRowDragHandle
import com.github.jershell.shadcn.containers.ShadcnUI
import com.github.jershell.shadcn.generated.resources.Res
import com.github.jershell.shadcn.generated.resources.tree_collapse
import com.github.jershell.shadcn.generated.resources.tree_expand
import com.github.jershell.shadcn.generated.resources.tree_loading
import com.github.jershell.shadcn.generated.resources.tree_retry
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class TreeTableInteractionTest {
    private val columns = listOf(
        DataTableColumn<String>("name", "Name") { it },
        DataTableColumn<String>("price", "Price") { "$it price" },
    )
    private val draggable = TableConfig(reorderRows = true, rowDragHandle = TableRowDragHandle.Row)

    @Test
    fun checkboxCascadesThroughCollapsedAndLazyGroupsAndUpdatesHeader() = runComposeUiTest {
        var expanded by mutableStateOf(setOf("Drinks", "Coffee"))
        var checked by mutableStateOf(emptySet<String>())
        var desserts by mutableStateOf(emptyList<String>())
        val roots = listOf("Drinks", "Desserts")
        val children: (String) -> List<String> = {
            when (it) {
                "Drinks" -> listOf("Coffee", "Tea")
                "Coffee" -> listOf("Latte", "Espresso")
                "Desserts" -> desserts
                else -> emptyList()
            }
        }
        setContent {
            ShadcnUI {
                val selection = TreeTableSelection(roots, checked, children)
                TreeTable(
                    roots = roots,
                    columns = columns,
                    nodeKey = { it },
                    children = children,
                    isExpandable = { it in roots || it == "Coffee" },
                    expandedKeys = expanded,
                    onExpandedKeysChange = { expanded = it },
                    headerContent = {
                        if (it.key == "name") Checkbox(
                            state = selection.state,
                            onClick = { checked = selection.toggleAll() },
                            accessibilityLabel = "All",
                        ) else BasicText(it.header)
                    },
                    cellContent = { column, row ->
                        if (column.key == "name") Checkbox(
                            state = selection.stateOf(row),
                            onClick = { checked = selection.toggle(row) },
                            accessibilityLabel = row,
                        ) else BasicText(row)
                    },
                    onRowClick = { error("Checkbox opened a row") },
                )
            }
        }
        val partial = SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState, ToggleableState.Indeterminate)
        onNodeWithContentDescription("All").assertIsOff()
        onNodeWithContentDescription("Latte").performTouchInput { click() }
        onNodeWithContentDescription("Coffee").assert(partial)
        onNodeWithContentDescription("Drinks").assert(partial)
        onNodeWithContentDescription("All").assert(partial)
        onNodeWithContentDescription("Espresso").performClick()
        onNodeWithContentDescription("Coffee").assertIsOn()
        onNodeWithContentDescription(getString(Res.string.tree_collapse, "Coffee")).performClick()
        onNodeWithContentDescription("Latte").assertDoesNotExist()
        onNodeWithContentDescription("Drinks").assert(partial).performClick()
        onNodeWithContentDescription("Tea").assertIsOn()
        onNodeWithContentDescription("Drinks").assertIsOn().performClick()
        onNodeWithContentDescription("Coffee").assertIsOff()
        onNodeWithContentDescription("All").assertIsOff()
        onNodeWithContentDescription("Desserts").performClick()
        onNodeWithContentDescription(getString(Res.string.tree_expand, "Desserts")).performClick()
        runOnIdle { desserts = listOf("Cake", "Tart") }
        onNodeWithContentDescription("Cake").assertIsOn().performClick()
        onNodeWithContentDescription("Tart").assertIsOn()
        onNodeWithContentDescription("Desserts").assert(partial)
        onNodeWithContentDescription("All").assert(partial).performClick()
        onNodeWithContentDescription("Coffee").assertIsOn()
        onNodeWithContentDescription("All").assertIsOn().performClick()
        onNodeWithContentDescription("All").assertIsOff()
    }

    @Test
    fun loadsEmptyBranchAndRetriesWithoutOpeningRow() = runComposeUiTest {
        var expanded by mutableStateOf(emptySet<String>())
        var children by mutableStateOf(emptyList<String>())
        val readChildren: (String) -> List<String> = { children }
        var state by mutableStateOf<TreeChildrenState>(TreeChildrenState.Ready)
        var rowClicks = 0
        setContent {
            ShadcnUI {
                TreeTable(
                    roots = listOf("Group", "Other"),
                    columns = columns,
                    nodeKey = { it },
                    children = readChildren,
                    expandedKeys = expanded,
                    onExpandedKeysChange = {
                        expanded = it
                        if (it.isNotEmpty() && children.isEmpty()) state = TreeChildrenState.Loading
                    },
                    isExpandable = { it == "Group" },
                    childrenState = { state },
                    onRowClick = { rowClicks++ },
                )
            }
        }
        val expand = getString(Res.string.tree_expand, "Group")
        val collapse = getString(Res.string.tree_collapse, "Group")
        val loading = getString(Res.string.tree_loading, "Group")
        onNodeWithContentDescription(expand).performTouchInput { click() }
        onNodeWithContentDescription(loading).assertIsDisplayed()
        onNodeWithContentDescription(collapse).performTouchInput { click() }
        onNodeWithContentDescription(loading).assertDoesNotExist()
        onNodeWithContentDescription(expand).performTouchInput { click() }
        runOnIdle { state = TreeChildrenState.Failed { state = TreeChildrenState.Loading } }
        onNodeWithContentDescription(getString(Res.string.tree_retry, "Group")).performTouchInput { click() }
        onNodeWithContentDescription(loading).assertIsDisplayed()
        runOnIdle { children = listOf("Child") }
        onNodeWithText("Child").assertIsDisplayed()
        runOnIdle { state = TreeChildrenState.Ready }
        onNodeWithContentDescription(collapse).performTouchInput { click() }
        onNodeWithText("Child").assertDoesNotExist()
        onNodeWithText("Other").assertIsDisplayed()
        runOnIdle { assertEquals(0, rowClicks) }
    }

    @Test
    fun headerAndCellActionsDoNotTriggerRowClick() = runComposeUiTest {
        var all by mutableStateOf(false)
        val clicks = mutableListOf<String>()
        setContent {
            ShadcnUI {
                TreeTable(
                    roots = listOf("Tea"),
                    columns = columns,
                    nodeKey = { it },
                    children = { emptyList() },
                    expandedKeys = emptySet(),
                    onExpandedKeysChange = {},
                    headerContent = {
                        if (it.key == "name") Checkbox(all, { value -> all = value }, accessibilityLabel = "All")
                        else BasicText(it.header)
                    },
                    onCellClick = { column, item ->
                        if (column.key == "price") clicks += "edit $item"
                        column.key == "price"
                    },
                    onRowClick = { clicks += "open $it" },
                )
            }
        }
        onNodeWithContentDescription("All").performTouchInput { click() }
        onNodeWithText("Tea price").performTouchInput { click() }
        onNodeWithText("Tea").performTouchInput { click() }
        runOnIdle {
            assertTrue(all)
            assertEquals(listOf("edit Tea", "open Tea"), clicks)
        }
    }

    @Test
    fun dragIntoCollapsedGroupReportsOneDropAndNoClick() = runComposeUiTest {
        val moves = mutableListOf<Triple<String, String, TableDropPosition>>()
        setContent {
            ShadcnUI {
                TreeTable(
                    roots = listOf("Tea", "Drinks"),
                    columns = columns,
                    nodeKey = { it },
                    children = { emptyList() },
                    expandedKeys = emptySet(),
                    onExpandedKeysChange = {},
                    config = draggable,
                    isExpandable = { it == "Drinks" },
                    onRowClick = { error("Unexpected row click") },
                    onNodeDrop = { source, target, position -> moves += Triple(source, target, position) },
                )
            }
        }
        val start = onNodeWithText("Tea").fetchSemanticsNode().boundsInRoot.center
        val end = onNodeWithText("Drinks").fetchSemanticsNode().boundsInRoot.center
        mainClock.autoAdvance = false
        onRoot().performMouseInput {
            moveTo(start)
            press()
            moveTo(end)
        }
        mainClock.advanceTimeByFrame()
        onRoot().performMouseInput { release() }
        mainClock.autoAdvance = true
        runOnIdle { assertEquals(listOf(Triple("Tea", "Drinks", TableDropPosition.Inside)), moves) }
    }

    @Test
    fun touchDragRequiresLongPressAndCanMoveInsideAGroup() = runComposeUiTest {
        val moves = mutableListOf<TableDropPosition>()
        setContent {
            ShadcnUI {
                TreeTable(
                    roots = listOf("Tea", "Drinks"),
                    columns = columns,
                    nodeKey = { it },
                    children = { emptyList() },
                    expandedKeys = emptySet(),
                    onExpandedKeysChange = {},
                    config = draggable,
                    isExpandable = { it == "Drinks" },
                    onNodeDrop = { _, _, position -> moves += position },
                )
            }
        }
        val start = onNodeWithText("Tea").fetchSemanticsNode().boundsInRoot.center
        val end = onNodeWithText("Drinks").fetchSemanticsNode().boundsInRoot.center
        onRoot().performTouchInput {
            down(start)
            moveTo(end)
            up()
        }
        runOnIdle { assertTrue(moves.isEmpty()) }
        onRoot().performTouchInput {
            down(start)
            advanceEventTime(800)
            moveTo(end)
            up()
        }
        runOnIdle { assertEquals(listOf(TableDropPosition.Inside), moves) }
    }

    @Test
    fun loadingChildrenDuringDragCannotMoveTheWrongItem() = runComposeUiTest {
        var children by mutableStateOf(emptyList<String>())
        var moves = 0
        setContent {
            ShadcnUI {
                TreeTable(
                    roots = listOf("Drinks", "Tart", "Desserts"),
                    columns = columns,
                    nodeKey = { it },
                    children = { if (it == "Drinks") children else emptyList() },
                    expandedKeys = setOf("Drinks"),
                    onExpandedKeysChange = {},
                    config = draggable,
                    isExpandable = { it == "Drinks" || it == "Desserts" },
                    onNodeDrop = { _, _, _ -> moves++ },
                )
            }
        }
        val start = onNodeWithText("Tart").fetchSemanticsNode().boundsInRoot.center
        val end = onNodeWithText("Desserts").fetchSemanticsNode().boundsInRoot.center
        mainClock.autoAdvance = false
        onRoot().performMouseInput {
            moveTo(start)
            press()
            moveTo(end)
        }
        mainClock.advanceTimeByFrame()
        runOnUiThread { children = listOf("Tea") }
        mainClock.advanceTimeBy(64)
        onRoot().performMouseInput { release() }
        mainClock.autoAdvance = true
        onNodeWithText("Tea").assertIsDisplayed()
        runOnIdle { assertEquals(0, moves) }
    }

    @Test
    fun flatTableStillClicksBothAndReordersByIndex() = runComposeUiTest {
        val events = mutableListOf<String>()
        setContent {
            ShadcnUI {
                Table(
                    rows = listOf("Tea", "Coffee"),
                    columns = columns,
                    config = draggable,
                    onRowClick = { _, row -> events += row },
                    onCellClick = { _, column, _ -> events += column.key },
                    onRowMoved = { from, to -> events += "$from-$to" },
                )
            }
        }
        onNodeWithText("Tea price").performTouchInput { click() }
        val start = onNodeWithText("Tea").fetchSemanticsNode().boundsInRoot.center
        val end = onNodeWithText("Coffee").fetchSemanticsNode().boundsInRoot.center
        onRoot().performMouseInput {
            moveTo(start)
            press()
            moveTo(start + (end - start) * 0.6f)
            moveTo(start + (end - start) * 1.2f)
            release()
        }
        runOnIdle { assertEquals(listOf("Tea", "price", "0-1"), events) }
    }
}
