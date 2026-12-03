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
 * The night mode recorded with the system on API 31+ (3-Stone AI D224, Splash Q4). Each case saves an appearance, opens the
 * settings screen and checks the mode this process recorded and the night mode the screen is drawn with; the appearance
 * is put back afterwards. [choosingToFollowTheSystemInTheSettingsDrawsTheSystem] and
 * [aHostThatBeginsToFollowTheSystemDrawsTheSystem] matter in a process that started under a recorded mode differing
 * from the system: run `-e held DARK|LIGHT -e class ...#hold` before each, in its own process. AutoJs6 is stood for by
 * [HostAppearanceReader.reader] where a case needs a given host.
 */
@RunWith(AndroidJUnit4::class)
class ApplicationNightModeDeviceTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context: Context = instrumentation.targetContext
    private val held = InstrumentationRegistry.getArguments().getString("held")
    private lateinit var before: AppearancePreferences
    private var hostBefore: HostAppearance? = null
    private var readerBefore: ((Context) -> HostAppearance?)? = null

    @Before
    fun remember() {
        assumeTrue("UiModeManager.setApplicationNightMode needs API 31", Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
        before = AppearancePreferences.read(context)
        hostBefore = HostAppearanceReader.cached(context)
        readerBefore = HostAppearanceReader.reader
    }

    @After
    fun restore() {
        readerBefore?.let { HostAppearanceReader.reader = it }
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
    fun followingAutoJs6RecordsItsAppearanceAndKeepsItWhileItIsNotReadable() {
        assumeTrue(held == null)
        save(AppearancePreferences.FOLLOW_HOST)
        follow(host(dark = true))
        assertEquals(true, openSettings())
        assertEquals(UiModeManager.MODE_NIGHT_YES, ApplicationNightModeSync.appliedForTest)
        if (hostInstalled()) {
            // An AutoJs6 that does not answer for now keeps the recorded mode.
            follow(null)
            openSettings()
            assertEquals(UiModeManager.MODE_NIGHT_YES, ApplicationNightModeSync.appliedForTest)
        }
        follow(host(dark = false))
        assertEquals(false, openSettings())
        assertEquals(UiModeManager.MODE_NIGHT_NO, ApplicationNightModeSync.appliedForTest)
        // An AutoJs6 that follows the system (Splash Q4).
        follow(host(systemNight(), followsSystem = true))
        assertSystem(openSettings())
        assertEquals(UiModeManager.MODE_NIGHT_AUTO, ApplicationNightModeSync.appliedForTest)
        assertEquals(true, HostAppearanceReader.cached(context)?.followsSystem)
    }

    @Test
    fun aHostThatChangedSinceTheLastReadIsFollowed() {
        assumeTrue(held == null)
        listOf(true, false).forEach { dark ->
            save(AppearancePreferences.FOLLOW_SYSTEM)
            openSettings()
            // The copy of an earlier process: the screen starts from it and follows the host once it is read again.
            HostAppearanceReader.reader = { host(dark) }
            HostAppearanceReader.accept(context, host(!dark))
            save(AppearancePreferences.FOLLOW_HOST)
            assertEquals(dark, openSettings())
            assertEquals(if (dark) UiModeManager.MODE_NIGHT_YES else UiModeManager.MODE_NIGHT_NO, ApplicationNightModeSync.appliedForTest)
        }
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

    @Test
    fun aHostThatBeginsToFollowTheSystemDrawsTheSystem() {
        assumeTrue(held == null)
        // Starts as the process was left by hold(); AutoJs6 follows the system and the screen begins to follow AutoJs6.
        HostAppearanceReader.reader = { host(systemNight(), followsSystem = true) }
        val dark = openSettings { it.applyAppearanceChangeTo(AppearancePreferences.FOLLOW_HOST) }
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

    /** Stands for AutoJs6 from now on and accepts [host] as if just read. */
    private fun follow(host: HostAppearance?) {
        HostAppearanceReader.reader = { host }
        HostAppearanceReader.accept(context, host)
    }

    private fun host(dark: Boolean, followsSystem: Boolean = false) =
        (hostBefore ?: HostAppearance("en-US", false, -0x1000000, -0x1000000)).copy(dark = dark, followsSystem = followsSystem)

    /** What an AutoJs6 that follows the system reports as its night mode. */
    private fun systemNight() = context.getSystemService(UiModeManager::class.java).nightMode == UiModeManager.MODE_NIGHT_YES

    private fun hostInstalled() =
        runCatching { context.packageManager.getApplicationInfo("org.autojs.autojs6", 0).enabled }.getOrDefault(false)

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
