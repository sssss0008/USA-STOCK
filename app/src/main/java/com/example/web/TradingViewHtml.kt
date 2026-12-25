package com.example.web

/**
 * Official TradingView Web Components and Widget implementations.
 * Optimized with DNS-prefetch/preconnect hints, Shadow DOM attribution removal,
 * and full vertical scrolling on the Home Market Overview watchlist.
 */
object TradingViewHtml {

    const val SYMBOL_URL =
        "https://wealthorbitcenter.com/free-live-screener-for-stock-forex-crypto-real-time/"

    private fun preconnectLinks(): String = """
        <link rel="preconnect" href="https://widgets.tradingview-widget.com" crossorigin>
        <link rel="preconnect" href="https://www.tradingview-widget.com" crossorigin>
        <link rel="preconnect" href="https://scanner.tradingview.com" crossorigin>
        <link rel="preconnect" href="https://s3-symbol-logo.tradingview.com" crossorigin>
        <link rel="preconnect" href="https://s3.tradingview.com" crossorigin>
        <link rel="preconnect" href="https://s.tradingview.com" crossorigin>
        <link rel="dns-prefetch" href="https://wealthorbitcenter.com">
    """.trimIndent()

    private fun shadowCleanerScript(isScrollable: Boolean): String = """
        <script>
          (function() {
            function stripAttribution() {
              try {
                document.querySelectorAll('.tradingview-widget-copyright, [class*="copyright"]').forEach(function(el) {
                  el.style.display = 'none';
                  el.style.pointerEvents = 'none';
                });
                var tags = ['tv-screener','tv-heatmap','tv-economic-calendar','tv-economic-map','tv-market-overview','tv-mini-chart','tv-technical-analysis','tv-company-profile'];
                tags.forEach(function(tag) {
                  document.querySelectorAll(tag).forEach(function(host) {
                    var sr = host.shadowRoot;
                    if (!sr) return;
                    var removed = false;
                    sr.querySelectorAll('.tradingview-widget-copyright, [class*="copyright"], [class*="attribution"]').forEach(function(n) {
                      n.style.display = 'none';
                      n.style.pointerEvents = 'none';
                      removed = true;
                    });
                    // Hide pure TradingView marketing links (but keep /symbols/ links clickable!)
                    sr.querySelectorAll('a[href*="tradingview.com"]').forEach(function(a) {
                      var href = (a.getAttribute('href') || '').toLowerCase();
                      if (href.indexOf('/symbols/') === -1) {
                        a.style.display = 'none';
                        a.style.pointerEvents = 'none';
                        removed = true;
                      }
                    });
                    if (removed && !${isScrollable}) {
                      host.style.height = '100%';
                    }
                  });
                });
              } catch (e) {}
            }
            stripAttribution();
            var attempts = 0;
            var timer = setInterval(function() {
              stripAttribution();
              if (++attempts > 25) clearInterval(timer);
            }, 400);
          })();
        </script>
    """.trimIndent()

    private fun wrap(
        body: String,
        isDark: Boolean = true,
        hideCopyright: Boolean = false,
        extraHead: String = "",
        extraCss: String = ""
    ): String {
        val bg = if (isDark) "#0F0F0F" else "#FFFFFF"
        val text = if (isDark) "#DBDBDB" else "#131722"
        val colorScheme = if (isDark) "dark" else "light"
        val widgetHeightCss = if (hideCopyright) "calc(100% + 36px)" else "100%"

        return """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="utf-8">
              <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
              <meta name="color-scheme" content="$colorScheme">
              ${preconnectLinks()}
              $extraHead
              <style>
                * {
                  box-sizing: border-box;
                  margin: 0;
                  padding: 0;
                }
                html, body {
                  width: 100%;
                  height: 100%;
                  background-color: $bg;
                  color: $text;
                  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif;
                  overflow: hidden;
                  -webkit-tap-highlight-color: transparent;
                }
                .widget-viewport {
                  width: 100%;
                  height: 100%;
                  overflow: hidden;
                  position: relative;
                  background-color: $bg;
                }
                .tradingview-widget-container {
                  width: 100% !important;
                  height: $widgetHeightCss !important;
                  position: relative;
                }
                .tradingview-widget-container__widget {
                  width: 100% !important;
                  height: 100% !important;
                }
                .tradingview-widget-copyright {
                  display: none !important;
                  pointer-events: none !important;
                }
                tv-screener,
                tv-heatmap,
                tv-economic-calendar,
                tv-economic-map,
                tv-mini-chart,
                tv-ticker-tape,
                tv-market-overview,
                tv-company-profile,
                tv-technical-analysis {
                  display: block !important;
                  width: 100% !important;
                  height: $widgetHeightCss !important;
                }
                iframe {
                  width: 100% !important;
                  height: 100% !important;
                  border: none !important;
                }
                $extraCss
              </style>
            </head>
            <body>
              <div class="widget-viewport">
                $body
              </div>
              ${if (hideCopyright) shadowCleanerScript(isScrollable = false) else ""}
            </body>
            </html>
        """.trimIndent()
    }

