package dev.mytv.ui.home

import dev.mytv.ui.common.screenPadding
import dev.mytv.ui.common.isPortrait
import dev.mytv.BuildConfig
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Border
import androidx.tv.material3.ClickableSurfaceDefaults
import androidx.tv.material3.MaterialTheme
import dev.mytv.ui.touch.OutlinedButton
import dev.mytv.ui.touch.Surface
import androidx.tv.material3.Text
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.size.Size
import dev.mytv.domain.model.Channel
import dev.mytv.domain.model.ResumePoint
import dev.mytv.update.UpdateState
import dev.mytv.ui.touch.Button
import dev.mytv.ui.components.ChannelLogo
import dev.mytv.ui.components.ProgramProgress
import dev.mytv.ui.components.SingleLineText
import dev.mytv.ui.common.tryRequestFocus
import dev.mytv.ui.components.Clock
import dev.mytv.ui.components.PosterCard
import dev.mytv.ui.components.PrivacyBadge
import dev.mytv.ui.theme.MyTvColors

/** Destinations proposées par l'accueil. */
enum class HomeSection { LIVE, MOVIES, SERIES, SEARCH }

/**
 * Accueil : quatre grandes tuiles (Live TV, Films, Séries, Recherche) puis « Continuer à regarder ».
 * Le focus part sur « Live TV » : un simple OK suffit pour regarder la télé.
 */
