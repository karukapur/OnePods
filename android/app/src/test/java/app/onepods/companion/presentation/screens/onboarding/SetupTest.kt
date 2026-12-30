package app.onepods.companion.presentation.screens.onboarding

import org.junit.Assert.assertEquals
import org.junit.Test

class SetupTest {
    @Test fun supportedDeviceGoesDirectlyFromPrivacyToPermissions() {
        assertEquals(listOf(SetupStep.Welcome, SetupStep.Privacy, SetupStep.Permissions), setupSteps(true, 35))
    }

    @Test fun unsupportedDeviceGetsTheCompatibilityChoiceBeforePermissions() {
        assertEquals(listOf(SetupStep.Welcome, SetupStep.Privacy, SetupStep.Compatibility,
            SetupStep.Permissions), setupSteps(false, 35))
    }

    @Test fun deniedAccessCanBeRetriedOrOpenedInSettings() {
        assertEquals(AccessAction.Request, accessAction(granted = false, denied = false, rationale = false))
        assertEquals(AccessAction.Request, accessAction(granted = false, denied = true, rationale = true))
        assertEquals(AccessAction.Settings, accessAction(granted = false, denied = true, rationale = false))
        assertEquals(AccessAction.Granted, accessAction(granted = true, denied = true, rationale = false))
    }

    @Test fun liveAlertsFollowPermissionsOnlyOnSupportedVersions() {
        for (supported in listOf(true, false)) {
            assertEquals(setupSteps(supported, 35) + SetupStep.LiveAlerts, setupSteps(supported, 36))
            assertEquals(SetupStep.LiveAlerts, setupSteps(supported, 37).last())
        }
    }

    @Test fun notificationAndPromotionAccessAreSeparate() {
        assertEquals(AlertAction.Request, alertAction(false, false, true, true))
        assertEquals(AlertAction.Notifications, alertAction(false, true, false, true))
        assertEquals(AlertAction.Promotion, alertAction(true, false, false, true))
        assertEquals(AlertAction.Enable, alertAction(true, false, true, false))
        assertEquals(AlertAction.Finish, alertAction(true, true, true, true))
    }
}
