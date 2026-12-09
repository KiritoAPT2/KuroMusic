package com.kuromusic

import com.kuromusic.data.sources.SourceConfig
import com.kuromusic.data.sources.SourceKind
import com.kuromusic.data.sources.SourceRegistry
import com.kuromusic.data.sources.addon.AddonAuth
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Search asks every enabled addon, even one playback is currently skipping.
 *
 * Regression: Search used [SourceRegistry.active], whose filters are about
 * playing and downloading. An addon that required a lossless output, or whose
 * auth had just been refused, vanished from that list, and Search told the
 * listener no addon was enabled while its switch was visibly on.
 */
class AddonSearchEligibilityTest {

    @Test
    fun `search includes an enabled addon that playback currently leaves out`() {
        AddonAuth.refuseForTest("auth refused by the service")
        val config = SourceConfig(
            kind = SourceKind.ADDON,
            label = "Still searchable",
            baseUrl = "https://search-eligibility.example",
            enabled = true,
            checkValidLossless = true,
            bitchordAuth = true,
        )
        SourceRegistry.add(config)

        try {
            assertTrue(
                "playback should leave this addon out",
                SourceRegistry.active().none { it.configId == config.id },
            )
            assertTrue(
                "search should still ask this addon",
                SourceRegistry.enabledAddonsForSearch().any { it.configId == config.id },
            )
        } finally {
            SourceRegistry.remove(config.id)
            AddonAuth.refuseForTest(null)
        }
    }
}
