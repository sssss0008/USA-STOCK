package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RssFeed
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.SymbolSearchDialog
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.CalculatorScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.DictionaryScreen
import com.example.ui.screens.EconomicMapScreen
import com.example.ui.screens.FeedScreen
import com.example.ui.screens.HeatmapsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ScreenerScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.WatchlistScreen
import com.example.ui.theme.AppTheme
import com.example.ui.theme.USAStocksTheme
import kotlinx.coroutines.launch

@Composable
fun AppRoot(vm: MainViewModel) {
    USAStocksTheme(darkTheme = vm.isDarkMode) {
        val c = AppTheme.c
        val drawerState = rememberDrawerState(DrawerValue.Closed)
        val scope = rememberCoroutineScope()

        // Handle back press to close drawer if open, or return to Home if on other screen
        BackHandler(enabled = drawerState.isOpen) {
            scope.launch { drawerState.close() }
        }
        BackHandler(enabled = !drawerState.isOpen && vm.screen !is Screen.Home) {
            vm.navigate(Screen.Home)
        }

        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                AppDrawer(
                    vm = vm,
                    onClose = { scope.launch { drawerState.close() } }
                )
            },
            scrimColor = Color.Black.copy(alpha = 0.65f),
            gesturesEnabled = true
        ) {
            Scaffold(
                containerColor = c.bg,
                topBar = {
                    AppTopBar(
                        vm = vm,
                        onMenuClick = { scope.launch { drawerState.open() } },
                        onSearchClick = { vm.openSearch() }
                    )
                },
                bottomBar = { AppBottomBar(vm) }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(c.bg)
                ) {
                    AnimatedContent(
                        targetState = vm.screen,
                        transitionSpec = {
                            fadeIn(tween(160)) togetherWith fadeOut(tween(100))
                        },
                        label = "screen_transition"
                    ) { screen ->
                        when (screen) {
                            is Screen.Home -> HomeScreen(vm)
                            is Screen.Screener -> ScreenerScreen(vm)
                            is Screen.Heatmaps -> HeatmapsScreen(vm)
                            is Screen.Feed -> FeedScreen(vm)
                            is Screen.Dictionary -> DictionaryScreen(vm)
                            is Screen.Calculator -> CalculatorScreen(vm)
                            is Screen.Calendar -> CalendarScreen(vm)
                            is Screen.EconomicMap -> EconomicMapScreen(vm)
                            is Screen.Watchlist -> WatchlistScreen(vm)
                            is Screen.Settings -> SettingsScreen(vm)
                            is Screen.About -> AboutScreen(vm)
                        }
                    }

                    // Symbol Search Dialog
                    SymbolSearchDialog(vm)
                }
            }
        }
    }
}

