package io.github.supermonster003.autojs6.plugin.three.block.compose.app

import android.app.UiModeManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.SystemClock
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The night mode recorded with the system on API 31+ (3-Stone AI D224). Each case saves an appearance, opens the
 * settings screen and checks the mode this process recorded and the night mode the screen is drawn with; the appearance
 * is put back afterwards. [choosingToFollowTheSystemInTheSettingsDrawsTheSystem] matters in a process that started under
 * a recorded mode differing from the system: run `-e held DARK|LIGHT -e class ...#hold` before it, in its own process.
 */
@RunWith(AndroidJUnit4::class)
class ApplicationNightModeDeviceTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context: Context = instrumentation.targetContext
    private val held = InstrumentationRegistry.getArguments().getString("held")
    private lateinit var before: AppearancePreferences
    private var hostBefore: HostAppearance? = null

    @Before
    fun remember() {
        assumeTrue("UiModeManager.setApplicationNightMode needs API 31", Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
        before = AppearancePreferences.read(context)
        hostBefore = HostAppearanceReader.cached(context)
    }

    @After
    fun restore() {
        if (!::before.isInitialized || held != null) return
        HostAppearanceReader.accept(context, hostBefore)
        before.save(context)
        openSettings()
    }

    @Test
    fun theChosenModeAndFollowingTheSystemAreRecorded() {
        assumeTrue(held == null)
        save(AppearancePreferences.DARK)
        assertEquals(true, openSettings())
        assertEquals(UiModeManager.MODE_NIGHT_YES, ApplicationNightModeSync.appliedForTest)

        save(AppearancePreferences.LIGHT)
        assertEquals(false, openSettings())
        assertEquals(UiModeManager.MODE_NIGHT_NO, ApplicationNightModeSync.appliedForTest)

        save(AppearancePreferences.FOLLOW_SYSTEM)
        assertSystem(openSettings())
        assertEquals(UiModeManager.MODE_NIGHT_AUTO, ApplicationNightModeSync.appliedForTest)
    }

    @Test
    fun followingAutoJs6RecordsItsAppearance() {
        assumeTrue(held == null)
        val host = HostAppearanceReader.read(context)
        assumeTrue("AutoJs6 must be installed and expose its settings", host != null)
        HostAppearanceReader.accept(context, host)
        save(AppearancePreferences.FOLLOW_HOST)
        val dark = checkNotNull(host).dark
        assertEquals(dark, openSettings())
        assertEquals(if (dark) UiModeManager.MODE_NIGHT_YES else UiModeManager.MODE_NIGHT_NO, ApplicationNightModeSync.appliedForTest)
    }

    @Test
    fun aHostThatChangedSinceTheLastReadIsFollowed() {
        assumeTrue(held == null)
        val host = HostAppearanceReader.read(context)
        assumeTrue("AutoJs6 must be installed and expose its settings", host != null)
        save(AppearancePreferences.FOLLOW_SYSTEM)
        openSettings()
        // The copy of an earlier process: the screen starts from it and follows the host once it is read again.
        //
        HostAppearanceReader.accept(context, checkNotNull(host).copy(dark = !host.dark))
        save(AppearancePreferences.FOLLOW_HOST)
        assertEquals(host.dark, openSettings())
        assertEquals(if (host.dark) UiModeManager.MODE_NIGHT_YES else UiModeManager.MODE_NIGHT_NO, ApplicationNightModeSync.appliedForTest)
    }

    @Test
    fun choosingToFollowTheSystemInTheSettingsDrawsTheSystem() {
        assumeTrue(held == null)
        // Starts as the process was left by hold(): drawn in the recorded mode.
        //
        val dark = openSettings { it.applyAppearanceChangeTo(AppearancePreferences.FOLLOW_SYSTEM) }
        assertSystem(dark)
        assertEquals(UiModeManager.MODE_NIGHT_AUTO, ApplicationNightModeSync.appliedForTest)
        assertFalse(ApplicationNightModeSync.pending(context))
    }

    /** Records [held] for the next process (device scripts only). */
    @Test
    fun hold() {
        assumeTrue("only with -e held", held != null)
        save(if (held == "DARK") AppearancePreferences.DARK else AppearancePreferences.LIGHT)
        assertEquals(held == "DARK", openSettings())
    }

    private fun save(darkMode: String) {
        AppearancePreferences.read(context).copy(darkMode = darkMode).save(context)
    }

    private fun assertSystem(dark: Boolean) {
        // Automatic schedules depend on the time of day; only the fixed system modes are compared.
        when (context.getSystemService(UiModeManager::class.java).nightMode) {
            UiModeManager.MODE_NIGHT_YES -> assertEquals("system dark", true, dark)
            UiModeManager.MODE_NIGHT_NO -> assertEquals("system light", false, dark)
            else -> Unit
        }
    }

    private fun SettingsActivity.applyAppearanceChangeTo(darkMode: String) {
        save(darkMode)
        refreshAppearance()
    }

    /**
     * Opens the settings screen, lets the host refresh settle, runs [change] and returns whether the screen is drawn dark.
     */
    private fun openSettings(change: ((SettingsActivity) -> Unit)? = null): Boolean {
        var dark = false
        ActivityScenario.launch<SettingsActivity>(Intent(context, SettingsActivity::class.java)).use { scenario ->
            SystemClock.sleep(SETTLE_MILLIS)
            if (change != null) {
                scenario.onActivity(change)
                SystemClock.sleep(2 * SETTLE_MILLIS)
            }
            scenario.onActivity { activity ->
                dark = activity.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
                assertEquals("the palette follows the configuration", dark, activity.appearance.dark)
            }
        }
        return dark
    }

    private companion object {
        const val SETTLE_MILLIS = 1_500L
    }
}
