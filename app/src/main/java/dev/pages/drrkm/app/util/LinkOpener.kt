package dev.pages.drrkm.app.util

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent

object LinkOpener {

    fun openUrl(
        context: Context,
        url: String,
        isDark: Boolean,
        preferBrowser: Boolean = false
    ) {
        val uri = Uri.parse(url)

        // 1. Prefer an installed native app (GitHub, YouTube, Instagram, WhatsApp, etc.)
        if (!preferBrowser && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                val nativeIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                    addCategory(Intent.CATEGORY_BROWSABLE)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REQUIRE_NON_BROWSER
                }
                context.startActivity(nativeIntent)
                return
            } catch (_: ActivityNotFoundException) {
                // No dedicated native app installed; continue to Chrome Custom Tabs
            } catch (_: Exception) {
                // Fall through cleanly
            }
        }

        // 2. Open in themed Chrome Custom Tab
        try {
            val toolbarColor = if (isDark) Color.BLACK else Color.parseColor("#F6F7F9")
            val colorParams = CustomTabColorSchemeParams.Builder()
                .setToolbarColor(toolbarColor)
                .build()

            val customTabsIntent = CustomTabsIntent.Builder()
                .setDefaultColorSchemeParams(colorParams)
                .setColorScheme(
                    if (isDark) CustomTabsIntent.COLOR_SCHEME_DARK
                    else CustomTabsIntent.COLOR_SCHEME_LIGHT
                )
                .setShowTitle(true)
                .build()

            customTabsIntent.launchUrl(context, uri)
            return
        } catch (_: Exception) {
            // Fall through to standard VIEW intent
        }

        // 3. Universal fallback
        runCatching {
            val fallback = Intent(Intent.ACTION_VIEW, uri).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(fallback)
        }
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    }
}