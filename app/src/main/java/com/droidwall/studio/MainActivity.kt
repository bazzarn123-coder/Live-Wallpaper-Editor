package com.droidwall.studio

import android.app.Activity
import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import org.json.JSONObject

class MainActivity : Activity() {
    private lateinit var web: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.settings.allowFileAccess = true
        web.webChromeClient = WebChromeClient()
        web.webViewClient = WebViewClient()
        web.addJavascriptInterface(WallpaperBridge(this), "AndroidWallpaper")
        setContentView(web)
        web.loadUrl("file:///android_asset/editor.html")
    }

    private class WallpaperBridge(private val activity: Activity) {
        @JavascriptInterface fun saveDesign(json: String) {
            try {
                val data = JSONObject(json)
                activity.getSharedPreferences("wallpaper", Context.MODE_PRIVATE)
                    .edit().putString("design", data.toString()).apply()
            } catch (_: Exception) { }
        }

        @JavascriptInterface fun applyWallpaper() {
            activity.runOnUiThread {
                val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
                    putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                        ComponentName(activity, DroidWallWallpaperService::class.java))
                }
                activity.startActivity(intent)
            }
        }
    }
}
