package io.github.supermonster003.autojs6.plugin.three.block.compose.app

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import android.net.Uri
import android.os.Bundle
import android.os.LocaleList
import org.autojs.plugin.common.api.AutoJs6HostSettingsContract as C
import java.util.Locale
import java.util.concurrent.Executors

/**
 * A read-only host snapshot or the resolved appearance of this plugin. Colors keep their seed.
 * [followsSystem] is set only on a host snapshot of an AutoJs6 that follows the system (Splash Q4): its night mode is then
 * recorded as automatic, and a new process takes the system's for it ([atProcessStart]).
 */
internal data class HostAppearance(
    val language: String,
    val dark: Boolean,
    val primary: Int,
    val accent: Int,
    val followsSystem: Boolean = false,
)

internal fun HostAppearance.configure(configuration: Configuration): Configuration = Configuration(configuration).apply {
    val locale = Locale.forLanguageTag(language)
    setLocales(LocaleList(locale))
    setLayoutDirection(locale)
    uiMode = (uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or
        if (dark) Configuration.UI_MODE_NIGHT_YES else Configuration.UI_MODE_NIGHT_NO
}

internal fun HostAppearance.wrap(context: Context): Context = context.createConfigurationContext(configure(context.resources.configuration))

/**
 * Whether the system is dark for this process; a process started under a recorded night mode sees that mode here.
 */
internal fun systemDark(): Boolean =
    Resources.getSystem().configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES

/**
 * A stored host snapshot as a new process starts from it (Splash Q4): of an AutoJs6 that follows the system only the
 * policy is kept, its night mode is the system's now, which may have changed since the snapshot was stored.
 */
internal fun HostAppearance.atProcessStart(systemNight: () -> Boolean = ::systemDark): HostAppearance =
    if (followsSystem) copy(dark = systemNight()) else this

/**
 * Independent plugin preferences for the gallery and settings screens (roadmap F.5). Language, dark mode
 * and theme color follow AutoJs6 by default; a choice made here is never written to the host.
 */
internal data class AppearancePreferences(
    val language: String = FOLLOW_HOST,
    val darkMode: String = FOLLOW_HOST,
    val color: Int? = null,
) {
    fun resolve(host: HostAppearance?, systemLanguage: String, systemDark: Boolean): HostAppearance {
        val resolvedLanguage = when (language) {
            FOLLOW_HOST -> host?.language ?: systemLanguage
            FOLLOW_SYSTEM -> systemLanguage
            in LANGUAGES -> language
            else -> host?.language ?: systemLanguage
        }
        val dark = when (darkMode) {
            LIGHT -> false
            DARK -> true
            FOLLOW_SYSTEM -> systemDark
            else -> host?.dark ?: systemDark
        }
        return HostAppearance(
            resolvedLanguage,
            dark,
            (color ?: host?.primary ?: DEFAULT_COLOR) or OPAQUE,
            (color ?: host?.accent ?: DEFAULT_COLOR) or OPAQUE,
        )
    }

    /** Returns the actual persistence result; nothing is written to the host. */
    fun save(context: Context): Boolean {
        require(language in LANGUAGES && darkMode in DARK_MODES)
        val editor = file(context).edit().putString(KEY_LANGUAGE, language).putString(KEY_DARK_MODE, darkMode)
        if (color == null) editor.remove(KEY_COLOR) else editor.putInt(KEY_COLOR, color or OPAQUE)
        return editor.commit()
    }

    companion object {
        /** #FFDEAD, the host's default seed. */
        const val DEFAULT_COLOR: Int = -0x2153
        const val FOLLOW_HOST = "host"
        const val FOLLOW_SYSTEM = "system"
        const val LIGHT = "light"
        const val DARK = "dark"
        private const val OPAQUE = -0x1000000
        private const val KEY_LANGUAGE = "language"
        private const val KEY_DARK_MODE = "darkMode"
        private const val KEY_COLOR = "color"
        val LANGUAGES = listOf(FOLLOW_HOST, FOLLOW_SYSTEM, "zh-Hans", "zh-Hant-HK", "zh-Hant-TW", "en", "fr", "es", "ja", "ko", "ru", "ar")
        val DARK_MODES = listOf(FOLLOW_HOST, FOLLOW_SYSTEM, LIGHT, DARK)

        fun read(context: Context): AppearancePreferences = runCatching {
            val prefs = file(context).all
            AppearancePreferences(
                (prefs[KEY_LANGUAGE] as? String)?.takeIf { it in LANGUAGES } ?: FOLLOW_HOST,
                (prefs[KEY_DARK_MODE] as? String)?.takeIf { it in DARK_MODES } ?: FOLLOW_HOST,
                (prefs[KEY_COLOR] as? Int)?.or(OPAQUE),
            )
        }.getOrDefault(AppearancePreferences())

        fun resolve(context: Context, host: HostAppearance?): HostAppearance {
            // The system configuration is independent of any locale or night override of a plugin Activity.
            val system = Resources.getSystem().configuration
            val language = if (system.locales.isEmpty) Locale.getDefault().toLanguageTag() else system.locales[0].toLanguageTag()
            return read(context).resolve(host, language, system.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES)
        }

        private fun file(context: Context) = context.applicationContext.getSharedPreferences("app-appearance", Context.MODE_PRIVATE)
    }
}

/** The official host settings Provider is the only source of host appearance. Missing access is a normal fallback. */
internal object HostAppearanceReader {
    /** The file of the stored copy and its keys. */
    internal const val FILE = "host-appearance"
    private const val KEY_LANGUAGE = "language"
    private const val KEY_DARK = "dark"
    private const val KEY_PRIMARY = "primary"
    private const val KEY_ACCENT = "accent"
    private const val KEY_FOLLOWS_SYSTEM = "followsSystem"
    private const val OPAQUE = -0x1000000
    @Volatile private var last: HostAppearance? = null
    @Volatile private var loaded = false
    val worker = Executors.newSingleThreadExecutor { task -> Thread(task, "three-block-compose-host-appearance").apply { isDaemon = true } }

    /**
     * The last host appearance this process read, else the copy an earlier process stored; null when the host was not
     * readable at the last read. Every resume reads the host again off the main thread and applies the result in place
     * when it differs, so a value of any age is only the first guess and it never expires. An expiring value (30
     * seconds before 2.0.1) fell back to the system language and night mode: a screen resumed later than that, after an
     * appearance change in the settings or at a cold start, first showed the system appearance and then the host
     * appearance, a flash where the system and AutoJs6 differ (3-Paper PDF E4 A19).
     */
    fun cached(context: Context): HostAppearance? {
        if (!loaded) {
            last = runCatching { fromStored(prefs(context).all)?.atProcessStart() }.getOrNull()
            loaded = true
        }
        return last
    }

    /** Called only after a still-resumed Activity accepts the refresh, including a missing host; stored for the next process. */
    fun accept(context: Context, value: HostAppearance?) {
        val changed = !loaded || value != last
        last = value
        loaded = true
        if (changed) {
            val editor = prefs(context).edit().clear()
            if (value != null) {
                editor.putString(KEY_LANGUAGE, value.language).putBoolean(KEY_DARK, value.dark)
                    .putInt(KEY_PRIMARY, value.primary).putInt(KEY_ACCENT, value.accent)
                    .putBoolean(KEY_FOLLOWS_SYSTEM, value.followsSystem)
            }
            editor.apply()
        }
    }

    /**
     * The stored copy, or null when a part is missing or malformed; a copy stored before the policy was kept does not
     * follow the system.
     */
    internal fun fromStored(values: Map<String, *>): HostAppearance? {
        val language = (values[KEY_LANGUAGE] as? String)?.takeIf(::validLanguage) ?: return null
        val dark = values[KEY_DARK] as? Boolean ?: return null
        val primary = values[KEY_PRIMARY] as? Int ?: return null
        val accent = values[KEY_ACCENT] as? Int ?: return null
        val followsSystem = values[KEY_FOLLOWS_SYSTEM] as? Boolean ?: false
        return HostAppearance(language, dark, primary or OPAQUE, accent or OPAQUE, followsSystem)
    }

    private fun prefs(context: Context) = context.applicationContext.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    /** A well-formed language tag; forLanguageTag alone silently truncates malformed subtags. */
    private fun validLanguage(language: String): Boolean = runCatching {
        language.length in 2..80 && language.matches(Regex("[A-Za-z0-9]+(?:-[A-Za-z0-9]+)*")) &&
            Locale.Builder().setLanguageTag(language).build().language.isNotEmpty()
    }.getOrDefault(false)

    /** The source of [read]; device tests replace it to stand for an AutoJs6 that follows the system or does not answer. */
    @Volatile internal var reader: (Context) -> HostAppearance? = ::readHost

    /** Must run on [worker]; keeps no Activity reference and closes the unstable client. */
    fun read(context: Context): HostAppearance? = reader(context)

    private fun readHost(context: Context): HostAppearance? = runCatching {
        context.applicationContext.contentResolver.acquireUnstableContentProviderClient(Uri.parse(C.CONTENT_URI))?.use { provider ->
            provider.call(C.METHOD_GET_SETTINGS, null, null)?.let(::decode)
        }
    }.getOrNull()

    @Suppress("DEPRECATION")
    fun decode(value: Bundle): HostAppearance? = runCatching {
        require(!value.hasFileDescriptors())
        require(value.get(C.KEY_PROTOCOL_VERSION) is Int && value.getInt(C.KEY_PROTOCOL_VERSION) == C.PROTOCOL_VERSION)
        require(value.getString(C.KEY_HOST_PACKAGE_NAME) == C.HOST_PACKAGE_NAME)
        require(value.get(C.KEY_DARK_MODE_ACTIVE) is Boolean)
        require(value.get(C.KEY_THEME_COLOR_PRIMARY) is Int && value.get(C.KEY_THEME_COLOR_ACCENT) is Int)
        val language = requireNotNull(value.getString(C.KEY_RESOLVED_LANGUAGE_TAG))
        require(validLanguage(language))
        HostAppearance(language, value.getBoolean(C.KEY_DARK_MODE_ACTIVE),
            value.getInt(C.KEY_THEME_COLOR_PRIMARY) or -0x1000000, value.getInt(C.KEY_THEME_COLOR_ACCENT) or -0x1000000,
            value.getString(C.KEY_DARK_MODE_POLICY) == C.DARK_MODE_FOLLOW_SYSTEM)
    }.getOrNull()
}
