package dev.mytv.desktop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.SwingPanel
import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.Pointer
import java.awt.Canvas
import java.awt.Color

/** Les quelques fonctions de libmpv dont on a besoin (API C stable de mpv). */
@Suppress("FunctionName")
private interface LibMpv : Library {
    fun mpv_create(): Pointer?
    fun mpv_initialize(ctx: Pointer): Int
    fun mpv_set_option_string(ctx: Pointer, name: String, data: String): Int
    fun mpv_command(ctx: Pointer, args: Array<String?>): Int
    fun mpv_wait_event(ctx: Pointer, timeout: Double): Pointer
    fun mpv_terminate_destroy(ctx: Pointer)
}

/**
 * Lecteur mpv dessiné dans une zone de la fenêtre (décodage par la carte graphique).
 * Intégré ainsi, mpv ne reçoit ni souris ni clavier : les commandes viennent de l'appli.
 */
class Mpv(private val onEvent: (Event) -> Unit) {
    enum class Event { Playing, Failed, DoubleClick }

    private val lib = Native.load("libmpv-2", LibMpv::class.java)
    private val ctx = lib.mpv_create() ?: error("libmpv indisponible")
    val canvas = Canvas().apply {
        background = Color.BLACK
        // Le clavier reste à l'appli (raccourcis), le double-clic bascule le plein écran.
        isFocusable = false
        addMouseListener(object : java.awt.event.MouseAdapter() {
            override fun mouseClicked(e: java.awt.event.MouseEvent) {
                if (e.clickCount == 2) onEvent(Event.DoubleClick)
            }
        })
    }
    @Volatile private var started = false

    /** Appelé quand la zone vidéo existe à l'écran (mpv a besoin de son handle de fenêtre). */
    private fun start() {
        if (started) return
        started = true
        mapOf(
            "wid" to Native.getComponentID(canvas).toString(),
            "hwdec" to "auto-safe",          // décodage matériel : le CPU reste quasi au repos
            "vo" to "gpu",
            "osc" to "no",
            "input-default-bindings" to "no",
            "osd-level" to "1",
            "keep-open" to "no",
            "ytdl" to "no",
            "cache" to "yes",
            // Tampons réduits (défaut mpv : 150 Mo) : la RAM reste basse, le direct n'en a pas besoin.
            "demuxer-max-bytes" to "32MiB",
            "demuxer-max-back-bytes" to "8MiB",
            "network-timeout" to "15",
            "user-agent" to USER_AGENT,
            // Tout le trafic vidéo passe par le relais local : DNS chiffré, comme le reste de l'appli.
            "http-proxy" to Net.proxyUrl,
            "config" to "no",                // n'importe pas un mpv.conf trouvé sur le PC
            "terminal" to "no",
        ).forEach { (k, v) -> lib.mpv_set_option_string(ctx, k, v) }
        // Dépannage : MYTV_MPV_LOG=chemin écrit le journal de mpv (désactivé par défaut).
        System.getenv("MYTV_MPV_LOG")?.let { lib.mpv_set_option_string(ctx, "log-file", it) }
        lib.mpv_initialize(ctx)
        Thread(::eventLoop, "mpv-events").apply { isDaemon = true }.start()
    }

    fun play(url: String) = command("loadfile", url)
    fun stop() = command("stop")
    fun togglePause() = command("cycle", "pause")
    fun seek(seconds: Int) = command("seek", seconds.toString())
    fun cycleAudio() = command("cycle", "aid")
    fun cycleSubtitles() = command("cycle", "sid")

    private fun command(vararg args: String) {
        if (started) lib.mpv_command(ctx, arrayOf(*args, null))
    }

    private fun eventLoop() {
        while (true) {
            val ev = lib.mpv_wait_event(ctx, -1.0)
            val data = ev.getPointer(16)
            when (ev.getInt(0)) {
                EVENT_SHUTDOWN -> return
                EVENT_FILE_LOADED -> onEvent(Event.Playing)
                EVENT_END_FILE -> if (data.getInt(0) == END_REASON_ERROR) onEvent(Event.Failed)
            }
        }
    }

    fun destroy() {
        if (started) lib.mpv_terminate_destroy(ctx)
    }

    @Composable
    fun View(modifier: Modifier) {
        SwingPanel(factory = { canvas }, modifier = modifier)
        DisposableEffect(Unit) {
            val listener = object : java.awt.event.HierarchyListener {
                override fun hierarchyChanged(e: java.awt.event.HierarchyEvent) {
                    if (canvas.isDisplayable) start()
                }
            }
            canvas.addHierarchyListener(listener)
            if (canvas.isDisplayable) start()
            onDispose { canvas.removeHierarchyListener(listener) }
        }
    }

    private companion object {
        const val EVENT_SHUTDOWN = 1
        const val EVENT_END_FILE = 7
        const val EVENT_FILE_LOADED = 8
        const val END_REASON_ERROR = 4
    }
}
