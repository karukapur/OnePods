package app.onepods.companion.presentation.overlays

import kotlin.math.PI
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NotchBudMotionTest {
    @Test fun budsStayInsideHeaderAndApartThroughoutLoop() {
        // Visible half-extents in dp, including the two-degree tilt.
        val halfWidth = 8.76f
        val halfHeight = 12f
        for (frame in 0..600) {
            val phase = (2 * PI * frame / 600).toFloat()
            val left = notchBudOffset(phase, -1)
            val right = notchBudOffset(phase, 1)
            assertTrue(left.x + halfWidth < right.x - halfWidth)
            for (bud in listOf(left, right)) {
                assertTrue(abs(bud.x) + halfWidth < 22f)
                assertTrue(abs(bud.y) + halfHeight < 22f)
            }
        }
    }

    @Test fun driftIsSubtleAndLoopsContinuously() {
        for (side in listOf(-1, 1)) {
            val start = notchBudOffset(0f, side)
            val end = notchBudOffset((2 * PI).toFloat(), side)
            assertEquals(start.x, end.x, .0001f)
            assertEquals(start.y, end.y, .0001f)
            val opposite = notchBudOffset(PI.toFloat(), side)
            assertTrue(abs(start.x - opposite.x) in .1f..1.3f)
            assertTrue(abs(start.y - opposite.y) in 1f..2.3f)
        }
    }
}
