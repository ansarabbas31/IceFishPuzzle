package com.icefishpuzzle.jfdsr.activity

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ProgressBar
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.icefishpuzzle.jfdsr.R

class PrivacyActivity : AppCompatActivity() {

    private lateinit var contentBrowser: WebView
    private lateinit var loadingOverlay: FrameLayout
    private lateinit var loadingIndicator: ProgressBar
    private lateinit var btnBack: ImageButton
    private var isFirstLoad = true

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_privacy)

        contentBrowser = findViewById(R.id.content_browser)
        loadingOverlay = findViewById(R.id.loading_overlay)
        loadingIndicator = findViewById(R.id.loading_indicator)
        btnBack = findViewById(R.id.btn_back)

        setupBrowser()

        val destination = intent.getStringExtra("destination") ?: ""
        if (destination.isNotEmpty()) {
            loadingOverlay.visibility = View.VISIBLE
            contentBrowser.loadUrl(destination)
        }

        btnBack.setOnClickListener {
            finish()
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                finish()
            }
        })
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupBrowser() {
        contentBrowser.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            cacheMode = WebSettings.LOAD_NO_CACHE
            allowFileAccess = false
            setSupportZoom(true)
            builtInZoomControls = true
            displayZoomControls = false
            useWideViewPort = true
            loadWithOverviewMode = true
            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        }

        contentBrowser.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                if (isFirstLoad) {
                    isFirstLoad = false
                    loadingOverlay.visibility = View.GONE
                }
            }
        }

        contentBrowser.webChromeClient = WebChromeClient()
    }
}
