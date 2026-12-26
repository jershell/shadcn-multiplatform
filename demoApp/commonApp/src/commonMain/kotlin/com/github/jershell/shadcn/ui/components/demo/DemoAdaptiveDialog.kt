package com.github.jershell.shadcn.ui.components.demo

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.github.jershell.shadcn.components.button.Button
import com.github.jershell.shadcn.components.button.ButtonText
import com.github.jershell.shadcn.components.button.ButtonVariant
import com.github.jershell.shadcn.components.dialog.AdaptiveDialog
import com.github.jershell.shadcn.components.dialog.Dialogs
import com.github.jershell.shadcn.components.field.Field
import com.github.jershell.shadcn.components.input.Input
import com.github.jershell.shadcn.components.select.Select
import com.github.jershell.shadcn.demoapp.generated.resources.*
import org.jetbrains.compose.resources.stringResource

private enum class Fulfillment { Pickup, Delivery }

@Composable
internal fun DemoAdaptiveDialog() {
    var open by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var method by remember { mutableStateOf(Fulfillment.Pickup) }
    var note by remember { mutableStateOf("") }
    val edit = stringResource(Res.string.dialog_edit_order)
    val cancel = stringResource(Res.string.dialog_cancel_order)
    val question = stringResource(Res.string.dialog_cancel_order_question)
    val stay = stringResource(Res.string.dialog_keep_editing)
    val discard = stringResource(Res.string.dialog_discard)
    val discardQuestion = stringResource(Res.string.dialog_discard_question)
    val saved = stringResource(Res.string.dialog_saved)

    PickerDemo {
        Button(onClick = { open = true }) { ButtonText(edit) }
        if (open) {
            val customer = rememberTextFieldState(name)
            val comment = rememberTextFieldState(note)
            var fulfillment by remember { mutableStateOf(method) }
            AdaptiveDialog(
                title = edit,
                onDismissRequest = {
                    if (customer.text.toString() == name && comment.text.toString() == note && fulfillment == method) {
                        open = false
                    } else {
                        Dialogs.confirmNested(
                            title = discardQuestion,
                            confirmLabel = discard,
                            cancelLabel = stay,
                            isDestructive = true,
                            onConfirm = { open = false },
                        )
                    }
                },
                actions = {
                    Button(
                        variant = ButtonVariant.Outline,
                        onClick = {
                            Dialogs.confirmNested(
                                title = question,
                                confirmLabel = cancel,
                                cancelLabel = stay,
                                isDestructive = true,
                                onConfirm = { open = false },
                            )
                        },
                    ) { ButtonText(cancel) }
                    Button(
                        onClick = {
                            name = customer.text.toString()
                            note = comment.text.toString()
                            method = fulfillment
                            Dialogs.alert(saved)
                            open = false
                        },
                    ) { ButtonText(stringResource(Res.string.dialog_save_changes)) }
                },
            ) {
                Field(label = stringResource(Res.string.table_customer)) { Input(customer) }
                Field(label = stringResource(Res.string.dialog_fulfillment)) {
                    Select(
                        items = Fulfillment.entries,
                        selected = fulfillment,
                        onSelectedChange = { fulfillment = it },
                        itemKey = { it },
                        itemLabel = {
                            stringResource(
                                when (it) {
                                    Fulfillment.Pickup -> Res.string.dialog_pickup
                                    Fulfillment.Delivery -> Res.string.dialog_delivery
                                },
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        matchTriggerWidth = true,
                    )
                }
                Field(label = stringResource(Res.string.alert_note)) { Input(comment) }
            }
        }
    }

    CodeUsage(
        markdown = """
            ```kotlin
            import androidx.compose.foundation.text.input.rememberTextFieldState
            import androidx.compose.runtime.*
            import com.github.jershell.shadcn.components.button.Button
            import com.github.jershell.shadcn.components.button.ButtonText
            import com.github.jershell.shadcn.components.dialog.AdaptiveDialog
            import com.github.jershell.shadcn.components.dialog.Dialogs
            import com.github.jershell.shadcn.components.input.Input

            @Composable
            fun EditCustomer() {
                var name by remember { mutableStateOf("Jane") }
                var open by remember { mutableStateOf(false) }
                Button(onClick = { open = true }) { ButtonText(name) }

                if (open) {
                    val draft = rememberTextFieldState(name)
                    AdaptiveDialog(
                        title = "Edit customer",
                        onDismissRequest = {
                            if (draft.text.toString() == name) {
                                open = false
                            } else {
                                Dialogs.confirmNested(
                                    title = "Discard changes?",
                                    confirmLabel = "Discard",
                                    cancelLabel = "Keep editing",
                                    isDestructive = true,
                                    onConfirm = { open = false },
                                )
                            }
                        },
                        actions = {
                            Button(onClick = {
                                name = draft.text.toString()
                                open = false
                            }) { ButtonText("Save") }
                        },
                    ) {
                        Input(draft, placeholder = "Customer name")
                    }
                }
            }
            ```
        """,
    )
}