@Composable
fun HomeScreen(
    onSection: (HomeSection) -> Unit,
    onResume: (ResumePoint) -> Unit,
    onPlayChannel: (Channel) -> Unit,
    onChangePortal: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val continueWatching by viewModel.continueWatching.collectAsStateWithLifecycle()
    val topChannels by viewModel.topChannels.collectAsStateWithLifecycle()
    val favorites by viewModel.favorites.collectAsStateWithLifecycle()
    // Rangée des chaînes : les favoris, ou à défaut les chaînes les plus regardées.
    val showFavorites = favorites.isNotEmpty()
    val rowChannels = if (showFavorites) favorites else topChannels
    val privacy by viewModel.privacy.collectAsStateWithLifecycle()
    val update by viewModel.update.collectAsStateWithLifecycle()
    // Chaque retour sur l'accueil (ou sortie de veille) relance la vérification, limitée à 1 fois / 6 h.
    LifecycleResumeEffect(Unit) {
        viewModel.checkForUpdate()
        onPauseOrDispose { }
    }
    val liveFocus = remember { FocusRequester() }
    val firstResumeFocus = remember { FocusRequester() }
    val firstChannelFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { liveFocus.tryRequestFocus() }

    // Retrait par appui long : le relâchement de OK qui suit ne doit pas « cliquer » la case qui
    // reçoit ensuite le focus (sinon on ouvrait une chaîne par erreur).
    var swallowOkUp by remember { mutableStateOf(false) }
    var refocusAfterRemoval by remember { mutableStateOf(false) }
    // Après un retrait, le focus reste dans une rangée (1re case), ou revient sur Live TV si tout est vide.
    LaunchedEffect(rowChannels, continueWatching) {
        if (!refocusAfterRemoval) return@LaunchedEffect
        withFrameNanos { }
        when {
            continueWatching.isNotEmpty() -> firstResumeFocus.tryRequestFocus()
            rowChannels.isNotEmpty() -> firstChannelFocus.tryRequestFocus()
            else -> liveFocus.tryRequestFocus()
        }
        refocusAfterRemoval = false
    }
    fun removing(action: () -> Unit) {
        swallowOkUp = true
        refocusAfterRemoval = true
        action()
    }

    val portrait = isPortrait()
    Box(Modifier.fillMaxSize()) {
    Column(
        Modifier
            .fillMaxSize()
            .onPreviewKeyEvent { e ->
                val ok = e.key == Key.DirectionCenter || e.key == Key.Enter || e.key == Key.NumPadEnter
                if (swallowOkUp && ok && e.type == KeyEventType.KeyUp) {
                    swallowOkUp = false
                    true
                } else {
                    false
                }
            }
            .background(MyTvColors.Background)
            .verticalScroll(rememberScrollState())
            .screenPadding(48.dp, 27.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                androidx.compose.foundation.Image(
                    painter = androidx.compose.ui.res.painterResource(dev.mytv.R.drawable.zapo_wordmark),
                    contentDescription = "Zapo",
                    modifier = Modifier.height(40.dp),
                )
                PrivacyBadge(privacy.vpnActive)
            }
            // En haut à droite : toujours visible, quelle que soit la longueur de l'écran.
            OutlinedButton(onClick = onChangePortal) { Text("Réglages") }
            if (!portrait) { // un téléphone affiche déjà l'heure
                Spacer(Modifier.width(24.dp))
                Clock(style = MaterialTheme.typography.displaySmall)
            }
        }
        Spacer(Modifier.height(20.dp))

        val tiles = listOf(
            Triple(dev.mytv.R.drawable.ic_live, "Live TV", HomeSection.LIVE),
            Triple(dev.mytv.R.drawable.ic_movies, "Films", HomeSection.MOVIES),
            Triple(dev.mytv.R.drawable.ic_series, "Séries", HomeSection.SERIES),
            Triple(dev.mytv.R.drawable.ic_search, "Recherche", HomeSection.SEARCH),
        )
        val gap = if (portrait) 12.dp else 20.dp
        Column(verticalArrangement = Arrangement.spacedBy(gap)) {
            tiles.chunked(if (portrait) 2 else 4).forEach { line ->
                Row(horizontalArrangement = Arrangement.spacedBy(gap), modifier = Modifier.focusRestorer()) {
                    line.forEach { (icon, label, section) ->
                        SectionTile(
                            icon,
                            label,
                            { onSection(section) },
                            (if (portrait) Modifier.weight(1f) else Modifier)
                                .then(if (section == HomeSection.LIVE) Modifier.focusRequester(liveFocus) else Modifier),
                        )
                    }
                }
            }
        }

        UpdateBanner(update, onInstall = viewModel::installUpdate)
        Spacer(Modifier.height(22.dp))
        if (continueWatching.isNotEmpty()) {
            Text("Reprendre", style = MaterialTheme.typography.titleMedium)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(vertical = 10.dp, horizontal = 4.dp),
                modifier = Modifier.focusRestorer(),
            ) {
                itemsIndexed(continueWatching, key = { _, it -> it.key }) { i, point ->
                    ResumeCard(
                        point,
                        onClick = { onResume(point) },
                        onLongClick = { removing { viewModel.removeResume(point) } },
                        modifier = if (i == 0) Modifier.focusRequester(firstResumeFocus) else Modifier,
                    )
                }
            }
        }
        if (rowChannels.isNotEmpty()) {
            Text(if (showFavorites) "Chaînes favorites" else "Chaînes les plus regardées", style = MaterialTheme.typography.titleMedium)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(vertical = 10.dp, horizontal = 4.dp),
                modifier = Modifier.focusRestorer(),
            ) {
                itemsIndexed(rowChannels, key = { _, it -> it.streamId }) { i, channel ->
                    ChannelCard(
                        channel,
                        onClick = { onPlayChannel(channel) },
                        onLongClick = {
                            removing { if (showFavorites) viewModel.removeFavorite(channel) else viewModel.removeChannel(channel) }
                        },
                        modifier = if (i == 0) Modifier.focusRequester(firstChannelFocus) else Modifier,
                    )
                }
            }
        }
        if (continueWatching.isNotEmpty() || rowChannels.isNotEmpty()) {
            Text(if (portrait) "Appui long : retirer de l'accueil" else "Appui long sur OK : retirer de l'accueil", style = MaterialTheme.typography.labelMedium, color = MyTvColors.OnSurfaceMuted)
        } else {
            Text(
                "Tes chaînes favorites et les films ou épisodes commencés apparaîtront ici.",
                style = MaterialTheme.typography.bodyMedium,
                color = MyTvColors.OnSurfaceMuted,
            )
        }
    }
    // Version installée, discrète en bas à droite (utile au support).
    if (!portrait) Text( // à la verticale, elle couvrirait les rangées (elle est aussi dans les Réglages)
        "v${BuildConfig.VERSION_NAME}",
        style = MaterialTheme.typography.labelMedium,
        color = MyTvColors.OnSurfaceMuted,
        modifier = Modifier.align(Alignment.BottomEnd).padding(end = 24.dp, bottom = 12.dp),
    )
    }
}

