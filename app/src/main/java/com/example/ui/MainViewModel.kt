package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.YouTubeFeedRepository
import com.example.data.YouTubePlaylist
import com.example.data.YouTubeVideo
import com.example.ui.data.DictionaryEntry
import com.example.ui.data.FinancialDictionaryData
import com.example.web.TradingViewHtml
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

sealed interface Screen {
    // Bottom tabs
    data object Home : Screen
    data object Screener : Screen
    data object Heatmaps : Screen
    data object Feed : Screen // Wealth Orbit Centre Feed

    // Drawer-only tools & pages
    data object CompanyDetails : Screen // Full scrollable Wealth Orbit Center Details & Fast Snapshot
    data object Calculator : Screen
    data object Dictionary : Screen
    data object Watchlist : Screen
    data object Calendar : Screen
    data object EconomicMap : Screen
    data object Settings : Screen
    data object About : Screen
}

enum class BottomTab(val label: String, val screen: Screen) {
    HOME("Home", Screen.Home),
    SCREENER("Screener", Screen.Screener),
    HEATMAPS("Heatmaps", Screen.Heatmaps),
    FEED("Feed", Screen.Feed)
}

data class StockSymbolItem(
    val ticker: String,
    val name: String,
    val exchange: String
) {
    val fullSymbol: String get() = "$exchange:$ticker"
}

class MainViewModel(app: Application) : AndroidViewModel(app) {

    // Navigation state
    var screen by mutableStateOf<Screen>(Screen.Home)
        private set

    // Default to dark mode with toggle capability
    var isDarkMode by mutableStateOf(true)
        private set

    var currentSymbol by mutableStateOf("NASDAQ:AAPL")
        private set

    // Company Details state (redirected from Screener / Heatmap / Watchlist or opened from Drawer)
    var companyDetailsUrl by mutableStateOf(TradingViewHtml.SYMBOL_URL)
        private set

    var companyDetailsMode by mutableIntStateOf(0) // 0 = Wealth Orbit Page, 1 = Fast Snapshot
        private set

    var previousScreenBeforeDetails by mutableStateOf<Screen>(Screen.Home)
        private set

    var isSearchOpen by mutableStateOf(false)
        private set

    var searchQuery by mutableStateOf("")
        private set

    // Dictionary state
    var dictionarySearchQuery by mutableStateOf("")
        private set

    var selectedDictionaryCategory by mutableStateOf("All")
        private set

    var selectedDictionaryLetter by mutableStateOf<Char?>(null)
        private set

    // Calculator Grid & Active Calculator state
    var activeCalculatorId by mutableStateOf<String?>(null)
        private set

    // -------------------------------------------------------------
    // Wealth Orbit Centre Feed State (YouTube Videos, Playlists, Facebook)
    // -------------------------------------------------------------
    var feedMainTab by mutableIntStateOf(0) // 0 = YouTube, 1 = Facebook
        private set

    var youTubeSubTab by mutableIntStateOf(0) // 0 = Latest Videos, 1 = Playlists, 2 = Channel
        private set

    var facebookViewMode by mutableIntStateOf(1) // 0 = Full Page, 1 = Timeline Widget
        private set

    var isFeedLoading by mutableStateOf(false)
        private set

    var feedLoadedOnce by mutableStateOf(false)
        private set

    var feedError by mutableStateOf<String?>(null)
        private set

    var latestVideos by mutableStateOf<List<YouTubeVideo>>(emptyList())
        private set

    var playlists by mutableStateOf<List<YouTubePlaylist>>(emptyList())
        private set

    var selectedPlaylist by mutableStateOf<YouTubePlaylist?>(null)
        private set

    var selectedPlaylistVideos by mutableStateOf<List<YouTubeVideo>>(emptyList())
        private set

    var isPlaylistLoading by mutableStateOf(false)
        private set

    var playingVideo by mutableStateOf<YouTubeVideo?>(null)
        private set

    var playingQueue by mutableStateOf<List<YouTubeVideo>>(emptyList())
        private set

    var playingPlaylistId by mutableStateOf<String?>(null)
        private set

    var useMobileWatchPlayer by mutableStateOf(false)
        private set

