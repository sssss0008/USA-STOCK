package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.Screen
import com.example.ui.components.AppDivider
import com.example.ui.components.InfoRow
import com.example.ui.components.SectionTitle
import com.example.ui.data.DictionaryEntry
import com.example.ui.data.FinancialDictionaryData
import com.example.ui.theme.AppTheme
import com.example.web.TradingViewHtml
import com.example.web.TradingViewWebView
import java.util.Locale

// -------------------------------------------------------------
// HOME — Clean Market Overview & Quick Navigation Hub
// (Removed ticker tape, symbol overview, and quick symbol switch)
// -------------------------------------------------------------
@Composable
fun HomeScreen(vm: MainViewModel) {
    val c = AppTheme.c

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .verticalScroll(rememberScrollState())
            .testTag("home_screen")
    ) {
        Spacer(Modifier.height(12.dp))

        // Clean Market Snapshot Banner
        SectionTitle(
            title = "US Market Hub",
            subtitle = "Real-time indices, blue chips, and institutional screener"
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HomeStatCard("S&P 500", "5,864.67", "+0.40%", true, Modifier.weight(1f))
            HomeStatCard("Nasdaq 100", "20,388.90", "+0.63%", true, Modifier.weight(1f))
            HomeStatCard("Dow Jones", "42,863.86", "-0.15%", false, Modifier.weight(1f))
        }

        Spacer(Modifier.height(16.dp))

        // Quick Tools Hub
        SectionTitle(
            title = "Trading Tools & Analytics",
            subtitle = "Direct access to market scanner, heatmaps, and calculators"
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HomeShortcutButton("Screener", Icons.Default.Tune, c.blue, Modifier.weight(1f)) {
                vm.navigate(Screen.Screener)
            }
            HomeShortcutButton("Heatmap", Icons.Default.GridView, c.up, Modifier.weight(1f)) {
                vm.navigate(Screen.Heatmaps)
            }
            HomeShortcutButton("Calculators", Icons.Default.Calculate, c.amber, Modifier.weight(1f)) {
                vm.navigate(Screen.Calculator)
            }
            HomeShortcutButton("Dictionary", Icons.Default.MenuBook, c.violet, Modifier.weight(1f)) {
                vm.navigate(Screen.Dictionary)
            }
        }

        Spacer(Modifier.height(18.dp))

        SectionTitle(
            title = "Live Market Watchlist",
            subtitle = "Major Indices · S&P 500 Equities · Digital Assets"
        )

        // Market Overview Widget (Full height, dark mode)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(480.dp)
                .padding(horizontal = 12.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(1.dp, c.border, RoundedCornerShape(14.dp))
                .background(c.surface)
        ) {
            TradingViewWebView(
                html = TradingViewHtml.marketOverview(isDark = vm.isDarkMode),
                cacheKey = "home-market-overview-dark-${vm.isDarkMode}"
            )
        }

        Spacer(Modifier.height(36.dp))
    }
}

@Composable
private fun HomeStatCard(
    title: String,
    price: String,
    change: String,
    isPositive: Boolean,
    modifier: Modifier = Modifier
) {
    val c = AppTheme.c
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(c.surface)
            .border(1.dp, c.border, RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Column {
            Text(title, color = c.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(4.dp))
            Text(price, color = c.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(2.dp))
            Text(
                change,
                color = if (isPositive) c.up else c.down,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun HomeShortcutButton(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val c = AppTheme.c
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(c.surface)
            .border(1.dp, c.border, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(20.dp))
            Spacer(Modifier.height(4.dp))
            Text(title, color = c.textPrimary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

// -------------------------------------------------------------
// SCREENER — Web Component Screener (Default Dark Mode)
// -------------------------------------------------------------
@Composable
fun ScreenerScreen(vm: MainViewModel) {
    val c = AppTheme.c
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .padding(6.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, c.border, RoundedCornerShape(12.dp))
            .testTag("screener_screen")
    ) {
        TradingViewWebView(
            html = TradingViewHtml.screener(isDark = vm.isDarkMode),
            cacheKey = "screener-dark-${vm.isDarkMode}"
        )
    }
}

// -------------------------------------------------------------
// HEATMAPS — Web Component Heatmap (Default Dark Mode)
// -------------------------------------------------------------
@Composable
fun HeatmapsScreen(vm: MainViewModel) {
    val c = AppTheme.c
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .padding(6.dp)
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, c.border, RoundedCornerShape(12.dp))
            .testTag("heatmaps_screen")
    ) {
        TradingViewWebView(
            html = TradingViewHtml.heatmap(isDark = vm.isDarkMode),
            cacheKey = "heatmap-dark-${vm.isDarkMode}"
        )
    }
}

// -------------------------------------------------------------
// FEED — Wealth Orbit Centre In-App Embeds (Facebook & YouTube)
// (Replaced Details screen)
// -------------------------------------------------------------
@Composable
fun FeedScreen(vm: MainViewModel) {
    val c = AppTheme.c
    var selectedTab by remember { mutableIntStateOf(0) }
    val feedTabs = listOf("YouTube Broadcasts", "Facebook Updates")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .testTag("feed_screen")
    ) {
        SectionTitle(
            title = "Wealth Orbit Centre",
            subtitle = "Official social updates and trading broadcasts"
        )

        // Tab switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            feedTabs.forEachIndexed { index, tabName ->
                val selected = selectedTab == index
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) c.blue else c.surface2)
                        .border(1.dp, if (selected) c.blue else c.border, RoundedCornerShape(10.dp))
                        .clickable { selectedTab = index }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tabName,
                        color = if (selected) Color.White else c.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 4.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, c.border, RoundedCornerShape(12.dp))
        ) {
            val feedHtml = if (selectedTab == 0) {
                TradingViewHtml.wealthOrbitYouTubeEmbed(isDark = vm.isDarkMode)
            } else {
                TradingViewHtml.wealthOrbitFacebookEmbed(isDark = vm.isDarkMode)
            }

            TradingViewWebView(
                html = feedHtml,
                cacheKey = "wealth-orbit-feed-$selectedTab-${vm.isDarkMode}"
            )
        }
    }
}

