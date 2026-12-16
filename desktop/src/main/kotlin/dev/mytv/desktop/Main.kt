package dev.mytv.desktop

import androidx.compose.foundation.Image
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import dev.mytv.data.source.IptvSource
import dev.mytv.data.source.xtream.XtreamAuthException
import dev.mytv.domain.model.AccountStatus
import dev.mytv.domain.model.PortalCredentials
import dev.mytv.domain.util.ServerUrl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.Normalizer

fun main() {
    // libmpv-2.dll est livré dans le dossier « resources » de l'appli.
    System.getProperty("compose.application.resources.dir")?.let { System.setProperty("jna.library.path", it) }
    Net.startRelay()
    application {
        val window = rememberWindowState(size = DpSize(1280.dp, 760.dp))
        val keys = remember { mutableStateOf<((KeyEvent) -> Boolean)?>(null) }
        Window(
            onCloseRequest = ::exitApplication, title = "Zapo", state = window, icon = painterResource("icon.png"),
            onPreviewKeyEvent = { it.type == KeyEventType.KeyDown && keys.value?.invoke(it) == true },
        ) {
            MaterialTheme(colorScheme = darkColorScheme(primary = Accent, onPrimary = OnAccent, background = Bg, surface = Bg, onBackground = Text1, onSurface = Text1)) {
                Surface(Modifier.fillMaxSize(), color = Bg) {
                    var credentials by remember { mutableStateOf(Store.load()) }
                    val c = credentials
                    if (c == null) Login { Store.save(it); credentials = it }
                    else Browser(c, window, keys, onLogout = { Store.clear(); credentials = null })
                }
            }
        }
    }
}

private val Accent = Color(0xFFFFC53D)
// Palette Zapo « Nuit jaune » (design/esquisses.html, direction A), la même que sur la TV.
private val Bg = Color(0xFF121212)
private val Muted = Color(0xFF9A9890)
private val Text1 = Color(0xFFF5F3EE)
private val OnAccent = Color(0xFF151515)

// ------------------------------------------------------------------ connexion

@Composable
private fun Login(onLogged: (PortalCredentials) -> Unit) {
    var url by remember { mutableStateOf("") }
    var user by remember { mutableStateOf("") }
    var pass by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun submit() {
        val server = ServerUrl.normalize(url) ?: run { error = "Adresse du serveur invalide"; return }
        val c = PortalCredentials(server, user.trim(), pass)
        busy = true
        error = null
        scope.launch {
            error = try {
                val account = withContext(Dispatchers.IO) { Net.source(c).authenticate() }
                if (account.status == AccountStatus.ACTIVE) null.also { onLogged(c) } else "Abonnement inactif ou expiré"
            } catch (_: XtreamAuthException) {
                "Identifiants refusés"
            } catch (e: Exception) {
                "Serveur injoignable ou ce n'est pas un portail Xtream"
            }
            busy = false
        }
    }

    Column(Modifier.fillMaxSize().padding(48.dp), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Image(painterResource("zapo-wordmark.svg"), contentDescription = "Zapo", modifier = Modifier.height(64.dp).aspectRatio(167f / 76f))
        Text("Ajouter un portail Xtream", color = Muted)
        OutlinedTextField(url, { url = it }, label = { Text("Serveur (ex. http://exemple.com:8080)") }, singleLine = true, modifier = Modifier.width(420.dp))
        OutlinedTextField(user, { user = it }, label = { Text("Nom d'utilisateur") }, singleLine = true, modifier = Modifier.width(420.dp))
        OutlinedTextField(pass, { pass = it }, label = { Text("Mot de passe") }, singleLine = true, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.width(420.dp))
        Button(onClick = ::submit, enabled = !busy && url.isNotBlank() && user.isNotBlank()) { Text(if (busy) "Connexion…" else "Se connecter") }
        error?.let { Text(it, color = Color(0xFFFF6B6B)) }
    }
}

// ------------------------------------------------------------------ catalogue + lecteur

private enum class Tab(val label: String) { LIVE("Live TV"), MOVIES("Films"), SERIES("Séries") }

private data class Category(val id: String?, val name: String)

/** Une ligne de liste. [play] donne l'URL du flux ; null = série (ouvre la liste des épisodes). */
private class Item(val title: String, val categoryId: String?, val play: (() -> String)?, val seriesId: Long? = null) {
    val key = fold(title)
}

