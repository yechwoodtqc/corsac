// SPDX-License-Identifier: MPL-2.0
package io.github.word_sys.corsac

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.view.KeyEvent
import android.view.View
import androidx.preference.Preference
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import io.github.word_sys.corsac.ui.BrowserActivity
import io.github.word_sys.corsac.ui.settings.MainSettingsFragment
import io.github.word_sys.corsac.ui.settings.SettingsActivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CorsacSmokeTest {

    @Test
    fun browserActivityLaunchesIntoRestrictedServiceHomeWithoutCrash() {
        ActivityScenario.launch(BrowserActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                assertFalse("BrowserActivity unexpectedly finishing", activity.isFinishing)
                assertFalse("BrowserActivity unexpectedly destroyed", activity.isDestroyed)
                assertNotNull(activity.findViewById<View>(R.id.browser_root))
                assertNotNull(activity.findViewById<View>(R.id.browser_toolbar))
                assertNotNull(activity.findViewById<View>(R.id.gecko_view))
                assertNotNull(
                    "Active tab should be initialized",
                    CorsacApplication.from(activity).tabManager.tabStore.activeTab(),
                )

                val toolbar = activity.findViewById<View>(R.id.browser_toolbar)
                assertEquals(View.VISIBLE, toolbar.findViewById<View>(R.id.service_switcher).visibility)
                assertEquals(View.GONE, toolbar.findViewById<View>(R.id.url_pill).visibility)
                assertEquals(View.GONE, toolbar.findViewById<View>(R.id.btn_tabs).visibility)
                assertEquals(View.GONE, toolbar.findViewById<View>(R.id.btn_menu).visibility)
                listOf(
                    R.id.service_github,
                    R.id.service_chatgpt,
                    R.id.service_claude,
                ).forEach { id ->
                    assertEquals(View.VISIBLE, toolbar.findViewById<View>(id).visibility)
                }

                val geckoView = activity.findViewById<View>(R.id.gecko_view)
                assertEquals(
                    "D-pad Up from the page should return to the service row",
                    R.id.service_github,
                    geckoView.nextFocusUpId,
                )
            }

            waitUntil(message = "Initial D-pad focus did not land on GitHub") {
                var focused = false
                scenario.onActivity { activity ->
                    focused = activity.findViewById<View>(R.id.service_github).hasFocus()
                }
                focused
            }
            scenario.onActivity { activity ->
                val github = activity.findViewById<View>(R.id.service_github)
                val geckoView = activity.findViewById<View>(R.id.gecko_view)
                activity.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_DOWN))
                activity.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DPAD_DOWN))
                assertTrue("D-pad Down must move focus from services into the page", geckoView.hasFocus())
                activity.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_UP))
                activity.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_DPAD_UP))
                assertTrue("D-pad Up at the top of the page must return to the last service", github.hasFocus())
            }
        }
    }

    @Test
    fun appDoesNotRegisterAsExternalBrowserOrCustomTabsProvider() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com/"))
        val resolvesToThisApp = context.packageManager
            .queryIntentActivities(webIntent, 0)
            .any { it.activityInfo.packageName == context.packageName }
        assertFalse("The restricted app must not register as a general web browser", resolvesToThisApp)

        val customTabsIntent = Intent("android.support.customtabs.action.CustomTabsService")
        val exposesCustomTabs = context.packageManager
            .queryIntentServices(customTabsIntent, 0)
            .any { it.serviceInfo.packageName == context.packageName }
        assertFalse("The restricted app must not expose an external Custom Tabs entry point", exposesCustomTabs)
    }

    @Test
    fun threeServiceShortcutsAreDpadReachableAndLoadTheirApprovedHomePages() {
        ActivityScenario.launch(BrowserActivity::class.java).use { scenario ->
            waitUntil(message = "Service row did not finish measuring") {
                var measured = false
                scenario.onActivity { activity ->
                    measured = activity.findViewById<View>(R.id.service_switcher).width > 0
                }
                measured
            }
            scenario.onActivity { activity ->
                val app = CorsacApplication.from(activity)
                val toolbar = activity.findViewById<View>(R.id.browser_toolbar)
                val serviceButtons = listOf(
                    R.id.service_github to "https://github.com/",
                    R.id.service_chatgpt to "https://chatgpt.com/",
                    R.id.service_claude to "https://claude.ai/",
                )
                val serviceRow = toolbar.findViewById<View>(R.id.service_switcher)
                assertTrue("Service row was not measured at the compact screen size", serviceRow.width > 0)
                serviceButtons.forEach { (viewId, expectedUrl) ->
                    val button = toolbar.findViewById<View>(viewId)
                    assertNotNull("Missing service shortcut $viewId", button)
                    assertTrue("Service shortcut must be focusable", button.isFocusable)
                    assertTrue("Service shortcut must accept initial focus", button.isFocusableInTouchMode)
                    assertTrue("Service shortcut has no width at 240dp", button.width > 0)
                    assertTrue(
                        "Service shortcut overflows the 240dp service row",
                        button.left >= 0 && button.right <= serviceRow.width,
                    )
                    assertEquals(
                        "D-pad Down should enter the page from each shortcut",
                        R.id.gecko_view,
                        button.nextFocusDownId,
                    )
                    button.performClick()
                    assertEquals(
                        "Shortcut should open only its configured service",
                        expectedUrl,
                        app.tabManager.tabStore.activeTab()?.url,
                    )
                }
            }
        }
    }

    @Test
    fun settingsActivityInflatesAllRootPreferencesOnSupportedAndroid() {
        ActivityScenario.launch(SettingsActivity::class.java).use { scenario ->
            waitUntil(message = "MainSettingsFragment did not inflate preferences") {
                var ready = false
                scenario.onActivity { activity ->
                    val fragment = activity.supportFragmentManager
                        .findFragmentById(R.id.settings_container) as? MainSettingsFragment
                    ready = fragment?.preferenceScreen != null && fragment.listView?.adapter != null
                }
                ready
            }

            scenario.onActivity { activity ->
                assertTrue("Expected Android 6 or newer", Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
                val fragment = activity.supportFragmentManager
                    .findFragmentById(R.id.settings_container) as MainSettingsFragment
                val screen = fragment.preferenceScreen
                assertEquals(5, screen.preferenceCount)

                val expectedKeys = listOf(
                    MainSettingsFragment.KEY_APPEARANCE,
                    MainSettingsFragment.KEY_SEARCH,
                    MainSettingsFragment.KEY_PRIVACY,
                    MainSettingsFragment.KEY_ADVANCED,
                    MainSettingsFragment.KEY_ABOUT,
                )
                for (key in expectedKeys) {
                    val pref = screen.findPreference<Preference>(key)
                    assertNotNull("Missing root preference: $key", pref)
                    assertTrue("Blank title for root preference: $key", !pref!!.title.isNullOrBlank())
                    assertTrue("Blank summary for root preference: $key", !pref.summary.isNullOrBlank())
                    assertTrue("Blank fragment class for root preference: $key", !pref.fragment.isNullOrBlank())
                }

                assertTrue(
                    "Settings list adapter has fewer than 5 items",
                    (fragment.listView?.adapter?.itemCount ?: 0) >= 5,
                )
            }
        }
    }

    private fun waitUntil(
        timeoutMs: Long = 5_000L,
        intervalMs: Long = 50L,
        message: String,
        condition: () -> Boolean,
    ) {
        val deadline = SystemClock.uptimeMillis() + timeoutMs
        while (SystemClock.uptimeMillis() < deadline) {
            if (condition()) return
            SystemClock.sleep(intervalMs)
        }
        if (condition()) return
        throw AssertionError("$message (timed out after ${timeoutMs}ms)")
    }
}
