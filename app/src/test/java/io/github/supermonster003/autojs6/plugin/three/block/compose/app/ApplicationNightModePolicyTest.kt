package io.github.supermonster003.autojs6.plugin.three.block.compose.app

import android.app.UiModeManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * The night mode recorded with the system (3-Stone AI D224): the four sources of the setting, each with the host light,
 * dark, not readable for now and gone for good.
 */
class ApplicationNightModePolicyTest {

    private val hosts = listOf(false to false, true to false, null to false, null to true)

    @Test
    fun `a chosen mode and following the system do not depend on the host`() {
        hosts.forEach { (dark, absent) ->
            assertEquals(UiModeManager.MODE_NIGHT_YES, ApplicationNightModePolicy.mode(AppearancePreferences.DARK, dark, absent))
            assertEquals(UiModeManager.MODE_NIGHT_NO, ApplicationNightModePolicy.mode(AppearancePreferences.LIGHT, dark, absent))
            assertEquals(UiModeManager.MODE_NIGHT_AUTO, ApplicationNightModePolicy.mode(AppearancePreferences.FOLLOW_SYSTEM, dark, absent))
        }
    }

    @Test
    fun `following AutoJs6 records its appearance`() {
        assertEquals(UiModeManager.MODE_NIGHT_NO, ApplicationNightModePolicy.mode(AppearancePreferences.FOLLOW_HOST, hostDark = false, hostAbsent = false))
        assertEquals(UiModeManager.MODE_NIGHT_YES, ApplicationNightModePolicy.mode(AppearancePreferences.FOLLOW_HOST, hostDark = true, hostAbsent = false))
    }

    @Test
    fun `an unreadable AutoJs6 keeps the recorded mode and a missing one returns to the system`() {
        assertNull(ApplicationNightModePolicy.mode(AppearancePreferences.FOLLOW_HOST, hostDark = null, hostAbsent = false))
        assertEquals(UiModeManager.MODE_NIGHT_AUTO, ApplicationNightModePolicy.mode(AppearancePreferences.FOLLOW_HOST, hostDark = null, hostAbsent = true))
    }
}
