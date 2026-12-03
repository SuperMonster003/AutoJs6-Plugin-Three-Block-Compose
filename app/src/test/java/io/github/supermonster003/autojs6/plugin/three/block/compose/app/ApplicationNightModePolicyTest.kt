package io.github.supermonster003.autojs6.plugin.three.block.compose.app

import android.app.UiModeManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * The night mode recorded with the system (3-Stone AI D224, Splash Q4): the four sources of the setting, each with the
 * host light, dark, following the system, not readable for now and gone for good.
 */
class ApplicationNightModePolicyTest {

    private val hosts = listOf(false, true).flatMap { dark -> listOf(host(dark), host(dark, followsSystem = true)) }

    @Test
    fun `a chosen mode and following the system do not depend on the host`() {
        (hosts + null).forEach { host ->
            listOf(false, true).forEach { absent ->
                assertEquals(UiModeManager.MODE_NIGHT_YES, ApplicationNightModePolicy.mode(AppearancePreferences.DARK, host, absent))
                assertEquals(UiModeManager.MODE_NIGHT_NO, ApplicationNightModePolicy.mode(AppearancePreferences.LIGHT, host, absent))
                assertEquals(UiModeManager.MODE_NIGHT_AUTO, ApplicationNightModePolicy.mode(AppearancePreferences.FOLLOW_SYSTEM, host, absent))
            }
        }
    }

    @Test
    fun `following AutoJs6 records its appearance`() {
        assertEquals(UiModeManager.MODE_NIGHT_NO, follow(host(dark = false)))
        assertEquals(UiModeManager.MODE_NIGHT_YES, follow(host(dark = true)))
    }

    @Test
    fun `an AutoJs6 that follows the system is recorded as automatic`() {
        listOf(false, true).forEach { dark -> assertEquals(UiModeManager.MODE_NIGHT_AUTO, follow(host(dark, followsSystem = true))) }
    }

    @Test
    fun `an unreadable AutoJs6 keeps the recorded mode and a missing one returns to the system`() {
        assertNull(follow(null))
        assertEquals(UiModeManager.MODE_NIGHT_AUTO, follow(null, hostAbsent = true))
    }

    private fun follow(host: HostAppearance?, hostAbsent: Boolean = false) =
        ApplicationNightModePolicy.mode(AppearancePreferences.FOLLOW_HOST, host, hostAbsent)

    private fun host(dark: Boolean, followsSystem: Boolean = false) = HostAppearance("en", dark, -0x1000000, -0x1000000, followsSystem)
}
