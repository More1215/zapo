package dev.mytv.ui.touch

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.tv.material3.ButtonBorder
import androidx.tv.material3.ButtonColors
import androidx.tv.material3.ButtonDefaults
import androidx.tv.material3.ButtonScale
import androidx.tv.material3.ButtonShape
import androidx.tv.material3.ClickableSurfaceBorder
import androidx.tv.material3.ClickableSurfaceColors
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.ClickableSurfaceScale
import androidx.tv.material3.ClickableSurfaceShape
import androidx.tv.material3.OutlinedButtonDefaults

/*
 * Les composants TV (androidx.tv.material3) ne réagissent qu'à la télécommande.
 * Ces remplaçants ajoutent l'appui au doigt (téléphones, tablettes) ; à la télécommande,
 * rien ne change : focus, OK et appui long passent toujours par le composant TV d'origine.
 */

/** Appui = clic, appui long = clic long. Inactif tant que l'écran n'est pas touché (coût nul à la télécommande). */
@Composable
fun Modifier.tap(enabled: Boolean = true, onLongClick: (() -> Unit)? = null, onClick: () -> Unit): Modifier {
    if (!enabled) return this
    val click by rememberUpdatedState(onClick)
    val longClick by rememberUpdatedState(onLongClick)
    return pointerInput(onLongClick != null) {
        detectTapGestures(
            onTap = { click() },
            onLongPress = if (onLongClick != null) { _ -> longClick?.invoke() } else null,
        )
    }
}

@Composable
fun Surface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    shape: ClickableSurfaceShape = ClickableSurfaceDefaults.shape(),
    colors: ClickableSurfaceColors = ClickableSurfaceDefaults.colors(),
    scale: ClickableSurfaceScale = ClickableSurfaceDefaults.scale(),
    border: ClickableSurfaceBorder = ClickableSurfaceDefaults.border(),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable BoxScope.() -> Unit,
) = androidx.tv.material3.Surface(
    onClick = onClick,
    modifier = modifier.tap(enabled, onLongClick, onClick),
    onLongClick = onLongClick,
    enabled = enabled,
    shape = shape,
    colors = colors,
    scale = scale,
    border = border,
    interactionSource = interactionSource,
    content = content,
)

@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    scale: ButtonScale = ButtonDefaults.scale(),
    shape: ButtonShape = ButtonDefaults.shape(),
    colors: ButtonColors = ButtonDefaults.colors(
        focusedContainerColor = dev.mytv.ui.theme.MyTvColors.Accent,
        focusedContentColor = dev.mytv.ui.theme.MyTvColors.OnAccent,
    ),
    border: ButtonBorder = ButtonDefaults.border(),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) = androidx.tv.material3.Button(
    onClick = onClick,
    modifier = modifier.tap(enabled, onClick = onClick),
    enabled = enabled,
    scale = scale,
    shape = shape,
    colors = colors,
    border = border,
    contentPadding = contentPadding,
    content = content,
)

@Composable
fun OutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = OutlinedButtonDefaults.ContentPadding,
    content: @Composable RowScope.() -> Unit,
) = androidx.tv.material3.OutlinedButton(
    onClick = onClick,
    modifier = modifier.tap(enabled, onClick = onClick),
    enabled = enabled,
    colors = OutlinedButtonDefaults.colors(
        focusedContainerColor = dev.mytv.ui.theme.MyTvColors.Accent,
        focusedContentColor = dev.mytv.ui.theme.MyTvColors.OnAccent,
    ),
    border = OutlinedButtonDefaults.border(
        focusedBorder = androidx.tv.material3.Border(androidx.compose.foundation.BorderStroke(2.dp, dev.mytv.ui.theme.MyTvColors.Accent)),
    ),
    contentPadding = contentPadding,
    content = content,
)
