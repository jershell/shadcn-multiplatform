package com.github.jershell.shadcn.ui.components.demo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.github.jershell.shadcn.components.select.MultiSelect
import com.github.jershell.shadcn.components.select.Select
import com.github.jershell.shadcn.components.select.SelectItem
import com.github.jershell.shadcn.components.select.SelectItemIndicator
import com.github.jershell.shadcn.components.select.SelectItemText
import com.github.jershell.shadcn.components.typography.H4
import com.github.jershell.shadcn.demoapp.generated.resources.Res
import com.github.jershell.shadcn.demoapp.generated.resources.select_apple
import com.github.jershell.shadcn.demoapp.generated.resources.select_banana
import com.github.jershell.shadcn.demoapp.generated.resources.select_custom_item_content
import com.github.jershell.shadcn.demoapp.generated.resources.select_dark
import com.github.jershell.shadcn.demoapp.generated.resources.select_disabled
import com.github.jershell.shadcn.demoapp.generated.resources.select_disabled_select
import com.github.jershell.shadcn.demoapp.generated.resources.select_grapes
import com.github.jershell.shadcn.demoapp.generated.resources.select_light
import com.github.jershell.shadcn.demoapp.generated.resources.select_multi_select
import com.github.jershell.shadcn.demoapp.generated.resources.select_orange
import com.github.jershell.shadcn.demoapp.generated.resources.select_pick_a_theme
import com.github.jershell.shadcn.demoapp.generated.resources.select_select_a_fruit
import com.github.jershell.shadcn.demoapp.generated.resources.select_select_fruits
import com.github.jershell.shadcn.demoapp.generated.resources.select_single_select
import com.github.jershell.shadcn.demoapp.generated.resources.select_strawberry
import com.github.jershell.shadcn.demoapp.generated.resources.select_system
import com.github.jershell.shadcn.models.DataItem
import com.github.jershell.shadcn.theme.BaseTokens
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

private data class Fruit(val code: String, val label: StringResource, val available: Boolean = true)

private val fruits = listOf(
    Fruit("apple", Res.string.select_apple),
    Fruit("banana", Res.string.select_banana),
    Fruit("orange", Res.string.select_orange),
    Fruit("strawberry", Res.string.select_strawberry),
    Fruit("grapes", Res.string.select_grapes, available = false),
)

@Composable
private fun themeItems() = listOf(
    DataItem(key = 10, title = stringResource(Res.string.select_light), data = "light"),
    DataItem(key = 11, title = stringResource(Res.string.select_dark), data = "dark"),
    DataItem(key = 12, title = stringResource(Res.string.select_system), data = "system"),
)

@Composable
fun DemoSelect() {
    var fruit by remember { mutableStateOf<String?>(null) }
    var basket by remember { mutableStateOf(emptySet<String>()) }
    var theme by remember { mutableStateOf(emptySet<Int>()) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(BaseTokens.token24),
    ) {
        DemoSection(title = stringResource(Res.string.select_single_select)) {
            Select(
                items = fruits,
                selected = fruit,
                onSelectedChange = { fruit = it },
                itemKey = Fruit::code,
                itemLabel = { stringResource(it.label) },
                itemEnabled = Fruit::available,
                searchable = true,
                matchTriggerWidth = true,
                panelMaxHeight = BaseTokens.token192,
                placeholder = stringResource(Res.string.select_select_a_fruit),
            )
        }

        DemoSection(title = stringResource(Res.string.select_multi_select)) {
            MultiSelect(
                items = fruits,
                selected = basket,
                onSelectedChange = { basket = it },
                itemKey = Fruit::code,
                itemLabel = { stringResource(it.label) },
                itemEnabled = Fruit::available,
                searchable = true,
                placeholder = stringResource(Res.string.select_select_fruits),
            )
        }

        DemoSection(title = stringResource(Res.string.select_disabled)) {
            Select(
                items = fruits,
                selected = fruit,
                onSelectedChange = {},
                itemKey = Fruit::code,
                itemLabel = { stringResource(it.label) },
                placeholder = stringResource(Res.string.select_disabled_select),
                enabled = false,
            )
        }

        DemoSection(title = stringResource(Res.string.select_custom_item_content)) {
            Select(
                items = themeItems(),
                selected = theme,
                onSelectedChange = { theme = it },
                placeholder = stringResource(Res.string.select_pick_a_theme),
                itemContent = { item, selected, onClick ->
                    SelectItem(
                        selected = selected,
                        onClick = onClick,
                    ) {
                        SelectItemText(item.title.uppercase())
                        if (selected) {
                            SelectItemIndicator()
                        }
                    }
                },
            )
        }

        CodeUsage(
            markdown = """
                ```kotlin
                import androidx.compose.foundation.layout.Arrangement
                import androidx.compose.foundation.layout.Column
                import androidx.compose.runtime.*
                import com.github.jershell.shadcn.components.select.MultiSelect
                import com.github.jershell.shadcn.components.select.Select
                import com.github.jershell.shadcn.theme.BaseTokens

                private data class Fruit(val code: String, val label: String, val available: Boolean = true)

                @Composable
                fun SelectExample() {
                    Column(verticalArrangement = Arrangement.spacedBy(BaseTokens.token8)) {
                        val fruits = listOf(
                            Fruit("apple", "Apple"),
                            Fruit("banana", "Banana"),
                            Fruit("orange", "Orange", available = false),
                        )
                        var fruit by remember { mutableStateOf<String?>(null) }
                        var basket by remember { mutableStateOf(emptySet<String>()) }

                        Select(
                            items = fruits,
                            selected = fruit,
                            onSelectedChange = { fruit = it },
                            itemKey = Fruit::code,
                            itemLabel = { it.label },
                            itemEnabled = Fruit::available,
                            searchable = true,
                            matchTriggerWidth = true,
                        )

                        MultiSelect(
                            items = fruits,
                            selected = basket,
                            onSelectedChange = { basket = it },
                            itemKey = Fruit::code,
                            itemLabel = { it.label },
                            itemEnabled = Fruit::available,
                            searchable = true,
                        )
                    }
                }
                ```
            """,
        )
    }
}

@Composable
private fun DemoSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(BaseTokens.token8)) {
        H4(title)
        content()
    }
}
