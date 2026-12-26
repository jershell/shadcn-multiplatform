package com.github.jershell.shadcn.components.dialog

import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runComposeUiTest
import com.github.jershell.shadcn.containers.ShadcnUI
import com.github.jershell.shadcn.generated.resources.Res
import com.github.jershell.shadcn.generated.resources.dialog_cancel
import com.github.jershell.shadcn.generated.resources.dialog_confirm
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class DialogHostTest {
    @Test
    fun alertHasOnlyConfirmAndTheNextConfirmationCanBeCancelled() = runComposeUiTest {
        val confirm = getString(Res.string.dialog_confirm)
        val cancel = getString(Res.string.dialog_cancel)
        val results = mutableListOf<String>()
        setContent { ShadcnUI { } }
        try {
            runOnIdle {
                Dialogs.alert("Information", onConfirm = { results += "alert" })
                Dialogs.confirm("Question", onCancel = { results += "cancel" })
            }
            onNodeWithText(cancel).assertDoesNotExist()
            onNodeWithText(confirm).performClick()
            mainClock.advanceTimeBy(600)
            onNodeWithText("Question").assertIsDisplayed()
            onNodeWithText(cancel).performClick()
            runOnIdle {
                Dialogs.clear()
                assertEquals(listOf("alert", "cancel"), results)
            }
        } finally {
            runOnIdle { Dialogs.clear() }
        }
    }
}
