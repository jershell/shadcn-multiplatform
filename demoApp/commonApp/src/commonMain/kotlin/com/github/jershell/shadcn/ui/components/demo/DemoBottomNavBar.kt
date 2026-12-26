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
import androidx.compose.ui.unit.dp
import com.composables.icons.lucide.Bell
import com.composables.icons.lucide.House
import com.composables.icons.lucide.Lucide
import com.composables.icons.lucide.Search
import com.composables.icons.lucide.Settings
import com.composables.icons.lucide.User
import com.github.jershell.shadcn.components.bottomnavbar.BottomNavBar
import com.github.jershell.shadcn.components.bottomnavbar.BottomNavBarItem
import com.github.jershell.shadcn.components.icon.toShadcnIcon
import com.github.jershell.shadcn.components.typography.H4
import com.github.jershell.shadcn.components.typography.P
import com.github.jershell.shadcn.demoapp.generated.resources.Res
import com.github.jershell.shadcn.demoapp.generated.resources.bottom_nav_bar_basic
import com.github.jershell.shadcn.demoapp.generated.resources.bottom_nav_bar_description
import com.github.jershell.shadcn.demoapp.generated.resources.bottom_nav_bar_home
import com.github.jershell.shadcn.demoapp.generated.resources.bottom_nav_bar_notifications
import com.github.jershell.shadcn.demoapp.generated.resources.bottom_nav_bar_profile
import com.github.jershell.shadcn.demoapp.generated.resources.bottom_nav_bar_search
import com.github.jershell.shadcn.demoapp.generated.resources.bottom_nav_bar_settings
import org.jetbrains.compose.resources.stringResource

@Composable
fun DemoBottomNavBar() {
    var selected by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        DemoSection(title = stringResource(Res.string.bottom_nav_bar_basic)) {
            BottomNavBar {
                BottomNavBarItem(
                    selected = selected == 0,
                    onClick = { selected = 0 },
                    icon = Lucide.House.toShadcnIcon(),
                    label = stringResource(Res.string.bottom_nav_bar_home),
                )
                BottomNavBarItem(
                    selected = selected == 1,
                    onClick = { selected = 1 },
                    icon = Lucide.Search.toShadcnIcon(),
                    label = stringResource(Res.string.bottom_nav_bar_search),
                )
                BottomNavBarItem(
                    selected = selected == 2,
                    onClick = { selected = 2 },
                    icon = Lucide.Bell.toShadcnIcon(),
                    label = stringResource(Res.string.bottom_nav_bar_notifications),
                    badgeCount = 5,
                )
                BottomNavBarItem(
                    selected = selected == 3,
                    onClick = { selected = 3 },
                    icon = Lucide.User.toShadcnIcon(),
                    label = stringResource(Res.string.bottom_nav_bar_profile),
                    showDot = true,
                )
                BottomNavBarItem(
                    selected = selected == 4,
                    onClick = { selected = 4 },
                    icon = Lucide.Settings.toShadcnIcon(),
                    label = stringResource(Res.string.bottom_nav_bar_settings),
                )
            }
        }

        CodeUsage(
            markdown = """
                ```kotlin
                import androidx.compose.runtime.*
                import com.composables.icons.lucide.*
                import com.github.jershell.shadcn.components.bottomnavbar.BottomNavBar
                import com.github.jershell.shadcn.components.bottomnavbar.BottomNavBarItem
                import com.github.jershell.shadcn.components.icon.toShadcnIcon

                @Composable
                fun BottomNavBarExample() {
                    var selected by remember { mutableStateOf(0) }
                    BottomNavBar {
                        BottomNavBarItem(
                            selected = selected == 0,
                            onClick = { selected = 0 },
                            icon = Lucide.House.toShadcnIcon(),
                            label = "Home",
                        )
                        BottomNavBarItem(
                            selected = selected == 1,
                            onClick = { selected = 1 },
                            icon = Lucide.Bell.toShadcnIcon(),
                            label = "Alerts",
                            badgeCount = 5,
                        )
                        BottomNavBarItem(
                            selected = selected == 2,
                            onClick = { selected = 2 },
                            icon = Lucide.User.toShadcnIcon(),
                            label = "Profile",
                            showDot = true,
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
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        H4(title)
        P(stringResource(Res.string.bottom_nav_bar_description))
        content()
    }
}
