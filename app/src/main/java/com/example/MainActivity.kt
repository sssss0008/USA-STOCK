package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppRoot
import com.example.ui.MainViewModel
import com.example.ui.theme.USAStocksTheme
import com.example.web.WebViewPoolManager
import com.example.web.cleanupWebViewVariationsSeeds

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cleanupWebViewVariationsSeeds(applicationContext)
        enableEdgeToEdge()
        setContent {
            val vm: MainViewModel = viewModel()
            USAStocksTheme(darkTheme = vm.isDarkMode) {
                AppRoot(vm)
            }
        }
    }

    override fun onDestroy() {
        if (isFinishing) {
            WebViewPoolManager.clearAll()
        }
        super.onDestroy()
    }
}
