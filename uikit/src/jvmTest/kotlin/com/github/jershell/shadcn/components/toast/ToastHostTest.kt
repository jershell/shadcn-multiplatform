package com.github.jershell.shadcn.components.toast

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.github.jershell.shadcn.theme.ShadcnTheme
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ToastHostTest {
    @Test
    fun emptyStackPassesTapsBeforeFirstToastAndAfterLastExit() = runComposeUiTest {
        val manager = ToastManager()
        var clicks = 0
        setContent {
            ShadcnTheme {
                Box(Modifier.size(350.dp, 635.dp)) {
                    Box(
                        Modifier.align(Alignment.BottomEnd).padding(48.dp)
                            .size(32.dp).testTag("action").clickable { clicks++ }
                    )
                    ToastHost(manager)
                }
            }
        }
        onNodeWithTag("action").performTouchInput { click() }
        val id = runOnIdle {
            assertEquals(1, clicks)
            manager.add("Saved", durationMillis = 0L)
        }
        onNodeWithText("Saved").assertIsDisplayed()
        runOnIdle { manager.close(id) }
        mainClock.advanceTimeBy(600)
        onNodeWithText("Saved").assertDoesNotExist()
        onNodeWithTag("action").performTouchInput { click() }
        runOnIdle { assertEquals(2, clicks) }
    }
}
