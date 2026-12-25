package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.example.ui.MainViewModel
import com.example.ui.theme.AppTheme
import com.example.web.PooledCompanyDetailsWebView

/**
 * Clean, full-screen, 100% scrollable Company Details view backed by the preloaded
 * Wealth Orbit Center live screener & asset detail page.
 * No extra search/reload header or mode buttons — Wealth Orbit Center provides its own
 * built-in search, stocks, forex, and crypto detail controls.
 */
@Composable
fun CompanyDetailsScreen(vm: MainViewModel) {
    val c = AppTheme.c
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .testTag("company_details_screen")
    ) {
        PooledCompanyDetailsWebView(
            url = vm.companyDetailsUrl,
            modifier = Modifier.fillMaxSize()
        )
    }
}