private class Catalog(val categories: List<Category>, val items: List<Item>)

private fun fold(s: String) = Normalizer.normalize(s, Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "").lowercase()

private suspend fun load(source: IptvSource, tab: Tab): Catalog = withContext(Dispatchers.IO) {
    val all = Category(null, "Tout")
    when (tab) {
        Tab.LIVE -> Catalog(
            listOf(all) + source.liveCategories().map { Category(it.id, it.name) },
            source.liveChannels().map { ch -> Item(listOfNotNull(ch.number, ch.name).joinToString("  "), ch.categoryId, { source.liveStreamUrl(ch.streamId) }) },
        )
        Tab.MOVIES -> Catalog(
            listOf(all) + source.movieCategories().map { Category(it.id, it.name) },
            source.movies().map { m -> Item(m.name, m.categoryId, { source.movieUrl(m.streamId, m.extension) }) },
        )
        Tab.SERIES -> Catalog(
            listOf(all) + source.seriesCategories().map { Category(it.id, it.name) },
            source.series().map { s -> Item(s.name, s.categoryId, null, s.seriesId) },
        )
    }
}

private suspend fun episodes(source: IptvSource, seriesId: Long): List<Item> = withContext(Dispatchers.IO) {
    source.seriesDetails(seriesId).seasons.flatMap { season ->
        season.episodes.map { ep -> Item("S${ep.season} E${ep.number}  ${ep.title}", null, { source.episodeUrl(ep.id, ep.containerExtension) }) }
    }
}