// -------------------------------------------------------------
// DICTIONARY — 1,000+ Financial & Stock Market Words
// -------------------------------------------------------------
@Composable
fun DictionaryScreen(vm: MainViewModel) {
    val c = AppTheme.c
    val letters = ('A'..'Z').toList()
    val entries = vm.filteredDictionaryEntries

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .testTag("dictionary_screen")
    ) {
        SectionTitle(
            title = "Financial Terms Dictionary",
            subtitle = "1,000+ stock market, trading, options and economic definitions"
        )

        // Search Input
        OutlinedTextField(
            value = vm.dictionarySearchQuery,
            onValueChange = { vm.updateDictionarySearch(it) },
            placeholder = { Text("Search 1,000+ words (e.g., Alpha, RSI, EBITDA, Put...)", color = c.textTertiary, fontSize = 12.sp) },
            leadingIcon = {
                Icon(Icons.Default.Search, contentDescription = "Search", tint = c.textSecondary)
            },
            trailingIcon = {
                if (vm.dictionarySearchQuery.isNotEmpty()) {
                    IconButton(onClick = { vm.updateDictionarySearch("") }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear", tint = c.textSecondary)
                    }
                }
            },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = c.textPrimary,
                unfocusedTextColor = c.textPrimary,
                focusedBorderColor = c.blue,
                unfocusedBorderColor = c.border,
                cursorColor = c.blue
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 4.dp)
                .testTag("dictionary_search_input")
        )

        // A-Z Quick Jump Row
        LazyRow(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            contentPadding = PaddingValues(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (vm.selectedDictionaryLetter == null) c.blue else c.surface2)
                        .clickable { vm.selectDictionaryLetter(null) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        "All",
                        color = if (vm.selectedDictionaryLetter == null) Color.White else c.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            items(letters) { letter ->
                val selected = vm.selectedDictionaryLetter == letter
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(if (selected) c.blue else c.surface2)
                        .clickable { vm.selectDictionaryLetter(letter) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        letter.toString(),
                        color = if (selected) Color.White else c.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        // Category Filter Chips
        LazyRow(
            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
            contentPadding = PaddingValues(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(FinancialDictionaryData.categories) { category ->
                val selected = vm.selectedDictionaryCategory == category
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) c.blue.copy(alpha = 0.2f) else c.surface2)
                        .border(1.dp, if (selected) c.blue else c.border, RoundedCornerShape(16.dp))
                        .clickable { vm.selectDictionaryCategory(category) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        category,
                        color = if (selected) c.blue else c.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        Text(
            text = "Showing ${entries.size} terms",
            color = c.textTertiary,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
        )

        // Dictionary List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(entries) { entry ->
                DictionaryEntryCard(entry)
            }
        }
    }
}

@Composable
private fun DictionaryEntryCard(entry: DictionaryEntry) {
    val c = AppTheme.c
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(c.surface)
            .border(1.dp, c.border, RoundedCornerShape(12.dp))
            .padding(14.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(entry.iconEmoji, fontSize = 16.sp)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = entry.term,
                        color = c.textPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(c.blue.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(entry.category, color = c.blue, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = entry.definition,
                color = c.textSecondary,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(c.surface2)
                    .padding(8.dp)
            ) {
                Text(
                    text = entry.example,
                    color = c.textTertiary,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

// -------------------------------------------------------------
// CALCULATOR HUB — Grid View of 12 Financial Calculators
// -------------------------------------------------------------
data class CalculatorItem(
    val id: String,
    val name: String,
    val symbolEmoji: String,
    val tag: String,
    val description: String,
    val accentColor: Color
)

@Composable
fun CalculatorScreen(vm: MainViewModel) {
    val c = AppTheme.c

    val calculators = remember {
        listOf(
            CalculatorItem("pnl", "Profit & Loss / ROI", "📊", "Equity Returns", "Calculate dollar profit, return percentage, and commission deduction.", c.blue),
            CalculatorItem("dca", "Dollar Cost Averaging", "📉", "Cost Basis", "Find your combined average share price across multiple dip purchases.", c.up),
            CalculatorItem("pos_size", "Position Sizing & Risk", "🛡️", "Risk Control", "Calculate exact share quantity based on account risk and stop loss.", c.amber),
            CalculatorItem("dividend", "Dividend & DRIP", "💰", "Passive Income", "Project annual dividend payouts and compounding reinvestment growth.", c.up),
            CalculatorItem("compound", "Compound Interest", "📈", "Wealth Building", "Forecast long-term growth with periodic deposits and interest rates.", c.violet),
            CalculatorItem("options", "Options Break-Even", "⚡", "Derivatives", "Calculate call/put strike break-evens, maximum profit, and risk.", c.blueLight),
            CalculatorItem("split", "Stock Split Adjuster", "✂️", "Corporate Actions", "Recalculate share volume and adjusted price after a forward or reverse split.", c.blue),
            CalculatorItem("margin", "Margin & Leverage", "⚖️", "Purchasing Power", "Determine required maintenance margin and maximum borrowable buying power.", c.down),
            CalculatorItem("fibonacci", "Fibonacci Retracement", "📐", "Technical Levels", "Calculate 23.6%, 38.2%, 50%, and 61.8% support and resistance zones.", c.amber),
            CalculatorItem("pivot", "Floor Pivot Points", "🎯", "Key Price Zones", "Generate classical pivot point, R1-R3 resistance, and S1-S3 support levels.", c.violet),
            CalculatorItem("cagr", "CAGR Growth Rate", "🚀", "Annualized Return", "Calculate Compound Annual Growth Rate over multi-year holding periods.", c.up),
            CalculatorItem("rule72", "Rule of 72 Doubling", "⏳", "Doubling Time", "Estimate the exact years required to double capital at a given rate.", c.blueLight)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .testTag("calculator_screen")
    ) {
        AnimatedContent(
            targetState = vm.activeCalculatorId,
            transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(120)) },
            label = "calculator_view_transition"
        ) { activeId ->
            if (activeId == null) {
                // GRID VIEW OF ALL CALCULATORS
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp)
                ) {
                    SectionTitle(
                        title = "Financial Calculators Suite",
                        subtitle = "Select a financial tool from the grid below"
                    )

                    Spacer(Modifier.height(8.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(640.dp)
                    ) {
                        items(calculators) { calc ->
                            CalculatorGridCard(calc) {
                                vm.selectCalculator(calc.id)
                            }
                        }
                    }

                    Spacer(Modifier.height(30.dp))
                }
            } else {
                // INDIVIDUAL ACTIVE CALCULATOR VIEW
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { vm.selectCalculator(null) }
                            .padding(vertical = 6.dp, horizontal = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = c.blue
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("All Calculators", color = c.blue, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(Modifier.height(10.dp))

                    when (activeId) {
                        "pnl" -> ProfitLossCalculator()
                        "dca" -> AverageDownCalculator()
                        "pos_size" -> PositionSizeCalculator()
                        "dividend" -> DividendCalculator()
                        "compound" -> CompoundInterestCalculator()
                        "options" -> OptionsCalculator()
                        "split" -> StockSplitCalculator()
                        "margin" -> MarginCalculator()
                        "fibonacci" -> FibonacciCalculator()
                        "pivot" -> PivotPointsCalculator()
                        "cagr" -> CagrCalculator()
                        "rule72" -> RuleOf72Calculator()
                        else -> ProfitLossCalculator()
                    }

                    Spacer(Modifier.height(40.dp))
                }
            }
        }
    }
}

@Composable
private fun CalculatorGridCard(calc: CalculatorItem, onClick: () -> Unit) {
    val c = AppTheme.c
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(145.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(c.surface)
            .border(1.dp, c.border, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(12.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(calc.accentColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(calc.symbolEmoji, fontSize = 17.sp)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(c.surface2)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(calc.tag, color = c.textTertiary, fontSize = 9.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            Column {
                Text(
                    text = calc.name,
                    color = c.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = calc.description,
                    color = c.textSecondary,
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                    maxLines = 2
                )
            }
        }
    }
}

// -------------------------------------------------------------
// CALCULATOR IMPLEMENTATIONS
// -------------------------------------------------------------

@Composable
private fun ProfitLossCalculator() {
    val c = AppTheme.c
    var buyPriceText by remember { mutableStateOf("150.00") }
    var sellPriceText by remember { mutableStateOf("175.00") }
    var sharesText by remember { mutableStateOf("50") }
    var commissionText by remember { mutableStateOf("0.00") }

    val buyPrice = buyPriceText.toDoubleOrNull() ?: 0.0
    val sellPrice = sellPriceText.toDoubleOrNull() ?: 0.0
    val shares = sharesText.toDoubleOrNull() ?: 0.0
    val commission = commissionText.toDoubleOrNull() ?: 0.0

    val totalCost = (buyPrice * shares) + commission
    val totalRevenue = (sellPrice * shares) - commission
    val netProfit = totalRevenue - (buyPrice * shares) - commission
    val roi = if (totalCost > 0) (netProfit / totalCost) * 100 else 0.0

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, c.border, RoundedCornerShape(14.dp))
            .background(c.surface)
            .padding(16.dp)
    ) {
        Text("📊 Profit & Loss / ROI", color = c.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))

        CalculatorInputField("Buy Price ($)", buyPriceText) { buyPriceText = it }
        Spacer(Modifier.height(8.dp))
        CalculatorInputField("Sell Price ($)", sellPriceText) { sellPriceText = it }
        Spacer(Modifier.height(8.dp))
        CalculatorInputField("Number of Shares", sharesText) { sharesText = it }
        Spacer(Modifier.height(8.dp))
        CalculatorInputField("Commission / Fees ($)", commissionText) { commissionText = it }

        Spacer(Modifier.height(16.dp))
        AppDivider()
        Spacer(Modifier.height(12.dp))

        val profitColor = if (netProfit >= 0) c.up else c.down
        val prefix = if (netProfit >= 0) "+" else ""

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Net Profit / Loss", color = c.textSecondary, fontSize = 14.sp)
            Text(
                text = "$prefix$${String.format(Locale.US, "%.2f", netProfit)}",
                color = profitColor,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black
            )
        }

        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Return on Investment (ROI)", color = c.textSecondary, fontSize = 13.sp)
            Text(
                text = "$prefix${String.format(Locale.US, "%.2f", roi)}%",
                color = profitColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(8.dp))
        AppDivider()
        Spacer(Modifier.height(8.dp))

        InfoRow("Total Capital Outlay", "$${String.format(Locale.US, "%.2f", totalCost)}")
        InfoRow("Total Exit Value", "$${String.format(Locale.US, "%.2f", totalRevenue)}")
    }
}

@Composable
private fun AverageDownCalculator() {
    val c = AppTheme.c
    var p1SharesText by remember { mutableStateOf("100") }
    var p1PriceText by remember { mutableStateOf("50.00") }
    var p2SharesText by remember { mutableStateOf("100") }
    var p2PriceText by remember { mutableStateOf("40.00") }

    val s1 = p1SharesText.toDoubleOrNull() ?: 0.0
    val p1 = p1PriceText.toDoubleOrNull() ?: 0.0
    val s2 = p2SharesText.toDoubleOrNull() ?: 0.0
    val p2 = p2PriceText.toDoubleOrNull() ?: 0.0

    val totalShares = s1 + s2
    val totalCost = (s1 * p1) + (s2 * p2)
    val avgPrice = if (totalShares > 0) totalCost / totalShares else 0.0

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, c.border, RoundedCornerShape(14.dp))
            .background(c.surface)
            .padding(16.dp)
    ) {
        Text("📉 Dollar-Cost Averaging (DCA)", color = c.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))

        Text("First Purchase", color = c.blue, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        CalculatorInputField("Shares", p1SharesText) { p1SharesText = it }
        Spacer(Modifier.height(4.dp))
        CalculatorInputField("Price per Share ($)", p1PriceText) { p1PriceText = it }

        Spacer(Modifier.height(12.dp))
        Text("Second Purchase (Dip Buy)", color = c.blue, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        CalculatorInputField("Shares", p2SharesText) { p2SharesText = it }
        Spacer(Modifier.height(4.dp))
        CalculatorInputField("Price per Share ($)", p2PriceText) { p2PriceText = it }

        Spacer(Modifier.height(16.dp))
        AppDivider()
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("New Average Price", color = c.textSecondary, fontSize = 14.sp)
            Text(
                text = "$${String.format(Locale.US, "%.2f", avgPrice)}",
                color = c.blue,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black
            )
        }

        Spacer(Modifier.height(6.dp))
        InfoRow("Combined Total Shares", String.format(Locale.US, "%.0f", totalShares))
        InfoRow("Total Capital Outlay", "$${String.format(Locale.US, "%.2f", totalCost)}")
    }
}

@Composable
private fun PositionSizeCalculator() {
    val c = AppTheme.c
    var accountSizeText by remember { mutableStateOf("10000") }
    var riskPctText by remember { mutableStateOf("2.0") }
    var entryPriceText by remember { mutableStateOf("150.00") }
    var stopLossText by remember { mutableStateOf("142.50") }

    val accountSize = accountSizeText.toDoubleOrNull() ?: 0.0
    val riskPct = riskPctText.toDoubleOrNull() ?: 0.0
    val entryPrice = entryPriceText.toDoubleOrNull() ?: 0.0
    val stopLoss = stopLossText.toDoubleOrNull() ?: 0.0

    val riskDollars = (accountSize * riskPct) / 100.0
    val riskPerShare = entryPrice - stopLoss
    val recommendedShares = if (riskPerShare > 0) riskDollars / riskPerShare else 0.0
    val totalPosition = recommendedShares * entryPrice

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, c.border, RoundedCornerShape(14.dp))
            .background(c.surface)
            .padding(16.dp)
    ) {
        Text("🛡️ Position Sizing & Risk Management", color = c.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))

        CalculatorInputField("Account Size ($)", accountSizeText) { accountSizeText = it }
        Spacer(Modifier.height(8.dp))
        CalculatorInputField("Risk Per Trade (%)", riskPctText) { riskPctText = it }
        Spacer(Modifier.height(8.dp))
        CalculatorInputField("Entry Price ($)", entryPriceText) { entryPriceText = it }
        Spacer(Modifier.height(8.dp))
        CalculatorInputField("Stop Loss Price ($)", stopLossText) { stopLossText = it }

        Spacer(Modifier.height(16.dp))
        AppDivider()
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Recommended Shares", color = c.textSecondary, fontSize = 14.sp)
            Text(
                text = "${recommendedShares.toInt()} Shares",
                color = c.blue,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black
            )
        }

        Spacer(Modifier.height(6.dp))
        InfoRow("Max Capital at Risk", "$${String.format(Locale.US, "%.2f", riskDollars)}")
        InfoRow("Total Position Value", "$${String.format(Locale.US, "%.2f", totalPosition)}")
    }
}

