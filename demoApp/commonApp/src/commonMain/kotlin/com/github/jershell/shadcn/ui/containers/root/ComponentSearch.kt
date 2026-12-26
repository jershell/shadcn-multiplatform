package com.github.jershell.shadcn.ui.containers.root

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Search
import com.composables.icons.lucide.X
import com.github.jershell.shadcn.components.button.ButtonIcon
import com.github.jershell.shadcn.components.input.Input
import com.github.jershell.shadcn.components.input.InputGroupButtonSize
import com.github.jershell.shadcn.demoapp.generated.resources.Res
import com.github.jershell.shadcn.demoapp.generated.resources.root_layout_clear_search
import com.github.jershell.shadcn.demoapp.generated.resources.root_layout_search_components
import com.github.jershell.shadcn.ui.navigation.ComponentEntry
import com.github.jershell.shadcn.ui.navigation.ComponentId
import org.jetbrains.compose.resources.stringResource

internal fun Map<ComponentId, ComponentEntry>.matchingComponents(query: CharSequence): Map<ComponentId, ComponentEntry> {
    val term = query.filterNot(Char::isWhitespace).toString()
    if (term.isEmpty()) return this
    return filter { (key, entry) ->
        entry.name.filterNot(Char::isWhitespace).contains(term, ignoreCase = true) ||
            key.id.filterNot(Char::isWhitespace).contains(term, ignoreCase = true)
    }
}

@Composable
internal fun ComponentSearch(state: TextFieldState) {
    val label = stringResource(Res.string.root_layout_search_components)
    Input(
        state = state,
        placeholder = label,
        modifier = Modifier.semantics { contentDescription = label }.onPreviewKeyEvent {
            if (it.key == Key.Escape && it.type == KeyEventType.KeyDown && state.text.isNotEmpty()) {
                state.clearText()
                true
            } else false
        },
        startAddon = { Icon(Lucide.Search, contentDescription = null) },
        endAddon = if (state.text.isEmpty()) null else {
            {
                Button(onClick = { state.clearText() }, size = InputGroupButtonSize.IconXs) {
                    ButtonIcon(Lucide.X, stringResource(Res.string.root_layout_clear_search))
                }
            }
        },
    )
}
