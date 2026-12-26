package com.example.web

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.CookieManager
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.ui.theme.AppTheme
import kotlinx.coroutines.delay
import java.io.File
import java.util.Collections
import java.util.WeakHashMap

private const val MOBILE_CHROME_UA =
    "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.6613.127 Mobile Safari/537.36"

private const val MAX_AUTO_RECOVERIES = 2

private val mainHandler = Handler(Looper.getMainLooper())

private val destroyedWebViews: MutableSet<WebView> =
    Collections.synchronizedSet(Collections.newSetFromMap(WeakHashMap()))

/**
 * Detects virtual Android emulators (where missing DRM hardware rendernodes can trigger
 * Chromium GPU/renderer crashes with code -1) so WebView can safely use software compositing.
 */
fun isRunningOnEmulator(): Boolean {
    val fingerprint = Build.FINGERPRINT.lowercase()
    val model = Build.MODEL.lowercase()
    val product = Build.PRODUCT.lowercase()
    val hardware = Build.HARDWARE.lowercase()
    val manufacturer = Build.MANUFACTURER.lowercase()
    return fingerprint.contains("generic") ||
        fingerprint.contains("emulator") ||
        model.contains("emulator") ||
        model.contains("sdk_gphone") ||
        model.contains("android sdk built for") ||
        product.contains("sdk") ||
        product.contains("emulator") ||
        hardware.contains("ranchu") ||
        hardware.contains("goldfish") ||
        manufacturer.contains("genymotion")
}

/**
 * Removes empty, truncated, or unsigned Chromium WebView variations seed files left in
 * `app_webview/` before the first WebView initializes, preventing Chromium's
 * `variations_seed_loader.cc: Seed missing signature.` startup error.
 */
fun cleanupWebViewVariationsSeeds(context: Context) {
    try {
        val dataDirPath = context.applicationInfo?.dataDir ?: return
        val dataDir = File(dataDirPath)
        val webViewDirs = dataDir.listFiles { file ->
            file.isDirectory && file.name.startsWith("app_webview")
        } ?: return

        val emulator = isRunningOnEmulator()
        val seedNames = listOf("variations_seed_new", "variations_seed")
        for (dir in webViewDirs) {
            for (name in seedNames) {
                val seedFile = File(dir, name)
                if (seedFile.exists() && (emulator || seedFile.length() < 64L)) {
                    seedFile.delete()
                }
            }
        }
    } catch (_: Exception) {
    }
}

private data class CompanyRedirect(val url: String, val symbol: String?)

/**
 * Parses ANY asset/company link emitted by TradingView widgets (Home Watchlist, Screener,
 * Heatmaps, Calendar) and normalizes it into a Wealth Orbit Center Company Details URL.
 *
 * Handles:
 *  - https://wealthorbitcenter.com/free-live-screener-for-stock-forex-crypto-real-time/?tvwidgetsymbol=NASDAQ%3AAAPL
 *  - https://www.tradingview.com/symbols/NASDAQ-AAPL/
 *  - https://www.tradingview.com/symbols/FOREXCOM-SPXUSD/
 *  - https://www.tradingview.com/chart/?symbol=NASDAQ%3AAAPL
 */
private fun parseCompanyRedirect(rawUrl: String): CompanyRedirect? {
    val lower = rawUrl.lowercase()
    if (!lower.startsWith("http://") && !lower.startsWith("https://")) return null

    // Case 1: Already a Wealth Orbit Center link
    if (lower.contains("wealthorbitcenter.com")) {
        val sym = try {
            val uri = Uri.parse(rawUrl)
            (uri.getQueryParameter("tvwidgetsymbol") ?: uri.getQueryParameter("symbol"))
                ?.trim()?.uppercase()?.takeIf { it.isNotEmpty() }
        } catch (_: Exception) {
            null
        }
        return CompanyRedirect(url = rawUrl, symbol = sym)
    }

    // Case 2: TradingView /symbols/EXCHANGE-TICKER/ or ?symbol=...
    if (lower.contains("tradingview.com")) {
        try {
            val uri = Uri.parse(rawUrl)
            val querySym = (uri.getQueryParameter("tvwidgetsymbol") ?: uri.getQueryParameter("symbol"))
                ?.trim()?.uppercase()?.takeIf { it.isNotEmpty() }
            if (querySym != null) {
                val target = "${TradingViewHtml.SYMBOL_URL}?tvwidgetsymbol=${Uri.encode(querySym)}"
                return CompanyRedirect(url = target, symbol = querySym)
            }

            val segments = uri.pathSegments
            val symIdx = segments.indexOfFirst { it.equals("symbols", ignoreCase = true) }
            if (symIdx >= 0 && symIdx + 1 < segments.size) {
                val rawSegment = segments[symIdx + 1].trim().uppercase()
                if (rawSegment.isNotEmpty()) {
                    // TradingView formats symbols in path as EXCHANGE-TICKER (e.g. NASDAQ-AAPL, FOREXCOM-SPXUSD)
                    val normalizedSymbol = if (rawSegment.contains("-")) {
                        val dashIdx = rawSegment.indexOf('-')
                        rawSegment.substring(0, dashIdx) + ":" + rawSegment.substring(dashIdx + 1)
                    } else {
                        rawSegment
                    }
                    val target = "${TradingViewHtml.SYMBOL_URL}?tvwidgetsymbol=${Uri.encode(normalizedSymbol)}"
                    return CompanyRedirect(url = target, symbol = normalizedSymbol)
                }
            }
        } catch (_: Exception) {
        }
    }

    return null
}