@Composable
private fun DividendCalculator() {
    val c = AppTheme.c
    var shareCountText by remember { mutableStateOf("200") }
    var sharePriceText by remember { mutableStateOf("75.00") }
    var dividendYieldText by remember { mutableStateOf("4.5") }

    val shares = shareCountText.toDoubleOrNull() ?: 0.0
    val price = sharePriceText.toDoubleOrNull() ?: 0.0
    val yield = dividendYieldText.toDoubleOrNull() ?: 0.0

    val totalInvested = shares * price
    val annualDividend = totalInvested * (yield / 100.0)
    val quarterlyDividend = annualDividend / 4.0
    val monthlyEquivalent = annualDividend / 12.0

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, c.border, RoundedCornerShape(14.dp))
            .background(c.surface)
            .padding(16.dp)
    ) {
        Text("💰 Dividend Yield & Income", color = c.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))

        CalculatorInputField("Number of Shares", shareCountText) { shareCountText = it }
        Spacer(Modifier.height(8.dp))
        CalculatorInputField("Share Price ($)", sharePriceText) { sharePriceText = it }
        Spacer(Modifier.height(8.dp))
        CalculatorInputField("Annual Dividend Yield (%)", dividendYieldText) { dividendYieldText = it }

        Spacer(Modifier.height(16.dp))
        AppDivider()
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Annual Dividend Income", color = c.textSecondary, fontSize = 14.sp)
            Text(
                text = "$${String.format(Locale.US, "%.2f", annualDividend)}",
                color = c.up,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black
            )
        }

        Spacer(Modifier.height(6.dp))
        InfoRow("Quarterly Payout", "$${String.format(Locale.US, "%.2f", quarterlyDividend)}")
        InfoRow("Monthly Income Equivalent", "$${String.format(Locale.US, "%.2f", monthlyEquivalent)}")
        InfoRow("Total Portfolio Value", "$${String.format(Locale.US, "%.2f", totalInvested)}")
    }
}

