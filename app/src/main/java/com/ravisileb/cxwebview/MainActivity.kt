package com.ravisileb.cxwebview

import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.isVisible
import com.google.android.material.button.MaterialButton
import com.ravisileb.cxwebview.capture.CaptureManager

class MainActivity : AppCompatActivity() {

    private lateinit var browserContainer: FrameLayout
    private lateinit var fullscreenContainer: FrameLayout
    private lateinit var tabBar: LinearLayout
    private lateinit var actionBar: LinearLayout
    private lateinit var switchButton: MaterialButton
    private lateinit var backButton: MaterialButton
    private lateinit var powerButton: MaterialButton
    private lateinit var closeButton: MaterialButton
    private lateinit var webView: WebView
    private lateinit var captureManager: CaptureManager
    private lateinit var rotationController: DisplayRotationController
    private val uiHandler = Handler(Looper.getMainLooper())
    private val hideUiRunnable = Runnable { hideSystemUi() }
    private val tabButtons = mutableListOf<Button>()
    private val tabUrls = mutableListOf<String>()
    private var selectedTabIndex = 0
    private var customView: View? = null

    private val projectionLauncher: ActivityResultLauncher<Intent> =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            captureManager.handleProjectionResult(result)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        rotationController = DisplayRotationController(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT)
        tabUrls.clear()
        repeat(3) { tabUrls.add(DEFAULT_TAB_URL) }
        setupUi()
        captureManager = CaptureManager(this, projectionLauncher)
        configureWebView()
        selectTab(0)
        hideSystemUi()
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun configureWebView() {
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            mediaPlaybackRequiresUserGesture = false
            loadWithOverviewMode = true
            useWideViewPort = true
            builtInZoomControls = true
            displayZoomControls = false
            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            setSupportZoom(true)
            userAgentString = MOBILE_UA
        }

        CookieManager.getInstance().setAcceptCookie(true)
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val url = request?.url?.toString() ?: return false
                return UrlBlocker.isBlocked(url)
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                if (view == null) return
                customView = view
                fullscreenContainer.addView(view)
                fullscreenContainer.isVisible = true
                webView.isVisible = false
                hideSystemUi()
            }

            override fun onHideCustomView() {
                fullscreenContainer.removeView(customView)
                customView = null
                fullscreenContainer.isVisible = false
                webView.isVisible = true
                hideSystemUi()
            }

            override fun onCreateWindow(
                view: WebView,
                isDialog: Boolean,
                isUserGesture: Boolean,
                resultMsg: android.os.Message
            ): Boolean {
                return !isUserGesture
            }
        }
    }

    private fun setupUi() {
        browserContainer = FrameLayout(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(Color.BLACK)
        }

        fullscreenContainer = FrameLayout(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            isVisible = false
            setBackgroundColor(Color.BLACK)
        }

        webView = WebView(this)

        tabBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(8), dp(12), dp(8))
            setBackgroundColor(Color.argb(180, 0, 0, 0))
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(52)
            ).apply {
                gravity = Gravity.TOP
            }
        }

        rebuildTabBar()

        actionBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(12), dp(12), dp(12))
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.BOTTOM
            }
        }

        backButton = MaterialButton(this).apply {
            text = "zpet"
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.argb(180, 70, 70, 70))
            setOnClickListener {
                if (webView.canGoBack()) webView.goBack()
                scheduleHideSystemUi()
            }
        }

        powerButton = MaterialButton(this).apply {
            text = "Power"
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.argb(200, 180, 40, 40))
            setOnClickListener {
                finishAffinity()
                moveTaskToBack(true)
            }
        }

        closeButton = MaterialButton(this).apply {
            text = "Close"
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.argb(200, 120, 80, 20))
            setOnClickListener { closeCurrentTabAndOpenNew() }
        }

        switchButton = MaterialButton(this).apply {
            text = "switch"
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.argb(200, 32, 72, 200))
            setOnClickListener {
                requestedOrientation = rotationController.nextOrientation()
                scheduleHideSystemUi()
            }
        }

        actionBar.addView(backButton)
        actionBar.addView(powerButton)
        actionBar.addView(closeButton)
        actionBar.addView(switchButton)

        browserContainer.addView(webView)
        browserContainer.addView(tabBar)
        browserContainer.addView(actionBar)

        setContentView(browserContainer)
        addContentView(
            fullscreenContainer,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK
    }

    private fun rebuildTabBar() {
        tabButtons.clear()
        tabBar.removeAllViews()

        tabUrls.forEachIndexed { index, _ ->
            val tabButton = MaterialButton(this).apply {
                text = "tab ${index + 1}"
                isAllCaps = false
                setTextColor(Color.WHITE)
                setBackgroundColor(Color.argb(150, 30, 30, 30))
                setOnClickListener { selectTab(index) }
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f).apply {
                    marginEnd = dp(8)
                }
            }
            tabButtons.add(tabButton)
            tabBar.addView(tabButton)
        }

        updateTabSelection()
    }

    private fun selectTab(index: Int) {
        if (tabUrls.isEmpty()) {
            tabUrls.add(DEFAULT_TAB_URL)
        }
        selectedTabIndex = index.coerceIn(0, tabUrls.lastIndex)
        updateTabSelection()
        webView.loadUrl(tabUrls[selectedTabIndex])
        scheduleHideSystemUi()
    }

    private fun closeCurrentTabAndOpenNew() {
        if (tabUrls.size == 1) {
            tabUrls[0] = DEFAULT_TAB_URL
            rebuildTabBar()
            selectTab(0)
            return
        }

        tabUrls.removeAt(selectedTabIndex)
        tabUrls.add(DEFAULT_TAB_URL)
        selectedTabIndex = tabUrls.lastIndex
        rebuildTabBar()
        selectTab(selectedTabIndex)
    }

    private fun updateTabSelection() {
        tabButtons.forEachIndexed { index, button ->
            button.setBackgroundColor(
                if (index == selectedTabIndex) {
                    Color.argb(200, 76, 175, 80)
                } else {
                    Color.argb(150, 30, 30, 30)
                }
            )
        }
    }

    private fun scheduleHideSystemUi() {
        uiHandler.removeCallbacks(hideUiRunnable)
        uiHandler.postDelayed(hideUiRunnable, 120)
    }

    private fun hideSystemUi() {
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        )
    }

    private fun dp(value: Int): Int = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        value.toFloat(),
        resources.displayMetrics
    ).toInt()

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            scheduleHideSystemUi()
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (event.isLongPress && (keyCode == KeyEvent.KEYCODE_VOLUME_DOWN || keyCode == KeyEvent.KEYCODE_VOLUME_UP)) {
            captureManager.takeScreenshot()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onPause() {
        super.onPause()
        webView.onPause()
    }

    override fun onResume() {
        super.onResume()
        webView.onResume()
        scheduleHideSystemUi()
    }

    override fun onDestroy() {
        webView.destroy()
        super.onDestroy()
    }

    companion object {
        private const val DEFAULT_TAB_URL = "https://www.xvideos.com"
        private const val MOBILE_UA = "Mozilla/5.0 (Linux; Android 14; Mobile; rv:128.0) Gecko/128.0 Firefox/128.0"
    }
}
