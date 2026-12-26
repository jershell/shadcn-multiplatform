package com.github.jershell.shadcn.components.dropdownmenu

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Pencil
import com.github.jershell.shadcn.components.button.Button
import com.github.jershell.shadcn.components.button.ButtonText
import com.github.jershell.shadcn.components.dialog.AdaptiveDialog
import com.github.jershell.shadcn.components.picker.LocalPickerPresentation
import com.github.jershell.shadcn.components.picker.PickerPresentation
import com.github.jershell.shadcn.containers.ShadcnUI
import com.github.jershell.shadcn.generated.resources.*
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

@OptIn(ExperimentalTestApi::class)
class AdaptiveMenuTest {
    @Test
    fun popupUsesTheSharedItemsAndKeyboard() = runComposeUiTest {
        var open by mutableStateOf(false)
        val events = mutableListOf<String>()
        setContent {
            ShadcnUI {
                DropdownMenu(
                    expanded = open,
                    onExpandedChange = {
                        open = it
                        if (!it) events += "close"
                    },
                    anchor = { Button(onClick = { open = true }) { ButtonText("Open") } },
                    sheetHeader = { BasicText("User") },
                ) {
                    DropdownMenuContent {
                        DropdownMenuItem(onClick = { events += "edit" }) {
                            DropdownMenuItemText("Edit")
                            DropdownMenuShortcut("Ctrl+E")
                        }
                        DropdownMenuSeparator()
                        DropdownMenuItem(onClick = { events += "remove" }) { DropdownMenuItemText("Remove") }
                    }
                }
            }
        }
        onNodeWithText("Open").performClick()
        onNodeWithText("Ctrl+E", useUnmergedTree = true).assertIsDisplayed()
        onNodeWithText("User").assertDoesNotExist()
        onRoot().performKeyInput { pressKey(Key.DirectionDown) }
        onNodeWithText("Edit").assertIsFocused()
        onRoot().performKeyInput { pressKey(Key.Enter) }
        onNodeWithText("Edit").assertDoesNotExist()
        runOnIdle { assertEquals(listOf("edit", "close"), events) }
    }

    @Test
    fun sheetHasFullWidthTouchTargetsAndClosesOnceBeforeOpeningTheForm() = runComposeUiTest {
        var open by mutableStateOf(false)
        var form by mutableStateOf(false)
        val events = mutableListOf<String>()
        setContent {
            ShadcnUI {
                CompositionLocalProvider(LocalPickerPresentation provides PickerPresentation.BottomSheet()) {
                    DropdownMenu(
                        expanded = open,
                        onExpandedChange = {
                            open = it
                            if (!it) events += "close"
                        },
                        anchor = { Button(onClick = { open = true }) { ButtonText("Open") } },
                        sheetHeader = { BasicText("User") },
                    ) {
                        DropdownMenuContent {
                            DropdownMenuItem(enabled = false, onClick = { events += "forbidden" }) {
                                DropdownMenuItemText("Disabled")
                            }
                            DropdownMenuItem(onClick = {
                                events += "edit"
                                form = true
                            }) {
                                DropdownMenuItemText("Edit")
                                DropdownMenuShortcut("Ctrl+E")
                            }
                        }
                    }
                    if (form) AdaptiveDialog(title = "Editor", onDismissRequest = { form = false }) {}
                }
            }
        }
        onNodeWithText("Open").performClick()
        onNodeWithText("User").assertIsDisplayed()
        onNodeWithText("Ctrl+E", useUnmergedTree = true).assertDoesNotExist()
        onNodeWithText("Disabled").assertIsNotEnabled().performTouchInput { click() }
        onNodeWithText("Edit").assertHeightIsAtLeast(44.dp).performTouchInput { click() }
        onNodeWithText("Editor").assertIsDisplayed()
        onNodeWithText("Edit").assertDoesNotExist()
        runOnIdle { assertEquals(listOf("close", "edit"), events) }
    }

    @Test
    fun checkboxesAndRadioGroupsCanStayOpenBeforeChoosingAnAction() = runComposeUiTest {
        var open by mutableStateOf(false)
        var checked by mutableStateOf(false)
        var selected by mutableStateOf(1)
        setContent {
            ShadcnUI {
                DropdownMenu(
                    expanded = open,
                    onExpandedChange = { open = it },
                    presentation = PickerPresentation.BottomSheet(),
                    anchor = { Button(onClick = { open = true }) { ButtonText("Open") } },
                ) {
                    DropdownMenuContent {
                        DropdownMenuCheckboxItem(checked, { checked = it }) { DropdownMenuItemText("Sound") }
                        DropdownMenuRadioGroup(selected, { selected = it }) {
                            DropdownMenuRadioItem(1) { DropdownMenuItemText("All") }
                            DropdownMenuRadioItem(2, closeOnClick = false) { DropdownMenuItemText("New") }
                        }
                    }
                }
            }
        }
        onNodeWithText("Open").performClick()
        onNodeWithText("Sound").performClick()
        onNodeWithText("Sound").assertIsOn()
        onNodeWithText("New").performClick()
        onNodeWithText("New").assertIsSelected()
        onNodeWithText("All").assertIsNotSelected().performClick()
        onNodeWithText("Sound").assertDoesNotExist()
        runOnIdle { assertEquals(1, selected) }
    }


