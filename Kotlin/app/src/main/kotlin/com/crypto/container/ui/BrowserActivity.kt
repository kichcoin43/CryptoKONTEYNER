package com.crypto.container.ui

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import com.crypto.container.R
import com.crypto.container.security.SecureFlags

class BrowserActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        supportActionBar?.hide()
        SecureFlags.apply(this)
        setContentView(R.layout.activity_browser)

        webView = findViewById(R.id.webView)

        // Настройки WebView
        val settings: WebSettings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.safeBrowsingEnabled = true
        settings.setSupportZoom(true)
        settings.displayZoomControls = false
        settings.builtInZoomControls = true
        settings.loadWithOverviewMode = true
        settings.useWideViewPort = true
        
        // Отключаем сохранение паролей
        settings.savePassword = false
        settings.saveFormData = false
        
        // Приватность
        settings.setGeolocationEnabled(false)
        settings.databaseEnabled = false
        
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean {
                view.loadUrl(url)
                return true
            }
        }

        webView.loadUrl("https://www.google.com")
        
        findViewById<android.widget.Button>(R.id.btnBackToHome).setOnClickListener {
            finish()
        }
    }

    override fun onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        
        // Очистка данных браузера
        webView.apply {
            clearHistory()
            clearCache(true)
            clearFormData()
            loadUrl("about:blank")
            onPause()
            removeAllViews()
            destroy()
        }
    }
}