    private var feedLoadJob: Job? = null
    private var playlistLoadJob: Job? = null

    val popularSymbols: List<StockSymbolItem> = listOf(
        StockSymbolItem("AAPL", "Apple", "NASDAQ"),
        StockSymbolItem("MSFT", "Microsoft", "NASDAQ"),
        StockSymbolItem("GOOGL", "Alphabet", "NASDAQ"),
        StockSymbolItem("AMZN", "Amazon", "NASDAQ"),
        StockSymbolItem("TSLA", "Tesla", "NASDAQ"),
        StockSymbolItem("NVDA", "NVIDIA", "NASDAQ"),
        StockSymbolItem("META", "Meta Platforms", "NASDAQ"),
        StockSymbolItem("NFLX", "Netflix", "NASDAQ"),
        StockSymbolItem("AMD", "Advanced Micro Devices", "NASDAQ"),
        StockSymbolItem("PLTR", "Palantir", "NASDAQ"),
        StockSymbolItem("JPM", "JPMorgan Chase", "NYSE"),
        StockSymbolItem("V", "Visa", "NYSE"),
        StockSymbolItem("WMT", "Walmart", "NYSE"),
        StockSymbolItem("JNJ", "Johnson & Johnson", "NYSE"),
        StockSymbolItem("BRK.B", "Berkshire Hathaway", "NYSE"),
        StockSymbolItem("VZ", "Verizon", "NYSE"),
        StockSymbolItem("DIS", "Walt Disney", "NYSE"),
        StockSymbolItem("MU", "Micron Technology", "NASDAQ"),
        StockSymbolItem("COIN", "Coinbase", "NASDAQ"),
        StockSymbolItem("SPY", "SPDR S&P 500 ETF", "AMEX")
    )

    val filteredSymbols: List<StockSymbolItem>
        get() {
            val q = searchQuery.trim().lowercase()
            if (q.isEmpty()) return popularSymbols
            return popularSymbols.filter {
                it.ticker.lowercase().contains(q) || it.name.lowercase().contains(q)
            }
        }

    val filteredDictionaryEntries: List<DictionaryEntry>
        get() {
            val q = dictionarySearchQuery.trim().lowercase()
            val cat = selectedDictionaryCategory
            val letter = selectedDictionaryLetter

            return FinancialDictionaryData.allEntries.filter { entry ->
                val matchesQuery = q.isEmpty() ||
                    entry.term.lowercase().contains(q) ||
                    entry.definition.lowercase().contains(q)

                val matchesCat = cat == "All" || entry.category == cat

                val matchesLetter = letter == null ||
                    entry.term.firstOrNull()?.equals(letter, ignoreCase = true) == true

                matchesQuery && matchesCat && matchesLetter
            }
        }

    fun toggleDarkMode() {
        isDarkMode = !isDarkMode
    }

    fun navigate(target: Screen) {
        if (target is Screen.CompanyDetails && screen !is Screen.CompanyDetails) {
            previousScreenBeforeDetails = screen
        }
        screen = target
        if (target is Screen.Feed) {
            loadFeedIfNeeded()
        }
    }

    fun openCompanyDetails(url: String? = null, symbol: String? = null) {
        if (screen !is Screen.CompanyDetails) {
            previousScreenBeforeDetails = screen
        }
        val cleanSymbol = symbol?.trim()?.uppercase()?.takeIf { it.isNotEmpty() }
        if (cleanSymbol != null) {
            currentSymbol = cleanSymbol
        }
        companyDetailsUrl = when {
            !url.isNullOrBlank() -> url
            cleanSymbol != null -> "${TradingViewHtml.SYMBOL_URL}?tvwidgetsymbol=${Uri.encode(cleanSymbol)}"
            else -> TradingViewHtml.SYMBOL_URL
        }
        companyDetailsMode = 0
        screen = Screen.CompanyDetails
    }

    fun selectCompanyDetailsMode(mode: Int) {
        companyDetailsMode = mode
    }

    fun closeCompanyDetails() {
        val target = if (previousScreenBeforeDetails is Screen.CompanyDetails) {
            Screen.Home
        } else {
            previousScreenBeforeDetails
        }
        screen = target
    }

