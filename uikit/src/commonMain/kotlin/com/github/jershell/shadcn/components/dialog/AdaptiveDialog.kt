package com.github.jershell.shadcn.components.dialog

import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalWithComputedDefaultOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.github.jershell.shadcn.components.picker.LocalPickerPresentation
import com.github.jershell.shadcn.components.picker.PickerPresentation
import com.github.jershell.shadcn.theme.TwDimensions

enum class DialogPresentation { Center, BottomSheet }

/** Follows the application's picker mode unless overridden for a subtree. */
val LocalDialogPresentation = compositionLocalWithComputedDefaultOf {
    if (LocalPickerPresentation.currentValue is PickerPresentation.BottomSheet) {
        DialogPresentation.BottomSheet
    } else {
        DialogPresentation.Center
    }
}

data class DialogDismissPolicy(
    val showCloseButton: Boolean = true,
    val dismissOnBackPress: Boolean = true,
    val dismissOnClickOutside: Boolean = false,
    val dismissOnSwipe: Boolean = true,
) {
    companion object {
        val Locked = DialogDismissPolicy(
            showCloseButton = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            dismissOnSwipe = false,
        )
    }
}

/**
 * A controlled form in the same queue as [Dialogs]. Remove it from composition or
 * set [open] to false in [onDismissRequest]. Keep editable state in the caller.
 * [actions] wrap and stay above the keyboard. Set [scrollContent] to false for
 * a lazy list or another body that owns its scroll. [maxWidth] applies to centered dialogs.
 * Use [Dialogs.confirmNested] to ask a question without disposing the form.
 */
@Composable
fun AdaptiveDialog(
    title: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    open: Boolean = true,
    description: String? = null,
    presentation: DialogPresentation = LocalDialogPresentation.current,
    dismissPolicy: DialogDismissPolicy = DialogDismissPolicy(),
    maxWidth: Dp = TwDimensions.maxWidthMaxWLg,
    contentPadding: Dp = defaultDialogPadding(presentation),
    scrollContent: Boolean = true,
    manager: DialogManager = Dialogs.manager,
    actions: (@Composable FlowRowScope.() -> Unit)? = null,
    content: @Composable DialogScope.() -> Unit,
) {
    if (!open) return
    val currentDismiss by rememberUpdatedState(onDismissRequest)
    var entry by remember(manager) { mutableStateOf<DialogEntry?>(null) }
    DisposableEffect(manager) {
        val form = manager.registerForm(DialogSpec(title, onCancel = { currentDismiss() }))
        entry = form
        onDispose { manager.finalizeRemove(form.id) }
    }
    val form = entry ?: return
    if (manager.entries.firstOrNull() !== form) return
    DialogLayer(manager, form, presentation) { active ->
        DialogSurface(
            open = !form.exiting,
            title = title,
            description = description,
            onDismissRequest = { if (!form.exiting && form.child == null) currentDismiss() },
            presentation = presentation,
            dismissPolicy = dismissPolicy.copy(dismissOnBackPress = active && dismissPolicy.dismissOnBackPress),
            modifier = modifier,
            maxWidth = maxWidth,
            contentPadding = contentPadding,
            scrollContent = scrollContent,
            actions = actions,
            content = content,
        )
    }
}

internal fun defaultDialogPadding(presentation: DialogPresentation): Dp =
    if (presentation == DialogPresentation.BottomSheet) TwDimensions.paddingPxToken4 else TwDimensions.paddingPxToken6
