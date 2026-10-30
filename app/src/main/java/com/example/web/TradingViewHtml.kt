package com.example.web

/**
 * Official TradingView Web Components and Widget implementations.
 * Using modern Web Components for Screener, Heatmap, Economic Calendar,
 * Mini Chart, Technical Analysis, Company Profile, and Economic Map.
 * Includes in-app embedded social feeds for Wealth Orbit Centre.
 */
object TradingViewHtml {

    private const val SYMBOL_URL =
        "https://wealthorbitcenter.com/free-live-screener-for-stock-forex-crypto-real-time/"

    /**
     * Dark/Light HTML shell with explicit sizing for custom Web Components.
     * Prevents custom elements from collapsing to 0 height.
     */
    private fun wrap(body: String, isDark: Boolean = true, extraCss: String = ""): String {
        val bg = if (isDark) "#0F0F0F" else "#FFFFFF"
        val text = if (isDark) "#DBDBDB" else "#131722"
        val colorScheme = if (isDark) "dark" else "light"

        return """
            <!DOCTYPE html>
            <html lang="en">
            <head>
              <meta charset="utf-8">
              <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
              <meta name="color-scheme" content="$colorScheme">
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
                .tradingview-widget-container {
                  width: 100% !important;
                  height: 100% !important;
                  position: relative;
                }
                .tradingview-widget-container__widget {
                  width: 100% !important;
                  height: 100% !important;
                }
                .tradingview-widget-copyright {
                  display: none !important;
                }
                /* Explicit full sizing for all TradingView Web Components */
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
                  height: 100% !important;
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
              $body
            </body>
            </html>
        """.trimIndent()
    }

    // ---------------------------------------------------------
    // 1. Stock Screener (Web Component, defaults to dark mode)
    // ---------------------------------------------------------
    fun screener(isDark: Boolean = true): String {
        val theme = if (isDark) "dark" else "light"
        return wrap("""
            <script type="module" src="https://widgets.tradingview-widget.com/w/en/tv-screener.js"></script>
            <tv-screener
              screener-type="stock"
              columns="overview"
              screen="most_capitalized"
              theme="$theme"
              color-theme="$theme"
              symbol-url="$SYMBOL_URL">
            </tv-screener>
        """.trimIndent(), isDark = isDark)
    }

    // ---------------------------------------------------------
    // 2. Stock Heatmap (Web Component, defaults to dark mode)
    // ---------------------------------------------------------
    fun heatmap(isDark: Boolean = true): String {
        val theme = if (isDark) "dark" else "light"
        return wrap("""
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
        """.trimIndent(), isDark = isDark)
    }

    // ---------------------------------------------------------
    // 3. Economic Calendar (Web Component)
    // ---------------------------------------------------------
    fun economicCalendar(isDark: Boolean = true): String {
        val theme = if (isDark) "dark" else "light"
        return wrap("""
            <script type="module" src="https://widgets.tradingview-widget.com/w/en/tv-economic-calendar.js"></script>
            <tv-economic-calendar
              countries="us"
              theme="$theme"
              color-theme="$theme"
              symbol-url="$SYMBOL_URL">
            </tv-economic-calendar>
        """.trimIndent(), isDark = isDark)
    }

    // ---------------------------------------------------------
    // 4. Economic Map (Web Component)
    // ---------------------------------------------------------
    fun economicMap(isDark: Boolean = true): String {
        val theme = if (isDark) "dark" else "light"
        return wrap("""
            <script type="module" src="https://widgets.tradingview-widget.com/w/en/tv-economic-map.js"></script>
            <tv-economic-map
              region="north-america"
              metrics="iryy,intr,gdg,ur,gdp"
              theme="$theme"
              color-theme="$theme"
              symbol-url="$SYMBOL_URL">
            </tv-economic-map>
        """.trimIndent(), isDark = isDark)
    }