    fun selectFeedMainTab(tab: Int) {
        feedMainTab = tab
    }

    fun selectYouTubeSubTab(tab: Int) {
        youTubeSubTab = tab
        if (tab != 1) {
            selectedPlaylist = null
        }
    }

    fun selectFacebookViewMode(mode: Int) {
        facebookViewMode = mode
    }

    fun loadFeedIfNeeded(force: Boolean = false) {
        if (!force && (feedLoadedOnce || isFeedLoading)) return
        feedLoadJob?.cancel()
        feedLoadJob = viewModelScope.launch {
            isFeedLoading = true
            feedError = null
            val res = YouTubeFeedRepository.fetchChannelFeed()
            latestVideos = res.latestVideos
            playlists = res.playlists
            feedError = res.errorMessage
            feedLoadedOnce = true
            isFeedLoading = false
        }
    }

    fun openPlaylist(playlist: YouTubePlaylist) {
        selectedPlaylist = playlist
        selectedPlaylistVideos = emptyList()
        playlistLoadJob?.cancel()
        playlistLoadJob = viewModelScope.launch {
            isPlaylistLoading = true
            selectedPlaylistVideos = YouTubeFeedRepository.fetchPlaylistVideos(playlist.playlistId)
            isPlaylistLoading = false
        }
    }

    fun closePlaylist() {
        playlistLoadJob?.cancel()
        selectedPlaylist = null
        selectedPlaylistVideos = emptyList()
        isPlaylistLoading = false
    }

    fun playVideo(
        video: YouTubeVideo,
        queue: List<YouTubeVideo>,
        playlistId: String? = null
    ) {
        playingVideo = video
        playingQueue = queue
        playingPlaylistId = playlistId
        useMobileWatchPlayer = false
    }

    fun toggleMobileWatchPlayer() {
        useMobileWatchPlayer = !useMobileWatchPlayer
    }

    fun closeVideoPlayer() {
        playingVideo = null
    }

    fun playNextVideo() {
        val current = playingVideo ?: return
        val idx = playingQueue.indexOfFirst { it.videoId == current.videoId }
        if (idx in 0 until playingQueue.lastIndex) {
            playingVideo = playingQueue[idx + 1]
        }
    }

    fun playPreviousVideo() {
        val current = playingVideo ?: return
        val idx = playingQueue.indexOfFirst { it.videoId == current.videoId }
        if (idx > 0) {
            playingVideo = playingQueue[idx - 1]
        }
    }

    fun handleBackPress(): Boolean {
        if (screen is Screen.Feed) {
            if (playingVideo != null) {
                closeVideoPlayer()
                return true
            }
            if (selectedPlaylist != null) {
                closePlaylist()
                return true
            }
        }
        if (screen is Screen.CompanyDetails) {
            closeCompanyDetails()
            return true
        }
        if (screen is Screen.Calculator && activeCalculatorId != null) {
            selectCalculator(null)
            return true
        }
        return false
    }

    fun selectCalculator(id: String?) {
        activeCalculatorId = id
    }

    fun selectSymbol(symbol: String) {
        currentSymbol = symbol
        openCompanyDetails(symbol = symbol)
    }

    fun openSearch() {
        isSearchOpen = true
        searchQuery = ""
    }

    fun closeSearch() {
        isSearchOpen = false
        searchQuery = ""
    }

    fun updateSearchQuery(query: String) {
        searchQuery = query
    }

    fun submitCustomSymbol(custom: String) {
        val clean = custom.trim().uppercase()
        if (clean.isNotEmpty()) {
            val full = if (clean.contains(":")) clean else "NASDAQ:$clean"
            selectSymbol(full)
        }
        closeSearch()
    }

    fun updateDictionarySearch(query: String) {
        dictionarySearchQuery = query
    }

    fun selectDictionaryCategory(category: String) {
        selectedDictionaryCategory = category
    }

    fun selectDictionaryLetter(letter: Char?) {
        selectedDictionaryLetter = if (selectedDictionaryLetter == letter) null else letter
    }

    fun isBottomTabSelected(tab: BottomTab): Boolean = screen == tab.screen
}
