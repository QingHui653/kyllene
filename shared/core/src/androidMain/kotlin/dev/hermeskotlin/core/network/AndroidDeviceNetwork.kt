package dev.hermeskotlin.core.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import dev.hermeskotlin.core.gateway.LanPreference

/**
 * Online while Android has a default network. Whether it reaches the internet doesn't matter: a local network
 * without it is just where a gateway on the same Wi-Fi answers.
 */
class AndroidDeviceNetwork(context: Context) : DeviceNetwork {
    private val connectivity = context.getSystemService(ConnectivityManager::class.java)

    override fun onLan(host: String): Boolean {
        if (!LanPreference.accepts(host)) return false
        val manager = connectivity ?: return false
        return runCatching {
            val network = manager.activeNetwork ?: return false
            val caps = manager.getNetworkCapabilities(network) ?: return false
            if (!caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) &&
                !caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) return false
            val target = host.split('.').map { it.toInt() }
            manager.getLinkProperties(network)?.linkAddresses?.any { link ->
                val bytes = link.address.address
                bytes.size == 4 && link.prefixLength in 1..32 && target.indices.all { i ->
                    val shift = (8 - (link.prefixLength - 8 * i).coerceIn(0, 8))
                    ((bytes[i].toInt() and 255) shr shift) == (target[i] shr shift)
                }
            } == true
        }.getOrDefault(false)
    }

    override fun online(): Boolean = runCatching { connectivity?.activeNetwork != null }.getOrNull() ?: true
}