@Composable
private fun CompoundInterestCalculator() {
    val c = AppTheme.c
    var principalText by remember { mutableStateOf("10000") }
    var monthlyDepositText by remember { mutableStateOf("500") }
    var annualRateText by remember { mutableStateOf("8.0") }
    var yearsText by remember { mutableStateOf("10") }

    val principal = principalText.toDoubleOrNull() ?: 0.0
    val monthly = monthlyDepositText.toDoubleOrNull() ?: 0.0
    val rate = (annualRateText.toDoubleOrNull() ?: 0.0) / 100.0
    val years = yearsText.toIntOrNull() ?: 1

    var futureValue = principal
    val monthlyRate = rate / 12.0
    val totalMonths = years * 12
    for (m in 1..totalMonths) {
        futureValue = (futureValue + monthly) * (1.0 + monthlyRate)
    }

    val totalDeposited = principal + (monthly * totalMonths)
    val totalInterest = futureValue - totalDeposited

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, c.border, RoundedCornerShape(14.dp))
            .background(c.surface)
            .padding(16.dp)
    ) {
        Text("📈 Compound Interest Growth", color = c.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))

        CalculatorInputField("Initial Deposit ($)", principalText) { principalText = it }
        Spacer(Modifier.height(8.dp))
        CalculatorInputField("Monthly Addition ($)", monthlyDepositText) { monthlyDepositText = it }
        Spacer(Modifier.height(8.dp))
        CalculatorInputField("Expected Annual Return (%)", annualRateText) { annualRateText = it }
        Spacer(Modifier.height(8.dp))
        CalculatorInputField("Investment Horizon (Years)", yearsText) { yearsText = it }

        Spacer(Modifier.height(16.dp))
        AppDivider()
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Estimated Future Balance", color = c.textSecondary, fontSize = 14.sp)
            Text(
                text = "$${String.format(Locale.US, "%.2f", futureValue)}",
                color = c.blue,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black
            )
        }

        Spacer(Modifier.height(6.dp))
        InfoRow("Total Cash Contributed", "$${String.format(Locale.US, "%.2f", totalDeposited)}")
        InfoRow("Total Interest / Gains", "$${String.format(Locale.US, "%.2f", totalInterest)}")
    }
}