private fun isBlockedTradingViewAttributionUrl(url: String): Boolean {
    val lower = url.lowercase()
    if (!lower.contains("tradingview.com")) return false
    val isWidgetAsset = lower.contains("tradingview-widget.com") ||
        lower.contains("s3.tradingview.com") ||
        lower.contains("embed-widget")
    return !isWidgetAsset
}

@SuppressLint("ClickableViewAccessibility")
private fun enableUnobstructedTouchScrolling(webView: WebView) {
    webView.isVerticalScrollBarEnabled = true
    webView.isHorizontalScrollBarEnabled = false
    webView.isScrollbarFadingEnabled = true
    webView.overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
    webView.isNestedScrollingEnabled = true
    webView.setOnTouchListener { view, event ->
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                view.parent?.requestDisallowInterceptTouchEvent(true)
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                view.parent?.requestDisallowInterceptTouchEvent(false)
            }
        }
        false
    }
}

@SuppressLint("SetJavaScriptEnabled")
private fun configureCommonWebViewSettings(
    webView: WebView,
    backgroundColor: Int,
    useMobileChromeUa: Boolean = false,
    supportMultipleWindows: Boolean = false,
    forceSoftwareLayer: Boolean = false
) {
    webView.setBackgroundColor(backgroundColor)
    val layerType = if (forceSoftwareLayer || isRunningOnEmulator()) {
        View.LAYER_TYPE_SOFTWARE
    } else {
        View.LAYER_TYPE_NONE
    }
    webView.setLayerType(layerType, null)
    enableUnobstructedTouchScrolling(webView)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        try {
            webView.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, true)
        } catch (_: Exception) {
        }
    }

    try {
        val cm = CookieManager.getInstance()
        cm.setAcceptCookie(true)
        cm.setAcceptThirdPartyCookies(webView, true)
    } catch (_: Exception) {
    }

    webView.settings.apply {
        javaScriptEnabled = true
        domStorageEnabled = true
        cacheMode = WebSettings.LOAD_DEFAULT
        mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        loadWithOverviewMode = true
        useWideViewPort = true
        loadsImagesAutomatically = true
        builtInZoomControls = false
        displayZoomControls = false
        mediaPlaybackRequiresUserGesture = false
        setSupportZoom(false)
        allowContentAccess = true
        allowFileAccess = false
        javaScriptCanOpenWindowsAutomatically = supportMultipleWindows
        setSupportMultipleWindows(supportMultipleWindows)

        if (useMobileChromeUa) {
            userAgentString = MOBILE_CHROME_UA
        } else {
            val currentUa = userAgentString
            if (currentUa != null && currentUa.contains("; wv")) {
                userAgentString = currentUa.replace("; wv", "")
            }
        }
    }
}

private fun safeDestroyWebView(webView: WebView?) {
    if (webView == null) return
    if (!destroyedWebViews.add(webView)) return
    try {
        webView.webChromeClient = null
        webView.webViewClient = WebViewClient()
        webView.setOnTouchListener(null)
        webView.stopLoading()
        webView.onPause()
        (webView.parent as? ViewGroup)?.removeView(webView)
        webView.removeAllViews()
        webView.destroy()
    } catch (_: Exception) {
    }
}

private fun handleContainedNavigation(url: String?): Boolean {
    if (url.isNullOrBlank()) return true
    val lower = url.lowercase()
    return !(lower.startsWith("http://") || lower.startsWith("https://"))
}

// -------------------------------------------------------------
// PRELOADED WARM WEBVIEW POOL (Instant Screener, Heatmap, Home, Company Details)
// -------------------------------------------------------------
object WebViewPoolManager {

    const val SLOT_HOME = "home"
    const val SLOT_SCREENER = "screener"
    const val SLOT_HEATMAP = "heatmap"
    const val SLOT_COMPANY_DETAILS = "company_details"

    class PooledEntry(
        val webView: WebView,
        var loadedKey: String,
        var isLoaded: Boolean = false,
        var onSymbolClick: ((url: String, symbol: String?) -> Unit)? = null,
        var onLoadingChanged: ((Boolean) -> Unit)? = null,
        var onCrashed: (() -> Unit)? = null
    )

    private val entries = HashMap<String, PooledEntry>()

