package app.onepods.companion.presentation.screens

import android.app.NotificationManager
import app.onepods.companion.R
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BackgroundSettingsTest {
    @Test fun appBlockOverridesChannelStatus() {
        for (importance in listOf(null, NotificationManager.IMPORTANCE_NONE, NotificationManager.IMPORTANCE_LOW)) {
            assertEquals(R.string.ongoing_blocked, notificationDescription(false, importance))
        }
    }

    @Test fun missingChannelIsDifferentFromUserOptOut() {
        assertEquals(R.string.ongoing_missing, notificationDescription(true, null))
        assertEquals(R.string.ongoing_hidden, notificationDescription(true, NotificationManager.IMPORTANCE_NONE))
        assertEquals(R.string.ongoing_enabled, notificationDescription(true, NotificationManager.IMPORTANCE_LOW))
    }

    @Test fun deviceAdviceIsSpecificToManufacturer() {
        assertEquals(R.string.background_oneplus, backgroundAdvice("OnePlus"))
        assertEquals(R.string.background_xiaomi, backgroundAdvice("Xiaomi"))
        assertEquals(R.string.background_samsung, backgroundAdvice("SAMSUNG"))
        assertEquals(R.string.background_vivo, backgroundAdvice("vivo"))
        assertNull(backgroundAdvice("Google"))
    }
}
