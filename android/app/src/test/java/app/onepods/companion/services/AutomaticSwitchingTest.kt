package app.onepods.companion.services


import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AutomaticSwitchingTest {
    private val config = AirPodsService.ServiceConfig()

    @Test fun needsBothATriggerAndAnAllowedState() {
        assertFalse(config.allowsAutomaticSwitch("music", "Idle", false))
        config.takeoverWhenMediaStart = true
        assertFalse(config.allowsAutomaticSwitch("music", "Idle", false))
        config.takeoverWhenIdle = true
        assertTrue(config.allowsAutomaticSwitch("music", "Idle", false))
        assertFalse(config.allowsAutomaticSwitch("call", "Idle", false))
        assertFalse(config.allowsAutomaticSwitch("music", "Music", false))
        config.takeoverWhenMusic = true
        assertTrue(config.allowsAutomaticSwitch("music", "Music", false))
    }

    @Test fun callStatesShareOnePreference() {
        config.takeoverWhenRingingCall = true
        config.takeoverWhenCall = true
        for (state in listOf("Call", "Ringing", "Hanging Up")) {
            assertTrue(config.allowsAutomaticSwitch("call", state, false))
            assertFalse(config.allowsAutomaticSwitch("music", state, false))
        }
    }

    @Test fun skipsUnknownStatesAndUnwornAirPods() {
        config.takeoverWhenDisconnected = true
        config.takeoverWhenMediaStart = true
        assertTrue(config.allowsAutomaticSwitch("music", "Disconnected", false))
        assertFalse(config.allowsAutomaticSwitch("music", "Disconnected", true))
        assertFalse(config.allowsAutomaticSwitch("music", null, false))
        assertFalse(config.allowsAutomaticSwitch("music", "Unknown", false))
        assertFalse(config.allowsAutomaticSwitch("other", "Disconnected", false))
    }
}
