package com.github.jershell.shadcn.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import com.composables.icons.lucide.Copy
import com.composables.icons.lucide.Lucide
import com.github.jershell.shadcn.components.toast.Toast
import com.github.jershell.shadcn.containers.ShadcnUI
import com.github.jershell.shadcn.theme.Mode
import com.github.jershell.shadcn.ui.components.demo.CodeUsage
import com.github.jershell.shadcn.ui.containers.root.ComponentSidebar
import com.github.jershell.shadcn.ui.containers.root.matchingComponents
import com.github.jershell.shadcn.ui.icons.IconEntry
import com.github.jershell.shadcn.ui.navigation.Component
import com.github.jershell.shadcn.ui.navigation.ComponentEntry
import com.github.jershell.shadcn.ui.navigation.ComponentId
import com.github.jershell.shadcn.ui.navigation.Overview
import com.github.jershell.shadcn.ui.screens.IconView
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class DemoComponentsTest {
    @Test
    fun searchMatchesCodeIdAndDisplayNameButIgnoresDescription() {
        val key = ComponentId("DatePicker")
        val entries = mapOf(key to ComponentEntry("Выбор даты", "Calendar"))
        assertEquals(entries, entries.matchingComponents("  DA te  Picker  "))
        assertEquals(entries, entries.matchingComponents("вЫбОрДа"))
        assertEquals(entries, entries.matchingComponents("    "))
        assertEquals(emptyMap(), entries.matchingComponents("Calendar"))
    }

    @Test
    fun searchFiltersOnlyComponentsAndSupportsNavigationAndClear() = runComposeUiTest {
        var route: NavKey = Overview
        setContent {
            ShadcnUI {
                ComponentSidebar(currentScreen = route, compact = false, onNavigate = { route = it })
            }
        }
        val search = onNode(hasSetTextAction())
        search.performTextInput("TrEEt able")
        onNodeWithText("Table").assertDoesNotExist()
        onNodeWithText("Overview").assertIsDisplayed()
        onNodeWithText("Icons").assertIsDisplayed()
        onNodeWithText("Tree Table").assertIsDisplayed().performClick()
        runOnIdle { assertEquals(Component(ComponentId("Tree Table")), route) }
        search.performTextReplacement("no match here")
        onNodeWithText("No components found").assertIsDisplayed()
        onNodeWithContentDescription("Clear search").performClick()
        onNodeWithText("Table").assertExists()
        search.performTextInput("xyz")
        search.performKeyInput { pressKey(Key.Escape) }
        onNodeWithText("Tree Table").assertExists()
    }

    @Test
    fun clickingIconConfirmsTheCopiedNameAndDismissesToast() = runComposeUiTest {
        val copies = mutableListOf<String>()
        setContent {
            WithClipboard(copies) {
                IconView(IconEntry("Copy", "copy") { Lucide.Copy }, copyPrefix = "Lucide")
            }
        }
        try {
            onNodeWithText("Copied to clipboard").assertDoesNotExist()
            onNodeWithText("Copy").performTouchInput { click() }
            runOnIdle { assertEquals(listOf("Lucide.Copy"), copies) }
            onNodeWithText("Copied to clipboard").assertIsDisplayed()
            onNodeWithText("Lucide.Copy").assertIsDisplayed()
            mainClock.advanceTimeBy(3000)
            onNodeWithText("Copied to clipboard").assertDoesNotExist()
        } finally {
            runOnIdle { Toast.clear() }
        }
    }

    @Test
    fun codeUsageHighlightsKotlinAndRecolorsTheSameSnippetOnThemeChange() = runComposeUiTest {
        val mode = mutableStateOf(Mode.Light)
        val snippet = "val message = \"Hello\"\nval size = 42"
        setContent {
            ShadcnUI(mode = mode.value) {
                CodeUsage("```kotlin\n$snippet\n```")
            }
        }
        fun palette(): Set<Color> = onAllNodesWithText(snippet, useUnmergedTree = true)
            .fetchSemanticsNodes().singleOrNull()
            ?.config?.get(SemanticsProperties.Text)?.single()?.spanStyles.orEmpty()
            .map { it.item.color }.filter { it != Color.Unspecified }.toSet()

        waitUntil(timeoutMillis = 5000) { palette().size >= 2 }
        val light = palette()
        runOnIdle { mode.value = Mode.Dark }
        waitUntil(timeoutMillis = 5000) { palette().let { it.size >= 2 && it != light } }
        onNodeWithText(snippet).assertIsDisplayed()
    }

    @Test
    fun eachMarkdownBlockCopiesItsOwnCodeWithoutProseOrFences() = runComposeUiTest {
        val copies = mutableListOf<String>()
        val first = "Button(onClick = {}) {\n    ButtonText(\"A very long line to scroll past the right edge\")\n}"
        val second = "val count = 2"
        val markdown = "First example\n\n```kotlin\n$first\n```\n\nSecond example\n\n```kotlin\n$second\n```"
        setContent {
            WithClipboard(copies) {
                Box(Modifier.width(280.dp)) { CodeUsage(markdown) }
            }
        }
        val buttons = onAllNodesWithContentDescription("Copy code")
        waitUntil(timeoutMillis = 5000) { buttons.fetchSemanticsNodes().size == 2 }
        onNodeWithText("Usage:").assertIsDisplayed()
        onNodeWithText("First example").assertIsDisplayed()
        onNodeWithText("Second example").assertIsDisplayed()
        val copyBounds = buttons[0].fetchSemanticsNode().boundsInRoot
        val code = onNodeWithText(first, useUnmergedTree = true)
        val start = code.getUnclippedBoundsInRoot().left
        code.performTouchInput { swipeLeft() }
        assertTrue(code.getUnclippedBoundsInRoot().left < start)
        assertEquals(copyBounds, buttons[0].fetchSemanticsNode().boundsInRoot)
        buttons[1].assertIsDisplayed().performTouchInput { click() }
        buttons[0].assertIsDisplayed().performTouchInput { click() }
        runOnIdle { assertEquals(listOf(second, first), copies) }
    }
}

@Composable
private fun WithClipboard(copies: MutableList<String>, content: @Composable () -> Unit) {
    val clipboard = object : ClipboardManager by LocalClipboardManager.current {
        override fun setText(annotatedString: AnnotatedString) {
            copies += annotatedString.text
        }
    }
    CompositionLocalProvider(LocalClipboardManager provides clipboard) {
        ShadcnUI { content() }
    }
}