    @Test
    fun originalCallUsesSheetAndNavigatesOneLevelBackAtATime() = runComposeUiTest {
        var open by mutableStateOf(false)
        var more by mutableStateOf(false)
        var nested by mutableStateOf(false)
        var calls = 0
        setContent {
            ShadcnUI {
                CompositionLocalProvider(LocalPickerPresentation provides PickerPresentation.BottomSheet()) {
                    DropdownMenu(
                        expanded = open,
                        onExpandedChange = { open = it },
                        anchor = { Button(onClick = { open = true }) { ButtonText("Open") } },
                    ) {
                        DropdownMenuContent {
                            var flag by remember { mutableStateOf(false) }
                            DropdownMenuCheckboxItem(flag, { flag = it }) { DropdownMenuItemText("Flag") }
                            DropdownMenuSub(more, { more = it }, trigger = { DropdownMenuItemText("More") }) {
                                DropdownMenuSub(nested, { nested = it }, trigger = { DropdownMenuItemText("Tools") }) {
                                    DropdownMenuItem(onClick = { calls++ }) { DropdownMenuItemText("Run") }
                                }
                            }
                        }
                    }
                }
            }
        }
        val back = getString(Res.string.menu_back)
        onNodeWithText("Open").performClick()
        onRoot().performTouchInput { click(Offset(10f, 10f)) }
        onNodeWithText("Flag").performClick()
        onNodeWithText("More").performClick()
        onNodeWithText("Flag").assertDoesNotExist()
        onNodeWithText("Tools").performClick()
        onNodeWithText("Run").assertIsDisplayed()
        onRoot().performKeyInput { pressKey(Key.Escape) }
        onNodeWithText("Tools").assertIsDisplayed()
        onNodeWithText(back).performClick()
        onNodeWithText("Flag").assertIsOn()
        onNodeWithText(back).assertDoesNotExist()
        onNodeWithText("More").performClick()
        onNodeWithText("Tools").performClick()
        onNodeWithText("Run").performClick()
        onNodeWithText("Run").assertDoesNotExist()
        runOnIdle {
            assertFalse(open)
            assertFalse(more)
            assertFalse(nested)
            assertEquals(1, calls)
        }
        onNodeWithText("Open").performClick()
        onNodeWithText("More").assertIsDisplayed()
        onNodeWithContentDescription(getString(Res.string.drawer_close)).performClick()
        onNodeWithText("More").assertDoesNotExist()
    }

    @Test
    fun subtreeCanOverridePickerAndMenuCanOverrideSubtree() = runComposeUiTest {
        var first by mutableStateOf(false)
        var second by mutableStateOf(false)
        setContent {
            ShadcnUI {
                CompositionLocalProvider(
                    LocalPickerPresentation provides PickerPresentation.BottomSheet(),
                    LocalMenuPresentation provides PickerPresentation.Popup,
                ) {
                    Column {
                        DropdownMenu(
                            expanded = first,
                            onExpandedChange = { first = it },
                            anchor = { Button(onClick = { first = true }) { ButtonText("Default") } },
                            sheetHeader = { BasicText("Header") },
                        ) {
                            DropdownMenuContent {
                                DropdownMenuItem(onClick = {}) { DropdownMenuItemText("Popup action") }
                            }
                        }
                        DropdownMenu(
                            expanded = second,
                            onExpandedChange = { second = it },
                            anchor = { Button(onClick = { second = true }) { ButtonText("Override") } },
                            presentation = PickerPresentation.BottomSheet(
                                showCloseButton = false,
                                dismissOnBackPress = false,
                                dismissOnClickOutside = false,
                                dismissOnSwipe = false,
                            ),
                        ) {
                            DropdownMenuContent {
                                repeat(50) { index ->
                                    DropdownMenuItem(onClick = {}) { DropdownMenuItemText("Item $index") }
                                }
                            }
                        }
                    }
                }
            }
        }
        onNodeWithText("Default").performClick()
        onNodeWithText("Header").assertDoesNotExist()
        onNodeWithText("Popup action").performClick()
        onNodeWithText("Override").performClick()
        onNodeWithContentDescription(getString(Res.string.drawer_close)).assertDoesNotExist()
        onRoot().performKeyInput { pressKey(Key.Escape) }
        onNodeWithText("Item 49").performScrollTo().assertIsDisplayed()
        onNodeWithText(getString(Res.string.picker_done)).performClick()
        onNodeWithText("Item 49").assertDoesNotExist()
    }

    @Test
    fun mobileRowsWrapAndSheetDismissesBySwipeOrEscape() = runComposeUiTest {
        var open by mutableStateOf(false)
        var requests = 0
        val label = "Edit the delivery schedule for all locations ".repeat(10)
        setContent {
            ShadcnUI {
                DropdownMenu(
                    expanded = open,
                    onExpandedChange = {
                        open = it
                        if (!it) requests++
                    },
                    presentation = PickerPresentation.BottomSheet(),
                    anchor = { Button(onClick = { open = true }) { ButtonText("Open") } },
                    sheetHeader = { BasicText("User") },
                ) {
                    DropdownMenuContent {
                        DropdownMenuItem(onClick = {}) {
                            DropdownMenuItemIcon(Lucide.Pencil, contentDescription = "Pencil")
                            DropdownMenuItemText(label)
                        }
                    }
                }
            }
        }
        onNodeWithText("Open").performClick()
        onNodeWithContentDescription("Pencil", useUnmergedTree = true).assertIsDisplayed()
        onNodeWithText(label, useUnmergedTree = true).assertHeightIsAtLeast(60.dp)
        onNodeWithText("User").performTouchInput {
            swipe(center, center + Offset(0f, 450f), durationMillis = 180)
        }
        onNodeWithText("User").assertDoesNotExist()
        onNodeWithText("Open").performClick()
        onNodeWithText("User").assertIsDisplayed()
        onRoot().performKeyInput { pressKey(Key.Escape) }
        onNodeWithText("User").assertDoesNotExist()
        runOnIdle { assertEquals(2, requests) }
    }
}
