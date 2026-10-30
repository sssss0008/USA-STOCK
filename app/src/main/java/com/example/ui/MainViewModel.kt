package com.example.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.example.ui.data.DictionaryEntry
import com.example.ui.data.FinancialDictionaryData

sealed interface Screen {
    // Bottom tabs
    data object Home : Screen
    data object Screener : Screen
    data object Heatmaps : Screen
    data object Feed : Screen // Wealth Orbit Centre Feed (replacing Details)

    // Drawer-only tools & pages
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
        screen = target
        if (target != Screen.Calculator) {
            // Keep calculator id or reset as appropriate
        }
    }

    fun selectCalculator(id: String?) {
        activeCalculatorId = id
    }

    fun selectSymbol(symbol: String) {
        currentSymbol = symbol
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
