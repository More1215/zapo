package dev.mytv.desktop

import com.sun.jna.platform.win32.Crypt32Util
import dev.mytv.data.network.EncryptedDns
import dev.mytv.data.remote.xtream.XtreamApiFactory
import dev.mytv.data.source.IptvSource
import dev.mytv.data.source.xtream.XtreamSource
import dev.mytv.domain.model.PortalCredentials
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.net.URI
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

const val USER_AGENT = "MyTV/1.0 (Windows)"

/** Réseau de l'appli Windows : même DNS chiffré (DoH) que l'appli Android, pour l'API comme pour la vidéo. */
object Net {
    val dns = EncryptedDns(OkHttpClient.Builder().connectTimeout(5, TimeUnit.SECONDS).build())

    private val http: OkHttpClient = OkHttpClient.Builder()
        .dns(dns)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .callTimeout(45, TimeUnit.SECONDS)
        .addInterceptor { it.proceed(it.request().newBuilder().header("User-Agent", USER_AGENT).build()) }
        .build()

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
        explicitNulls = false
    }

    fun source(credentials: PortalCredentials): IptvSource =
        XtreamSource(credentials, "ts", XtreamApiFactory(http, json), json, http.newBuilder().callTimeout(0, TimeUnit.SECONDS).build())

    /** VPN détecté sur le PC (WireGuard, OpenVPN et la plupart des VPN grand public). Tailscale n'est pas un VPN de confidentialité. */
    fun vpnActive(): Boolean = runCatching {
        NetworkInterface.networkInterfaces().anyMatch { nic ->
            val name = "${nic.name} ${nic.displayName}"
            nic.isUp && !nic.isLoopback && VPN_NAMES.containsMatchIn(name) && !name.contains("tailscale", ignoreCase = true)
        }
    }.getOrDefault(false)

    private val VPN_NAMES = Regex("wireguard|wintun|openvpn|tap-windows|nordlynx|vpn", RegexOption.IGNORE_CASE)

    // ------------------------------------------------------------ relais local pour mpv
    // mpv résoudrait les noms avec le DNS du FAI ; il passe donc par ce petit relais (127.0.0.1
    // seulement) qui résout en DoH puis transmet les octets tels quels (HTTP et HTTPS).

    private val server = ServerSocket(0, 16, InetAddress.getLoopbackAddress())
    val proxyUrl = "http://127.0.0.1:${server.localPort}"
    private val pool = Executors.newCachedThreadPool { Thread(it, "relay").apply { isDaemon = true } }

    fun startRelay() = pool.execute {
        while (true) {
            val client = runCatching { server.accept() }.getOrNull() ?: continue
            pool.execute { runCatching { relay(client) }; runCatching { client.close() } }
        }
    }

    private fun relay(client: Socket) {
        val input = client.getInputStream()
        val head = readHead(input) ?: return
        val requestLine = head.substringBefore("\r\n")
        val (method, target) = requestLine.split(' ').takeIf { it.size == 3 } ?: return
        val upstream: Socket
        if (method == "CONNECT") {
            // HTTPS : tunnel chiffré de bout en bout, on ne voit que l'hôte.
            val (host, port) = target.split(':').let { it[0] to (it.getOrNull(1)?.toIntOrNull() ?: 443) }
            upstream = connect(host, port)
            client.getOutputStream().write("HTTP/1.1 200 Connection established\r\n\r\n".toByteArray())
        } else {
            val uri = URI(target)
            if (uri.scheme != "http") return
            upstream = connect(uri.host, if (uri.port > 0) uri.port else 80)
            val path = (uri.rawPath.ifEmpty { "/" }) + (uri.rawQuery?.let { "?$it" } ?: "")
            val headers = head.substringAfter("\r\n").lines().filterNot { it.startsWith("Proxy-", ignoreCase = true) }.joinToString("\r\n")
            upstream.getOutputStream().write("$method $path ${requestLine.substringAfterLast(' ')}\r\n$headers".toByteArray(Charsets.ISO_8859_1))
        }
        upstream.use {
            pool.execute { runCatching { input.copyTo(it.getOutputStream()) }; runCatching { it.shutdownOutput() } }
            it.getInputStream().copyToFlushing(client.getOutputStream())
        }
    }

    private fun connect(host: String, port: Int): Socket {
        val ip = dns.lookup(host).first()
        return Socket().apply { connect(InetSocketAddress(ip, port), 10_000); tcpNoDelay = true }
    }

    /** En-tête HTTP jusqu'à la ligne vide (incluse). 16 Ko max. */
    private fun readHead(input: InputStream): String? {
        val buf = StringBuilder()
        while (buf.length < 16_384) {
            val b = input.read()
            if (b < 0) return null
            buf.append(b.toChar())
            if (buf.endsWith("\r\n\r\n")) return buf.toString()
        }
        return null
    }

    private fun InputStream.copyToFlushing(out: OutputStream) {
        val buffer = ByteArray(64 * 1024)
        while (true) {
            val n = read(buffer)
            if (n < 0) return
            out.write(buffer, 0, n)
            out.flush()
        }
    }
}

/** Identifiants du portail, chiffrés par Windows (DPAPI) : lisibles seulement par ce compte Windows sur ce PC. */
object Store {
    private val file = File(System.getenv("APPDATA") ?: System.getProperty("user.home"), "Zapo/portal.bin")

    fun load(): PortalCredentials? = runCatching {
        val (url, user, pass) = String(Crypt32Util.cryptUnprotectData(file.readBytes()), Charsets.UTF_8).split('\u0000')
        PortalCredentials(url, user, pass)
    }.getOrNull()

    fun save(c: PortalCredentials) {
        file.parentFile.mkdirs()
        file.writeBytes(Crypt32Util.cryptProtectData(listOf(c.serverUrl, c.username, c.password).joinToString("\u0000").toByteArray(Charsets.UTF_8)))
    }

    fun clear() {
        file.delete()
    }
}
