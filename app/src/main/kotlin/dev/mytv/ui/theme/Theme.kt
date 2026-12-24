package dev.mytv.ui.theme

import dev.mytv.ui.common.isPortrait
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.tv.material3.LocalContentColor
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Typography
import androidx.tv.material3.darkColorScheme

/**
 * Palette Zapo « Nuit jaune » (design/esquisses.html, direction A) : fond noir neutre, cartes
 * anthracite, et l'élément sélectionné rempli du jaune du logo avec le texte en noir.
 */
object MyTvColors {
    val Background = Color(0xFF121212)
    val Surface = Color(0xFF1E1E1E)
    val SurfaceFocused = Color(0xFF2A2A2A)
    val Accent = Color(0xFFFFC53D)
    /** Texte posé sur le jaune (élément sélectionné). */
    val OnAccent = Color(0xFF151515)
    val OnBackground = Color(0xFFF5F3EE)
    val OnSurfaceMuted = Color(0xFF9A9890)
    /** Texte secondaire qui suit la couleur du contenu : reste lisible sur le jaune quand l'élément est sélectionné. */
    val ContentMuted: Color
        @Composable @ReadOnlyComposable get() = LocalContentColor.current.copy(alpha = 0.68f)
    val Success = Color(0xFF3DDC84)
    val Error = Color(0xFFFF6B6B)
}

private val colorScheme = darkColorScheme(
    primary = MyTvColors.Accent,
    onPrimary = MyTvColors.OnAccent,
    background = MyTvColors.Background,
    onBackground = MyTvColors.OnBackground,
    surface = MyTvColors.Surface,
    onSurface = MyTvColors.OnBackground,
    surfaceVariant = MyTvColors.SurfaceFocused,
    onSurfaceVariant = MyTvColors.OnSurfaceMuted,
    error = MyTvColors.Error,
    border = MyTvColors.Accent,
)

// Tailles volontairement plus grandes que les défauts : la TV est regardée de loin.
private val typography = Typography(
    displaySmall = TextStyle(fontSize = 34.sp, fontWeight = FontWeight.SemiBold),
    headlineSmall = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontSize = 18.sp),
    bodyMedium = TextStyle(fontSize = 16.sp),
    labelLarge = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium),
    labelMedium = TextStyle(fontSize = 14.sp),
)

// Téléphone tenu à la verticale : lu de près et écran étroit, tailles habituelles d'un mobile.
private val portraitTypography = Typography(
    displaySmall = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.SemiBold),
    headlineSmall = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontSize = 16.sp),
    bodyMedium = TextStyle(fontSize = 14.sp),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium),
    labelMedium = TextStyle(fontSize = 12.sp),
)

@Composable
fun MyTvTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colorScheme, typography = if (isPortrait()) portraitTypography else typography) {
        // Hors d'une Surface, le Text TV hérite d'un LocalContentColor noir par défaut :
        // on fixe la couleur de texte de base pour tout l'arbre.
        CompositionLocalProvider(LocalContentColor provides MyTvColors.OnBackground, content = content)
    }
}
