package com.github.jershell.shadcn.components.table

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runComposeUiTest
import com.github.jershell.shadcn.components.checkbox.Checkbox
import com.github.jershell.shadcn.containers.ShadcnUI
import com.github.jershell.shadcn.generated.resources.Res
import com.github.jershell.shadcn.generated.resources.table_select_all
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class TableSelectAllCheckboxTest {
    @Test
    fun partialClickSelectsThePageAndFullClickOnlyClearsThatPage() = runComposeUiTest {
        val rows = listOf("A", "B")
        var selected by mutableStateOf(setOf("Other page"))
        setContent {
            ShadcnUI {
                Table(
                    rows = rows,
                    columns = listOf(DataTableColumn("select", "")),
                    headerContent = { _, _ ->
                        TableSelectAllCheckbox(rows.toSet(), selected, onSelectionChange = { selected = it })
                    },
                    cellContent = { _, _, row ->
                        Checkbox(
                            checked = row in selected,
                            onCheckedChange = { selected = if (it) selected + row else selected - row },
                            accessibilityLabel = row,
                        )
                    },
                )
            }
        }
        val header = onNodeWithContentDescription(getString(Res.string.table_select_all))
        val partial = SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState, ToggleableState.Indeterminate)
        header.assertIsOff()
        onNodeWithContentDescription("A").performTouchInput { click() }
        header.assert(partial).performTouchInput { click() }
        onNodeWithContentDescription("B").assertIsOn().performClick()
        header.assert(partial)
        onNodeWithContentDescription("B").performClick()
        header.assertIsOn().performClick()
        header.assertIsOff()
        onNodeWithContentDescription("A").assertIsOff()
        onNodeWithContentDescription("B").assertIsOff()
        runOnIdle { assertEquals(setOf("Other page"), selected) }
    }

    @Test
    fun filtersRecomputeStateAndEmptyPageDisablesSelection() = runComposeUiTest {
        var page by mutableStateOf(setOf(1, 2))
        setContent {
            ShadcnUI {
                TableSelectAllCheckbox(
                    rowKeys = page,
                    selectedKeys = setOf(1, 2),
                    onSelectionChange = { error("No selection changes expected") },
                    accessibilityLabel = "Page",
                )
            }
        }
        val header = onNodeWithContentDescription("Page")
        header.assertIsOn()
        runOnIdle { page = setOf(2, 3) }
        header.assert(SemanticsMatcher.expectValue(SemanticsProperties.ToggleableState, ToggleableState.Indeterminate))
        runOnIdle { page = setOf(3, 4) }
        header.assertIsOff().assertIsEnabled()
        runOnIdle { page = emptySet() }
        header.assertIsOff().assertIsNotEnabled().performTouchInput { click() }
    }
}
