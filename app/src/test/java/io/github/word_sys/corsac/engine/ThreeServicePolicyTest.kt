// SPDX-License-Identifier: MPL-2.0
package io.github.word_sys.corsac.engine

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [23])
class ThreeServicePolicyTest {
    @Test
    fun permitsOnlyTheThreeHttpsServiceRootsAndTheirSubdomains() {
        listOf(
            "https://github.com/",
            "https://gist.github.com/",
            "https://chatgpt.com/",
            "https://cdn.chatgpt.com/",
            "https://auth.openai.com/",
            "https://claude.ai/",
            "https://www.claude.ai/",
            "https://filterlghacked.com/",
            "https://www.filterlghacked.com/check",
        ).forEach { assertTrue("$it should be allowed", ThreeServicePolicy.isAllowedNavigation(it)) }
    }

    @Test
    fun rejectsLookalikeHostsAndUnlistedServices() {
        listOf(
            "https://github.com.attacker.example/",
            "https://notgithub.com/",
            "https://chatgpt.com.evil.test/",
            "https://claude.ai.example/",
            "https://google.com/",
            "https://drive.google.com/",
            "https://openai.com/",
            "https://platform.openai.com/",
            "https://anthropic.com/",
            "https://accounts.google.com/",
            "https://myaccount.google.com/",
            "https://mail.google.com/",
            "https://gmail.com/",
            "https://filterlghacked.com.attacker.example/",
            "https://notfilterlghacked.com/",
        ).forEach { assertFalse("$it should be rejected", ThreeServicePolicy.isAllowedNavigation(it)) }
    }

    @Test
    fun permitsFileHostNavigationOnlyWhenTriggeredByAnApprovedService() {
        assertTrue(
            ThreeServicePolicy.isAllowedNavigation(
                "https://release-assets.githubusercontent.com/release.apk",
                "https://github.com/yechwoodtqc/corsac/releases",
            ),
        )
        assertTrue(
            ThreeServicePolicy.isAllowedNavigation(
                "https://files.oaiusercontent.com/file.pdf",
                "https://chatgpt.com/",
            ),
        )
        assertFalse(
            ThreeServicePolicy.isAllowedNavigation(
                "https://release-assets.githubusercontent.com/release.apk",
            ),
        )
        assertFalse(
            ThreeServicePolicy.isAllowedNavigation(
                "https://release-assets.githubusercontent.com/release.apk",
                "about:home",
            ),
        )
        assertFalse(
            ThreeServicePolicy.isAllowedNavigation(
                "https://evil.example/file.apk",
                "https://github.com/",
            ),
        )
        assertFalse(
            ThreeServicePolicy.isAllowedNavigation(
                "https://platform.openai.com/",
                "https://chatgpt.com/",
            ),
        )
        assertFalse(
            ThreeServicePolicy.isAllowedNavigation(
                "https://console.anthropic.com/",
                "https://claude.ai/",
            ),
        )
        assertTrue(
            ThreeServicePolicy.isAllowedNavigation(
                "https://downloads.claude.ai/file.pdf",
                "https://claude.ai/",
            ),
        )
    }

    @Test
    fun permitsDownloadsOnlyFromApprovedFileHostsAndApprovedPages() {
        assertTrue(
            ThreeServicePolicy.isAllowedDownload(
                "https://release-assets.githubusercontent.com/release.apk",
                "https://github.com/yechwoodtqc/corsac/releases",
            ),
        )
        assertTrue(
            ThreeServicePolicy.isAllowedDownload(
                "https://files.oaiusercontent.com/file.pdf",
                "https://chatgpt.com/",
            ),
        )
        assertFalse(
            ThreeServicePolicy.isAllowedDownload(
                "https://evil.example/file.apk",
                "https://github.com/",
            ),
        )
        assertFalse(
            ThreeServicePolicy.isAllowedDownload(
                "https://release-assets.githubusercontent.com/file.apk",
                "https://evil.example/",
            ),
        )
        assertTrue(
            ThreeServicePolicy.isAllowedDownload(
                "data:application/pdf;base64,SGVsbG8=",
                "https://chatgpt.com/",
            ),
        )
        assertFalse(
            ThreeServicePolicy.isAllowedDownload(
                "data:application/pdf;base64,SGVsbG8=",
                "about:home",
            ),
        )
    }

    @Test
    fun rejectsInsecureSchemesAndNonstandardPorts() {
        listOf(
            "http://github.com/",
            "ftp://github.com/",
            "https://github.com:8443/",
            "https://github.com:8080/",
            "javascript:alert(1)",
            "data:text/html,blocked",
        ).forEach { assertFalse("$it should be rejected", ThreeServicePolicy.isAllowedNavigation(it)) }
    }

    @Test
    fun rejectsCredentialBearingUrls() {
        assertFalse(
            ThreeServicePolicy.isAllowedNavigation("https://attacker@github.com/"),
        )
    }

    @Test
    fun permitsOnlyRequiredInternalGeckoDocuments() {
        assertTrue(ThreeServicePolicy.isAllowedNavigation("about:blank"))
        assertTrue(ThreeServicePolicy.isAllowedNavigation("about:home"))
        assertTrue(ThreeServicePolicy.isAllowedNavigation("about:newtab"))
        assertTrue(
            ThreeServicePolicy.isAllowedNavigation("resource://android/assets/error.html?kind=network"),
        )
        assertFalse(ThreeServicePolicy.isAllowedNavigation("about:config"))
        assertFalse(ThreeServicePolicy.isAllowedNavigation("resource://android/other.html"))
    }
}
