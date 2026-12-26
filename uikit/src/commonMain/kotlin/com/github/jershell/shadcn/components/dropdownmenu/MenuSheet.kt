package com.github.jershell.shadcn.components.dropdownmenu

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.composables.icons.lucide.ChevronLeft
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.X
import com.composeunstyled.DropdownMenuScope
import com.composeunstyled.EscapeHandler
import com.composeunstyled.PortalHost
import com.github.jershell.shadcn.components.button.*
import com.github.jershell.shadcn.components.drawer.DragHandle
import com.github.jershell.shadcn.components.drawer.ModalSheet
import com.github.jershell.shadcn.components.picker.LocalPickerPresentation
import com.github.jershell.shadcn.components.picker.PickerPresentation
import com.github.jershell.shadcn.generated.resources.*
import com.github.jershell.shadcn.theme.BaseTokens
import com.github.jershell.shadcn.theme.TwDimensions
import org.jetbrains.compose.resources.stringResource

/** Menu defaults inherit the picker mode and its dismissal policy. */
val LocalMenuPresentation = compositionLocalWithComputedDefaultOf { LocalPickerPresentation.currentValue }

internal object SheetMenuScope : DropdownMenuScope

internal class MenuPage(val back: (() -> Unit)?, val content: @Composable () -> Unit) {
    var child by mutableStateOf<MenuPage?>(null)
}

internal val LocalMenuPage = compositionLocalOf<MenuPage?> { null }

@Composable
internal fun SubmenuPage(
    parent: MenuPage,
    onExpandedChange: (Boolean) -> Unit,
    content: @Composable DropdownMenuEntryScope.() -> Unit,
) {
    val update by rememberUpdatedState(onExpandedChange)
    val entries by rememberUpdatedState(content)
    val page = remember { MenuPage(back = { update(false) }) { entries(DropdownMenuEntryScopeInstance) } }
    DisposableEffect(parent, page) {
        parent.child = page
        onDispose { if (parent.child === page) parent.child = null }
    }
}

@Composable
internal fun MenuSheet(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    presentation: PickerPresentation.BottomSheet,
    sheetHeader: (@Composable () -> Unit)?,
    content: @Composable DropdownMenuScope.() -> Unit,
) {
    val currentContent by rememberUpdatedState(content)
    val header by rememberUpdatedState(sheetHeader)
    val root = remember {
        MenuPage(back = null) {
            header?.invoke()
            currentContent(SheetMenuScope)
        }
    }
    val pages = generateSequence(root) { it.child }.toList()
    val back = pages.last().back
    val close = {
        if (expanded) {
            pages.asReversed().forEach { it.back?.invoke() }
            onExpandedChange(false)
        }
    }
    ModalSheet(
        open = expanded,
        onDismiss = close,
        controlled = true,
        draggable = presentation.dismissOnSwipe,
        dismissOnClickOutside = presentation.dismissOnClickOutside,
        dismissOnBackPress = presentation.dismissOnBackPress && back == null,
        offsetForIme = true,
        modifier = Modifier.safeDrawingPadding().onKeyEvent { event ->
            if (presentation.dismissOnBackPress && event.type == KeyEventType.KeyDown &&
                (event.key == Key.Escape || event.key == Key.Back)
            ) {
                (back ?: close)()
                true
            } else false
        },
    ) {
        if (back != null && presentation.dismissOnBackPress) EscapeHandler(back)
        PortalHost {
            Column(Modifier.fillMaxWidth().padding(horizontal = TwDimensions.paddingPxToken3)) {
                MenuSheetHeader(presentation, back, close)
                Box(Modifier.fillMaxWidth().weight(1f, fill = false)) {
                    for (page in pages) key(page) {
                        CompositionLocalProvider(LocalMenuPage provides page, LocalDropdownMenuClose provides close) {
                            // Keep parent state and scroll position without laying out hidden rows.
                            val visibility = if (page === pages.last()) Modifier else {
                                Modifier.clearAndSetSemantics {}.layout { _, _ -> layout(0, 0) {} }
                            }
                            Column(
                                visibility.fillMaxWidth().verticalScroll(rememberScrollState())
                                    .padding(bottom = TwDimensions.paddingPxToken3),
                            ) { page.content() }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuSheetHeader(
    presentation: PickerPresentation.BottomSheet,
    back: (() -> Unit)?,
    close: () -> Unit,
) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        if (back != null) {
            Button(
                onClick = back,
                modifier = Modifier.heightIn(min = BaseTokens.token48),
                variant = ButtonVariant.Ghost,
            ) {
                ButtonIcon(Lucide.ChevronLeft, contentDescription = null)
                ButtonText(stringResource(Res.string.menu_back))
            }
        }
        Box(Modifier.weight(1f)) {
            if (presentation.dismissOnSwipe) DragHandle()
        }
        if (presentation.showCloseButton) {
            Button(
                onClick = close,
                modifier = Modifier.size(BaseTokens.token48),
                size = ButtonSize.Icon,
                variant = ButtonVariant.Ghost,
            ) {
                ButtonIcon(Lucide.X, stringResource(Res.string.drawer_close))
            }
        } else if (!presentation.canDismiss) {
            Button(onClick = close) {
                ButtonText(stringResource(Res.string.picker_done))
            }
        }
    }
}
