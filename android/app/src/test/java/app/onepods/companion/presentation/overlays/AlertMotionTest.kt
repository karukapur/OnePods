package app.onepods.companion.presentation.overlays

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import org.junit.Assert.*
import org.junit.Test

class AlertMotionTest {
    @Test fun maskGrowsFromTheSameCenterWithoutClippingTheFinalCard() {
        val size = Size(320f, 170f)
        var lastWidth = 0f
        for (i in 0..100) {
            val shape = AlertShape(i / 100f)
            val rect = (shape.createOutline(size, LayoutDirection.Ltr, Density(1f)) as Outline.Rounded).roundRect
            assertEquals(160f, (rect.left + rect.right) / 2, .001f)
            assertTrue(rect.width >= lastWidth)
            assertEquals(0f, rect.top, .001f)
            assertTrue(rect.bottom <= size.height)
            if (i == 0) {
                assertEquals(102f, rect.width, .001f)
                assertEquals(29f, rect.height, .001f)
            }
            if (i == 100) assertEquals(size.height, rect.height, .001f)
            lastWidth = rect.width
        }
        assertEquals(size.width, lastWidth, .001f)
    }

    @Test fun releaseContinuesFromDragAndAlwaysReachesZero() {
        for (i in 0..120) {
            val pull = i / 120f
            val start = alertProgress(1f, pull)
            assertTrue(start in .29f..1f)
            assertEquals(0f, alertProgress(1f - start, pull), .0001f)
            assertTrue(collapseMillis(start, 1400f) <= collapseMillis(start, 0f))
        }
        assertEquals(280, collapseMillis(1f, 0f))
        assertEquals(0f, alertProgress(.01f, .5f), .001f)
    }

    @Test fun pillAndCardDoNotBothDisappearAtHandoff() {
        for (i in 0..100) {
            val t = i / 100f
            val pill = 1f - reveal(t, 0f, .24f)
            val card = reveal(t, 0f, .12f)
            assertTrue(pill + card >= .99f)
        }
    }
}
