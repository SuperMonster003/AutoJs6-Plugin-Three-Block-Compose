package io.github.supermonster003.autojs6.plugin.three.block.compose.app

import android.content.ComponentCallbacks
import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import java.lang.ref.WeakReference
import java.util.Locale

/**
 * Base of the plugin's own screens (roadmap F.5). They run in the plugin process without any host class
 * loader; the appearance (language, dark mode, theme color) follows AutoJs6 through the official settings
 * Provider unless overridden in this plugin's settings. Only presentation refreshes; no renderer or script
 * state lives here.
 */
internal abstract class StandaloneActivity : ComponentActivity() {
    internal var appearance: HostAppearance by mutableStateOf(HostAppearance("en", false, AppearancePreferences.DEFAULT_COLOR, AppearancePreferences.DEFAULT_COLOR))
        private set
    private var refreshGeneration = 0

    /**
     * The configuration of the process reaches the application after the page got its own and sets the resources of the
     * page back to the appearance it was created with; it also carries the system's night mode once the recorded one changed.
     */
    private val processConfiguration = object : ComponentCallbacks {
        override fun onConfigurationChanged(newConfig: Configuration) {
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) applyIfStale()
        }

        @Deprecated("Deprecated in Java")
        override fun onLowMemory() = Unit
    }

    override fun attachBaseContext(newBase: Context) {
        ApplicationNightModeSync.sync(newBase)
        appearance = AppearancePreferences.resolve(newBase, HostAppearanceReader.cached(newBase))
        super.attachBaseContext(appearance.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        applyWindowAppearance()
        super.onCreate(savedInstanceState)
        application.registerComponentCallbacks(processConfiguration)
        setContent {
            val palette = StandalonePalette.resolve(appearance)
            MaterialTheme(colorScheme = palette.colorScheme()) { Content(palette) }
        }
    }

    @Composable
    protected abstract fun Content(palette: StandalonePalette)

    override fun onResume() {
        super.onResume()
        applyIfStale()
        val expected = ++refreshGeneration
        val owner = WeakReference(this)
        val application = applicationContext
        HostAppearanceReader.worker.execute {
            val snapshot = HostAppearanceReader.read(application)
            main.post {
                owner.get()?.takeIf { !it.isFinishing && !it.isDestroyed && it.refreshGeneration == expected }?.let { activity ->
                    HostAppearanceReader.accept(application, snapshot)
                    activity.applyAppearance(AppearancePreferences.resolve(application, snapshot))
                }
            }
        }
    }

    override fun onPause() {
        refreshGeneration++
        super.onPause()
    }

    override fun onDestroy() {
        refreshGeneration++
        application.unregisterComponentCallbacks(processConfiguration)
        super.onDestroy()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        applyAppearance(AppearancePreferences.resolve(this, HostAppearanceReader.cached(this)), configurationChanged = true)
    }

    /** Called by the settings screen after a confirmed change; the current page redraws in place. */
    internal fun refreshAppearance() = applyAppearance(AppearancePreferences.resolve(this, HostAppearanceReader.cached(this)))

    /** Applies the appearance when it changed or when the resources of the page no longer carry it. */
    private fun applyIfStale() {
        val next = AppearancePreferences.resolve(this, HostAppearanceReader.cached(this))
        val current = resources.configuration
        val dark = current.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
        val stale = dark != next.dark || current.locales[0] != Locale.forLanguageTag(next.language)
        applyAppearance(next, configurationChanged = stale)
    }

    @Suppress("DEPRECATION")
    private fun applyAppearance(next: HostAppearance, configurationChanged: Boolean = false) {
        // Also for an unchanged appearance, see ApplicationNightModeSync.pending: a changed record comes back as a
        // configuration change, which redraws the page with the system's night mode.
        ApplicationNightModeSync.sync(this)
        if (!configurationChanged && appearance == next) return
        appearance = next
        // attachBaseContext created a private configuration context; the application and system resources
        // remain untouched. Resource strings and layout direction follow the same override as the composition.
        resources.updateConfiguration(next.configure(resources.configuration), resources.displayMetrics)
        applyWindowAppearance()
    }

    private fun applyWindowAppearance() {
        val palette = StandalonePalette.resolve(appearance)
        val style = if (appearance.dark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
        window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(palette.background))
    }

    private companion object {
        val main = Handler(Looper.getMainLooper())
    }
}