    // ---------------------------------------------------------
    // 1. Stock Screener (Web Component, dark mode default, copyright hidden)
    // ---------------------------------------------------------
    fun screener(isDark: Boolean = true): String {
        val theme = if (isDark) "dark" else "light"
        return wrap(
            body = """
                <script type="module" src="https://widgets.tradingview-widget.com/w/en/tv-screener.js"></script>
                <tv-screener
                  screener-type="stock"
                  columns="overview"
                  screen="most_capitalized"
                  theme="$theme"
                  color-theme="$theme"
                  symbol-url="$SYMBOL_URL">
                </tv-screener>
            """.trimIndent(),
            isDark = isDark,
            hideCopyright = true,
            extraHead = """<link rel="modulepreload" href="https://widgets.tradingview-widget.com/w/en/tv-screener.js" crossorigin>"""
        )
    }

    // ---------------------------------------------------------
    // 2. Stock Heatmap (Web Component, dark mode default, copyright hidden)
    // ---------------------------------------------------------
    fun heatmap(isDark: Boolean = true): String {
        val theme = if (isDark) "dark" else "light"
        return wrap(
            body = """
                <script type="module" src="https://widgets.tradingview-widget.com/w/en/tv-heatmap.js"></script>
                <tv-heatmap
                  heatmap-type="stock"
                  data-source="AllUSA"
                  grouping="sector"
                  block-size="market_cap_basic"
                  block-color="change"
                  theme="$theme"
                  color-theme="$theme"
                  symbol-url="$SYMBOL_URL">
                </tv-heatmap>
            """.trimIndent(),
            isDark = isDark,
            hideCopyright = true,
            extraHead = """<link rel="modulepreload" href="https://widgets.tradingview-widget.com/w/en/tv-heatmap.js" crossorigin>"""
        )
    }

    // ---------------------------------------------------------
    // 3. Economic Calendar (Web Component, copyright hidden)
    // ---------------------------------------------------------
    fun economicCalendar(isDark: Boolean = true): String {
        val theme = if (isDark) "dark" else "light"
        return wrap(
            body = """
                <script type="module" src="https://widgets.tradingview-widget.com/w/en/tv-economic-calendar.js"></script>
                <tv-economic-calendar
                  countries="us"
                  theme="$theme"
                  color-theme="$theme"
                  symbol-url="$SYMBOL_URL">
                </tv-economic-calendar>
            """.trimIndent(),
            isDark = isDark,
            hideCopyright = true
        )
    }

    // ---------------------------------------------------------
    // 4. Economic Map (Web Component, copyright hidden)
    // ---------------------------------------------------------
    fun economicMap(isDark: Boolean = true): String {
        val theme = if (isDark) "dark" else "light"
        return wrap(
            body = """
                <script type="module" src="https://widgets.tradingview-widget.com/w/en/tv-economic-map.js"></script>
                <tv-economic-map
                  region="north-america"
                  metrics="iryy,intr,gdg,ur,gdp"
                  theme="$theme"
                  color-theme="$theme"
                  symbol-url="$SYMBOL_URL">
                </tv-economic-map>
            """.trimIndent(),
            isDark = isDark,
            hideCopyright = true
        )
    }

    // ---------------------------------------------------------
    // 5. Market Overview / Watchlist (FULLY SCROLLABLE TOP-TO-BOTTOM + copyright hidden)
    // ---------------------------------------------------------
    fun marketOverview(isDark: Boolean = true): String {
        val theme = if (isDark) "dark" else "light"
        val bg = if (isDark) "#0F0F0F" else "#FFFFFF"
        val text = if (isDark) "#DBDBDB" else "#131722"

        return """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="utf-8">
              <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
              <meta name="color-scheme" content="$theme">
              ${preconnectLinks()}
              <script type="module" src="https://widgets.tradingview-widget.com/w/en/tv-market-overview.js"></script>
              <style>
                * { box-sizing: border-box; margin: 0; padding: 0; }
                html, body {
                  width: 100%;
                  min-height: 100%;
                  background-color: $bg;
                  color: $text;
                  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif;
                  overflow-x: hidden;
                  overflow-y: auto;
                  -webkit-overflow-scrolling: touch;
                  -webkit-tap-highlight-color: transparent;
                }
                .scroll-shell {
                  width: 100%;
                  min-height: 760px;
                  height: 760px;
                  position: relative;
                  overflow: hidden;
                  background-color: $bg;
                }
                tv-market-overview {
                  display: block !important;
                  width: 100% !important;
                  height: 796px !important;
                }
                .bottom-mask {
                  position: absolute;
                  left: 0;
                  right: 0;
                  bottom: 0;
                  height: 36px;
                  background-color: $bg;
                  z-index: 9999;
                  pointer-events: auto;
                }
                .tradingview-widget-copyright {
                  display: none !important;
                  pointer-events: none !important;
                }
              </style>
            </head>
            <body>
              <div class="scroll-shell">
                <tv-market-overview
                  symbol-sectors='[{"sectionName":"Indices","symbols":["FOREXCOM:SPXUSD","FOREXCOM:NSXUSD","FOREXCOM:DJI","FOREXCOM:UKXGBP"]},{"sectionName":"Stocks","symbols":["NASDAQ:AAPL","NASDAQ:ADBE","NASDAQ:NVDA","NASDAQ:TSLA","NASDAQ:MSFT","NASDAQ:AMZN"]},{"sectionName":"Crypto","symbols":["BITSTAMP:BTCUSD","BITSTAMP:ETHUSD","CRYPTO:XRPUSD","BITSTAMP:SOLUSD"]}]'
                  theme="$theme"
                  color-theme="$theme"
                  symbol-url="$SYMBOL_URL">
                </tv-market-overview>
                <div class="bottom-mask"></div>
              </div>
              ${shadowCleanerScript(isScrollable = true)}
            </body>
            </html>
        """.trimIndent()
    }

