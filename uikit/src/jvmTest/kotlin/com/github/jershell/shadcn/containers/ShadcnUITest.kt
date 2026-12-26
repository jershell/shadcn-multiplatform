package com.github.jershell.shadcn.containers

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runComposeUiTest
import com.github.jershell.shadcn.components.dialog.AdaptiveDialog
import com.github.jershell.shadcn.components.dialog.DialogHost
import com.github.jershell.shadcn.components.dialog.DialogManager
import com.github.jershell.shadcn.components.dialog.DialogSpec
import com.github.jershell.shadcn.components.dialog.Dialogs
import com.github.jershell.shadcn.components.popover.Popover
import com.github.jershell.shadcn.components.toast.Toast
import com.github.jershell.shadcn.components.toast.ToastHost
import com.github.jershell.shadcn.components.toast.ToastManager
import com.github.jershell.shadcn.components.toast.ToastPosition
import com.github.jershell.shadcn.components.toast.ToasterConfig
import com.github.jershell.shadcn.components.tooltip.Tooltip
import com.github.jershell.shadcn.components.tooltip.TooltipText
import com.github.jershell.shadcn.theme.Mode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ShadcnUITest {
    @Test
    fun originalPositionalCallStillShowsGlobalToastsAtBottomEnd() = runComposeUiTest {
        setContent {
            ShadcnUI(Mode.Light, {}, null, null, { Box(Modifier.fillMaxSize().testTag("app")) })
        }
        try {
            runOnIdle { Toast("Saved", durationMillis = 0) }
            val app = onNodeWithTag("app").fetchSemanticsNode().boundsInRoot
            val message = onNodeWithText("Saved").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
            assertTrue(message.center.x > app.center.x && message.center.y > app.center.y)
        } finally {
            runOnIdle { Toast.clear() }
        }
    }

    @Test
    fun columnPositionCanChangeWithoutLosingContentOrToasts() = runComposeUiTest {
        var config by mutableStateOf(ToasterConfig(ToastPosition.TopStart, stacked = false))
        var creations = 0
        setContent {
            ShadcnUI(toasterConfig = config) {
                remember { ++creations }
                Box(Modifier.fillMaxSize().testTag("app"))
            }
        }
        try {
            runOnIdle {
                Toast("Older", durationMillis = 0)
                Toast("Newer", durationMillis = 0)
            }
            val app = onNodeWithTag("app").fetchSemanticsNode().boundsInRoot
            val first = onNodeWithText("Newer").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
            val second = onNodeWithText("Older").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
            assertTrue(first.bottom < second.top && first.center.x < app.center.x && first.center.y < app.center.y)
            runOnIdle { config = config.copy(position = ToastPosition.BottomEnd) }
            val last = onNodeWithText("Newer").assertIsDisplayed().fetchSemanticsNode().boundsInRoot
            assertTrue(last.top > onNodeWithText("Older").fetchSemanticsNode().boundsInRoot.bottom)
            assertTrue(last.center.x > app.center.x && last.center.y > app.center.y)
            assertEquals(1, creations)
        } finally {
            runOnIdle { Toast.clear() }
        }
    }

    @Test
    fun switchingFromStackToColumnKeepsTheOriginalToastTimeout() = runComposeUiTest {
        var stacked by mutableStateOf(true)
        var dismissed = 0
        setContent { ShadcnUI(toasterConfig = ToasterConfig(stacked = stacked)) {} }
        try {
            mainClock.autoAdvance = false
            runOnIdle { Toast("Temporary", durationMillis = 2000L, onDismiss = { dismissed++ }) }
            mainClock.advanceTimeBy(1300)
            onNodeWithText("Temporary").assertIsDisplayed()
            runOnIdle { stacked = false }
            mainClock.advanceTimeBy(400)
            onNodeWithText("Temporary").assertIsDisplayed()
            mainClock.advanceTimeBy(900)
            onNodeWithText("Temporary").assertDoesNotExist()
            runOnIdle { assertEquals(1, dismissed) }
        } finally {
            mainClock.autoAdvance = true
            runOnIdle { Toast.clear() }
        }
    }

    @Test
    fun disablingOnlyToastHostLeavesTheGlobalDialogVisible() = runComposeUiTest {
        setContent { ShadcnUI(toastHost = null) {} }
        try {
            runOnIdle {
                Toast("Hidden", durationMillis = 0)
                Dialogs.alert("Visible")
            }
            onNodeWithText("Hidden").assertDoesNotExist()
            onNodeWithText("Visible").assertIsDisplayed()
            runOnIdle { assertEquals(1, Toast.manager.entries.size) }
        } finally {
            runOnIdle {
                Dialogs.clear()
                Toast.clear()
            }
        }
    }

    @Test
    fun disablingOnlyDialogHostLeavesTheGlobalToastVisible() = runComposeUiTest {
        setContent { ShadcnUI(dialogHost = null) {} }
        try {
            runOnIdle {
                Dialogs.alert("Hidden")
                Toast("Visible", durationMillis = 0)
            }
            onNodeWithText("Hidden").assertDoesNotExist()
            onNodeWithText("Visible").assertIsDisplayed()
            runOnIdle { assertEquals(1, Dialogs.manager.entries.size) }
        } finally {
            runOnIdle {
                Dialogs.clear()
                Toast.clear()
            }
        }
    }

    @Test
    fun customHostsReplaceDefaultsAndReceiveTheCurrentConfig() = runComposeUiTest {
        val messages = ToastManager()
        val dialogs = DialogManager()
        var config by mutableStateOf(ToasterConfig())
        var received: ToasterConfig? = null
        setContent {
            ShadcnUI(
                toasterConfig = config,
                toastHost = {
                    received = it
                    ToastHost(manager = messages, config = it)
                },
                dialogHost = { DialogHost(dialogs) },
            ) {}
        }
        try {
            runOnIdle {
                Toast("Global toast", durationMillis = 0)
                Dialogs.alert("Global dialog")
                messages.add("Private toast", durationMillis = 0)
                dialogs.show(DialogSpec("Private dialog"))
                config = ToasterConfig(ToastPosition.TopCenter, stacked = false)
            }
            onNodeWithText("Global toast").assertDoesNotExist()
            onNodeWithText("Global dialog").assertDoesNotExist()
            onNodeWithText("Private toast").assertIsDisplayed()
            onNodeWithText("Private dialog").assertIsDisplayed()
            runOnIdle { assertEquals(config, received) }
        } finally {
            runOnIdle {
                Dialogs.clear()
                Toast.clear()
            }
        }
    }

    @Test
    fun disablingBothHostsKeepsTooltipsPopoversAndLocalDialogs() = runComposeUiTest {
        var expanded by mutableStateOf(false)
        var showForm by mutableStateOf(false)
        setContent {
            ShadcnUI(dialogHost = null, toastHost = null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Popover(
                        expanded = expanded,
                        onExpandedChange = { expanded = it },
                        anchor = {
                            Tooltip(tooltip = { TooltipText("Hint") }) { BasicText("Anchor") }
                        },
                    ) { BasicText("Panel") }
                    if (showForm) AdaptiveDialog(title = "Form", onDismissRequest = {}) {}
                }
            }
        }
        onNodeWithText("Anchor").performMouseInput { moveTo(center) }
        onNodeWithText("Hint").assertIsDisplayed()
        onNodeWithText("Anchor").performMouseInput { exit() }
        runOnIdle { expanded = true }
        onNodeWithText("Panel").assertIsDisplayed()
        runOnIdle {
            expanded = false
            showForm = true
        }
        onNodeWithText("Form").assertIsDisplayed()
    }
}