    @SuppressLint("SetJavaScriptEnabled")
    fun getOrCreateTradingView(
        context: Context,
        slotKey: String,
        html: String,
        cacheKey: String,
        bgArgb: Int,
        onSymbolClick: ((url: String, symbol: String?) -> Unit)?
    ): PooledEntry {
        val existing = entries[slotKey]
        if (existing != null && !destroyedWebViews.contains(existing.webView)) {
            existing.onSymbolClick = onSymbolClick
            existing.webView.setBackgroundColor(bgArgb)
            if (existing.loadedKey != cacheKey) {
                existing.loadedKey = cacheKey
                existing.isLoaded = false
                existing.onLoadingChanged?.invoke(true)
                existing.webView.loadDataWithBaseURL(
                    "https://www.tradingview.com/",
                    html,
                    "text/html",
                    "UTF-8",
                    null
                )
            }
            return existing
        }

        val appCtx = context.applicationContext
        val webView = WebView(appCtx)
        val entry = PooledEntry(
            webView = webView,
            loadedKey = cacheKey,
            isLoaded = false,
            onSymbolClick = onSymbolClick
        )

        fun dispatchUrl(targetUrl: String?): Boolean {
            if (targetUrl.isNullOrBlank()) return true
            val lower = targetUrl.lowercase()
            if (!lower.startsWith("http://") && !lower.startsWith("https://")) return true

            val redirect = parseCompanyRedirect(targetUrl)
            if (redirect != null) {
                mainHandler.post {
                    entry.onSymbolClick?.invoke(redirect.url, redirect.symbol)
                }
                return true
            }
            if (isBlockedTradingViewAttributionUrl(targetUrl)) {
                return true
            }
            return false
        }

        webView.apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            configureCommonWebViewSettings(
                webView = this,
                backgroundColor = bgArgb,
                supportMultipleWindows = true
            )

            webChromeClient = object : WebChromeClient() {
                override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean = true

                override fun onCreateWindow(
                    view: WebView?,
                    isDialog: Boolean,
                    isUserGesture: Boolean,
                    resultMsg: Message?
                ): Boolean {
                    // Fast path: check hitTestResult directly if Chromium already knows the tapped href
                    val hitExtra = view?.hitTestResult?.extra
                    if (!hitExtra.isNullOrBlank() &&
                        (hitExtra.startsWith("http://") || hitExtra.startsWith("https://"))
                    ) {
                        val directRedirect = parseCompanyRedirect(hitExtra)
                        if (directRedirect != null) {
                            mainHandler.post {
                                entry.onSymbolClick?.invoke(directRedirect.url, directRedirect.symbol)
                            }
                            return false
                        }
                    }

                    val transport = resultMsg?.obj as? WebView.WebViewTransport ?: return false
                    var handled = false
                    val tempWebView = WebView(appCtx).apply {
                        settings.javaScriptEnabled = true
                        webViewClient = object : WebViewClient() {
                            private fun capture(v: WebView?, url: String?) {
                                if (handled || url.isNullOrBlank() || url == "about:blank") return
                                handled = true
                                dispatchUrl(url)
                                mainHandler.postDelayed({ safeDestroyWebView(v) }, 120L)
                            }

                            override fun shouldOverrideUrlLoading(
                                v: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                capture(v, request?.url?.toString())
                                return true
                            }

                            @Deprecated("Deprecated in Java")
                            override fun shouldOverrideUrlLoading(v: WebView?, url: String?): Boolean {
                                capture(v, url)
                                return true
                            }

                            override fun onPageStarted(v: WebView?, url: String?, favicon: Bitmap?) {
                                capture(v, url)
                            }
                        }
                    }
                    transport.webView = tempWebView
                    resultMsg.sendToTarget()
                    return true
                }
            }

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean = dispatchUrl(request?.url?.toString())

                @Deprecated("Deprecated in Java")
                override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean =
                    dispatchUrl(url)

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    entry.isLoaded = true
                    entry.onLoadingChanged?.invoke(false)
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?
                ) {
                    super.onReceivedError(view, request, error)
                    if (request?.isForMainFrame == true) {
                        entry.isLoaded = true
                        entry.onLoadingChanged?.invoke(false)
                    }
                }

