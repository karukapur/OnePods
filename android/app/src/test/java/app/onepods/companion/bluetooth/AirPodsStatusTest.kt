package app.onepods.companion.bluetooth

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AirPodsStatusTest {
    private val idle = BLEManager.AirPodsStatus("test", lastSeen = 1, connectionState = "Disconnected")

    @Test fun firstActiveReportDoesNotNeedASecondAdvertisement() {
        assertFalse(idle.shouldNotify(null))
        assertTrue(idle.copy(lidOpen = true).shouldNotify(null))
        assertTrue(idle.copy(isLeftInEar = true).shouldNotify(null))
        assertTrue(idle.copy(isRightInEar = true).shouldNotify(null))
    }

    @Test fun repeatedReportsRefreshPresenceWithoutTriggeringWork() {
        val open = idle.copy(lidOpen = true)
        assertFalse(open.copy(lastSeen = 2).shouldNotify(open))
        assertTrue(open.copy(lastSeen = 2, isLeftInEar = true).shouldNotify(open))
        assertTrue(idle.shouldNotify(open))
    }
}
