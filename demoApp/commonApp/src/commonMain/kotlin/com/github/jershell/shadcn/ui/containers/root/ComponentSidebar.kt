package com.github.jershell.shadcn.ui.containers.root

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import com.github.jershell.shadcn.components.sidebar.Sidebar
import com.github.jershell.shadcn.components.sidebar.SidebarCollapsible
import com.github.jershell.shadcn.components.typography.H4
import com.github.jershell.shadcn.components.typography.Muted
import com.github.jershell.shadcn.components.typography.Small
import com.github.jershell.shadcn.demoapp.generated.BuildConfig
import com.github.jershell.shadcn.demoapp.generated.resources.Res
import com.github.jershell.shadcn.demoapp.generated.resources.root_layout_components
import com.github.jershell.shadcn.demoapp.generated.resources.root_layout_icons
import com.github.jershell.shadcn.demoapp.generated.resources.root_layout_no_components
import com.github.jershell.shadcn.demoapp.generated.resources.root_layout_overview
import com.github.jershell.shadcn.demoapp.generated.resources.root_layout_shadcn_for_compose
import com.github.jershell.shadcn.demoapp.generated.resources.sidebar_sdk_version
import com.github.jershell.shadcn.theme.BaseTokens
import com.github.jershell.shadcn.ui.components.GithubButton
import com.github.jershell.shadcn.ui.navigation.Component
import com.github.jershell.shadcn.ui.navigation.ComponentsRegistry
import com.github.jershell.shadcn.ui.navigation.Icons
import com.github.jershell.shadcn.ui.navigation.Overview
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun ComponentSidebar(
    currentScreen: NavKey?,
    compact: Boolean,
    onNavigate: (NavKey) -> Unit,
) {
    val componentsLabel = stringResource(Res.string.root_layout_components)
    val iconsLabel = stringResource(Res.string.root_layout_icons)
    val overviewLabel = stringResource(Res.string.root_layout_overview)
    val registryEntries = ComponentsRegistry.all()
    val componentSearch = rememberTextFieldState()
    Sidebar(
        modifier = Modifier.fillMaxHeight(),
        collapsible = if (compact) SidebarCollapsible.Offcanvas else SidebarCollapsible.Icon,
        showRail = false,
    ) {
        Header {
            if (isExpanded) {
                H4(stringResource(Res.string.root_layout_shadcn_for_compose))
                ComponentSearch(componentSearch)
            }
        }
        Content {
            Group {
                Menu {
                    Item {
                        Button(
                            label = overviewLabel,
                            onClick = { onNavigate(Overview) },
                            isSelected = currentScreen == Overview
                        )
                    }
                    Item {
                        Button(
                            label = iconsLabel,
                            onClick = { onNavigate(Icons) },
                            isSelected = currentScreen == Icons
                        )
                    }
                }
            }
            Separator()
            Group {
                Label(componentsLabel)
                val matches = registryEntries.matchingComponents(componentSearch.text)
                if (matches.isEmpty()) {
                    ComposeItem { Muted(stringResource(Res.string.root_layout_no_components)) }
                }
                Menu {
                    matches.forEach { (id, component) ->
                        Item(key = id.id) {
                            Button(
                                label = component.name,
                                isSelected = currentScreen is Component && id == currentScreen.id,
                                onClick = { onNavigate(Component(id)) }
                            )
                        }
                    }
                }
            }
        }
        Footer {
            if (isExpanded) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    GithubButton()
                    Spacer(Modifier.width(BaseTokens.token8))
                    Small(stringResource(Res.string.sidebar_sdk_version, BuildConfig.SDK_VERSION))
                }
            }
        }
    }
}
