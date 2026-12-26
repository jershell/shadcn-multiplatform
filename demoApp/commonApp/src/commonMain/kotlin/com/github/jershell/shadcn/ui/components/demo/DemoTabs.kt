package com.github.jershell.shadcn.ui.components.demo

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.github.jershell.shadcn.components.button.Button
import com.github.jershell.shadcn.components.button.ButtonSize
import com.github.jershell.shadcn.components.button.ButtonText
import com.github.jershell.shadcn.components.button.ButtonVariant
import com.github.jershell.shadcn.components.checkbox.Checkbox
import com.github.jershell.shadcn.components.tabs.Tabs
import com.github.jershell.shadcn.components.tabs.TabsLayout
import com.github.jershell.shadcn.components.typography.H4
import com.github.jershell.shadcn.components.typography.P
import com.github.jershell.shadcn.models.DataItem
import com.github.jershell.shadcn.demoapp.generated.resources.Res
import com.github.jershell.shadcn.demoapp.generated.resources.tabs_a_set_of_layered_sections_of_content_known_as_ta
import com.github.jershell.shadcn.demoapp.generated.resources.tabs_account
import com.github.jershell.shadcn.demoapp.generated.resources.tabs_as_a_radio_like_list
import com.github.jershell.shadcn.demoapp.generated.resources.tabs_content_for_x
import com.github.jershell.shadcn.demoapp.generated.resources.tabs_content_for_x_2
import com.github.jershell.shadcn.demoapp.generated.resources.tabs_default
import com.github.jershell.shadcn.demoapp.generated.resources.tabs_enterprise
import com.github.jershell.shadcn.demoapp.generated.resources.tabs_fill
import com.github.jershell.shadcn.demoapp.generated.resources.tabs_fill_description
import com.github.jershell.shadcn.demoapp.generated.resources.tabs_integrations
import com.github.jershell.shadcn.demoapp.generated.resources.tabs_narrow
import com.github.jershell.shadcn.demoapp.generated.resources.tabs_next
import com.github.jershell.shadcn.demoapp.generated.resources.tabs_notifications
import com.github.jershell.shadcn.demoapp.generated.resources.tabs_overview
import com.github.jershell.shadcn.demoapp.generated.resources.tabs_password
import com.github.jershell.shadcn.demoapp.generated.resources.tabs_photos
import com.github.jershell.shadcn.demoapp.generated.resources.tabs_scrollbar
import com.github.jershell.shadcn.demoapp.generated.resources.tabs_vertical
import com.github.jershell.shadcn.demoapp.generated.resources.tabs_working_hours
import com.github.jershell.shadcn.theme.BaseTokens
import org.jetbrains.compose.resources.stringResource

@Composable
private fun tabItems() = listOf(
    DataItem(key = 1, title = stringResource(Res.string.tabs_account), data = "account"),
    DataItem(key = 2, title = stringResource(Res.string.tabs_password), data = "password"),
    DataItem(key = 3, title = stringResource(Res.string.tabs_notifications), data = "notifications"),
    DataItem(key = 4, title = stringResource(Res.string.tabs_enterprise), data = "enterprise", enabled = false),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DemoTabs() {
    var defaultSelected by remember { mutableStateOf(1) }
    var verticalSelected by remember { mutableStateOf(1) }
    var radioLikeSelected by remember { mutableStateOf(1) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(BaseTokens.token24),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(BaseTokens.token8)) {
            DemoFillTabs()
        }

        DemoSection(title = stringResource(Res.string.tabs_default)) {
            P(stringResource(Res.string.tabs_a_set_of_layered_sections_of_content_known_as_ta))
            Tabs(
                items = tabItems(),
                selectedKey = defaultSelected,
                onSelectedChange = { defaultSelected = it },
                panelContent = { item ->
                    P(
                        text = stringResource(Res.string.tabs_content_for_x, item.title),
                        modifier = Modifier.padding(top = BaseTokens.token12),
                    )
                },
            )
        }

        DemoSection(title = stringResource(Res.string.tabs_vertical)) {
            Tabs(
                items = tabItems(),
                selectedKey = verticalSelected,
                onSelectedChange = { verticalSelected = it },
                orientation = Orientation.Vertical,
                panelContent = { item ->
                    P(
                        text = stringResource(Res.string.tabs_content_for_x_2, item.title),
                        modifier = Modifier.padding(start = BaseTokens.token12),
                    )
                },
            )
        }

        DemoSection(title = stringResource(Res.string.tabs_as_a_radio_like_list)) {
            Tabs(
                items = tabItems(),
                selectedKey = radioLikeSelected,
                onSelectedChange = { radioLikeSelected = it },
            )
        }

        CodeUsage(
            markdown = """
                ```kotlin
                import androidx.compose.runtime.*
                import com.github.jershell.shadcn.components.tabs.Tabs
                import com.github.jershell.shadcn.components.tabs.TabsLayout
                import com.github.jershell.shadcn.components.typography.P
                import com.github.jershell.shadcn.models.DataItem

                @Composable
                fun TabsExample() {
                    val items = listOf(
                        DataItem(1, "Account", "Edit your profile"),
                        DataItem(2, "Security", "Manage passwords"),
                    )
                    var selected by remember { mutableStateOf(1) }
                    Tabs(
                        items = items,
                        selectedKey = selected,
                        onSelectedChange = { selected = it },
                        layout = TabsLayout.Fill,
                        panelContent = { item ->
                            P(item.data)
                        },
                    )
                }
                ```
            """,
        )
    }
}

@Composable
private fun DemoFillTabs() {
    val items = listOf(
        DataItem(10, stringResource(Res.string.tabs_overview), Unit),
        DataItem(20, stringResource(Res.string.tabs_working_hours), Unit),
        DataItem(30, stringResource(Res.string.tabs_photos), Unit),
        DataItem(40, stringResource(Res.string.tabs_integrations), Unit),
        DataItem(50, stringResource(Res.string.tabs_notifications), Unit),
    )
    var selected by remember { mutableStateOf(items.first().key) }
    var narrow by remember { mutableStateOf(false) }
    var showScrollbar by remember { mutableStateOf(false) }
    H4(stringResource(Res.string.tabs_fill))
    P(stringResource(Res.string.tabs_fill_description))
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(BaseTokens.token16),
        verticalArrangement = Arrangement.spacedBy(BaseTokens.token8),
    ) {
        Checkbox(narrow, { narrow = it }, label = stringResource(Res.string.tabs_narrow))
        Checkbox(showScrollbar, { showScrollbar = it }, label = stringResource(Res.string.tabs_scrollbar))
    }
    Tabs(
        items = items,
        selectedKey = selected,
        onSelectedChange = { selected = it },
        layout = TabsLayout.Fill,
        modifier = if (narrow) Modifier.widthIn(max = BaseTokens.token288) else Modifier.fillMaxWidth(),
        showScrollbar = showScrollbar,
    ) { item ->
        P(stringResource(Res.string.tabs_content_for_x, item.title))
    }
    Button(
        onClick = {
            val current = items.indexOfFirst { it.key == selected }
            selected = items[(current + 1) % items.size].key
        },
        variant = ButtonVariant.Outline,
        size = ButtonSize.Sm,
    ) { ButtonText(stringResource(Res.string.tabs_next)) }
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