                override fun onRenderProcessGone(
                    view: WebView?,
                    detail: RenderProcessGoneDetail?
                ): Boolean {
                    entries.remove(slotKey)
                    safeDestroyWebView(view)
                    entry.onCrashed?.invoke()
                    return true
                }
            }

            loadDataWithBaseURL("https://www.tradingview.com/", html, "text/html", "UTF-8", null)
        }

        entries[slotKey] = entry
        return entry
    }

    @SuppressLint("SetJavaScriptEnabled")
    fun getOrCreateCompanyDetails(
        context: Context,
        url: String,
        bgArgb: Int
    ): PooledEntry {
        val existing = entries[SLOT_COMPANY_DETAILS]
        if (existing != null && !destroyedWebViews.contains(existing.webView)) {
            existing.webView.setBackgroundColor(bgArgb)
            if (existing.loadedKey != url) {
                existing.loadedKey = url
                existing.isLoaded = false
                existing.onLoadingChanged?.invoke(true)
                existing.webView.loadUrl(url)
            }
            return existing
        }

        val appCtx = context.applicationContext
        val webView = WebView(appCtx)
        val entry = PooledEntry(
            webView = webView,
            loadedKey = url,
            isLoaded = false
        )

        webView.apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            configureCommonWebViewSettings(
                webView = this,
                backgroundColor = bgArgb,
                useMobileChromeUa = true,
                supportMultipleWindows = true
            )

            webChromeClient = object : WebChromeClient() {
                override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean = true

                override fun onCreateWindow(
                    view: WebView?,
                    isDialog: Boolean,
                    isUserGesture: Boolean,
                    resultMsg: Message?
                ): Boolean {
                    val transport = resultMsg?.obj as? WebView.WebViewTransport ?: return false
                    val temp = WebView(appCtx).apply {
                        settings.javaScriptEnabled = true
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                v: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val target = request?.url?.toString()
                                if (!target.isNullOrBlank() &&
                                    (target.startsWith("http://") || target.startsWith("https://")) &&
                                    !isBlockedTradingViewAttributionUrl(target)
                                ) {
                                    mainHandler.post { view?.loadUrl(target) }
                                }
                                mainHandler.postDelayed({ safeDestroyWebView(v) }, 120L)
                                return true
                            }
                        }
                    }
                    transport.webView = temp
                    resultMsg.sendToTarget()
                    return true
                }
            }

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean {
                    val target = request?.url?.toString()
                    if (target != null && isBlockedTradingViewAttributionUrl(target)) return true
                    return handleContainedNavigation(target)
                }

                override fun onPageStarted(view: WebView?, pageUrl: String?, favicon: Bitmap?) {
                    super.onPageStarted(view, pageUrl, favicon)
                    entry.isLoaded = false
                    entry.onLoadingChanged?.invoke(true)
                }

                override fun onPageFinished(view: WebView?, pageUrl: String?) {
                    super.onPageFinished(view, pageUrl)
                    entry.isLoaded = true
                    entry.onLoadingChanged?.invoke(false)
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?
                ) {
                    super.onReceivedError(view, request, error)
                    if (request?.isForMainFrame == true) {
                        entry.isLoaded = true
                        entry.onLoadingChanged?.invoke(false)
                    }
                }

                override fun onRenderProcessGone(
                    view: WebView?,
                    detail: RenderProcessGoneDetail?
                ): Boolean {
                    entries.remove(SLOT_COMPANY_DETAILS)
                    safeDestroyWebView(view)
                    entry.onCrashed?.invoke()
                    return true
                }
            }

            loadUrl(url)
        }

        entries[SLOT_COMPANY_DETAILS] = entry
        return entry
    }

    fun canGoBackCompanyDetails(): Boolean {
        val entry = entries[SLOT_COMPANY_DETAILS] ?: return false
        return if (!destroyedWebViews.contains(entry.webView) && entry.webView.canGoBack()) {
            entry.webView.goBack()
            true
        } else {
            false
        }
    }

    fun preloadSlot(
        context: Context,
        slotKey: String,
        html: String?,
        url: String?,
        cacheKey: String,
        bgArgb: Int,
        onSymbolClick: ((url: String, symbol: String?) -> Unit)? = null
    ) {
        if (entries.containsKey(slotKey)) return
        try {
            if (slotKey == SLOT_COMPANY_DETAILS && url != null) {
                getOrCreateCompanyDetails(context, url, bgArgb)
            } else if (html != null) {
                getOrCreateTradingView(context, slotKey, html, cacheKey, bgArgb, onSymbolClick)
            }
        } catch (_: Exception) {
        }
    }

    fun clearAll() {
        val all = entries.values.toList()
        entries.clear()
        all.forEach { safeDestroyWebView(it.webView) }
    }
}

/**
 * Attaches a pooled WebView into a full-size `View.INVISIBLE` FrameLayout while the user is on
 * another tab. Unlike a detached 0x0 WebView, `View.INVISIBLE` gives ResizeObserver-based widgets
 * (such as TradingView's AllUSA Heatmap treemap) real viewport width & height so they fetch data
 * and lay out completely in the background without intercepting any touch events.
 */
