package dev.hermeskotlin.core.gateway

/** Two consecutive anonymous status probes before moving a healthy chat. */
class LanPreference {
    private var previous: String? = null
    private var blocked: String? = null
    private var until = 0L

    fun failed(url: String, now: Long) {
        previous = null
        blocked = url
        until = now + 60_000
    }

    fun ready(url: String, healthy: Boolean, now: Long): Boolean {
        if (!healthy || blocked == url && now < until) {
            previous = null
            return false
        }
        val confirmed = previous == url
        previous = if (confirmed) null else url
        return confirmed
    }

    companion object {
        /** Limit automatic discovery to explicit RFC 1918 literals. Never resolve arbitrary DNS names. */
        fun accepts(host: String): Boolean {
            val parts = host.split('.')
            if (parts.size != 4) return false
            val ip = parts.map { part ->
                val n = part.toIntOrNull() ?: return false
                if (n !in 0..255 || n.toString() != part) return false
                n
            }
            return ip[0] == 10 || ip[0] == 172 && ip[1] in 16..31 || ip[0] == 192 && ip[1] == 168
        }
    }
}
