package dev.mytv.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.mytv.domain.model.Channel
import dev.mytv.domain.model.ResumePoint
import dev.mytv.domain.model.Category
import dev.mytv.domain.usecase.ChannelStatsUseCase
import dev.mytv.domain.usecase.ObserveChannelsUseCase
import dev.mytv.domain.usecase.ToggleFavoriteUseCase
import dev.mytv.domain.usecase.ObserveActivePortalUseCase
import dev.mytv.domain.usecase.ObserveNetworkProtectionUseCase
import dev.mytv.domain.usecase.ObserveResumeUseCase
import dev.mytv.domain.usecase.SyncLiveUseCase
import dev.mytv.domain.usecase.SyncVodUseCase
import dev.mytv.ui.live.PrivacyState
import dev.mytv.update.UpdateManager
import dev.mytv.update.UpdateState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Accueil : accès aux sections et rangée « Continuer à regarder ».
 * Lance aussi en arrière-plan les synchros Live puis VOD si elles sont périmées, pour que chaque
 * section s'ouvre ensuite instantanément depuis le cache.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    observeActivePortal: ObserveActivePortalUseCase,
    private val observeResume: ObserveResumeUseCase,
    private val channelStats: ChannelStatsUseCase,
    private val updates: UpdateManager,
    observeProtection: ObserveNetworkProtectionUseCase,
    private val syncLive: SyncLiveUseCase,
    private val syncVod: SyncVodUseCase,
    observeChannels: ObserveChannelsUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
) : ViewModel() {

    private val portal = observeActivePortal().stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val continueWatching: StateFlow<List<ResumePoint>> = portal.filterNotNull()
        .flatMapLatest { observeResume.continueWatching(it.id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Les chaînes les plus regardées (requête limitée : rien de plus en mémoire). Montrées s'il n'y a aucun favori. */
    val topChannels: StateFlow<List<Channel>> = portal.filterNotNull()
        .flatMapLatest { channelStats.mostWatched(it.id, limit = 8) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Rangée « Chaînes favorites » de l'accueil (12 au plus : une rangée, pas tout le catalogue). */
    val favorites: StateFlow<List<Channel>> = portal.filterNotNull()
        .flatMapLatest { observeChannels(it.id, Category.FAVORITES_ID) }
        .map { it.take(12) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val privacy: StateFlow<PrivacyState> = observeProtection()
        .map { PrivacyState(it.vpnActive) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PrivacyState(observeProtection().value.vpnActive))

    /** Nouvelle version disponible / téléchargement en cours (bandeau de l'accueil). */
    val update: StateFlow<UpdateState> = updates.state

    fun installUpdate() = updates.install()

    /** À chaque affichage de l'accueil (y compris au retour de veille) ; limité à une fois / 6 h. */
    fun checkForUpdate() = updates.autoCheck()

    init {
        viewModelScope.launch {
            val id = portal.filterNotNull().first().id
            syncLive(id)
            syncVod(id)
        }
    }

    /** Appui long sur un favori de l'accueil : le retire des favoris. */
    fun removeFavorite(channel: Channel) = viewModelScope.launch {
        val id = portal.value?.id ?: return@launch
        toggleFavorite(id, channel.streamId)
    }

    /** Appui long sur une chaîne « les plus regardées » : la retire (compteur à zéro). */
    fun removeChannel(channel: Channel) = viewModelScope.launch {
        val id = portal.value?.id ?: return@launch
        channelStats.forget(id, channel.streamId)
    }

    /** Appui long sur une reprise : l'efface (elle disparaît aussi de « Continuer à regarder »). */
    fun removeResume(point: ResumePoint) = viewModelScope.launch {
        val id = portal.value?.id ?: return@launch
        observeResume.remove(id, point.key)
    }
}
