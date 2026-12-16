package com.nonerai.catalog

import android.app.Activity
import android.app.DownloadManager
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.webkit.WebViewAssetLoader

class MainActivity : Activity() {
    private lateinit var web: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = 0xFF140D1F.toInt()
        window.navigationBarColor = 0xFF140D1F.toInt()

        web = WebView(this)
        setContentView(web)

        val loader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
            .build()

        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? =
                loader.shouldInterceptRequest(request.url)
        }
        web.addJavascriptInterface(Bridge(), "Android")
        web.loadUrl("https://appassets.androidplatform.net/assets/index.html")
    }

    inner class Bridge {
        @JavascriptInterface
        fun download(url: String, name: String) {
            runOnUiThread {
                if (!url.startsWith("https://")) {
                    Toast.makeText(this@MainActivity, "Ссылка должна начинаться с https://", Toast.LENGTH_LONG).show()
                    return@runOnUiThread
                }
                var file = name.replace(Regex("[\\\\/:*?\"<>|]"), "_").trim().ifEmpty { "archive" }
                if (!file.endsWith(".nonerai")) file += ".nonerai"
                try {
                    val req = DownloadManager.Request(Uri.parse(url))
                        .setTitle(file)
                        .setMimeType("application/octet-stream")
                        .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                        .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, file)
                    (getSystemService(DOWNLOAD_SERVICE) as DownloadManager).enqueue(req)
                    Toast.makeText(this@MainActivity, "Скачивание: $file (папка «Загрузки»)", Toast.LENGTH_LONG).show()
                } catch (e: Exception) {
                    Toast.makeText(this@MainActivity, "Не удалось начать скачивание", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