@Composable
fun InvisibleSlotPrewarmer(
    slotKey: String,
    html: String,
    cacheKey: String,
    onSymbolUrlClicked: ((url: String, symbol: String?) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.c
    val bgArgb = colors.bg.toArgb()

    AndroidView(
        modifier = modifier,
        factory = { context ->
            val container = FrameLayout(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                visibility = View.INVISIBLE
                isClickable = false
                isFocusable = false
            }
            val entry = WebViewPoolManager.getOrCreateTradingView(
                context = context,
                slotKey = slotKey,
                html = html,
                cacheKey = cacheKey,
                bgArgb = bgArgb,
                onSymbolClick = onSymbolUrlClicked
            )
            // Only attach here if not currently displayed in the active tab
            if (entry.webView.parent == null) {
                container.addView(
                    entry.webView,
                    FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                )
                entry.webView.onResume()
            }
            container.tag = entry
            container
        },
        update = { container ->
            val entry = WebViewPoolManager.getOrCreateTradingView(
                context = container.context,
                slotKey = slotKey,
                html = html,
                cacheKey = cacheKey,
                bgArgb = bgArgb,
                onSymbolClick = onSymbolUrlClicked
            )
            if (entry.webView.parent == null) {
                container.addView(
                    entry.webView,
                    FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                )
                entry.webView.onResume()
            }
        },
        onRelease = { container ->
            val entry = container.tag as? WebViewPoolManager.PooledEntry
            try {
                if (entry?.webView?.parent === container) {
                    container.removeAllViews()
                }
            } catch (_: Exception) {
            }
        }
    )
}

@Composable
private fun WebViewRecoveryPlaceholder(
    onReload: () -> Unit
) {
    val c = AppTheme.c
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Display paused to free memory",
            color = c.textPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Tap below to reload this view.",
            color = c.textSecondary,
            fontSize = 12.sp
        )
        Spacer(Modifier.height(14.dp))
        Button(
            onClick = onReload,
            colors = ButtonDefaults.buttonColors(
                containerColor = c.blue,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text("Reload View", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

/**
 * Instant-display Pooled TradingView WebView for Home, Screener, and Heatmaps.
 * Keeps the WebView warm across tab switches (calling onPause when hidden, onResume when shown)
 * so switching tabs is instant with zero blank reload delay.
 */
@Composable
fun PooledTradingViewWebView(
    slotKey: String,
    html: String,
    cacheKey: String,
    modifier: Modifier = Modifier,
    onSymbolUrlClicked: ((url: String, symbol: String?) -> Unit)? = null
) {
    val colors = AppTheme.c
    val bgArgb = colors.bg.toArgb()
    var isLoading by remember(slotKey, cacheKey) { mutableStateOf(true) }
    var recoveryCount by remember(slotKey, cacheKey) { mutableIntStateOf(0) }
    var isRecovering by remember(slotKey, cacheKey) { mutableStateOf(false) }
    var needsManualReload by remember(slotKey, cacheKey) { mutableStateOf(false) }

    LaunchedEffect(isRecovering) {
        if (isRecovering) {
            delay(350L)
            recoveryCount++
            isLoading = true
            isRecovering = false
        }
    }

    Box(
        modifier = modifier
            .background(colors.bg)
            .testTag("tv_pooled_webview_$slotKey")
    ) {
        if (needsManualReload) {
            WebViewRecoveryPlaceholder(
                onReload = {
                    needsManualReload = false
                    isLoading = true
                    recoveryCount++
                }
            )
        } else if (!isRecovering) {
            key(recoveryCount) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { context ->
                        val container = FrameLayout(context).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            setBackgroundColor(bgArgb)
                        }
                        val entry = WebViewPoolManager.getOrCreateTradingView(
                            context = context,
                            slotKey = slotKey,
                            html = html,
                            cacheKey = cacheKey,
                            bgArgb = bgArgb,
                            onSymbolClick = onSymbolUrlClicked
                        )
                        isLoading = !entry.isLoaded
                        entry.onLoadingChanged = { loading -> isLoading = loading }
                        entry.onCrashed = {
                            if (recoveryCount < MAX_AUTO_RECOVERIES) {
                                isRecovering = true
                            } else {
                                needsManualReload = true
                            }
                        }
                        (entry.webView.parent as? ViewGroup)?.removeView(entry.webView)
                        container.addView(
                            entry.webView,
                            FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                        )
                        entry.webView.onResume()
                        container.tag = entry
                        container
                    },
                    update = { container ->
                        container.setBackgroundColor(bgArgb)
                        val entry = WebViewPoolManager.getOrCreateTradingView(
                            context = container.context,
                            slotKey = slotKey,
                            html = html,
                            cacheKey = cacheKey,
                            bgArgb = bgArgb,
                            onSymbolClick = onSymbolUrlClicked
                        )
                        entry.onLoadingChanged = { loading -> isLoading = loading }
                        if (entry.webView.parent !== container) {
                            (entry.webView.parent as? ViewGroup)?.removeView(entry.webView)
                            container.removeAllViews()
                            container.addView(
                                entry.webView,
                                FrameLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                            )
                        }
                        entry.webView.onResume()
                    },
                    onRelease = { container ->
                        val entry = container.tag as? WebViewPoolManager.PooledEntry
                        entry?.onLoadingChanged = null
                        entry?.onCrashed = null
                        try {
                            entry?.webView?.onPause()
                            container.removeAllViews()
                        } catch (_: Exception) {
                        }
                    }
                )
            }
        }

        AnimatedVisibility(
            visible = (isLoading || isRecovering) && !needsManualReload,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp),
                color = colors.blue,
                trackColor = colors.surface2
            )
        }
    }
}

/**
 * Preloaded, instant-open, 100% scrollable Company Details WebView (Wealth Orbit Center).
 */
