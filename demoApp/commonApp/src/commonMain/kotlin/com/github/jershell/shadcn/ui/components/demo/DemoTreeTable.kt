package com.github.jershell.shadcn.ui.components.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.composables.icons.lucide.Check
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.X
import com.composeunstyled.theme.Theme
import com.github.jershell.shadcn.components.button.Button
import com.github.jershell.shadcn.components.button.ButtonIcon
import com.github.jershell.shadcn.components.button.ButtonSize
import com.github.jershell.shadcn.components.button.ButtonText
import com.github.jershell.shadcn.components.button.ButtonVariant
import com.github.jershell.shadcn.components.checkbox.Checkbox
import com.github.jershell.shadcn.components.input.Input
import com.github.jershell.shadcn.components.table.DataTableColumn
import com.github.jershell.shadcn.components.table.TableConfig
import com.github.jershell.shadcn.components.table.TableDropPosition
import com.github.jershell.shadcn.components.table.TableRowDragHandle
import com.github.jershell.shadcn.components.treetable.TreeChildrenState
import com.github.jershell.shadcn.components.treetable.TreeTable
import com.github.jershell.shadcn.components.treetable.TreeTableSelection
import com.github.jershell.shadcn.components.typography.Muted
import com.github.jershell.shadcn.components.typography.Small
import com.github.jershell.shadcn.demoapp.generated.resources.*
import com.github.jershell.shadcn.theme.BaseTokens
import com.github.jershell.shadcn.theme.ColorProps
import com.github.jershell.shadcn.theme.ColorTokens
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

private const val Root = 0
private const val Desserts = 6

private data class Entry(val id: Int, val name: String, val price: Int? = null)

