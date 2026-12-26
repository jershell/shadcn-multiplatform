package com.github.jershell.shadcn.components.select

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.github.jershell.shadcn.components.picker.LocalPickerPresentation
import com.github.jershell.shadcn.components.picker.PickerPresentation
import com.github.jershell.shadcn.containers.ShadcnUI
import com.github.jershell.shadcn.generated.resources.Res
import com.github.jershell.shadcn.generated.resources.drawer_close
import com.github.jershell.shadcn.generated.resources.select_empty
import com.github.jershell.shadcn.models.DataItem
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class SelectTest {
    private val items = (1..100).map { DataItem(it, "Option $it", it) }
    private data class Group(val id: Long?, val name: String)

    @Test
    fun singleSelectMatchesNullableLongKeysAfterReordering() = runComposeUiTest {
        var groups by mutableStateOf(listOf(Group(null, "No group"), Group(5000000042L, "Soup"), Group(7L, "Salad")))
        var selection by mutableStateOf<Long?>(null)
        setContent {
            ShadcnUI {
                Select(
                    items = groups,
                    selected = selection,
                    onSelectedChange = { selection = it },
                    itemKey = Group::id,
                    itemLabel = { it.name },
                    modifier = Modifier.width(280.dp),
                    matchTriggerWidth = true,
                    panelModifier = Modifier.testTag("panel"),
                    itemEnabled = { it.id != 7L },
                )
            }
        }
        onNodeWithText("No group").performClick()
        onNodeWithTag("panel").assertWidthIsEqualTo(280.dp)
        onNodeWithText("Salad").assertIsNotEnabled()
        onNodeWithText("Soup").performClick()
        runOnIdle {
            assertEquals(5000000042L, selection)
            groups = groups.reversed()
        }
        onNodeWithText("Soup").assertIsDisplayed().performClick()
        onNodeWithText("No group").performClick()
        runOnIdle { assertEquals(null, selection) }
    }

    @Test
    fun popupSearchKeepsSelectionAndResetsAfterDismissal() = runComposeUiTest {
        var code by mutableStateOf<String?>(null)
        setContent {
            ShadcnUI {
                Select(
                    items = listOf("RUB", "BYN", "USD"),
                    selected = code,
                    onSelectedChange = { code = it },
                    itemKey = { it },
                    itemLabel = { it },
                    searchable = true,
                    placeholder = "Currency",
                    modifier = Modifier.width(180.dp),
                    matchTriggerWidth = true,
                    panelModifier = Modifier.width(220.dp).testTag("panel"),
                )
            }
        }
        onNodeWithText("Currency").performClick()
        onNodeWithTag("panel").assertWidthIsEqualTo(220.dp)
        onNode(hasSetTextAction()).performTextInput("xyz")
        onNodeWithText(getString(Res.string.select_empty)).assertIsDisplayed()
        onNode(hasSetTextAction()).performTextReplacement(" by ")
        onNodeWithText("USD").assertDoesNotExist()
        onNodeWithText("BYN").performClick()
        runOnIdle { assertEquals("BYN", code) }
        onNodeWithText("BYN").performClick()
        onNodeWithText("USD").assertIsDisplayed()
        onNode(hasSetTextAction()).performTextInput("usd")
        onNodeWithText("USD").performClick()
        runOnIdle { assertEquals("USD", code) }
    }

    @Test
    fun bottomSheetMultiSelectPreservesFilteredAndUnloadedKeys() = runComposeUiTest {
        var selection by mutableStateOf(setOf("missing", "First"))
        setContent {
            ShadcnUI {
                CompositionLocalProvider(LocalPickerPresentation provides PickerPresentation.BottomSheet()) {
                    MultiSelect(
                        items = listOf("First", "Second", "Third"),
                        selected = selection,
                        onSelectedChange = { selection = it },
                        itemKey = { it },
                        itemLabel = { it },
                        searchable = true,
                    )
                }
            }
        }
        onNodeWithText("First").performClick()
        onNode(hasSetTextAction()).performTextInput("eco")
        onNodeWithText("Second").performClick()
        runOnIdle { assertEquals(setOf("missing", "First", "Second"), selection) }
        onNode(hasSetTextAction()).performTextReplacement("fir")
        onNodeWithText("First").performClick()
        onNodeWithContentDescription(getString(Res.string.drawer_close)).performClick()
        runOnIdle { assertEquals(setOf("missing", "Second"), selection) }
        onNodeWithText("Second").assertIsDisplayed()
    }

    @Test
    fun longPanelCanBeLimitedWithoutMatchingTheTrigger() = runComposeUiTest {
        var selection by mutableStateOf(emptySet<Int>())
        setContent {
            ShadcnUI {
                MultiSelect(
                    items = (1..100).toList(),
                    selected = selection,
                    onSelectedChange = { selection = it },
                    itemKey = { it },
                    itemLabel = { "Option $it" },
                    modifier = Modifier.width(300.dp),
                    panelModifier = Modifier.testTag("panel"),
                    panelMaxHeight = 160.dp,
                    placeholder = "Choose",
                    closeOnSelect = true,
                )
            }
        }
        onNodeWithText("Choose").performClick()
        onNodeWithTag("panel").assertWidthIsEqualTo(240.dp).assertHeightIsEqualTo(160.dp)
        onNode(hasSetTextAction()).assertDoesNotExist()
        onNodeWithText("Option 100").performScrollTo().performClick()
        onNodeWithTag("panel").assertDoesNotExist()
        runOnIdle { assertEquals(setOf(100), selection) }
    }

    @Test
    fun customRowsRespectDisabledItemsAndDefaultWidth() = runComposeUiTest {
        var status by mutableStateOf<String?>(null)
        setContent {
            ShadcnUI {
                Select(
                    items = listOf("Draft", "Published"),
                    selected = status,
                    onSelectedChange = { status = it },
                    itemKey = { it },
                    itemLabel = { it },
                    itemEnabled = { it != "Draft" },
                    placeholder = "Status",
                    modifier = Modifier.width(300.dp),
                    panelModifier = Modifier.testTag("panel"),
                ) { item, selected, onClick ->
                    SelectItem(selected, onClick) { SelectItemText(item) }
                }
            }
        }
        onNodeWithText("Status").performClick()
        onNodeWithTag("panel").assertWidthIsEqualTo(240.dp)
        onNode(hasSetTextAction()).assertDoesNotExist()
        onNodeWithText("Draft").assertIsNotEnabled()
        onNodeWithText("Published").assertIsEnabled().performClick()
        onNodeWithTag("panel").assertDoesNotExist()
        runOnIdle { assertEquals("Published", status) }
    }

    @Test
    fun lastItemInALongPopupIsReachableByScrolling() = runComposeUiTest {
        var selection by mutableStateOf(emptySet<Int>())
        setContent {
            ShadcnUI {
                Select(items, selection, { selection = it }, placeholder = "Choose")
            }
        }
        onNodeWithText("Choose").performClick()
        onNodeWithText("Option 100").assertIsNotDisplayed()
        onNodeWithText("Option 100").performScrollTo().assertIsDisplayed().performClick()
        runOnIdle { assertEquals(setOf(100), selection) }
        onNodeWithText("Option 1").assertDoesNotExist()
        onNodeWithText("Option 100").performClick()
        onNode(hasText("Option 100") and hasAnyAncestor(hasScrollAction())).assertIsDisplayed()
    }

    @Test
    fun endKeyReachesLastItemInALongPopup() = runComposeUiTest {
        var selection by mutableStateOf(emptySet<Int>())
        setContent {
            ShadcnUI {
                Select(items, selection, { selection = it }, placeholder = "Choose")
            }
        }
        onNodeWithText("Choose").performClick()
        onNodeWithText("Option 1").performKeyInput { pressKey(Key.MoveEnd) }
        onNodeWithText("Option 100").assertIsFocused().assertIsDisplayed()
            .performKeyInput { pressKey(Key.Enter) }
        runOnIdle { assertEquals(setOf(100), selection) }
    }
}
