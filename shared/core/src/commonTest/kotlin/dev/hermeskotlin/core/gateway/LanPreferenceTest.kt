package dev.hermeskotlin.core.gateway

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LanPreferenceTest {
    @Test
    fun privateAddressesOnly() {
        listOf("10.0.0.2", "172.16.0.1", "172.31.255.254", "192.168.1.10").forEach { assertTrue(LanPreference.accepts(it)) }
        listOf("172.32.0.2", "192.169.0.1", "127.0.0.1", "100.64.0.5", "10.0.0.999", "10.00.1.2", "example.org").forEach {
            assertFalse(LanPreference.accepts(it))
        }
    }

    @Test
    fun requiresStableHealthyRouteAndBacksOffBrokenSockets() {
        val preference = LanPreference()
        assertFalse(preference.ready("a", true, 0))
        assertFalse(preference.ready("b", true, 1000))
        assertFalse(preference.ready("b", false, 2000))
        assertFalse(preference.ready("b", true, 3000))
        assertTrue(preference.ready("b", true, 4000))
        preference.failed("b", 5000)
        assertFalse(preference.ready("b", true, 6000))
        assertFalse(preference.ready("b", true, 8000))
        assertFalse(preference.ready("b", true, 70000))
        assertTrue(preference.ready("b", true, 71000))
    }
}
