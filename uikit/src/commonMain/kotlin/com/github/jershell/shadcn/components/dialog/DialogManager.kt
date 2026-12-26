package com.github.jershell.shadcn.components.dialog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.Dp
import com.github.jershell.shadcn.theme.TwDimensions

/**
 * Declarative description of a dialog shown through [Dialogs] / [DialogHost].
 *
 * The host renders [title], [description], optional [content] and action buttons.
 *
 * @param title Dialog title.
 * @param description Optional secondary message below the title.
 * @param confirmLabel Label of the primary action button; `null` hides the button.
 * @param cancelLabel Label of the secondary action button; `null` hides the button.
 * @param isDestructive Renders the confirm button in the destructive variant.
 * @param dismissOnBackPress Whether Escape/back press dismisses the dialog.
 * @param dismissOnClickOutside Whether clicks on the scrim dismiss the dialog.
 * @param showCloseButton Whether the close (X) button is rendered.
 * @param content Optional custom body rendered between the header and the footer.
 *   The receiver [DialogScope] provides [DialogScope.close].
 * @param scrollContent Set to false for content that handles its own scrolling.
 * @param dismissOnSwipe Applies to nested confirmations presented as sheets.
 * @param onConfirm Called when the confirm button is pressed, before the dialog closes.
 * @param onCancel Called when the dialog is dismissed without confirm (cancel button,
 *   scrim click, Escape/back press, close button).
 */
data class DialogSpec(
    val title: String,
    val description: String? = null,
    val confirmLabel: String? = null,
    val cancelLabel: String? = null,
    val isDestructive: Boolean = false,
    val dismissOnBackPress: Boolean = true,
    val dismissOnClickOutside: Boolean = true,
    val showCloseButton: Boolean = true,
    val content: (@Composable DialogScope.() -> Unit)? = null,
    val onConfirm: (() -> Unit)? = null,
    val onCancel: (() -> Unit)? = null,
    /** When true, unspecified labels resolve to library defaults (see [DialogHost]). */
    val useDefaultLabels: Boolean = false,
    val dismissOnSwipe: Boolean = dismissOnBackPress,
    val maxWidth: Dp = TwDimensions.maxWidthMaxWLg,
    val scrollContent: Boolean = content == null,
)

internal class DialogEntry(
    val id: Long,
    val spec: DialogSpec,
    val isAlert: Boolean = false,
    val isLocal: Boolean = false,
) {
    var child by mutableStateOf<DialogEntry?>(null)
    var exiting by mutableStateOf(false)
        private set

    fun finish(confirmed: Boolean = false) {
        if (exiting) return
        exiting = true
        child?.finish()
        if (confirmed) spec.onConfirm?.invoke() else spec.onCancel?.invoke()
    }
}

/**
 * Independent dialogs wait in FIFO order. Only [showNested] opens a child above
 * the active dialog. Call on the UI thread.
 */
class DialogManager {
    internal val entries = mutableStateListOf<DialogEntry>()
    private var idCounter = 0L

    fun show(spec: DialogSpec): Long = enqueue(spec, isAlert = false)

    internal fun enqueue(spec: DialogSpec, isAlert: Boolean): Long {
        val entry = DialogEntry(++idCounter, spec, isAlert)
        entries += entry
        return entry.id
    }

    internal fun registerForm(spec: DialogSpec): DialogEntry =
        DialogEntry(++idCounter, spec, isLocal = true).also { entries += it }

    private fun activeLayers() = generateSequence(entries.firstOrNull()) { it.child }

    /** Opens above the active dialog. With no parent it becomes a regular dialog. */
    fun showNested(spec: DialogSpec): Long {
        val parent = activeLayers().takeWhile { !it.exiting }.lastOrNull() ?: return show(spec)
        val child = DialogEntry(++idCounter, spec)
        parent.child = child
        return child.id
    }

    /** Closes the dialog and its descendants, or silently removes a waiting dialog. */
    fun close(id: Long) {
        val active = activeLayers().firstOrNull { it.id == id }
        if (active != null) active.finish() else entries.removeAll { it.id == id }
    }

    /** Cancels active dialogs from top to bottom and drops waiting entries. */
    fun clear() {
        val current = entries.firstOrNull()
        entries.clear()
        current?.finish()
    }

    internal fun finalizeRemove(id: Long) {
        val parent = activeLayers().firstOrNull { it.child?.id == id }
        if (parent != null) {
            parent.child = null
        } else {
            val entry = entries.firstOrNull { it.id == id } ?: return
            entries.remove(entry)
            entry.child?.finish()
        }
    }
}

/**
 * Global dialog facade with a [Toast]-style ergonomics, backed by [Dialogs.manager].
 *
 * ```
 * Dialogs.alert("Saved", "Your changes are stored.")
 * Dialogs.confirm(
 *     title = "Delete account",
 *     description = "This action cannot be undone.",
 *     confirmLabel = "Delete",
 *     isDestructive = true,
 *     onConfirm = { deleteAccount() },
 * )
 * ```
 *
 * The default [DialogHost] inside
 * [com.github.jershell.shadcn.containers.ShadcnUI] renders [Dialogs.manager];
 * pass a custom manager to both to keep separate queues.
 */
object Dialogs {

    /**
     * The manager used by the [Dialogs] helpers and the default [DialogHost].
     */
    val manager = DialogManager()

    /**
     * Queues [spec]. See [DialogManager.show] for details.
     */
    fun show(spec: DialogSpec): Long = manager.show(spec)

    /**
     * Queues an informational dialog with a single confirm button.
     */
    fun alert(
        title: String,
        description: String? = null,
        confirmLabel: String? = null,
        onConfirm: (() -> Unit)? = null,
    ): Long = manager.enqueue(
        DialogSpec(
            title = title,
            description = description,
            confirmLabel = confirmLabel,
            onConfirm = onConfirm,
            useDefaultLabels = true,
        ),
        isAlert = true,
    )

    /**
     * Queues a confirmation dialog with confirm and cancel buttons.
     * Set [isDestructive] for destructive confirmations (red confirm button).
     */
    fun confirm(
        title: String,
        description: String? = null,
        confirmLabel: String? = null,
        cancelLabel: String? = null,
        isDestructive: Boolean = false,
        onConfirm: (() -> Unit)? = null,
        onCancel: (() -> Unit)? = null,
    ): Long = manager.show(
        DialogSpec(
            title = title,
            description = description,
            confirmLabel = confirmLabel,
            cancelLabel = cancelLabel,
            isDestructive = isDestructive,
            onConfirm = onConfirm,
            onCancel = onCancel,
            useDefaultLabels = true,
        ),
    )

    /** Opens a confirmation above the active form and keeps its draft mounted. */
    fun confirmNested(
        title: String,
        description: String? = null,
        confirmLabel: String? = null,
        cancelLabel: String? = null,
        isDestructive: Boolean = false,
        onConfirm: (() -> Unit)? = null,
        onCancel: (() -> Unit)? = null,
    ): Long = manager.showNested(
        DialogSpec(
            title = title,
            description = description,
            dismissOnClickOutside = false,
            confirmLabel = confirmLabel,
            cancelLabel = cancelLabel,
            isDestructive = isDestructive,
            onConfirm = onConfirm,
            onCancel = onCancel,
            useDefaultLabels = true,
        ),
    )

    /**
     * Starts the dismiss animation for the dialog with [id].
     */
    fun close(id: Long) = manager.close(id)

    /**
     * Removes every dialog immediately.
     */
    fun clear() = manager.clear()
}
