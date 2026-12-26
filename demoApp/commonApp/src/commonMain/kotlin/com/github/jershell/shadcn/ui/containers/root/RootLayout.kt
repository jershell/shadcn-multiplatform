package com.github.jershell.shadcn.ui.containers.root

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.composeunstyled.theme.Theme
import com.github.jershell.shadcn.components.sidebar.SidebarProvider
import com.github.jershell.shadcn.theme.ColorProps
import com.github.jershell.shadcn.theme.ColorTokens
import com.github.jershell.shadcn.ui.containers.ToolBar
import com.github.jershell.shadcn.util.Log

@Composable
fun RootLayout(navStack: NavBackStack<NavKey>, compact: Boolean, content: @Composable () -> Unit) {
    val currentScreen = navStack.lastOrNull()

    LaunchedEffect(navStack.toList()) {
        navStack.forEachIndexed { idx, item ->
            Log.debug("Navstack: [$idx] ${item}")
        }
    }

    var expanded by remember(compact) { mutableStateOf(!compact) }
    SidebarProvider(expanded = expanded, onExpandedChange = { expanded = it }) {
        Row(Modifier.fillMaxSize().background(Theme[ColorProps][ColorTokens.sidebar]).safeDrawingPadding()) {
            ComponentSidebar(currentScreen, compact) { screen ->
                navStack.clear()
                navStack.add(screen)
                if (compact) expanded = false
            }

            Column(Modifier.fillMaxSize().weight(1f, fill = true)) {
                ToolBar()
                Box(Modifier.fillMaxSize().padding(16.dp)) {
                    content()
                }
            }
        }
    }
}