// -------------------------------------------------------------
// TOP APP BAR
// -------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppTopBar(
    vm: MainViewModel,
    onMenuClick: () -> Unit,
    onSearchClick: () -> Unit
) {
    val c = AppTheme.c
    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Brush.linearGradient(listOf(c.blue, c.blueLight))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "US",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = "USA Stocks",
                        color = c.textPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.2).sp
                    )
                    Text(
                        text = screenLabel(vm.screen),
                        color = c.textTertiary,
                        fontSize = 10.sp
                    )
                }
            }
        },
        navigationIcon = {
            IconButton(
                onClick = onMenuClick,
                modifier = Modifier.testTag("menu_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Open Navigation Menu",
                    tint = c.textPrimary
                )
            }
        },
        actions = {
            // Dark Mode Toggle Button
            IconButton(
                onClick = { vm.toggleDarkMode() },
                modifier = Modifier.testTag("theme_toggle_button")
            ) {
                Icon(
                    imageVector = if (vm.isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                    contentDescription = if (vm.isDarkMode) "Switch to Light Mode" else "Switch to Dark Mode",
                    tint = if (vm.isDarkMode) c.amber else c.blue
                )
            }
            IconButton(
                onClick = onSearchClick,
                modifier = Modifier.testTag("search_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search Ticker Symbol",
                    tint = c.textPrimary
                )
            }
            IconButton(
                onClick = { vm.navigate(Screen.Calculator) },
                modifier = Modifier.testTag("calculator_shortcut_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Calculate,
                    contentDescription = "Stock Calculator",
                    tint = if (vm.screen is Screen.Calculator) c.blue else c.textSecondary
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = c.bg,
            titleContentColor = c.textPrimary
        )
    )
}

private fun screenLabel(s: Screen): String = when (s) {
    is Screen.Home -> "Market Overview"
    is Screen.Screener -> "Stock Screener"
    is Screen.Heatmaps -> "Market Heatmap"
    is Screen.Feed -> "Wealth Orbit Centre"
    is Screen.Dictionary -> "Financial Dictionary"
    is Screen.Calculator -> "Stock Calculator"
    is Screen.Calendar -> "Economic Calendar"
    is Screen.EconomicMap -> "Economic Map"
    is Screen.Watchlist -> "Market Watchlist"
    is Screen.Settings -> "Settings"
    is Screen.About -> "About"
}

// -------------------------------------------------------------
// BOTTOM NAVIGATION BAR (4 tabs)
// -------------------------------------------------------------
@Composable
private fun AppBottomBar(vm: MainViewModel) {
    val c = AppTheme.c

    NavigationBar(
        containerColor = c.surface,
        tonalElevation = 0.dp,
        modifier = Modifier.testTag("bottom_navigation_bar")
    ) {
        BottomTab.entries.forEach { tab ->
            val selected = vm.isBottomTabSelected(tab)
            val icon = when (tab) {
                BottomTab.HOME -> Icons.Default.Home
                BottomTab.SCREENER -> Icons.Default.Tune
                BottomTab.HEATMAPS -> Icons.Default.GridView
                BottomTab.FEED -> Icons.Default.RssFeed
            }

            NavigationBarItem(
                selected = selected,
                onClick = { vm.navigate(tab.screen) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = tab.label
                    )
                },
                label = {
                    Text(
                        text = tab.label,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = c.blue,
                    selectedTextColor = c.blue,
                    indicatorColor = c.blue.copy(alpha = 0.15f),
                    unselectedIconColor = c.textSecondary,
                    unselectedTextColor = c.textSecondary
                ),
                modifier = Modifier.testTag("bottom_tab_${tab.name.lowercase()}")
            )
        }
    }
}

// -------------------------------------------------------------
// NAVIGATION DRAWER
// -------------------------------------------------------------
@Composable
private fun AppDrawer(vm: MainViewModel, onClose: () -> Unit) {
    val c = AppTheme.c
    ModalDrawerSheet(
        drawerContainerColor = c.surface,
        modifier = Modifier
            .width(300.dp)
            .testTag("navigation_drawer")
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .background(c.surface)
                .padding(vertical = 18.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.linearGradient(listOf(c.blue, c.blueLight))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "US",
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = "USA Stocks",
                        color = c.textPrimary,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Live Tracker & Screener",
                        color = c.textTertiary,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(Modifier.height(18.dp))
            DrawerSectionHeader("NAVIGATION")

            DrawerItem("Home", Icons.Default.Home, vm.screen is Screen.Home) {
                vm.navigate(Screen.Home)
                onClose()
            }
            DrawerItem("Screener", Icons.Default.Tune, vm.screen is Screen.Screener) {
                vm.navigate(Screen.Screener)
                onClose()
            }
            DrawerItem("Heatmaps", Icons.Default.GridView, vm.screen is Screen.Heatmaps) {
                vm.navigate(Screen.Heatmaps)
                onClose()
            }
            DrawerItem("Wealth Orbit Feed", Icons.Default.RssFeed, vm.screen is Screen.Feed) {
                vm.navigate(Screen.Feed)
                onClose()
            }

            Spacer(Modifier.height(14.dp))
            DrawerSectionHeader("TOOLS")

            DrawerItem("Stock Calculators", Icons.Default.Calculate, vm.screen is Screen.Calculator) {
                vm.navigate(Screen.Calculator)
                onClose()
            }
            DrawerItem("Financial Dictionary", Icons.Default.MenuBook, vm.screen is Screen.Dictionary) {
                vm.navigate(Screen.Dictionary)
                onClose()
            }
            DrawerItem("Market Watchlist", Icons.Default.Star, vm.screen is Screen.Watchlist) {
                vm.navigate(Screen.Watchlist)
                onClose()
            }
            DrawerItem("Economic Calendar", Icons.Default.CalendarMonth, vm.screen is Screen.Calendar) {
                vm.navigate(Screen.Calendar)
                onClose()
            }
            DrawerItem("Economic Map", Icons.Default.Map, vm.screen is Screen.EconomicMap) {
                vm.navigate(Screen.EconomicMap)
                onClose()
            }

            Spacer(Modifier.height(14.dp))
            DrawerSectionHeader("APP")

            DrawerItem("Settings", Icons.Default.Settings, vm.screen is Screen.Settings) {
                vm.navigate(Screen.Settings)
                onClose()
            }
            DrawerItem("About", Icons.Default.Info, vm.screen is Screen.About) {
                vm.navigate(Screen.About)
                onClose()
            }

            Spacer(Modifier.weight(1f))

            // Clean bottom footer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "USA Stocks v1.0.0",
                    color = c.textTertiary,
                    fontSize = 11.sp
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun DrawerSectionHeader(title: String) {
    val c = AppTheme.c
    Text(
        text = title,
        color = c.textTertiary,
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
    )
}

@Composable
private fun DrawerItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    val c = AppTheme.c
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 2.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) c.blue.copy(alpha = 0.15f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp)
            .testTag("drawer_item_${label.lowercase().replace(" ", "_")}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) c.blue else c.textSecondary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            color = if (selected) c.blue else c.textPrimary,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}
