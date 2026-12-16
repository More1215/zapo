package dev.mytv.domain.repository

import kotlinx.coroutines.flow.StateFlow

/**
 * État du réseau, affiché à titre indicatif (aucun blocage).
 *
 * @property vpnActive le trafic de l'appli passe par un VPN (le FAI ne voit que le tunnel chiffré).
 */
data class NetworkProtection(val vpnActive: Boolean)

/** Implémenté par la couche data (surveillance du réseau Android). */
interface NetworkGuard {
    val protection: StateFlow<NetworkProtection>
}
