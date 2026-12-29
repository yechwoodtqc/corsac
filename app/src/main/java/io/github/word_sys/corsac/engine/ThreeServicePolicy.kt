// SPDX-License-Identifier: MPL-2.0
package io.github.word_sys.corsac.engine

import android.net.Uri
import java.util.Locale

/**
 * Destination policy for the restricted Workspace app.
 * Page navigation is limited to the requested services and Google account/Gmail.
 * Downloads are accepted only from known service file hosts while a permitted service
 * page is active. This is not a packet-level firewall for arbitrary page subresources.
 */
object ThreeServicePolicy {
    private val serviceRoots = setOf(
        "github.com",
        "chatgpt.com",
        "claude.ai",
        "gmail.com",
    )

    private val googleAccountHosts = setOf(
        "accounts.google.com",
        "myaccount.google.com",
        "mail.google.com",
        "consent.google.com",
        "oauthaccountmanager.google.com",
    )

    private val serviceAuthHosts = setOf(
        // ChatGPT's first-party sign-in origin; keep the rest of openai.com blocked.
        "auth.openai.com",
    )

    private val downloadRoots = setOf(
        "github.com",
        "githubusercontent.com",
        "githubassets.com",
        "codeload.github.com",
        "chatgpt.com",
        "oaiusercontent.com",
        "openai.com",
        "claude.ai",
        "anthropic.com",
        "anthropicusercontent.com",
        "gmail.com",
        "googleusercontent.com",
    )

    private val downloadExactHosts = setOf(
        "objects.githubusercontent.com",
        "release-assets.githubusercontent.com",
        "files.oaiusercontent.com",
        "storage.googleapis.com",
        "mail.google.com",
    )

    fun isAllowedNavigation(rawUri: String, triggerUri: String? = null): Boolean {
        val uri = runCatching { Uri.parse(rawUri) }.getOrNull() ?: return false
        val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: return false
        if (scheme == "about") {
            return rawUri.equals("about:blank", ignoreCase = true) ||
                rawUri.equals("about:home", ignoreCase = true) ||
                rawUri.equals("about:newtab", ignoreCase = true)
        }
        if (scheme == "resource") {
            return uri.authority.equals("android", ignoreCase = true) &&
                uri.path == "/assets/error.html"
        }
        if (isAllowedServicePage(rawUri)) return true

        // A service page may open or redirect to its own file-delivery hosts. Keep this
        // exception tied to an approved HTTPS service origin instead of globally allowing
        // file hosts or treating the local home/error page as a trusted origin.
        val approvedTrigger = triggerUri?.let { source ->
            isAllowedServicePage(source) || isAllowedDownloadHost(source)
        } == true
        return approvedTrigger && isAllowedDownloadHost(rawUri)
    }

    fun isAllowedDownload(rawUri: String, activePageUri: String?): Boolean {
        if (rawUri.startsWith("data:", ignoreCase = true)) {
            return activePageUri?.let { isAllowedServicePage(it) || isAllowedDownloadHost(it) } == true
        }
        val activeAllowed = activePageUri?.let { page ->
            isAllowedServicePage(page) || isAllowedDownloadHost(page)
        } == true
        return activeAllowed && isAllowedDownloadHost(rawUri)
    }

    fun isAllowedServiceHost(host: String?): Boolean {
        val normalized = host?.lowercase(Locale.ROOT)?.trimEnd('.') ?: return false
        return isServiceHost(normalized)
    }

    private fun isAllowedServicePage(rawUri: String): Boolean {
        val uri = runCatching { Uri.parse(rawUri) }.getOrNull() ?: return false
        if (!isSecureWebUri(uri)) return false
        val host = normalizedHost(uri) ?: return false
        return isServiceHost(host)
    }

    private fun isServiceHost(host: String): Boolean =
        isUnderAnyRoot(host, serviceRoots) ||
            host in googleAccountHosts ||
            host in serviceAuthHosts

    private fun isAllowedDownloadHost(rawUri: String): Boolean {
        val uri = runCatching { Uri.parse(rawUri) }.getOrNull() ?: return false
        if (!isSecureWebUri(uri)) return false
        val host = normalizedHost(uri) ?: return false
        return host in downloadExactHosts || isUnderAnyRoot(host, downloadRoots)
    }

    private fun isSecureWebUri(uri: Uri): Boolean {
        if (!uri.scheme.equals("https", ignoreCase = true)) return false
        if (!uri.userInfo.isNullOrEmpty()) return false
        return uri.port == -1 || uri.port == 443
    }

    private fun normalizedHost(uri: Uri): String? =
        uri.host?.lowercase(Locale.ROOT)?.trimEnd('.')?.takeIf { it.isNotBlank() }

    private fun isUnderAnyRoot(host: String, roots: Set<String>): Boolean =
        roots.any { root -> host == root || host.endsWith(".$root") }
}
