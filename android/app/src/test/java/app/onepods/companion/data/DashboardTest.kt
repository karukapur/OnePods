package app.onepods.companion.data

import app.onepods.companion.R
import app.onepods.companion.presentation.components.available
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DashboardTest {
    @Test fun missingReadingsAreDifferentFromAnEmptyBattery() {
        for (component in listOf(BatteryComponent.LEFT, BatteryComponent.RIGHT, BatteryComponent.CASE)) {
            assertFalse(Battery(component, 75, BatteryStatus.DISCONNECTED).available())
            assertFalse(Battery(component, -1, BatteryStatus.NOT_CHARGING).available())
            assertFalse(Battery(component, 101, BatteryStatus.CHARGING).available())
            assertTrue(Battery(component, 0, BatteryStatus.NOT_CHARGING).available())
            assertTrue(Battery(component, 100, BatteryStatus.CHARGING).available())
            assertTrue(Battery(component, 80, BatteryStatus.OPTIMIZED_CHARGING).available())
        }
    }

    @Test fun bothPro2VariantsUseMatchingBudsCaseAndAlert() {
        for (model in listOf(AirPodsPro2Lightning(), AirPodsPro2USBC())) {
            assertEquals(R.drawable.airpods_pro_2_left, model.leftBudsRes)
            assertEquals(R.drawable.airpods_pro_2_right, model.rightBudsRes)
            assertEquals(R.drawable.airpods_pro_2_case, model.caseRes)
            assertEquals(R.drawable.airpods_pro_2_buds, model.budsRes)
        }
    }

    @Test fun everyModelHasSeparateEarbudArtwork() {
        for (model in AirPodsModels.models) {
            assertEquals(model.name, 4, setOf(model.budsRes, model.leftBudsRes, model.rightBudsRes, model.caseRes).size)
        }
    }
}
