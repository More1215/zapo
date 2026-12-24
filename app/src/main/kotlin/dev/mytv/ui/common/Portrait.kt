package dev.mytv.ui.common

import android.content.res.Configuration
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Téléphone ou tablette tenu à la verticale. Une TV est toujours à l'horizontale (voir MainActivity). */
@Composable
@ReadOnlyComposable
fun isPortrait(): Boolean = LocalConfiguration.current.orientation == Configuration.ORIENTATION_PORTRAIT

/** Marges de l'écran : celles de la TV (overscan) à l'horizontale, réduites sur un téléphone vertical. */
@Composable
fun Modifier.screenPadding(horizontal: Dp, vertical: Dp): Modifier =
    if (isPortrait()) padding(horizontal = 16.dp, vertical = 12.dp) else padding(horizontal = horizontal, vertical = vertical)
