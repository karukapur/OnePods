package app.onepods.companion.services

import app.onepods.companion.data.Battery
import app.onepods.companion.data.BatteryComponent
import app.onepods.companion.data.BatteryStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class AlertReadingTest {
    private val left = Battery(BatteryComponent.LEFT, 100, BatteryStatus.CHARGING)
    private val right = Battery(BatteryComponent.RIGHT, 99, BatteryStatus.NOT_CHARGING)
    private val case = Battery(BatteryComponent.CASE, 28, BatteryStatus.NOT_CHARGING)

    @Test fun identicalReadingsAreStableAcrossOrderAndDuplicates() {
        val reading = alertReading(listOf(left, right, case))
        assertEquals(AlertReading("L 100%   R 99%   Case 28%", 99), reading)
        assertEquals(reading, alertReading(listOf(right, case, left, right)))
    }

    @Test fun onlyAvailableBudsContributeToThePill() {
        val missing = left.copy(status = BatteryStatus.DISCONNECTED)
        assertEquals(AlertReading("", null), alertReading(emptyList()))
        assertEquals(AlertReading("Case 28%", null), alertReading(listOf(missing, case)))
        assertEquals(0, alertReading(listOf(right.copy(level = 0), case)).level)
    }

    @Test fun waitsForBudBeforeShowingPercentage() {
        val session = AlertSession(emptyList())
        assertEquals(null, session.ready())
        assertEquals(null, session.update(listOf(case)))
        assertEquals(100, session.update(listOf(left))?.level)
        assertEquals(null, session.onWaitExpired())
        assertEquals(99, session.update(listOf(left, right))?.level)
        assertEquals(null, session.update(emptyList()))
    }

    @Test fun lateBatteryUpdatesDetailWithoutResizingFallback() {
        val session = AlertSession(listOf(case))
        assertEquals(AlertReading("Case 28%", null), session.onWaitExpired())
        assertEquals(AlertReading("L 100%", null), session.update(listOf(left)))
        assertEquals(100, AlertSession(listOf(left)).ready()?.level)
    }
}