    // ---------------------------------------------------------
    // 5. Mini Chart (Web Component)
    // ---------------------------------------------------------
    fun miniChart(symbol: String = "NASDAQ:AAPL", isDark: Boolean = true): String {
        val theme = if (isDark) "dark" else "light"
        return wrap("""
            <script type="module" src="https://widgets.tradingview-widget.com/w/en/tv-mini-chart.js"></script>
            <tv-mini-chart
              symbol="$symbol"
              theme="$theme"
              date-range="12M"
              color-theme="$theme"
              symbol-url="$SYMBOL_URL"
              autosize>
            </tv-mini-chart>
        """.trimIndent(), isDark = isDark)
    }

    // ---------------------------------------------------------
    // 6. Technical Analysis (Web Component)
    // ---------------------------------------------------------
    fun technicalAnalysis(symbol: String = "NASDAQ:AAPL", isDark: Boolean = true): String {
        val theme = if (isDark) "dark" else "light"
        return wrap("""
            <script type="module" src="https://widgets.tradingview-widget.com/w/en/tv-technical-analysis.js"></script>
            <tv-technical-analysis
              symbol="$symbol"
              ratings-mode="multiple"
              theme="$theme"
              color-theme="$theme"
              symbol-url="$SYMBOL_URL">
            </tv-technical-analysis>
        """.trimIndent(), isDark = isDark)
    }

    // ---------------------------------------------------------
    // 7. Company Profile (Web Component)
    // ---------------------------------------------------------
    fun companyProfile(symbol: String = "NASDAQ:AAPL", isDark: Boolean = true): String {
        val theme = if (isDark) "dark" else "light"
        return wrap("""
            <script type="module" src="https://widgets.tradingview-widget.com/w/en/tv-company-profile.js"></script>
            <tv-company-profile
              symbol="$symbol"
              theme="$theme"
              color-theme="$theme"
              symbol-url="$SYMBOL_URL">
            </tv-company-profile>
        """.trimIndent(), isDark = isDark)
    }

    // ---------------------------------------------------------
    // 8. Ticker Tape (Web Component)
    // ---------------------------------------------------------
    fun tickerTape(isDark: Boolean = true): String {
        val theme = if (isDark) "dark" else "light"
        return wrap("""
            <script type="module" src="https://widgets.tradingview-widget.com/w/en/tv-ticker-tape.js"></script>
            <tv-ticker-tape
              symbols="FOREXCOM:SPXUSD,FOREXCOM:NSXUSD,FOREXCOM:DJI,FX:EURUSD,BITSTAMP:BTCUSD,BITSTAMP:ETHUSD,CMCMARKETS:GOLD,NASDAQ:GOOGL,NASDAQ:INTC,NASDAQ:MSTR"
              theme="$theme"
              color-theme="$theme"
              symbol-url="$SYMBOL_URL">
            </tv-ticker-tape>
        """.trimIndent(), isDark = isDark)
    }

    // ---------------------------------------------------------
    // 9. Market Overview / Watchlist (Web Component)
    // ---------------------------------------------------------
    fun marketOverview(isDark: Boolean = true): String {
        val theme = if (isDark) "dark" else "light"
        return wrap("""
            <script type="module" src="https://widgets.tradingview-widget.com/w/en/tv-market-overview.js"></script>
            <tv-market-overview
              symbol-sectors='[{"sectionName":"Indices","symbols":["FOREXCOM:SPXUSD","FOREXCOM:NSXUSD","FOREXCOM:DJI","FOREXCOM:UKXGBP"]},{"sectionName":"Stocks","symbols":["NASDAQ:AAPL","NASDAQ:ADBE","NASDAQ:NVDA","NASDAQ:TSLA","NASDAQ:MSFT","NASDAQ:AMZN"]},{"sectionName":"Crypto","symbols":["BITSTAMP:BTCUSD","BITSTAMP:ETHUSD","CRYPTO:XRPUSD","BITSTAMP:SOLUSD"]}]'
              theme="$theme"
              color-theme="$theme"
              symbol-url="$SYMBOL_URL">
            </tv-market-overview>
        """.trimIndent(), isDark = isDark)
    }

