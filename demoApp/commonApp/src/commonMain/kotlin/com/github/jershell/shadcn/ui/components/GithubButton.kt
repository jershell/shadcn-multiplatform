package com.github.jershell.shadcn.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import com.composables.icons.tabler.Tabler
import com.composables.icons.tabler.outline.BrandGithub
import com.github.jershell.shadcn.components.button.Button
import com.github.jershell.shadcn.components.button.ButtonIcon
import com.github.jershell.shadcn.components.button.ButtonSize
import com.github.jershell.shadcn.components.button.ButtonVariant
import com.github.jershell.shadcn.demoapp.generated.resources.Res
import com.github.jershell.shadcn.demoapp.generated.resources.github_link
import org.jetbrains.compose.resources.stringResource

private const val GITHUB_REPOSITORY_URL = "https://github.com/jershell/shadcn-multiplatform"

@Composable
fun GithubButton(modifier: Modifier = Modifier) {
    val uriHandler = LocalUriHandler.current
    Button(
        onClick = { uriHandler.openUri(GITHUB_REPOSITORY_URL) },
        modifier = modifier,
        variant = ButtonVariant.Ghost,
        size = ButtonSize.Icon,
    ) {
        ButtonIcon(
            imageVector = Tabler.Outline.BrandGithub,
            contentDescription = stringResource(Res.string.github_link),
        )
    }
}
