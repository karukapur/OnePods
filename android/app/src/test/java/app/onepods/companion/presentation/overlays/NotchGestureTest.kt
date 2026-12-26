package app.onepods.companion.presentation.overlays

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotchGestureTest {
    @Test fun slowPullOrQuickUpwardFlickCollapses() {
        assertTrue(shouldCollapse(-48f, 0f))
        assertTrue(shouldCollapse(-12f, -900f))
    }

    @Test fun shortPullOrDownwardMotionReturnsToControls() {
        assertFalse(shouldCollapse(-25f, -80f))
        assertFalse(shouldCollapse(-10f, 900f))
        assertFalse(shouldCollapse(0f, -900f))
    }
}
