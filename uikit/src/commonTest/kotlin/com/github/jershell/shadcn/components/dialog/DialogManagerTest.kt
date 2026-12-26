package com.github.jershell.shadcn.components.dialog

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DialogManagerTest {
    @Test
    fun followUpQuestionFromConfirmationRemainsAboveParent() {
        val manager = DialogManager()
        manager.show(DialogSpec("Form"))
        manager.show(DialogSpec("Waiting"))
        val first = manager.showNested(DialogSpec("First", onConfirm = {
            manager.showNested(DialogSpec("Second"))
        }))
        val parent = manager.entries.first()
        parent.child!!.finish(confirmed = true)
        manager.finalizeRemove(first)
        assertEquals("Second", parent.child?.spec?.title)
        assertEquals(listOf("Form", "Waiting"), manager.entries.map { it.spec.title })
    }

    @Test
    fun nestedConfirmationLeavesNextIndependentMessageWaiting() {
        val manager = DialogManager()
        val results = mutableListOf<String>()
        manager.show(DialogSpec("Order", onCancel = { results += "order" }))
        manager.show(DialogSpec("Queued"))
        val parent = manager.entries.first()
        val child = manager.showNested(DialogSpec("Cancel?", onCancel = { results += "cancel" }))
        assertEquals("Cancel?", parent.child?.spec?.title)
        manager.close(child)
        manager.close(child)
        manager.finalizeRemove(child)
        assertEquals(null, parent.child)
        assertEquals(listOf("Order", "Queued"), manager.entries.map { it.spec.title })
        assertEquals(listOf("cancel"), results)
    }

    @Test
    fun clearCancelsOnlyOpenLayersFromTheTopAndPreservesNewMessages() {
        val manager = DialogManager()
        val results = mutableListOf<String>()
        manager.show(DialogSpec("Form", onCancel = { results += "form" }))
        manager.show(DialogSpec("Queued", onCancel = { results += "queued" }))
        manager.showNested(DialogSpec("Child", onCancel = {
            results += "child"
            manager.show(DialogSpec("New"))
        }))
        manager.showNested(DialogSpec("Grandchild", onCancel = { results += "grandchild" }))
        manager.clear()
        assertEquals(listOf("grandchild", "child", "form"), results)
        assertEquals("New", manager.entries.single().spec.title)
    }

    @Test
    fun closingParentFromConfirmationDoesNotCancelTheConfirmedChild() {
        val manager = DialogManager()
        val results = mutableListOf<String>()
        val id = manager.show(DialogSpec("Order", onCancel = { results += "closed" }))
        manager.showNested(DialogSpec("Cancel?", onConfirm = {
            results += "confirmed"
            manager.close(id)
        }, onCancel = { results += "cancelled" }))
        manager.entries.first().child!!.finish(confirmed = true)
        manager.clear()
        assertEquals(listOf("confirmed", "closed"), results)
    }

    @Test
    fun confirmingAndClearingDuringExitHasOnlyOneResult() {
        val manager = DialogManager()
        val results = mutableListOf<String>()
        manager.show(
            DialogSpec(
                title = "Confirm",
                onConfirm = {
                    results += "confirmed"
                    manager.clear()
                },
                onCancel = { results += "cancelled" },
            )
        )
        val dialog = manager.entries.first()
        dialog.finish(confirmed = true)
        dialog.finish(confirmed = true)
        dialog.finish()
        assertEquals(listOf("confirmed"), results)
        assertTrue(manager.entries.isEmpty())
    }

    @Test
    fun closingTwiceThenClearingSkipsTheWaitingDialog() {
        val manager = DialogManager()
        val cancelled = mutableListOf<String>()
        val id = manager.show(DialogSpec("First", onCancel = { cancelled += "First" }))
        manager.show(DialogSpec("Second", onCancel = { cancelled += "Second" }))
        manager.close(id)
        manager.close(id)
        manager.clear()
        assertEquals(listOf("First"), cancelled)
        assertTrue(manager.entries.isEmpty())
    }

    @Test
    fun clearLetsTheCancelCallbackOpenAnotherDialog() {
        val manager = DialogManager()
        manager.show(DialogSpec("First", onCancel = { manager.show(DialogSpec("New")) }))
        manager.show(DialogSpec("Queued"))
        manager.clear()
        assertEquals("New", manager.entries.single().spec.title)
    }
}
