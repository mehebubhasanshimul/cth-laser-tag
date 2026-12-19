package com.cyberteamhelp.lasertag

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.PermissionRequest
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import java.io.ByteArrayInputStream

/**
 * Stable WebView host (v2.0.0 crash fix):
 * - No camera permission request at launch (only when user picks Camera mode).
 * - Assets served over https://appassets.androidplatform.net via shouldInterceptRequest
 *   (secure origin for getUserMedia + ES module import; no file:// universal access).
 * - Renderer-process-gone recovery instead of "keeps stopping".
 * - Nullable WebView + guarded lifecycle, safe destroy.
 */
class MainActivity : Activity() {
    private var web: WebView? = null

    inner class Bridge {
        @JavascriptInterface
        fun requestCamera() {
            runOnUiThread {
                try {
                    if (checkSelfPermission(Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                        requestPermissions(arrayOf(Manifest.permission.CAMERA), 7)
                    }
                } catch (_: Exception) { }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try { window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) } catch (_: Exception) { }
        createWebView()
    }

    private fun createWebView() {
        val w = WebView(this)
        w.layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        )
        w.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            mediaPlaybackRequiresUserGesture = false
            loadWithOverviewMode = false
            useWideViewPort = true
            textZoom = 100
            builtInZoomControls = false
            displayZoomControls = false
            setSupportZoom(false)
            cacheMode = WebSettings.LOAD_DEFAULT
            allowFileAccess = false
            allowContentAccess = false
        }
        w.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(
                view: WebView, request: WebResourceRequest
            ): WebResourceResponse? {
                val url = request.url
                if (url.host != "appassets.androidplatform.net") return null
                val path = (url.path ?: "").removePrefix("/assets/")
                if (path.isEmpty() || path.contains("..")) return null
                return try {
                    val mime = when {
                        path.endsWith(".html") -> "text/html"
                        path.endsWith(".js") -> "text/javascript"
                        path.endsWith(".json") -> "application/json"
                        path.endsWith(".svg") -> "image/svg+xml"
                        else -> "application/octet-stream"
                    }
                    WebResourceResponse(mime, "UTF-8", assets.open(path))
                } catch (_: Exception) {
                    WebResourceResponse("text/plain", "UTF-8", 404, "Not Found",
                        mapOf("Access-Control-Allow-Origin" to "*"),
                        ByteArrayInputStream(ByteArray(0)))
                }
            }

            override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
                // WebView renderer died (common on HyperOS) — recreate instead of crashing the app.
                try {
                    (view.parent as? ViewGroup)?.removeView(view)
                    view.destroy()
                } catch (_: Exception) { }
                if (web === view) web = null
                createWebView()
                return true
            }
        }
        w.webChromeClient = object : WebChromeClient() {
            override fun onPermissionRequest(request: PermissionRequest) {
                runOnUiThread {
                    try {
                        val wanted = request.resources.filter {
                            it == PermissionRequest.RESOURCE_VIDEO_CAPTURE
                        }.toTypedArray()
                        val granted = checkSelfPermission(Manifest.permission.CAMERA) ==
                            PackageManager.PERMISSION_GRANTED
                        if (wanted.isNotEmpty() && granted) request.grant(wanted) else request.deny()
                    } catch (_: Exception) {
                        try { request.deny() } catch (_: Exception) { }
                    }
                }
            }
        }
        try { w.addJavascriptInterface(Bridge(), "AndroidBridge") } catch (_: Exception) { }
        web = w
        setContentView(w)
        w.loadUrl("https://appassets.androidplatform.net/assets/index.html")
    }

    override fun onPause() {
        super.onPause()
        try { web?.onPause() } catch (_: Exception) { }
    }

    override fun onResume() {
        super.onResume()
        try { web?.onResume() } catch (_: Exception) { }
    }

    override fun onDestroy() {
        try {
            web?.let { w ->
                (w.parent as? ViewGroup)?.removeView(w)
                w.stopLoading()
                w.destroy()
            }
        } catch (_: Exception) { }
        web = null
        super.onDestroy()
    }
}