@Composable
private fun SectionTile(icon: Int, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        modifier = modifier.size(width = 196.dp, height = 100.dp),
        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(14.dp)),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = MyTvColors.Surface,
            contentColor = MyTvColors.OnBackground,
            focusedContainerColor = MyTvColors.Accent,
            focusedContentColor = MyTvColors.OnAccent,
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.05f),
    ) {
        Column(
            Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            androidx.compose.foundation.Image(
                androidx.compose.ui.res.painterResource(icon),
                contentDescription = null,
                colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(androidx.tv.material3.LocalContentColor.current),
                modifier = Modifier.size(30.dp),
            )
            Spacer(Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

/** Carte « Reprendre » : affiche recadrée, avancement, titre et temps restant. */
@Composable
private fun ResumeCard(point: ResumePoint, onClick: () -> Unit, onLongClick: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    HomeCard(onClick, onLongClick, modifier.width(208.dp)) {
        Box(Modifier.fillMaxWidth().height(96.dp).background(MyTvColors.Background)) {
            Text(point.title, style = MaterialTheme.typography.labelLarge, color = MyTvColors.OnSurfaceMuted, maxLines = 2, modifier = Modifier.align(Alignment.Center).padding(8.dp))
            if (point.imageUrl != null) {
                AsyncImage(
                    // Petite vignette : décodée en 240x360 px, presque rien en mémoire.
                    model = ImageRequest.Builder(context).data(point.imageUrl).size(Size(240, 360)).build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        ProgramProgress(point.progress)
        Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            SingleLineText(point.title, style = MaterialTheme.typography.titleSmall)
            SingleLineText(listOfNotNull(point.subtitle, remaining(point)).joinToString(" · "), style = MaterialTheme.typography.labelMedium, color = MyTvColors.ContentMuted)
        }
    }
}

/** Carte de chaîne : logo, numéro et nom ; OK la lance directement en plein écran. */
@Composable
private fun ChannelCard(channel: Channel, onClick: () -> Unit, onLongClick: () -> Unit, modifier: Modifier = Modifier) {
    HomeCard(onClick, onLongClick, modifier.width(208.dp)) {
        Row(Modifier.height(64.dp).padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            ChannelLogo(channel.logoUrl, channel.name, size = 44.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                SingleLineText(channel.name, style = MaterialTheme.typography.titleSmall)
                if (channel.number > 0) Text("N° ${channel.number}", style = MaterialTheme.typography.labelMedium, color = MyTvColors.ContentMuted)
            }
        }
    }
}

/** « reste 52 min » / « reste 1 h 30 » ; null si la durée est inconnue. */
private fun remaining(point: ResumePoint): String? {
    if (point.durationMs <= 0) return null
    val min = ((point.durationMs - point.positionMs).coerceAtLeast(0) / 60_000).toInt()
    return if (min >= 60) "reste ${min / 60} h ${"%02d".format(min % 60)}" else "reste ${min.coerceAtLeast(1)} min"
}

@Composable
private fun HomeCard(onClick: () -> Unit, onLongClick: () -> Unit, modifier: Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        onClick = onClick,
        onLongClick = onLongClick,
        modifier = modifier,
        shape = ClickableSurfaceDefaults.shape(RoundedCornerShape(14.dp)),
        colors = ClickableSurfaceDefaults.colors(
            containerColor = MyTvColors.Surface,
            contentColor = MyTvColors.OnBackground,
            focusedContainerColor = MyTvColors.Accent,
            focusedContentColor = MyTvColors.OnAccent,
        ),
        scale = ClickableSurfaceDefaults.scale(focusedScale = 1.05f),
    ) {
        Column(content = content)
    }
}

/**
 * Bandeau « nouvelle version » : n'apparaît que s'il y a quelque chose à faire. Il ne prend
 * jamais le focus de lui-même (Bas depuis les tuiles y mène).
 */
@Composable
private fun UpdateBanner(state: UpdateState, onInstall: () -> Unit) {
    val (text, button) = when (state) {
        is UpdateState.Available -> "⬆ Nouvelle version ${state.update.version} disponible" to "Installer"
        is UpdateState.Downloading -> {
            val p = if (state.progress >= 0) " ${(state.progress * 100).toInt()} %" else "…"
            "⬇ Téléchargement de la version ${state.update.version}$p" to null
        }
        is UpdateState.Ready -> "Version ${state.update.version} prête : confirme l'installation" to "Installer"
        is UpdateState.NeedsPermission -> PERMISSION_STEP to "Ouvrir le réglage"
        is UpdateState.Failed -> if (state.update != null) state.message to "Réessayer" else return
        else -> return
    }
    Spacer(Modifier.height(18.dp))
    Row(
        Modifier
            .background(MyTvColors.Surface, RoundedCornerShape(12.dp))
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f, fill = false))
        if (button != null) Button(onClick = onInstall) { Text(button) }
    }
}

/** Explication affichée avant d'ouvrir le réglage Android « Installer des applis inconnues ». */
const val PERMISSION_STEP =
    "Pour installer la mise à jour, Android demande d'autoriser Zapo une seule fois : " +
        "dans le menu qui va s'ouvrir, active Zapo (« Autoriser cette source »), puis reviens dans Zapo et appuie encore sur « Installer »."
