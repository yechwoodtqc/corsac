// SPDX-License-Identifier: MPL-2.0
package io.github.word_sys.corsac.ui.home

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import io.github.word_sys.corsac.storage.TopSite

/**
 * Minimal D-pad-first launcher for the three-service terminal build.
 * The web engine remains embedded in BrowserActivity; this view only selects a fixed origin.
 */
class HomeView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : LinearLayout(context, attrs, defStyleAttr) {

    interface Callbacks {
        fun onOpenUrl(url: String)
        fun onTopSiteLongClick(site: TopSite)
        fun onOpenBookmarks()
        fun onOpenHistory()
        fun onOpenDownloads()
        fun onOpenExtensions()
    }

    var callbacks: Callbacks? = null
    private val serviceButtons = mutableListOf<TextView>()
    private var initialFocusRequested = false

    init {
        orientation = VERTICAL
        gravity = Gravity.CENTER
        setPadding(dp(18), dp(22), dp(18), dp(18))
        setBackgroundColor(Color.rgb(16, 20, 29))
        isFocusable = false
        descendantFocusability = FOCUS_AFTER_DESCENDANTS

        val heading = TextView(context).apply {
            text = "WORKSPACE"
            textSize = 12f
            letterSpacing = 0.18f
            setTextColor(Color.rgb(151, 164, 185))
            gravity = Gravity.CENTER
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }
        addView(heading, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))

        val title = TextView(context).apply {
            text = "Choose a service"
            textSize = 22f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            setPadding(0, dp(8), 0, dp(5))
        }
        addView(title, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))

        val subtitle = TextView(context).apply {
            text = "GitHub, ChatGPT, Claude and Filter LG Hacked"
            textSize = 12f
            setTextColor(Color.rgb(174, 184, 201))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(22))
        }
        addView(subtitle, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))

        addServiceButton("GitHub", "github.com", "https://github.com/")
        addServiceButton("ChatGPT", "chatgpt.com", "https://chatgpt.com/")
        addServiceButton("Claude", "claude.ai", "https://claude.ai/")
        addServiceButton("Filter LG Hacked", "filterlghacked.com", "https://filterlghacked.com/")

        val footer = TextView(context).apply {
            text = "Use the D-pad to choose · CENTER to open"
            textSize = 10f
            setTextColor(Color.rgb(128, 143, 165))
            gravity = Gravity.CENTER
            setPadding(0, dp(20), 0, 0)
        }
        addView(footer, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT))

    }

    private fun addServiceButton(label: String, host: String, url: String) {
        val button = TextView(context).apply {
            text = "$label    $host"
            textSize = 16f
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(18), 0, dp(18), 0)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            isFocusable = true
            isFocusableInTouchMode = true
            isClickable = true
            background = serviceButtonBackground(false)
            setTextColor(Color.WHITE)
            contentDescription = "Open $label"
            setOnClickListener { callbacks?.onOpenUrl(url) }
            setOnFocusChangeListener { view, focused ->
                view.background = serviceButtonBackground(focused)
                (view as TextView).setTextColor(
                    if (focused) Color.rgb(16, 20, 29) else Color.WHITE,
                )
            }
        }
        serviceButtons += button
        val params = LayoutParams(LayoutParams.MATCH_PARENT, dp(54)).apply {
            bottomMargin = dp(10)
        }
        addView(button, params)
    }

    private fun serviceButtonBackground(focused: Boolean): GradientDrawable =
        GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(10).toFloat()
            setColor(if (focused) Color.rgb(229, 235, 246) else Color.rgb(35, 43, 58))
            setStroke(
                dp(if (focused) 2 else 1),
                if (focused) Color.WHITE else Color.rgb(73, 88, 111),
            )
        }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()

    fun render(isPrivate: Boolean, topSites: List<TopSite>) {
        if (!initialFocusRequested) {
            initialFocusRequested = true
            post { serviceButtons.firstOrNull()?.requestFocus() }
        }
    }

    fun submitTopSites(topSites: List<TopSite>) = Unit

    companion object {
        const val URL_ABOUT_HOME = "about:home"
        const val URL_ABOUT_NEWTAB = "about:newtab"

        fun isHomeUrl(url: String?): Boolean {
            if (url.isNullOrBlank()) return true
            return url.equals(URL_ABOUT_HOME, ignoreCase = true) ||
                url.equals(URL_ABOUT_NEWTAB, ignoreCase = true)
        }
    }
}