@Composable
fun PooledCompanyDetailsWebView(
    url: String,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.c
    val bgArgb = colors.bg.toArgb()
    var isLoading by remember(url) { mutableStateOf(true) }
    var recoveryCount by remember(url) { mutableIntStateOf(0) }
    var isRecovering by remember(url) { mutableStateOf(false) }
    var needsManualReload by remember(url) { mutableStateOf(false) }

    LaunchedEffect(isRecovering) {
        if (isRecovering) {
            delay(350L)
            recoveryCount++
            isLoading = true
            isRecovering = false
        }
    }

    Box(
        modifier = modifier
            .background(colors.bg)
            .testTag("company_details_webview")
    ) {
        if (needsManualReload) {
            WebViewRecoveryPlaceholder(
                onReload = {
                    needsManualReload = false
                    isLoading = true
                    recoveryCount++
                }
            )
        } else if (!isRecovering) {
            key(recoveryCount) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { context ->
                        val container = FrameLayout(context).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            setBackgroundColor(bgArgb)
                        }
                        val entry = WebViewPoolManager.getOrCreateCompanyDetails(
                            context = context,
                            url = url,
                            bgArgb = bgArgb
                        )
                        isLoading = !entry.isLoaded
                        entry.onLoadingChanged = { loading -> isLoading = loading }
                        entry.onCrashed = {
                            if (recoveryCount < MAX_AUTO_RECOVERIES) {
                                isRecovering = true
                            } else {
                                needsManualReload = true
                            }
                        }
                        (entry.webView.parent as? ViewGroup)?.removeView(entry.webView)
                        container.addView(
                            entry.webView,
                            FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                        )
                        entry.webView.onResume()
                        container.tag = entry
                        container
                    },
                    update = { container ->
                        container.setBackgroundColor(bgArgb)
                        val entry = WebViewPoolManager.getOrCreateCompanyDetails(
                            context = container.context,
                            url = url,
                            bgArgb = bgArgb
                        )
                        entry.onLoadingChanged = { loading -> isLoading = loading }
                        if (entry.webView.parent !== container) {
                            (entry.webView.parent as? ViewGroup)?.removeView(entry.webView)
                            container.removeAllViews()
                            container.addView(
                                entry.webView,
                                FrameLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT
                                )
                            )
                        }
                        entry.webView.onResume()
                    },
                    onRelease = { container ->
                        val entry = container.tag as? WebViewPoolManager.PooledEntry
                        entry?.onLoadingChanged = null
                        entry?.onCrashed = null
                        try {
                            entry?.webView?.onPause()
                            container.removeAllViews()
                        } catch (_: Exception) {
                        }
                    }
                )
            }
        }

        AnimatedVisibility(
            visible = (isLoading || isRecovering) && !needsManualReload,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp),
                color = colors.blue,
                trackColor = colors.surface2
            )
        }
    }
}