    // ---------------------------------------------------------
    // 6. Wealth Orbit Centre In-App Embeds (Facebook & YouTube)
    // ---------------------------------------------------------
    fun wealthOrbitFacebookEmbed(isDark: Boolean = true): String {
        val bg = if (isDark) "#0F0F0F" else "#F4F6F9"
        val text = if (isDark) "#DBDBDB" else "#131722"
        val encodedPageUrl = "https%3A%2F%2Fwww.facebook.com%2Fprofile.php%3Fid%3D61594869357037"
        return """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="utf-8">
              <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
              <meta name="color-scheme" content="${if (isDark) "dark" else "light"}">
              <style>
                * { box-sizing: border-box; margin: 0; padding: 0; }
                html, body {
                  width: 100%;
                  height: 100%;
                  background: $bg;
                  color: $text;
                  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
                  overflow: hidden;
                }
                #fb-root-wrap {
                  width: 100%;
                  height: 100%;
                  display: flex;
                  justify-content: center;
                  align-items: stretch;
                  background: $bg;
                }
                #fb-frame {
                  border: none;
                  overflow: hidden;
                  width: 100%;
                  height: 100%;
                  display: block;
                }
              </style>
            </head>
            <body>
              <div id="fb-root-wrap">
                <iframe
                  id="fb-frame"
                  scrolling="yes"
                  frameborder="0"
                  allowfullscreen="true"
                  allow="autoplay; clipboard-write; encrypted-media; picture-in-picture; web-share">
                </iframe>
              </div>
              <script>
                function mountFacebookPlugin() {
                  var w = Math.min(500, Math.max(280, Math.floor(window.innerWidth || document.documentElement.clientWidth || 360)));
                  var h = Math.max(520, Math.floor(window.innerHeight || document.documentElement.clientHeight || 720));
                  var frame = document.getElementById('fb-frame');
                  if (!frame) return;
                  frame.style.width = w + 'px';
                  frame.style.height = h + 'px';
                  frame.src = 'https://www.facebook.com/plugins/page.php?href=$encodedPageUrl'
                    + '&tabs=timeline'
                    + '&width=' + w
                    + '&height=' + h
                    + '&small_header=true'
                    + '&adapt_container_width=true'
                    + '&hide_cover=false'
                    + '&show_facepile=false';
                }
                mountFacebookPlugin();
                window.addEventListener('resize', function() {
                  clearTimeout(window.__fbResizeTimer);
                  window.__fbResizeTimer = setTimeout(mountFacebookPlugin, 250);
                });
              </script>
            </body>
            </html>
        """.trimIndent()
    }

    fun youtubeVideoPlayerHtml(videoId: String, playlistId: String? = null): String {
        val safeVideoId = videoId.replace(Regex("[^A-Za-z0-9_-]"), "")
        val listParam = if (!playlistId.isNullOrBlank()) {
            val safeList = playlistId.replace(Regex("[^A-Za-z0-9_-]"), "")
            "&list=$safeList"
        } else {
            ""
        }
        val embedSrc =
            "https://www.youtube-nocookie.com/embed/$safeVideoId?autoplay=1&playsinline=1&rel=0&modestbranding=1&fs=1&enablejsapi=1&origin=https://wealthorbitcenter.com$listParam"

        return """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="utf-8">
              <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
              <style>
                * { box-sizing: border-box; margin: 0; padding: 0; }
                html, body {
                  width: 100%;
                  height: 100%;
                  background: #000000;
                  overflow: hidden;
                }
                iframe {
                  position: fixed;
                  inset: 0;
                  width: 100%;
                  height: 100%;
                  border: 0;
                }
              </style>
            </head>
            <body>
              <iframe
                src="$embedSrc"
                title="Wealth Orbit Centre Video"
                frameborder="0"
                referrerpolicy="strict-origin-when-cross-origin"
                allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share; fullscreen"
                allowfullscreen>
              </iframe>
            </body>
            </html>
        """.trimIndent()
    }
}
