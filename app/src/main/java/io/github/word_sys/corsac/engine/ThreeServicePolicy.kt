// SPDX-License-Identifier: MPL-2.0
package io.github.word_sys.corsac.engine

import android.net.Uri
import java.util.Locale

/**
 * Navigation allowlist for the dedicated three-service build.
 *
 * This policy governs document navigations handled by GeckoSession.NavigationDelegate.
 * It is NOT a complete network firewall: subresource requests (scripts, images, API calls,
 * WebSockets, service workers and other fetches) require a separate Gecko network-request
 * enforcement layer before this build can be described as fully site-locked.
 */
object ThreeServicePolicy {
    private val allowedRoots = setOf(
        "github.com",
        "chatgpt.com",
        "claude.ai",
    )

    fun isAllowedNavigation(rawUri: String): Boolean {
        val uri = runCatching { Uri.parse(rawUri) }.getOrNull() ?: return false
        val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: return false
        // Gecko's local error document and blank iframe documents are not remote destinations.
        if (scheme == "about") {
            return rawUri.equals("about:blank", ignoreCase = true) ||
                rawUri.equals("about:home", ignoreCase = true) ||
                rawUri.equals("about:newtab", ignoreCase = true)
        }
        if (scheme == "resource") {
            return uri.authority.equals("android", ignoreCase = true) &&
                uri.path == "/assets/error.html"
        }
        if (scheme != "https") return false
        if (!uri.userInfo.isNullOrEmpty()) return false
        if (uri.port != -1 && uri.port != 443) return false

        val host = uri.host?.lowercase(Locale.ROOT)?.trimEnd('.') ?: return false
        return allowedRoots.any { root ->
            host == root || host.endsWith(".$root")
        }
    }

    fun isAllowedServiceHost(host: String?): Boolean {
        val normalized = host?.lowercase(Locale.ROOT)?.trimEnd('.') ?: return false
        return allowedRoots.any { root ->
            normalized == root || normalized.endsWith(".$root")
        }
    }
}