/**
 * Standalone TradingView WebView wrapper for secondary drawer screens (Calendar, Economic Map, Watchlist).
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun TradingViewWebView(
    html: String,
    modifier: Modifier = Modifier,
    cacheKey: String = html,
    baseUrl: String = "https://www.tradingview.com/",
    onSymbolUrlClicked: ((url: String, symbol: String?) -> Unit)? = null
) {
    val colors = AppTheme.c
    val bgArgb = colors.bg.toArgb()
    var isLoading by remember(cacheKey) { mutableStateOf(true) }
    var recoveryCount by remember(cacheKey) { mutableIntStateOf(0) }
    var isRecovering by remember(cacheKey) { mutableStateOf(false) }
    var needsManualReload by remember(cacheKey) { mutableStateOf(false) }

    LaunchedEffect(isRecovering) {
        if (isRecovering) {
            delay(350L)
            recoveryCount++
            isLoading = true
            isRecovering = false
        }
    }

    fun routeInterceptedUrl(targetUrl: String?): Boolean {
        if (targetUrl.isNullOrBlank()) return true
        val lower = targetUrl.lowercase()
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) return true

        val redirect = parseCompanyRedirect(targetUrl)
        if (redirect != null) {
            mainHandler.post {
                onSymbolUrlClicked?.invoke(redirect.url, redirect.symbol)
            }
            return true
        }
        if (isBlockedTradingViewAttributionUrl(targetUrl)) {
            return true
        }
        return false
    }

    Box(
        modifier = modifier
            .background(colors.bg)
            .testTag("tv_webview_$cacheKey")
    ) {
        if (needsManualReload) {
            WebViewRecoveryPlaceholder(
                onReload = {
                    needsManualReload = false
                    isLoading = true
                    recoveryCount++
                }
            )
        } else if (!isRecovering) {
            key(recoveryCount) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { context ->
                        WebView(context).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            configureCommonWebViewSettings(
                                webView = this,
                                backgroundColor = bgArgb,
                                supportMultipleWindows = true,
                                forceSoftwareLayer = recoveryCount > 0
                            )

                            webChromeClient = object : WebChromeClient() {
                                override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean = true

                                override fun onCreateWindow(
                                    view: WebView?,
                                    isDialog: Boolean,
                                    isUserGesture: Boolean,
                                    resultMsg: Message?
                                ): Boolean {
                                    val hitExtra = view?.hitTestResult?.extra
                                    if (!hitExtra.isNullOrBlank() &&
                                        (hitExtra.startsWith("http://") || hitExtra.startsWith("https://"))
                                    ) {
                                        val directRedirect = parseCompanyRedirect(hitExtra)
                                        if (directRedirect != null) {
                                            mainHandler.post {
                                                onSymbolUrlClicked?.invoke(directRedirect.url, directRedirect.symbol)
                                            }
                                            return false
                                        }
                                    }

                                    val transport = resultMsg?.obj as? WebView.WebViewTransport ?: return false
                                    var handled = false
                                    val tempWebView = WebView(context).apply {
                                        settings.javaScriptEnabled = true
                                        webViewClient = object : WebViewClient() {
                                            private fun capture(v: WebView?, url: String?) {
                                                if (handled || url.isNullOrBlank() || url == "about:blank") return
                                                handled = true
                                                routeInterceptedUrl(url)
                                                mainHandler.postDelayed({ safeDestroyWebView(v) }, 120L)
                                            }

                                            override fun shouldOverrideUrlLoading(
                                                v: WebView?,
                                                request: WebResourceRequest?
                                            ): Boolean {
                                                capture(v, request?.url?.toString())
                                                return true
                                            }

                                            @Deprecated("Deprecated in Java")
                                            override fun shouldOverrideUrlLoading(v: WebView?, url: String?): Boolean {
                                                capture(v, url)
                                                return true
                                            }

                                            override fun onPageStarted(v: WebView?, url: String?, favicon: Bitmap?) {
                                                capture(v, url)
                                            }
                                        }
                                    }
                                    transport.webView = tempWebView
                                    resultMsg.sendToTarget()
                                    return true
                                }
                            }

                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean = routeInterceptedUrl(request?.url?.toString())

                                @Deprecated("Deprecated in Java")
                                override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean =
                                    routeInterceptedUrl(url)

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    super.onPageFinished(view, url)
                                    isLoading = false
                                }

                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?
                                ) {
                                    super.onReceivedError(view, request, error)
                                    if (request?.isForMainFrame == true) {
                                        isLoading = false
                                    }
                                }

                                override fun onRenderProcessGone(
                                    view: WebView?,
                                    detail: RenderProcessGoneDetail?
                                ): Boolean {
                                    isLoading = false
                                    safeDestroyWebView(view)
                                    if (recoveryCount < MAX_AUTO_RECOVERIES) {
                                        isRecovering = true
                                    } else {
                                        needsManualReload = true
                                    }
                                    return true
                                }
                            }

                            tag = cacheKey
                            loadDataWithBaseURL(baseUrl, html, "text/html", "UTF-8", null)
                        }
                    },
                    update = { webView ->
                        webView.setBackgroundColor(bgArgb)
                        if (webView.tag != cacheKey) {
                            isLoading = true
                            webView.tag = cacheKey
                            webView.loadDataWithBaseURL(baseUrl, html, "text/html", "UTF-8", null)
                        }
                    },
                    onRelease = { webView ->
                        safeDestroyWebView(webView)
                    }
                )
            }
        }

        AnimatedVisibility(
            visible = (isLoading || isRecovering) && !needsManualReload,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp),
                color = colors.blue,
                trackColor = colors.surface2
            )
        }
    }
}

/**
 * Full-bleed contained scrollable WebView for live URLs or HTML widgets (Facebook page,
 * YouTube channel, or YouTube video player).
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun ContainedWebView(
    url: String? = null,
    html: String? = null,
    baseUrl: String = "https://www.youtube.com/",
    cacheKey: String,
    reloadNonce: Int = 0,
    modifier: Modifier = Modifier,
    onCanGoBackChanged: (Boolean) -> Unit = {},
    onWebViewAttached: (WebView?) -> Unit = {}
) {
    val colors = AppTheme.c
    val bgArgb = colors.bg.toArgb()
    var isLoading by remember(cacheKey, reloadNonce) { mutableStateOf(true) }
    var recoveryCount by remember(cacheKey, reloadNonce) { mutableIntStateOf(0) }
    var isRecovering by remember(cacheKey, reloadNonce) { mutableStateOf(false) }
    var needsManualReload by remember(cacheKey, reloadNonce) { mutableStateOf(false) }
    var customFullscreenView by remember { mutableStateOf<View?>(null) }
    var customViewCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }

    LaunchedEffect(isRecovering) {
        if (isRecovering) {
            delay(350L)
            recoveryCount++
            isLoading = true
            isRecovering = false
        }
    }

    Box(
        modifier = modifier
            .background(colors.bg)
            .testTag("contained_webview_$cacheKey")
    ) {
        if (needsManualReload) {
            WebViewRecoveryPlaceholder(
                onReload = {
                    needsManualReload = false
                    isLoading = true
                    recoveryCount++
                }
            )
        } else if (!isRecovering) {
            key(recoveryCount) {
                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { context ->
                        WebView(context).apply {
                            layoutParams = ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            configureCommonWebViewSettings(
                                webView = this,
                                backgroundColor = bgArgb,
                                useMobileChromeUa = true,
                                supportMultipleWindows = true,
                                forceSoftwareLayer = recoveryCount > 0
                            )

                            webChromeClient = object : WebChromeClient() {
                                override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean = true

                                override fun onCreateWindow(
                                    view: WebView?,
                                    isDialog: Boolean,
                                    isUserGesture: Boolean,
                                    resultMsg: Message?
                                ): Boolean {
                                    val transport = resultMsg?.obj as? WebView.WebViewTransport ?: return false
                                    val temp = WebView(context).apply {
                                        settings.javaScriptEnabled = true
                                        webViewClient = object : WebViewClient() {
                                            override fun shouldOverrideUrlLoading(
                                                v: WebView?,
                                                request: WebResourceRequest?
                                            ): Boolean {
                                                val target = request?.url?.toString()
                                                if (!target.isNullOrBlank() &&
                                                    (target.startsWith("http://") || target.startsWith("https://")) &&
                                                    !isBlockedTradingViewAttributionUrl(target)
                                                ) {
                                                    mainHandler.post { view?.loadUrl(target) }
                                                }
                                                mainHandler.postDelayed({ safeDestroyWebView(v) }, 120L)
                                                return true
                                            }
                                        }
                                    }
                                    transport.webView = temp
                                    resultMsg.sendToTarget()
                                    return true
                                }

                                override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                                    if (customFullscreenView != null) {
                                        callback?.onCustomViewHidden()
                                        return
                                    }
                                    customFullscreenView = view
                                    customViewCallback = callback
                                }

                                override fun onHideCustomView() {
                                    customFullscreenView = null
                                    customViewCallback?.onCustomViewHidden()
                                    customViewCallback = null
                                }
                            }

                            webViewClient = object : WebViewClient() {
                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean {
                                    val target = request?.url?.toString()
                                    if (target != null && isBlockedTradingViewAttributionUrl(target)) {
                                        return true
                                    }
                                    return handleContainedNavigation(target)
                                }

                                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                    super.onPageStarted(view, url, favicon)
                                    isLoading = true
                                    onCanGoBackChanged(view?.canGoBack() == true)
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    super.onPageFinished(view, url)
                                    isLoading = false
                                    onCanGoBackChanged(view?.canGoBack() == true)
                                }

                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?
                                ) {
                                    super.onReceivedError(view, request, error)
                                    if (request?.isForMainFrame == true) {
                                        isLoading = false
                                    }
                                }

                                override fun onRenderProcessGone(
                                    view: WebView?,
                                    detail: RenderProcessGoneDetail?
                                ): Boolean {
                                    isLoading = false
                                    onWebViewAttached(null)
                                    customFullscreenView = null
                                    customViewCallback = null
                                    safeDestroyWebView(view)
                                    if (recoveryCount < MAX_AUTO_RECOVERIES) {
                                        isRecovering = true
                                    } else {
                                        needsManualReload = true
                                    }
                                    return true
                                }
                            }

                            val loadKey = "$cacheKey#$reloadNonce"
                            tag = loadKey
                            onWebViewAttached(this)
                            if (html != null) {
                                loadDataWithBaseURL(baseUrl, html, "text/html", "UTF-8", null)
                            } else if (!url.isNullOrBlank()) {
                                loadUrl(url)
                            }
                        }
                    },
                    update = { webView ->
                        webView.setBackgroundColor(bgArgb)
                        val loadKey = "$cacheKey#$reloadNonce"
                        if (webView.tag != loadKey) {
                            isLoading = true
                            webView.tag = loadKey
                            if (html != null) {
                                webView.loadDataWithBaseURL(baseUrl, html, "text/html", "UTF-8", null)
                            } else if (!url.isNullOrBlank()) {
                                webView.loadUrl(url)
                            }
                        }
                    },
                    onRelease = { webView ->
                        onWebViewAttached(null)
                        try {
                            customViewCallback?.onCustomViewHidden()
                        } catch (_: Exception) {
                        }
                        customFullscreenView = null
                        customViewCallback = null
                        safeDestroyWebView(webView)
                    }
                )
            }
        }

        customFullscreenView?.let { fsView ->
            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black),
                factory = { ctx ->
                    FrameLayout(ctx).apply {
                        (fsView.parent as? ViewGroup)?.removeView(fsView)
                        addView(
                            fsView,
                            FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                        )
                    }
                }
            )
        }

        AnimatedVisibility(
            visible = (isLoading || isRecovering) && !needsManualReload,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp),
                color = colors.blue,
                trackColor = colors.surface2
            )
        }
    }
}
