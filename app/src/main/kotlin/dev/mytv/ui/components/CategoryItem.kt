package dev.mytv.ui.components

import dev.mytv.ui.common.isPortrait
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.MaterialTheme
import dev.mytv.ui.touch.Surface
import androidx.tv.material3.Text
import dev.mytv.domain.model.Category
import dev.mytv.ui.theme.MyTvColors

/**
 * Ligne de la colonne de catégories (Live TV, films, séries). La catégorie est sélectionnée dès
 * qu'elle reçoit le focus : pas besoin d'appuyer sur OK pour voir son contenu.
 * À la verticale, elle sert de pastille dans une rangée ; la sélection y est jaune, faute de focus.
 */
@Composable
fun CategoryItem(
    category: Category,
    selected: Boolean,
    onFocused: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val portrait = isPortrait()
    Surface(
        onClick = onFocused,
        modifier = modifier
            .fillMaxWidth()
            .onFocusChanged { if (it.isFocused) onFocused() },
        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(8.dp)),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = when {
                portrait && selected -> MyTvColors.Accent
                portrait || selected -> MyTvColors.Surface
                else -> Color.Transparent
            },
            focusedContainerColor = MyTvColors.Accent,
            contentColor = when {
                portrait && selected -> MyTvColors.OnAccent
                selected -> MyTvColors.OnBackground
                else -> MyTvColors.OnSurfaceMuted
            },
            focusedContentColor = MyTvColors.OnAccent,
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1f),
    ) {
        val prefix = when (category.kind) {
            Category.Kind.FAVORITES -> "★  "
            Category.Kind.ALL -> "≡  "
            Category.Kind.PORTAL -> ""
        }
        Text(
            prefix + category.name,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
        )
    }
}
