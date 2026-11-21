package io.github.supermonster003.autojs6.plugin.three.block.compose.app

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * The host appearance the screens start from does not expire and is stored for the next process (3-Paper PDF E4 A19:
 * a screen refreshed later than 30 seconds after the last read showed the system appearance first, a flash where the
 * system and AutoJs6 differ). The state before the test is put back afterwards.
 */
@RunWith(AndroidJUnit4::class)
class HostAppearanceStoreDeviceTest {

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    private var before: HostAppearance? = null

    @Before
    fun remember() {
        before = HostAppearanceReader.cached(context)
    }

    @After
    fun restore() {
        HostAppearanceReader.accept(context, before)
    }

    @Test
    fun theAcceptedAppearanceStaysAndIsStoredAndAMissingHostClearsBoth() {
        val host = HostAppearance("ar-EG", true, -0x2153, -0x10000)
        HostAppearanceReader.accept(context, host)
        assertEquals(host, HostAppearanceReader.cached(context))
        assertEquals(host, HostAppearanceReader.fromStored(stored()))

        HostAppearanceReader.accept(context, null)
        assertNull(HostAppearanceReader.cached(context))
        assertTrue(stored().toString(), stored().isEmpty())
    }

    private fun stored(): Map<String, *> {
        // apply() writes the memory copy at once, so a fresh read of the same file sees it.
        return context.getSharedPreferences(HostAppearanceReader.FILE, Context.MODE_PRIVATE).all
    }
}