@Composable
private fun OptionsCalculator() {
    val c = AppTheme.c
    var strikePriceText by remember { mutableStateOf("150.00") }
    var premiumPaidText by remember { mutableStateOf("4.50") }
    var contractsText by remember { mutableStateOf("2") }

    val strike = strikePriceText.toDoubleOrNull() ?: 0.0
    val premium = premiumPaidText.toDoubleOrNull() ?: 0.0
    val contracts = contractsText.toIntOrNull() ?: 1

    val totalCost = premium * 100.0 * contracts
    val callBreakEven = strike + premium
    val putBreakEven = strike - premium

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, c.border, RoundedCornerShape(14.dp))
            .background(c.surface)
            .padding(16.dp)
    ) {
        Text("⚡ Options Break-Even & Outlay", color = c.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))

        CalculatorInputField("Strike Price ($)", strikePriceText) { strikePriceText = it }
        Spacer(Modifier.height(8.dp))
        CalculatorInputField("Option Premium per Share ($)", premiumPaidText) { premiumPaidText = it }
        Spacer(Modifier.height(8.dp))
        CalculatorInputField("Number of Contracts", contractsText) { contractsText = it }

        Spacer(Modifier.height(16.dp))
        AppDivider()
        Spacer(Modifier.height(12.dp))

        InfoRow("Total Contract Cost", "$${String.format(Locale.US, "%.2f", totalCost)}")
        InfoRow("Call Option Break-Even", "$${String.format(Locale.US, "%.2f", callBreakEven)}")
        InfoRow("Put Option Break-Even", "$${String.format(Locale.US, "%.2f", putBreakEven)}")
        InfoRow("Max Risk (Long)", "$${String.format(Locale.US, "%.2f", totalCost)}")
    }
}