    // ---------------------------------------------------------
    // 10. Symbol Info Header
    // ---------------------------------------------------------
    fun symbolInfo(symbol: String = "NASDAQ:AAPL", isDark: Boolean = true): String {
        val theme = if (isDark) "dark" else "light"
        return wrap("""
            <div class="tradingview-widget-container">
              <div class="tradingview-widget-container__widget"></div>
            </div>
            <script type="text/javascript"
              src="https://s3.tradingview.com/external-embedding/embed-widget-symbol-info.js"
              async>
              {
                "symbol": "$symbol",
                "colorTheme": "$theme",
                "isTransparent": false,
                "locale": "en",
                "largeChartUrl": "$SYMBOL_URL",
                "width": "100%"
              }
            </script>
        """.trimIndent(), isDark = isDark)
    }

    // ---------------------------------------------------------
    // 11. Symbol Overview
    // ---------------------------------------------------------
    fun symbolOverview(isDark: Boolean = true): String {
        val theme = if (isDark) "dark" else "light"
        val bg = if (isDark) "#0F0F0F" else "#FFFFFF"
        val text = if (isDark) "#DBDBDB" else "#131722"
        return wrap("""
            <div class="tradingview-widget-container">
              <div class="tradingview-widget-container__widget"></div>
            </div>
            <script type="text/javascript"
              src="https://s3.tradingview.com/external-embedding/embed-widget-symbol-overview.js"
              async>
              {
                "lineWidth": 2,
                "lineType": 0,
                "chartType": "area",
                "fontColor": "rgb(106, 109, 120)",
                "gridLineColor": "rgba(242, 242, 242, 0.06)",
                "volumeUpColor": "rgba(34, 171, 148, 0.5)",
                "volumeDownColor": "rgba(247, 82, 95, 0.5)",
                "backgroundColor": "$bg",
                "widgetFontColor": "$text",
                "colorTheme": "$theme",
                "isTransparent": false,
                "locale": "en",
                "chartOnly": false,
                "scalePosition": "right",
                "scaleMode": "Normal",
                "fontFamily": "-apple-system, BlinkMacSystemFont, Trebuchet MS, Roboto, Ubuntu, sans-serif",
                "valuesTracking": "1",
                "changeMode": "price-and-percent",
                "symbols": [
                  ["Apple", "NASDAQ:AAPL|1D"],
                  ["Google", "NASDAQ:GOOGL|1D"],
                  ["Microsoft", "NASDAQ:MSFT|1D"],
                  ["Tesla", "NASDAQ:TSLA|1D"],
                  ["Amazon", "NASDAQ:AMZN|1D"],
                  ["NVIDIA", "NASDAQ:NVDA|1D"],
                  ["Palantir", "NASDAQ:PLTR|1D"],
                  ["Micron", "NASDAQ:MU|1D"]
                ],
                "dateRanges": ["1d|1","1m|30","3m|60","12m|1D","60m|1W","all|1M"],
                "fontSize": "10",
                "headerFontSize": "medium",
                "autosize": true,
                "width": "100%",
                "height": "100%",
                "noTimeScale": false,
                "hideDateRanges": false,
                "hideMarketStatus": false,
                "hideSymbolLogo": false
              }
            </script>
        """.trimIndent(), isDark = isDark)
    }

