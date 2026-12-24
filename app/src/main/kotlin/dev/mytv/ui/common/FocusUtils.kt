package dev.mytv.ui.common

import android.content.res.Resources
import android.content.res.Configuration
import androidx.compose.ui.focus.FocusRequester

/**
 * requestFocus() lève une exception si le composant ciblé n'est pas (encore) affiché — fréquent
 * avec les listes paresseuses. Sur TV, mieux vaut ignorer la demande que planter l'appli.
 * Téléphone vertical : pas de télécommande, on ne surligne aucun élément d'office.
 */
fun FocusRequester.tryRequestFocus(): Boolean = try {
    Resources.getSystem().configuration.orientation == Configuration.ORIENTATION_PORTRAIT || requestFocus()
} catch (_: IllegalStateException) {
    false
}
