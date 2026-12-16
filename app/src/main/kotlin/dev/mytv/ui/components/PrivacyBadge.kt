package dev.mytv.ui.components

import androidx.compose.runtime.Composable
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import dev.mytv.ui.theme.MyTvColors

/** « VPN actif » quand le trafic passe par un VPN ; rien sinon (le VPN est facultatif). */
@Composable
fun PrivacyBadge(vpnActive: Boolean) {
    if (vpnActive) Text("🔒 VPN actif", style = MaterialTheme.typography.labelMedium, color = MyTvColors.Success, maxLines = 1)
}
