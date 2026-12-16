package dev.mytv.data.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import dagger.hilt.android.qualifiers.ApplicationContext
import dev.mytv.domain.repository.NetworkGuard
import dev.mytv.domain.repository.NetworkProtection
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Surveille en temps réel si le trafic DE CETTE APPLI passe par un VPN (indicateur « VPN actif »).
 * Le VPN est facultatif : sans lui, l'appli fonctionne normalement.
 *
 * Fiabilité de la détection : ConnectivityManager renvoie le réseau par défaut DE L'APPLI. Si un
 * VPN tourne mais exclut cette appli (split tunneling), il n'est pas vu comme actif : c'est voulu,
 * puisque dans ce cas notre trafic ne passe justement pas dans le tunnel.
 */
@Singleton
class VpnMonitor @Inject constructor(
    @param:ApplicationContext context: Context,
) : NetworkGuard {

    private val connectivity = context.getSystemService(ConnectivityManager::class.java)

    private val _protection = MutableStateFlow(NetworkProtection(vpnActive = currentlyOnVpn()))
    override val protection: StateFlow<NetworkProtection> = _protection.asStateFlow()

    init {
        connectivity?.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                setVpn(caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN))
            }

            override fun onLost(network: Network) {
                setVpn(currentlyOnVpn())
            }
        })
    }

    private fun setVpn(active: Boolean) = _protection.update { it.copy(vpnActive = active) }

    private fun currentlyOnVpn(): Boolean {
        val cm = connectivity ?: return false
        val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
    }
}

