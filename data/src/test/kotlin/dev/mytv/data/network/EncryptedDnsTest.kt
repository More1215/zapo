package dev.mytv.data.network

import okhttp3.Dns
import org.junit.Assert.assertEquals
import org.junit.Test
import java.net.InetAddress
import java.net.UnknownHostException

class EncryptedDnsTest {
    /** Résolveur chiffré factice qui échoue toujours (DoH injoignable). */
    private val failingDoh = object : Dns {
        override fun lookup(hostname: String): List<InetAddress> = throw UnknownHostException(hostname)
    }

    @Test fun `premier resolveur en panne, le second repond`() {
        val ok = object : Dns {
            override fun lookup(hostname: String) = listOf(InetAddress.getByName("192.0.2.1"))
        }
        val dns = EncryptedDns(listOf(failingDoh, ok))
        assertEquals("192.0.2.1", dns.lookup("exemple.com").single().hostAddress)
        assertEquals(EncryptedDns.Resolution.ENCRYPTED, dns.lastResolution)
    }
}
