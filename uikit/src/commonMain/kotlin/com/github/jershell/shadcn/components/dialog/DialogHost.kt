package com.github.jershell.shadcn.components.dialog

import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import com.github.jershell.shadcn.components.button.Button
import com.github.jershell.shadcn.components.button.ButtonText
import com.github.jershell.shadcn.components.button.ButtonVariant
import com.github.jershell.shadcn.generated.resources.Res
import com.github.jershell.shadcn.generated.resources.dialog_cancel
import com.github.jershell.shadcn.generated.resources.dialog_confirm
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

/**
 * Render once inside ModalHost. [com.github.jershell.shadcn.containers.ShadcnUI]
 * already hosts [Dialogs.manager]. Local forms render at their call site.
 */
@Composable
fun DialogHost(manager: DialogManager = Dialogs.manager) {
    val current = manager.entries.firstOrNull() ?: return
    if (!current.isLocal) HostedDialog(manager, current, DialogPresentation.Center)
}

@Composable
private fun HostedDialog(manager: DialogManager, entry: DialogEntry, presentation: DialogPresentation) {
    val spec = entry.spec
    DialogLayer(manager, entry, presentation) { active ->
        val confirm = spec.confirmLabel ?: if (spec.useDefaultLabels) stringResource(Res.string.dialog_confirm) else null
        val cancel = spec.cancelLabel ?: if (spec.useDefaultLabels && !entry.isAlert) {
            stringResource(Res.string.dialog_cancel)
        } else null
        val buttons: (@Composable FlowRowScope.() -> Unit)? = if (cancel == null && confirm == null) null else {
            {
                if (cancel != null) {
                    Button(onClick = { entry.finish() }, enabled = active, variant = ButtonVariant.Outline) {
                        ButtonText(cancel)
                    }
                }
                if (confirm != null) {
                    Button(
                        onClick = { entry.finish(confirmed = true) },
                        enabled = active,
                        variant = if (spec.isDestructive) ButtonVariant.Destructive else ButtonVariant.Default,
                    ) { ButtonText(confirm) }
                }
            }
        }
        DialogSurface(
            open = !entry.exiting,
            title = spec.title,
            description = spec.description,
            onDismissRequest = { if (active) entry.finish() },
            presentation = presentation,
            dismissPolicy = DialogDismissPolicy(
                showCloseButton = spec.showCloseButton,
                dismissOnBackPress = active && spec.dismissOnBackPress,
                dismissOnClickOutside = spec.dismissOnClickOutside,
                dismissOnSwipe = spec.dismissOnSwipe,
            ),
            modifier = Modifier,
            maxWidth = spec.maxWidth,
            contentPadding = defaultDialogPadding(presentation),
            scrollContent = spec.scrollContent,
            actions = buttons,
            content = spec.content,
        )
    }
}

@Composable
internal fun DialogLayer(
    manager: DialogManager,
    entry: DialogEntry,
    presentation: DialogPresentation,
    content: @Composable (active: Boolean) -> Unit,
) {
    key(entry) {
        content(entry.child == null && !entry.exiting)
        entry.child?.let { HostedDialog(manager, it, presentation) }
        if (entry.exiting) {
            LaunchedEffect(entry) {
                delay(DialogAnimMillis + 50L)
                manager.finalizeRemove(entry.id)
            }
        }
    }
}
