package io.github.supermonster003.autojs6.plugin.three.block.compose.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * The stored copy of the host appearance (3-Paper PDF E4 A19): a screen created before the first read of a process
 * starts from it instead of the system language and night mode; a missing or malformed part means no copy.
 */
class HostAppearanceStoreTest {

    private val complete = mapOf("language" to "zh-Hans-CN", "dark" to false, "primary" to 0x00FFDEAD, "accent" to -0x10000)

    @Test
    fun `a complete copy gives the host appearance with opaque colors`() {
        assertEquals(HostAppearance("zh-Hans-CN", false, -0x2153, -0x10000), HostAppearanceReader.fromStored(complete))
        assertEquals(
            HostAppearance("en", true, -0x2153, -0x10000),
            HostAppearanceReader.fromStored(complete + mapOf("language" to "en", "dark" to true)),
        )
    }

    @Test
    fun `a missing or malformed part means no copy`() {
        assertNull("empty", HostAppearanceReader.fromStored(emptyMap<String, Any>()))
        listOf("language", "dark", "primary", "accent").forEach { key -> assertNull(key, HostAppearanceReader.fromStored(complete - key)) }
        assertNull("dark as a string", HostAppearanceReader.fromStored(complete + ("dark" to "false")))
        assertNull("primary as a long", HostAppearanceReader.fromStored(complete + ("primary" to 1L)))
        listOf("", "x", "en_US", "en--US", "zh-Hans-", "a".repeat(81), "123").forEach { tag ->
            assertNull(tag, HostAppearanceReader.fromStored(complete + ("language" to tag)))
        }
    }

    @Test
    fun `the policy of an AutoJs6 that follows the system survives the copy`() {
        val following = HostAppearance("zh-Hans-CN", true, -0x2153, -0x10000, followsSystem = true)
        assertEquals(following, HostAppearanceReader.fromStored(complete + mapOf("dark" to true, "followsSystem" to true)))
        val fixed = HostAppearance("zh-Hans-CN", false, -0x2153, -0x10000)
        assertEquals("not following", fixed, HostAppearanceReader.fromStored(complete + ("followsSystem" to false)))
        assertEquals("a copy stored before the policy", fixed, HostAppearanceReader.fromStored(complete))
        assertEquals("a malformed policy", fixed, HostAppearanceReader.fromStored(complete + ("followsSystem" to "true")))
    }

    @Test
    fun `a new process takes the system's night mode for an AutoJs6 that follows the system`() {
        listOf(false, true).forEach { system ->
            listOf(false, true).forEach { stored ->
                val following = HostAppearance("en", stored, -0x2153, -0x10000, followsSystem = true)
                assertEquals(following.copy(dark = system), following.atProcessStart { system })
                val fixed = HostAppearance("en", stored, -0x2153, -0x10000)
                assertEquals(fixed, fixed.atProcessStart { system })
            }
        }
    }
}
