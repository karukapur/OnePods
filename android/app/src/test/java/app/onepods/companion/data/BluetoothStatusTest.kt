package app.onepods.companion.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BluetoothStatusTest {
    @Test fun onlyASavedDeviceCanReconnect() {
        for (status in BluetoothStatus.entries) {
            if (status == BluetoothStatus.Ready) assertTrue(status.canReconnect(false, false))
            else assertFalse(status.canReconnect(false, false))
        }
    }

    @Test fun doNotInterruptOrDuplicateConnections() {
        assertFalse(BluetoothStatus.Ready.canReconnect(connected = true, busy = false))
        assertFalse(BluetoothStatus.Ready.canReconnect(connected = false, busy = true))
    }

    @Test fun scannerRunsOnlyWithAnEnabledAdapter() {
        assertTrue(BluetoothStatus.Unpaired.enabled)
        assertTrue(BluetoothStatus.Ready.enabled)
        assertFalse(BluetoothStatus.TurningOn.enabled)
        assertFalse(BluetoothStatus.TurningOff.enabled)
        assertFalse(BluetoothStatus.PermissionRequired.enabled)
        assertFalse(BluetoothStatus.Off.enabled)
        assertFalse(BluetoothStatus.Unavailable.enabled)
    }

    @Test fun approvalWaitsForOnAndIsConsumedOnlyOnce() {
        val retry = EnableReconnect()
        retry.onResult(true)
        assertFalse(retry.consume(BluetoothStatus.TurningOn))
        assertTrue(retry.consume(BluetoothStatus.Ready))
        assertFalse(retry.consume(BluetoothStatus.Ready))
    }

    @Test fun externalToggleDenialOrInterruptedEnableCannotScheduleRetry() {
        val retry = EnableReconnect()
        assertFalse(retry.consume(BluetoothStatus.Ready))
        retry.onResult(false)
        assertFalse(retry.consume(BluetoothStatus.Ready))
        for (status in listOf(BluetoothStatus.Off, BluetoothStatus.TurningOff,
            BluetoothStatus.PermissionRequired, BluetoothStatus.Unpaired, BluetoothStatus.Unavailable)) {
            retry.onResult(true)
            assertFalse(retry.consume(status))
            assertFalse(retry.consume(BluetoothStatus.Ready))
        }
    }
}
