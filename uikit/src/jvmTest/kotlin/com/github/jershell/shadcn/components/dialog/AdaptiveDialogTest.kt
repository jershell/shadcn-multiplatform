package com.github.jershell.shadcn.components.dialog

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.github.jershell.shadcn.components.button.Button
import com.github.jershell.shadcn.components.button.ButtonText
import com.github.jershell.shadcn.components.input.Input
import com.github.jershell.shadcn.components.picker.LocalPickerPresentation
import com.github.jershell.shadcn.components.picker.PickerPresentation
import com.github.jershell.shadcn.components.select.Select
import com.github.jershell.shadcn.containers.ShadcnUI
import com.github.jershell.shadcn.generated.resources.Res
import com.github.jershell.shadcn.generated.resources.dialog_close
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class AdaptiveDialogTest {
    @Test
    fun closeOrSwipeCanAskBeforeDiscardingTheDraft() = runComposeUiTest {
        var open by mutableStateOf(true)
        var requests = 0
        setContent {
            ShadcnUI {
                AdaptiveDialog(
                    title = "Draft",
                    open = open,
                    presentation = DialogPresentation.BottomSheet,
                    modifier = Modifier.testTag("sheet"),
                    onDismissRequest = {
                        requests++
                        Dialogs.confirmNested(
                            title = "Discard?",
                            cancelLabel = "Stay",
                            confirmLabel = "Discard",
                            onConfirm = { open = false },
                        )
                    },
                ) {
                    Input(rememberTextFieldState())
                    Spacer(Modifier.height(180.dp))
                }
            }
        }
        try {
            onNode(hasSetTextAction()).performTextInput("unsaved")
            onNodeWithContentDescription(getString(Res.string.dialog_close)).performClick()
            onNodeWithText("Stay").performClick()
            mainClock.advanceTimeBy(600)
            onNodeWithText("unsaved").assertIsDisplayed()
            onNodeWithTag("sheet").performTouchInput { swipeDown() }
            mainClock.advanceTimeBy(800)
            onNodeWithText("Stay").performClick()
            mainClock.advanceTimeBy(600)
            onNodeWithText("unsaved").assertIsDisplayed()
            runOnIdle { assertEquals(2, requests) }
        } finally {
            runOnIdle { open = false }
            runOnIdle { Dialogs.clear() }
        }
    }

    @Test
    fun escapeDismissesOnlyTheTopLayerAndReturnsToTheForm() = runComposeUiTest {
        var open by mutableStateOf(true)
        val results = mutableListOf<String>()
        setContent {
            ShadcnUI {
                AdaptiveDialog(
                    title = "Order",
                    open = open,
                    onDismissRequest = {
                        results += "order"
                        open = false
                    },
                    presentation = DialogPresentation.BottomSheet,
                ) {
                    Button(onClick = { Dialogs.confirmNested("Question", onCancel = { results += "question" }) }) {
                        ButtonText("Ask")
                    }
                }
            }
        }
        try {
            onNodeWithText("Ask").performClick()
            onNodeWithText("Question").assertIsDisplayed()
            onRoot().performKeyInput { pressKey(Key.Escape) }
            mainClock.advanceTimeBy(600)
            onNodeWithText("Question").assertDoesNotExist()
            onNodeWithText("Ask").assertIsDisplayed()
            onRoot().performKeyInput { pressKey(Key.Escape) }
            runOnIdle { assertEquals(listOf("question", "order"), results) }
        } finally {
            runOnIdle { Dialogs.clear() }
        }
    }

    @Test
    fun regularCallsStayCenteredAndRespectTheirQueueUnderMobileDefaults() = runComposeUiTest {
        setContent {
            CompositionLocalProvider(LocalPickerPresentation provides PickerPresentation.BottomSheet()) {
                ShadcnUI { }
            }
        }
        try {
            runOnIdle {
                Dialogs.show(DialogSpec("First", confirmLabel = "Next"))
                Dialogs.confirm("Second", confirmLabel = "OK")
            }
            val root = onRoot().fetchSemanticsNode().boundsInRoot
            onNodeWithText("Second").assertDoesNotExist()
            assertTrue(onNodeWithText("First").fetchSemanticsNode().boundsInRoot.bottom < root.bottom * 0.75f)
            onNodeWithText("Next").performClick()
            mainClock.advanceTimeBy(600)
            assertTrue(onNodeWithText("Second").fetchSemanticsNode().boundsInRoot.bottom < root.bottom * 0.75f)
            onNodeWithText("OK").performClick()
        } finally {
            runOnIdle { Dialogs.clear() }
        }
    }

    @Test
    fun mobileFormKeepsDraftAcrossNestedCancelAndHoldsTheQueue() = runComposeUiTest {
        var open by mutableStateOf(true)
        val results = mutableListOf<String>()
        setContent {
            CompositionLocalProvider(LocalPickerPresentation provides PickerPresentation.BottomSheet()) {
                ShadcnUI {
                    AdaptiveDialog(
                        title = "Order",
                        open = open,
                        onDismissRequest = { open = false },
                        modifier = Modifier.testTag("panel"),
                        actions = {
                            Button(onClick = {
                                Dialogs.confirmNested(
                                    title = "Discard?",
                                    confirmLabel = "Discard",
                                    cancelLabel = "Stay",
                                    onConfirm = { results += "discard"; open = false },
                                    onCancel = { results += "stay" },
                                )
                            }) { ButtonText("Remove") }
                        },
                    ) { Input(rememberTextFieldState()) }
                }
            }
        }
        try {
            val root = onRoot().fetchSemanticsNode().boundsInRoot
            val form = onNodeWithTag("panel").fetchSemanticsNode().boundsInRoot
            assertEquals(root.width, form.width, 1f)
            assertEquals(root.bottom, form.bottom, 1f)
            onNode(hasSetTextAction()).performTextInput("draft")
            runOnIdle { Dialogs.alert("Waiting", confirmLabel = "Done") }
            onNodeWithText("Waiting").assertDoesNotExist()
            onNodeWithText("Remove").performTouchInput { click() }
            onNodeWithText("Stay").assertIsDisplayed().performTouchInput { click() }
            mainClock.advanceTimeBy(600)
            onNodeWithText("draft").assertIsDisplayed()
            onNodeWithText("Waiting").assertDoesNotExist()
            onNodeWithText("Remove").performTouchInput { click() }
            onNodeWithText("Discard").performTouchInput { click() }
            mainClock.advanceTimeBy(600)
            onNodeWithText("Order").assertDoesNotExist()
            val alert = onNodeWithText("Waiting").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
            assertTrue(alert.bottom < root.bottom * 0.75f)
            onNodeWithText("Done").performClick()
            runOnIdle { assertEquals(listOf("stay", "discard"), results) }
        } finally {
            runOnIdle { Dialogs.clear() }
        }
    }

    @Test
    fun localOverrideAndFieldOverrideControlPresentation() = runComposeUiTest {
        var presentation by mutableStateOf(DialogPresentation.Center)
        var override by mutableStateOf(false)
        setContent {
            ShadcnUI {
                CompositionLocalProvider(
                    LocalPickerPresentation provides PickerPresentation.BottomSheet(),
                    LocalDialogPresentation provides presentation,
                ) {
                    AdaptiveDialog(
                        title = "Form",
                        onDismissRequest = {},
                        modifier = Modifier.testTag("panel"),
                        presentation = if (override) DialogPresentation.Center else LocalDialogPresentation.current,
                        maxWidth = 320.dp,
                    ) { BasicText("Body") }
                }
            }
        }
        onNodeWithTag("panel").assertWidthIsEqualTo(320.dp)
        runOnIdle { presentation = DialogPresentation.BottomSheet }
        onNodeWithTag("panel").assertWidthIsAtLeast(321.dp)
        runOnIdle { override = true }
        onNodeWithTag("panel").assertWidthIsEqualTo(320.dp)
    }

    @Test
    fun selectPopupReceivesClicksInsideForm() = runComposeUiTest {
        var selection by mutableStateOf<String?>(null)
        setContent {
            ShadcnUI {
                AdaptiveDialog(title = "Filters", onDismissRequest = { error("Unexpected dismissal") }) {
                    Select(
                        items = listOf("Tea", "Coffee"),
                        selected = selection,
                        itemKey = { it },
                        itemLabel = { it },
                        onSelectedChange = { selection = it },
                        placeholder = "Drink",
                    )
                }
            }
        }
        onNodeWithText("Drink").performClick()
        onNodeWithText("Coffee").assertIsDisplayed().performTouchInput { click() }
        runOnIdle { assertEquals("Coffee", selection) }
        onNodeWithText("Filters").assertIsDisplayed()
    }

    @Test
    fun scrollKeepsTitleAndWrappingActionsVisible() = runComposeUiTest {
        setContent {
            ShadcnUI {
                AdaptiveDialog(
                    title = "Title",
                    modifier = Modifier.height(270.dp),
                    maxWidth = 260.dp,
                    onDismissRequest = {},
                    actions = {
                        Button(onClick = {}) { ButtonText("Cancel changes") }
                        Button(onClick = {}) { ButtonText("Apply changes") }
                    },
                ) { repeat(40) { BasicText("Line $it") } }
            }
        }
        val apply = onNodeWithText("Apply changes")
        val before = apply.assertIsDisplayed().fetchSemanticsNode().boundsInRoot
        assertTrue(before.top >= onNodeWithText("Cancel changes").fetchSemanticsNode().boundsInRoot.bottom)
        onNodeWithText("Line 39").performScrollTo().assertIsDisplayed()
        onNodeWithText("Title").assertIsDisplayed()
        assertEquals(before, apply.fetchSemanticsNode().boundsInRoot)
    }

    @Test
    fun lazyContentOwnsItsScrollInTheSheet() = runComposeUiTest {
        setContent {
            ShadcnUI {
                AdaptiveDialog(
                    title = "Rows",
                    presentation = DialogPresentation.BottomSheet,
                    scrollContent = false,
                    onDismissRequest = {},
                    actions = { BasicText("Footer") },
                ) {
                    LazyColumn(Modifier.testTag("rows")) {
                        items(100) { BasicText("Item $it") }
                    }
                }
            }
        }
        onNodeWithTag("rows").performScrollToIndex(99)
        onNodeWithText("Item 99").assertIsDisplayed()
        onNodeWithText("Footer").assertIsDisplayed()
    }

    @Test
    fun defaultFormIgnoresScrimAndLockedFormRejectsEscapeAndSwipe() = runComposeUiTest {
        var policy by mutableStateOf(DialogDismissPolicy())
        var open by mutableStateOf(true)
        var dismissed = 0
        val close = getString(Res.string.dialog_close)
        setContent {
            ShadcnUI {
                AdaptiveDialog(
                    title = "Form",
                    open = open,
                    onDismissRequest = { dismissed++; open = false },
                    presentation = DialogPresentation.BottomSheet,
                    modifier = Modifier.testTag("sheet"),
                    dismissPolicy = policy,
                ) { Spacer(Modifier.height(220.dp)) }
            }
        }
        onRoot().performTouchInput { click(Offset(10f, 10f)) }
        onNodeWithContentDescription(close).assertIsDisplayed()
        runOnIdle { policy = DialogDismissPolicy.Locked }
        onNodeWithContentDescription(close).assertDoesNotExist()
        onRoot().performKeyInput { pressKey(Key.Escape) }
        onNodeWithTag("sheet").performTouchInput { swipeDown() }
        runOnIdle {
            assertEquals(0, dismissed)
            policy = DialogDismissPolicy()
        }
        onNodeWithTag("sheet").performTouchInput { swipeDown() }
        mainClock.advanceTimeBy(800)
        runOnIdle { assertEquals(1, dismissed) }
    }
}