@Composable
private fun StockSplitCalculator() {
    val c = AppTheme.c
    var preSharesText by remember { mutableStateOf("100") }
    var prePriceText by remember { mutableStateOf("400.00") }
    var splitRatioText by remember { mutableStateOf("4") } // e.g. 4 for 4-for-1

    val shares = preSharesText.toDoubleOrNull() ?: 0.0
    val price = prePriceText.toDoubleOrNull() ?: 0.0
    val ratio = splitRatioText.toDoubleOrNull() ?: 1.0

    val postShares = if (ratio > 0) shares * ratio else shares
    val postPrice = if (ratio > 0) price / ratio else price
    val totalValue = shares * price

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, c.border, RoundedCornerShape(14.dp))
            .background(c.surface)
            .padding(16.dp)
    ) {
        Text("✂️ Stock Split Adjuster", color = c.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))

        CalculatorInputField("Pre-Split Shares", preSharesText) { preSharesText = it }
        Spacer(Modifier.height(8.dp))
        CalculatorInputField("Pre-Split Share Price ($)", prePriceText) { prePriceText = it }
        Spacer(Modifier.height(8.dp))
        CalculatorInputField("Split Ratio (e.g. 4 for 4:1)", splitRatioText) { splitRatioText = it }

        Spacer(Modifier.height(16.dp))
        AppDivider()
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Adjusted Post-Split Price", color = c.textSecondary, fontSize = 14.sp)
            Text(
                text = "$${String.format(Locale.US, "%.2f", postPrice)}",
                color = c.blue,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black
            )
        }

        Spacer(Modifier.height(6.dp))
        InfoRow("Post-Split Total Shares", String.format(Locale.US, "%.0f", postShares))
        InfoRow("Total Position Value (Unchanged)", "$${String.format(Locale.US, "%.2f", totalValue)}")
    }
}

@Composable
private fun MarginCalculator() {
    val c = AppTheme.c
    var equityText by remember { mutableStateOf("5000") }
    var leverageRatioText by remember { mutableStateOf("2.0") } // 2x

    val equity = equityText.toDoubleOrNull() ?: 0.0
    val leverage = leverageRatioText.toDoubleOrNull() ?: 1.0

    val purchasingPower = equity * leverage
    val borrowedAmount = purchasingPower - equity

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, c.border, RoundedCornerShape(14.dp))
            .background(c.surface)
            .padding(16.dp)
    ) {
        Text("⚖️ Margin & Leverage Purchasing Power", color = c.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))

        CalculatorInputField("Cash Equity Deposited ($)", equityText) { equityText = it }
        Spacer(Modifier.height(8.dp))
        CalculatorInputField("Leverage Multiplier (e.g., 2 for 2x)", leverageRatioText) { leverageRatioText = it }

        Spacer(Modifier.height(16.dp))
        AppDivider()
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Total Purchasing Power", color = c.textSecondary, fontSize = 14.sp)
            Text(
                text = "$${String.format(Locale.US, "%.2f", purchasingPower)}",
                color = c.blue,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black
            )
        }

        Spacer(Modifier.height(6.dp))
        InfoRow("Broker Margin Loan Amount", "$${String.format(Locale.US, "%.2f", borrowedAmount)}")
        InfoRow("Initial Margin Requirement", "${String.format(Locale.US, "%.1f", (1.0 / leverage) * 100)}%")
    }
}

@Composable
private fun FibonacciCalculator() {
    val c = AppTheme.c
    var swingHighText by remember { mutableStateOf("200.00") }
    var swingLowText by remember { mutableStateOf("150.00") }

    val high = swingHighText.toDoubleOrNull() ?: 0.0
    val low = swingLowText.toDoubleOrNull() ?: 0.0
    val diff = high - low

    val r236 = high - (diff * 0.236)
    val r382 = high - (diff * 0.382)
    val r500 = high - (diff * 0.500)
    val r618 = high - (diff * 0.618)
    val r786 = high - (diff * 0.786)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, c.border, RoundedCornerShape(14.dp))
            .background(c.surface)
            .padding(16.dp)
    ) {
        Text("📐 Fibonacci Retracement Levels", color = c.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))

        CalculatorInputField("Swing High ($)", swingHighText) { swingHighText = it }
        Spacer(Modifier.height(8.dp))
        CalculatorInputField("Swing Low ($)", swingLowText) { swingLowText = it }

        Spacer(Modifier.height(16.dp))
        AppDivider()
        Spacer(Modifier.height(12.dp))

        InfoRow("23.6% Retracement", "$${String.format(Locale.US, "%.2f", r236)}")
        InfoRow("38.2% Retracement", "$${String.format(Locale.US, "%.2f", r382)}")
        InfoRow("50.0% Key Level", "$${String.format(Locale.US, "%.2f", r500)}")
        InfoRow("61.8% Golden Ratio", "$${String.format(Locale.US, "%.2f", r618)}")
        InfoRow("78.6% Deep Support", "$${String.format(Locale.US, "%.2f", r786)}")
    }
}