    // ---------------------------------------------------------
    // 12. Wealth Orbit Centre In-App Embeds (Facebook & YouTube)
    // ---------------------------------------------------------
    fun wealthOrbitFacebookEmbed(isDark: Boolean = true): String {
        val bg = if (isDark) "#0F0F0F" else "#FFFFFF"
        val text = if (isDark) "#DBDBDB" else "#131722"
        return """
            <!DOCTYPE html>
            <html>
            <head>
              <meta charset="utf-8">
              <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0">
              <style>
                * { box-sizing: border-box; margin:0; padding:0; }
                html, body {
                  width: 100%; height: 100%;
                  background: $bg; color: $text;
                  font-family: -apple-system, BlinkMacSystemFont, sans-serif;
                  overflow-y: auto;
                }
                .container {
                  padding: 12px;
                  max-width: 600px;
                  margin: 0 auto;
                }
                .card {
                  background: ${if (isDark) "#1A1A1A" else "#F0F2F5"};
                  border: 1px solid ${if (isDark) "#2A2A2A" else "#E2E6EC"};
                  border-radius: 12px;
                  padding: 16px;
                  margin-bottom: 14px;
                }
                .badge {
                  display: inline-block;
                  background: #1877F2;
                  color: white;
                  font-size: 11px;
                  font-weight: bold;
                  padding: 4px 8px;
                  border-radius: 6px;
                  margin-bottom: 8px;
                }
                h3 { font-size: 16px; margin-bottom: 6px; }
                p { font-size: 13px; line-height: 1.5; color: ${if (isDark) "#A0A0A0" else "#555555"}; }
                .iframe-wrapper {
                  width: 100%;
                  min-height: 580px;
                  border-radius: 10px;
                  overflow: hidden;
                  background: $bg;
                }
              </style>
            </head>
            <body>
              <div class="container">
                <div class="card">
                  <span class="badge">Facebook Official Feed</span>
                  <h3>Wealth Orbit Centre</h3>
                  <p>Real-time trading insights, stock screener alerts, and market updates from Wealth Orbit Centre.</p>
                </div>
                <div class="iframe-wrapper">
                  <iframe 
                    src="https://www.facebook.com/plugins/page.php?href=https%3A%2F%2Fwww.facebook.com%2Fprofile.php%3Fid%3D61594869357037&tabs=timeline&width=500&height=650&small_header=false&adapt_container_width=true&hide_cover=false&show_facepile=true&appId" 
                    width="100%" 
                    height="650" 
                    style="border:none;overflow:hidden;width:100%;height:650px;" 
                    scrolling="yes" 
                    frameborder="0" 
                    allowfullscreen="true">
                  </iframe>
                </div>
              </div>
            </body>
            </html>
        """.trimIndent()
    }

    fun wealthOrbitYouTubeEmbed(isDark: Boolean = true): String {
        val bg = if (isDark) "#0F0F0F" else "#FFFFFF"
        val text = if (isDark) "#DBDBDB" else "#131722"
        return """
            <!DOCTYPE html>
            <html>
            <head>
              <meta charset="utf-8">
              <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0">
              <style>
                * { box-sizing: border-box; margin:0; padding:0; }
                html, body {
                  width: 100%; height: 100%;
                  background: $bg; color: $text;
                  font-family: -apple-system, BlinkMacSystemFont, sans-serif;
                  overflow-y: auto;
                }
                .container {
                  padding: 12px;
                  max-width: 600px;
                  margin: 0 auto;
                }
                .card {
                  background: ${if (isDark) "#1A1A1A" else "#F0F2F5"};
                  border: 1px solid ${if (isDark) "#2A2A2A" else "#E2E6EC"};
                  border-radius: 12px;
                  padding: 16px;
                  margin-bottom: 14px;
                }
                .badge {
                  display: inline-block;
                  background: #FF0000;
                  color: white;
                  font-size: 11px;
                  font-weight: bold;
                  padding: 4px 8px;
                  border-radius: 6px;
                  margin-bottom: 8px;
                }
                h3 { font-size: 16px; margin-bottom: 6px; }
                p { font-size: 13px; line-height: 1.5; color: ${if (isDark) "#A0A0A0" else "#555555"}; }
                .video-box {
                  position: relative;
                  padding-bottom: 56.25%;
                  height: 0;
                  overflow: hidden;
                  border-radius: 10px;
                  margin-bottom: 14px;
                  background: #000;
                }
                .video-box iframe {
                  position: absolute;
                  top: 0; left: 0;
                  width: 100%; height: 100%;
                  border: 0;
                }
              </style>
            </head>
            <body>
              <div class="container">
                <div class="card">
                  <span class="badge">YouTube Feed</span>
                  <h3>@WEALTHORBITCENTRE</h3>
                  <p>Daily live market analysis, US equities watchlists, forex reviews, and screener tutorials.</p>
                </div>
                <div class="card" style="padding:12px;">
                  <h4 style="font-size:14px;margin-bottom:10px;">Latest Video Broadcast</h4>
                  <div class="video-box">
                    <iframe 
                      src="https://www.youtube.com/embed?listType=user_uploads&list=WEALTHORBITCENTRE" 
                      allowfullscreen>
                    </iframe>
                  </div>
                </div>
              </div>
            </body>
            </html>
        """.trimIndent()
    }
}