@Composable
fun DemoTreeTable() {
    val items = listOf(
        Entry(1, stringResource(Res.string.tree_drinks)),
        Entry(2, stringResource(Res.string.tree_coffee)),
        Entry(3, stringResource(Res.string.tree_espresso), 3),
        Entry(4, stringResource(Res.string.tree_cappuccino), 5),
        Entry(5, stringResource(Res.string.tree_tea), 4),
        Entry(Desserts, stringResource(Res.string.tree_desserts)),
        Entry(7, stringResource(Res.string.tree_tart), 6),
        Entry(8, stringResource(Res.string.tree_cookie), 2),
    ).associateBy { it.id }
    var order by remember {
        mutableStateOf(mapOf(Root to listOf(1, Desserts), 1 to listOf(2, 5), 2 to listOf(3, 4), Desserts to listOf(7, 8)))
    }
    var expanded by remember { mutableStateOf(setOf(1, 2)) }
    var checked by remember { mutableStateOf(emptySet<Int>()) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var editing by remember { mutableStateOf<Int?>(null) }
    var prices by remember { mutableStateOf(emptyMap<Int, Int>()) }
    var dessertsLoaded by remember { mutableStateOf(false) }
    var dessertsState by remember { mutableStateOf<TreeChildrenState>(TreeChildrenState.Ready) }
    val scope = rememberCoroutineScope()

    fun loadDesserts(fail: Boolean) {
        if (dessertsState == TreeChildrenState.Loading) return
        dessertsLoaded = false
        dessertsState = TreeChildrenState.Loading
        scope.launch {
            delay(1000)
            dessertsLoaded = !fail
            dessertsState = if (fail) TreeChildrenState.Failed { loadDesserts(false) } else TreeChildrenState.Ready
        }
    }

    fun expand(keys: Set<Int>) {
        expanded = keys
        if (Desserts in keys && !dessertsLoaded && dessertsState == TreeChildrenState.Ready) loadDesserts(false)
    }

    val selection = remember(order, checked) {
        TreeTableSelection(order.getValue(Root), checked) { order[it].orEmpty() }
    }
    val allGroups = order.keys - Root
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(BaseTokens.token8),
        verticalArrangement = Arrangement.spacedBy(BaseTokens.token8),
    ) {
        Button(
            onClick = { expand(allGroups) },
            variant = ButtonVariant.Outline,
            size = ButtonSize.Sm,
        ) { ButtonText(stringResource(Res.string.tree_expand_all)) }
        Button(
            onClick = { expand(emptySet()) },
            variant = ButtonVariant.Outline,
            size = ButtonSize.Sm,
        ) { ButtonText(stringResource(Res.string.tree_collapse_all)) }
        Button(
            onClick = {
                expanded = allGroups
                loadDesserts(true)
            },
            enabled = dessertsState != TreeChildrenState.Loading,
            variant = ButtonVariant.Outline,
            size = ButtonSize.Sm,
        ) { ButtonText(stringResource(Res.string.tree_simulate_failure)) }
    }

    val colors = Theme[ColorProps]
    TreeTable(
        roots = order.getValue(Root).map(items::getValue),
        columns = listOf(
            DataTableColumn("check", "", BaseTokens.token56, alignment = Alignment.Center),
            DataTableColumn("name", stringResource(Res.string.tree_name), BaseTokens.token256, weight = 1f) { it.name },
            DataTableColumn("price", stringResource(Res.string.tree_price), BaseTokens.token192),
        ),
        nodeKey = Entry::id,
        children = { row ->
            if (row.id == Desserts && !dessertsLoaded) emptyList()
            else order[row.id].orEmpty().map(items::getValue)
        },
        isExpandable = { it.id in allGroups },
        childrenState = { if (it.id == Desserts) dessertsState else TreeChildrenState.Ready },
        expandedKeys = expanded,
        onExpandedKeysChange = ::expand,
        treeColumnKey = "name",
        config = TableConfig(
            rowHoverBackground = colors[ColorTokens.muted].copy(alpha = 0.5f),
            reorderRows = true,
            rowDragHandle = TableRowDragHandle.Row,
        ),
        onRowClick = { selected = it.id },
        onCellClick = { column, row ->
            val edit = column.key == "price" && row.price != null
            if (edit) editing = row.id
            edit || column.key == "check"
        },
        headerContent = { column ->
            if (column.key == "check") {
                Checkbox(
                    state = selection.state,
                    onClick = { checked = selection.toggleAll() },
                    accessibilityLabel = stringResource(Res.string.tree_select_all),
                )
            } else {
                Small(column.header)
            }
        },
        cellContent = { column, row ->
            when (column.key) {
                "check" -> Checkbox(
                    state = selection.stateOf(row.id),
                    onClick = { checked = selection.toggle(row.id) },
                    accessibilityLabel = row.name,
                )
                "name" -> Small(row.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                "price" -> if (row.price != null) {
                    val price = prices[row.id] ?: row.price
                    if (editing == row.id) {
                        key(row.id) {
                            EditPrice(price) { value ->
                                if (value != null) prices = prices + (row.id to value)
                                editing = null
                            }
                        }
                    } else {
                        Small(price.toString(), color = colors[ColorTokens.primary])
                    }
                }
            }
        },
        canDrop = { _, target, position ->
            position != TableDropPosition.Inside || target.id != Desserts || dessertsState == TreeChildrenState.Ready
        },
        onNodeDrop = { source, target, position ->
            order = order.move(source.id, target.id, position)
            if (position == TableDropPosition.Inside) expand(expanded + target.id)
        },
        rowBackground = { row ->
            when {
                row.id == selected -> colors[ColorTokens.accent]
                row.id in allGroups -> colors[ColorTokens.muted]
                else -> colors[ColorTokens.background]
            }
        },
    )
    selected?.let { Muted(stringResource(Res.string.demo_selected_value, items.getValue(it).name)) }
    CodeUsage(
        markdown = """
            ```kotlin
            import androidx.compose.runtime.*
            import androidx.compose.ui.Alignment
            import com.github.jershell.shadcn.components.checkbox.Checkbox
            import com.github.jershell.shadcn.components.table.DataTableColumn
            import com.github.jershell.shadcn.components.treetable.TreeTable
            import com.github.jershell.shadcn.components.treetable.TreeTableSelection
            import com.github.jershell.shadcn.components.typography.Small
            import com.github.jershell.shadcn.theme.BaseTokens

            @Composable
            fun MenuTree() {
                val names = mapOf(
                    1 to "Drinks", 2 to "Coffee", 3 to "Espresso",
                    4 to "Cappuccino", 5 to "Tea", 6 to "Desserts", 7 to "Tart",
                )
                val roots = listOf(1, 6)
                val children = mapOf(1 to listOf(2, 5), 2 to listOf(3, 4), 6 to listOf(7))
                var expanded by remember { mutableStateOf(setOf(1, 2)) }
                var checked by remember { mutableStateOf(emptySet<Int>()) }
                val selection = remember(roots, children, checked) {
                    TreeTableSelection(roots, checked) { children[it].orEmpty() }
                }

                TreeTable(
                    roots = roots,
                    nodeKey = { it },
                    children = { children[it].orEmpty() },
                    expandedKeys = expanded,
                    onExpandedKeysChange = { expanded = it },
                    treeColumnKey = "name",
                    columns = listOf(
                        DataTableColumn("check", "", BaseTokens.token56, alignment = Alignment.Center),
                        DataTableColumn("name", "Name", weight = 1f) { names.getValue(it) },
                    ),
                    headerContent = { column ->
                        if (column.key == "check") {
                            Checkbox(
                                state = selection.state,
                                onClick = { checked = selection.toggleAll() },
                                accessibilityLabel = "Select all",
                            )
                        } else Small(column.header)
                    },
                    cellContent = { column, id ->
                        if (column.key == "check") {
                            Checkbox(
                                state = selection.stateOf(id),
                                onClick = { checked = selection.toggle(id) },
                                accessibilityLabel = names.getValue(id),
                            )
                        } else Small(names.getValue(id))
                    },
                )
            }
            ```
        """,
    )
}

private fun Map<Int, List<Int>>.move(source: Int, target: Int, position: TableDropPosition): Map<Int, List<Int>> {
    val parent = if (position == TableDropPosition.Inside) target else entries.first { target in it.value }.key
    val updated = mapValues { (_, children) -> children - source }
    val siblings = updated.getValue(parent).toMutableList()
    val index = when (position) {
        TableDropPosition.Inside -> siblings.size
        TableDropPosition.Before -> siblings.indexOf(target)
        TableDropPosition.After -> siblings.indexOf(target) + 1
    }
    siblings.add(index, source)
    return updated + (parent to siblings)
}

@Composable
private fun EditPrice(price: Int, onFinish: (Int?) -> Unit) {
    val state = rememberTextFieldState(price.toString())
    val value = state.text.toString().toIntOrNull()?.takeIf { it >= 0 }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Input(state, modifier = Modifier.weight(1f), isInvalid = value == null)
        Button(
            onClick = { onFinish(value) },
            enabled = value != null,
            variant = ButtonVariant.Ghost,
            size = ButtonSize.IconSm,
        ) { ButtonIcon(Lucide.Check, stringResource(Res.string.overview_apply)) }
        Button(
            onClick = { onFinish(null) },
            variant = ButtonVariant.Ghost,
            size = ButtonSize.IconSm,
        ) { ButtonIcon(Lucide.X, stringResource(Res.string.overview_cancel)) }
    }
}