@Composable
private fun PivotPointsCalculator() {
    val c = AppTheme.c
    var highText by remember { mutableStateOf("185.00") }
    var lowText by remember { mutableStateOf("179.50") }
    var closeText by remember { mutableStateOf("183.20") }

    val high = highText.toDoubleOrNull() ?: 0.0
    val low = lowText.toDoubleOrNull() ?: 0.0
    val close = closeText.toDoubleOrNull() ?: 0.0

    val pivot = (high + low + close) / 3.0
    val r1 = (2 * pivot) - low
    val s1 = (2 * pivot) - high
    val r2 = pivot + (high - low)
    val s2 = pivot - (high - low)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, c.border, RoundedCornerShape(14.dp))
            .background(c.surface)
            .padding(16.dp)
    ) {
        Text("🎯 Floor Pivot Points (S&R)", color = c.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))

        CalculatorInputField("Period High ($)", highText) { highText = it }
        Spacer(Modifier.height(8.dp))
        CalculatorInputField("Period Low ($)", lowText) { lowText = it }
        Spacer(Modifier.height(8.dp))
        CalculatorInputField("Period Close ($)", closeText) { closeText = it }

        Spacer(Modifier.height(16.dp))
        AppDivider()
        Spacer(Modifier.height(12.dp))

        InfoRow("Resistance 2 (R2)", "$${String.format(Locale.US, "%.2f", r2)}")
        InfoRow("Resistance 1 (R1)", "$${String.format(Locale.US, "%.2f", r1)}")
        InfoRow("Central Pivot (P)", "$${String.format(Locale.US, "%.2f", pivot)}")
        InfoRow("Support 1 (S1)", "$${String.format(Locale.US, "%.2f", s1)}")
        InfoRow("Support 2 (S2)", "$${String.format(Locale.US, "%.2f", s2)}")
    }
}

@Composable
private fun CagrCalculator() {
    val c = AppTheme.c
    var startValueText by remember { mutableStateOf("10000") }
    var endValueText by remember { mutableStateOf("25000") }
    var yearsText by remember { mutableStateOf("5") }

    val start = startValueText.toDoubleOrNull() ?: 0.0
    val end = endValueText.toDoubleOrNull() ?: 0.0
    val years = yearsText.toDoubleOrNull() ?: 1.0

    val cagr = if (start > 0 && years > 0) (Math.pow(end / start, 1.0 / years) - 1.0) * 100.0 else 0.0

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, c.border, RoundedCornerShape(14.dp))
            .background(c.surface)
            .padding(16.dp)
    ) {
        Text("🚀 Compound Annual Growth Rate (CAGR)", color = c.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))

        CalculatorInputField("Initial Investment ($)", startValueText) { startValueText = it }
        Spacer(Modifier.height(8.dp))
        CalculatorInputField("Ending Portfolio Value ($)", endValueText) { endValueText = it }
        Spacer(Modifier.height(8.dp))
        CalculatorInputField("Duration (Years)", yearsText) { yearsText = it }

        Spacer(Modifier.height(16.dp))
        AppDivider()
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Annualized CAGR", color = c.textSecondary, fontSize = 14.sp)
            Text(
                text = "${String.format(Locale.US, "%.2f", cagr)}%",
                color = c.up,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black
            )
        }
    }
}

@Composable
private fun RuleOf72Calculator() {
    val c = AppTheme.c
    var annualReturnText by remember { mutableStateOf("10.0") }

    val rate = annualReturnText.toDoubleOrNull() ?: 0.0
    val yearsToDouble = if (rate > 0) 72.0 / rate else 0.0

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, c.border, RoundedCornerShape(14.dp))
            .background(c.surface)
            .padding(16.dp)
    ) {
        Text("⏳ Rule of 72 Capital Doubling", color = c.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))

        CalculatorInputField("Expected Annual Return (%)", annualReturnText) { annualReturnText = it }

        Spacer(Modifier.height(16.dp))
        AppDivider()
        Spacer(Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Years to Double Capital", color = c.textSecondary, fontSize = 14.sp)
            Text(
                text = "${String.format(Locale.US, "%.1f", yearsToDouble)} Years",
                color = c.blue,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black
            )
        }
    }
}

@Composable
private fun CalculatorInputField(label: String, value: String, onValueChange: (String) -> Unit) {
    val c = AppTheme.c
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = c.textSecondary, fontSize = 12.sp) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = c.textPrimary,
            unfocusedTextColor = c.textPrimary,
            focusedBorderColor = c.blue,
            unfocusedBorderColor = c.border,
            cursorColor = c.blue
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