@Composable
private fun Browser(
    credentials: PortalCredentials,
    window: WindowState,
    keys: androidx.compose.runtime.MutableState<((KeyEvent) -> Boolean)?>,
    onLogout: () -> Unit,
) {
    val source = remember(credentials) { Net.source(credentials) }
    val scope = rememberCoroutineScope()
    var tab by remember { mutableStateOf(Tab.LIVE) }
    val catalogs = remember(source) { mutableStateMapOf<Tab, Catalog>() }
    var loadError by remember { mutableStateOf(false) }
    var categoryId by remember { mutableStateOf<String?>(null) }
    var query by remember { mutableStateOf("") }
    var series by remember { mutableStateOf<Pair<String, List<Item>>?>(null) }
    var playing by remember { mutableStateOf<Item?>(null) }
    var status by remember { mutableStateOf("") }
    var fullscreen by remember { mutableStateOf(false) }
    var vpn by remember { mutableStateOf(Net.vpnActive()) }
    var retry by remember { mutableStateOf(0) }

    LaunchedEffect(source, tab, retry) {
        loadError = false
        if (tab !in catalogs) runCatching { load(source, tab) }.onSuccess { catalogs[tab] = it }.onFailure { loadError = true }
    }
    val catalog = catalogs[tab]
    val q = fold(query.trim())
    val visible = remember(catalog, categoryId, q, series) {
        series?.second ?: catalog?.items.orEmpty().filter { (categoryId == null || it.categoryId == categoryId) && (q.isEmpty() || q in it.key) }
    }
    val currentVisible by rememberUpdatedState(visible)

    lateinit var mpv: Mpv
    fun play(item: Item) {
        playing = item
        status = "Chargement…"
        scope.launch(Dispatchers.IO) { item.play?.invoke()?.let(mpv::play) }
    }
    fun zap(delta: Int) {
        if (tab != Tab.LIVE || series != null) return
        currentVisible.getOrNull(currentVisible.indexOf(playing) + delta)?.let(::play)
    }
    mpv = remember {
        Mpv { event ->
            scope.launch {
                when (event) {
                    Mpv.Event.Playing -> status = ""
                    Mpv.Event.Failed -> status = "Lecture impossible : flux indisponible"
                    Mpv.Event.DoubleClick -> fullscreen = !fullscreen
                }
            }
        }
    }
    DisposableEffect(mpv) {
        // Raccourcis : F11 plein écran, Échap pour en sortir, Page préc./suiv. pour zapper.
        // En plein écran, les flèches et Espace pilotent la lecture.
        keys.value = { e ->
            when {
                e.key == Key.F11 -> { fullscreen = !fullscreen; true }
                e.key == Key.PageUp -> { zap(-1); true }
                e.key == Key.PageDown -> { zap(1); true }
                !fullscreen -> false
                e.key == Key.Escape -> { fullscreen = false; true }
                e.key == Key.DirectionUp -> { zap(-1); true }
                e.key == Key.DirectionDown -> { zap(1); true }
                e.key == Key.Spacebar -> { mpv.togglePause(); true }
                e.key == Key.DirectionLeft -> { mpv.seek(-10); true }
                e.key == Key.DirectionRight -> { mpv.seek(30); true }
                else -> false
            }
        }
        onDispose { keys.value = null; mpv.destroy() }
    }
    LaunchedEffect(fullscreen) { window.placement = if (fullscreen) WindowPlacement.Fullscreen else WindowPlacement.Floating }
    // L'état du VPN peut changer pendant l'utilisation (connexion / déconnexion).
    LaunchedEffect(Unit) { while (true) { delay(10_000); vpn = Net.vpnActive() } }

    Column(Modifier.fillMaxSize()) {
        if (!fullscreen) Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource("zapo-wordmark.svg"), contentDescription = "Zapo", modifier = Modifier.height(30.dp).aspectRatio(167f / 76f))
            Spacer(Modifier.width(24.dp))
            Tab.entries.forEach { t ->
                TextButton(
                    onClick = { tab = t; categoryId = null; series = null; query = "" },
                    colors = if (t == tab) ButtonDefaults.textButtonColors(containerColor = Accent, contentColor = OnAccent)
                    else ButtonDefaults.textButtonColors(contentColor = Text1),
                ) { Text(t.label) }
            }
            Spacer(Modifier.weight(1f))
            if (vpn) Text("🔒 VPN actif", color = Color(0xFF6BCB77))
            TextButton(onClick = { mpv.stop(); onLogout() }) { Text("Changer de portail") }
        }
        Row(Modifier.fillMaxSize()) {
            // Largeur 0 en plein écran plutôt que retirées : la zone vidéo ne doit jamais être recréée.
            LazyColumn(Modifier.width(if (fullscreen) 0.dp else 220.dp).fillMaxHeight()) {
                items(catalog?.categories.orEmpty()) { cat ->
                    Line(cat.name, cat.id == categoryId && series == null) { categoryId = cat.id; series = null }
                }
            }
            Column(Modifier.width(if (fullscreen) 0.dp else 360.dp).fillMaxHeight()) {
                if (series != null) {
                    Line("←  ${series!!.first}", false) { series = null }
                } else {
                    OutlinedTextField(query, { query = it }, placeholder = { Text("Rechercher") }, singleLine = true, modifier = Modifier.fillMaxWidth().padding(8.dp))
                }
                when {
                    loadError -> Column(Modifier.padding(16.dp)) {
                        Text("Impossible de charger la liste.", color = Muted)
                        Button(onClick = { retry++ }) { Text("Réessayer") }
                    }
                    catalog == null -> Text("Chargement…", color = Muted, modifier = Modifier.padding(16.dp))
                    visible.isEmpty() -> Text("Aucun résultat", color = Muted, modifier = Modifier.padding(16.dp))
                }
                LazyColumn(Modifier.fillMaxSize()) {
                    items(visible) { item ->
                        Line(item.title, item === playing) {
                            val id = item.seriesId
                            if (id == null) play(item)
                            else scope.launch { runCatching { episodes(source, id) }.onSuccess { series = item.title to it } }
                        }
                    }
                }
            }
            Column(Modifier.weight(1f).fillMaxHeight().background(Color.Black)) {
                mpv.View(Modifier.weight(1f).fillMaxWidth())
                if (!fullscreen) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = mpv::togglePause) { Text("⏯ Pause") }
                        TextButton(onClick = { mpv.seek(-10) }) { Text("−10 s") }
                        TextButton(onClick = { mpv.seek(30) }) { Text("+30 s") }
                        TextButton(onClick = mpv::cycleAudio) { Text("Audio") }
                        TextButton(onClick = mpv::cycleSubtitles) { Text("Sous-titres") }
                        TextButton(onClick = { fullscreen = true }) { Text("⛶ Plein écran") }
                    }
                    Text(
                        status.ifEmpty { playing?.title ?: "Choisis une chaîne, un film ou un épisode" },
                        color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 12.dp, bottom = 10.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun Line(text: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        color = if (selected) OnAccent else Text1,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 1.dp)
            .background(if (selected) Accent else Color.Transparent, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick).padding(horizontal = 10.dp, vertical = 8.dp),
    )
}