// -------------------------------------------------------------
// CALENDAR — Economic Calendar (Web Component)
// -------------------------------------------------------------
@Composable
fun CalendarScreen(vm: MainViewModel) {
    val c = AppTheme.c
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .testTag("calendar_screen")
    ) {
        SectionTitle(
            title = "Economic Calendar",
            subtitle = "High-impact US macroeconomic releases & Fed decisions"
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, c.border, RoundedCornerShape(12.dp))
        ) {
            TradingViewWebView(
                html = TradingViewHtml.economicCalendar(isDark = vm.isDarkMode),
                cacheKey = "calendar-web-component-${vm.isDarkMode}"
            )
        }
    }
}

// -------------------------------------------------------------
// ECONOMIC MAP — Economic Map (Web Component)
// -------------------------------------------------------------
@Composable
fun EconomicMapScreen(vm: MainViewModel) {
    val c = AppTheme.c
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .testTag("economic_map_screen")
    ) {
        SectionTitle(
            title = "North America Economic Map",
            subtitle = "GDP, unemployment, inflation & interest rate comparisons"
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, c.border, RoundedCornerShape(12.dp))
        ) {
            TradingViewWebView(
                html = TradingViewHtml.economicMap(isDark = vm.isDarkMode),
                cacheKey = "econ-map-web-component-${vm.isDarkMode}"
            )
        }
    }
}

// -------------------------------------------------------------
// WATCHLIST — Dedicated Market Overview
// -------------------------------------------------------------
@Composable
fun WatchlistScreen(vm: MainViewModel) {
    val c = AppTheme.c
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .testTag("watchlist_screen")
    ) {
        SectionTitle(
            title = "Market Watchlist",
            subtitle = "Indices, US blue-chips and digital assets"
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, c.border, RoundedCornerShape(12.dp))
        ) {
            TradingViewWebView(
                html = TradingViewHtml.marketOverview(isDark = vm.isDarkMode),
                cacheKey = "watchlist-full-page-${vm.isDarkMode}"
            )
        }
    }
}

// -------------------------------------------------------------
// SETTINGS
// -------------------------------------------------------------
@Composable
fun SettingsScreen(vm: MainViewModel) {
    val c = AppTheme.c
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .verticalScroll(rememberScrollState())
            .testTag("settings_screen")
    ) {
        SectionTitle(title = "App Preferences", subtitle = "Appearance and display modes")

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(1.dp, c.border, RoundedCornerShape(14.dp))
                .background(c.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Dark Theme", color = c.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (vm.isDarkMode) "Enabled (Dark Studio Mode)" else "Disabled (Light Mode)",
                        color = c.textSecondary,
                        fontSize = 11.sp
                    )
                }
                Switch(
                    checked = vm.isDarkMode,
                    onCheckedChange = { vm.toggleDarkMode() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = c.blue
                    )
                )
            }

            AppDivider()
            InfoRow("Version", "1.0.0 (Production)")
            AppDivider()
            InfoRow("Screener Market", "America (US Equities)")
            AppDivider()
            InfoRow("Heatmap Source", "All USA Stocks")
            AppDivider()
            InfoRow("Hardware Acceleration", "Enabled (Vulkan/GLES)")
        }

        Spacer(Modifier.height(14.dp))

        SectionTitle(title = "Live Screener Integration", subtitle = "WealthOrbit Center")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(1.dp, c.border, RoundedCornerShape(14.dp))
                .background(c.surface)
                .padding(16.dp)
        ) {
            Text(
                text = "Market widgets route ticker links to the live screener for stocks, forex, and cryptocurrency.",
                color = c.textSecondary,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "https://wealthorbitcenter.com/free-live-screener-for-stock-forex-crypto-real-time/",
                color = c.blue,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(Modifier.height(40.dp))
    }
}

// -------------------------------------------------------------
// ABOUT
// -------------------------------------------------------------
@Composable
fun AboutScreen(vm: MainViewModel) {
    val c = AppTheme.c
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
            .testTag("about_screen")
    ) {
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(c.blue)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "USA",
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 14.sp
                )
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = "USA Stocks",
                    color = c.textPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "Market Tracker & Screener",
                    color = c.textSecondary,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        Text(
            text = "A high-performance Android financial application designed for investors, day traders, and swing traders. USA Stocks provides institutional-grade market screening, interactive heatmaps, technical indicators, a comprehensive 1,000+ financial dictionary, 12 stock calculators, and US macroeconomic event calendars.",
            color = c.textSecondary,
            fontSize = 13.sp,
            lineHeight = 20.sp
        )

        Spacer(Modifier.height(20.dp))

        SectionTitle(title = "Integrated Capabilities", subtitle = "Feature Overview")

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .border(1.dp, c.border, RoundedCornerShape(14.dp))
                .background(c.surface)
        ) {
            InfoRow("Live Stock Screener", "Official Screener Web Component")
            AppDivider()
            InfoRow("Stock Heatmaps", "AllUSA Sector Performance")
            AppDivider()
            InfoRow("Economic Calendar", "US Macroeconomic Releases")
            AppDivider()
            InfoRow("Economic Map", "North America Macro Comparisons")
            AppDivider()
            InfoRow("Financial Calculators", "12 Advanced Investment Calculators")
            AppDivider()
            InfoRow("Financial Dictionary", "1,000+ Words with Examples")
            AppDivider()
            InfoRow("Social Media Feeds", "Wealth Orbit YouTube & Facebook")
        }

        Spacer(Modifier.height(30.dp))
    }
}
