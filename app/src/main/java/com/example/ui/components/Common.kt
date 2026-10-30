package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel
import com.example.ui.StockSymbolItem
import com.example.ui.theme.AppTheme

@Composable
fun SectionTitle(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    val c = AppTheme.c
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("section_title_$title")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .width(3.dp)
                    .height(16.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(c.blue)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = title,
                color = c.textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.2.sp
            )
        }
        if (subtitle != null) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = c.textTertiary,
                fontSize = 11.sp,
                modifier = Modifier.padding(start = 11.dp)
            )
        }
    }
}

@Composable
fun SymbolChip(
    symbol: String,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = AppTheme.c
    val ticker = symbol.substringAfter(":")

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) c.blue.copy(alpha = 0.18f) else c.surface2)
            .border(
                1.dp,
                if (selected) c.blue.copy(alpha = 0.7f) else c.border,
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("symbol_chip_$ticker")
    ) {
        Column {
            Text(
                text = label,
                color = if (selected) c.blue else c.textPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = ticker,
                color = if (selected) c.blue.copy(alpha = 0.8f) else c.textTertiary,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
fun InfoRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val c = AppTheme.c
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = c.textSecondary,
            fontSize = 13.sp,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            color = c.textPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun AppDivider(modifier: Modifier = Modifier) {
    val c = AppTheme.c
    Box(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(c.border.copy(alpha = 0.7f))
    )
}

@Composable
fun SymbolSearchDialog(vm: MainViewModel) {
    val c = AppTheme.c
    if (!vm.isSearchOpen) return

    AlertDialog(
        onDismissRequest = { vm.closeSearch() },
        containerColor = c.surface,
        title = {
            Text(
                text = "Search Ticker Symbol",
                color = c.textPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = vm.searchQuery,
                    onValueChange = { vm.updateSearchQuery(it) },
                    placeholder = { Text("Search e.g. NVDA, AAPL, QQQ...", color = c.textTertiary, fontSize = 13.sp) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = "Search", tint = c.textSecondary)
                    },
                    trailingIcon = {
                        if (vm.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { vm.updateSearchQuery("") }) {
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
                        .testTag("symbol_search_input")
                )

                Spacer(Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 240.dp)
                ) {
                    val items = vm.filteredSymbols
                    items(items) { item: StockSymbolItem ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    vm.selectSymbol(item.fullSymbol)
                                    vm.closeSearch()
                                }
                                .padding(horizontal = 10.dp, vertical = 9.dp)
                                .testTag("search_result_${item.ticker}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(c.surface2),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = item.exchange.take(2),
                                    color = c.textTertiary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = item.ticker,
                                    color = c.textPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = item.name,
                                    color = c.textSecondary,
                                    fontSize = 11.sp
                                )
                            }
                            Text(
                                text = item.exchange,
                                color = c.textTertiary,
                                fontSize = 10.sp
                            )
                        }
                    }

                    if (vm.searchQuery.isNotEmpty() && items.none { it.ticker.equals(vm.searchQuery.trim(), ignoreCase = true) }) {
                        item {
                            TextButton(
                                onClick = { vm.submitCustomSymbol(vm.searchQuery) },
                                modifier = Modifier.fillMaxWidth().testTag("search_custom_ticker_btn")
                            ) {
                                Text(
                                    text = "Load custom symbol: \"${vm.searchQuery.trim().uppercase()}\"",
                                    color = c.blue,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { vm.closeSearch() }) {
                Text("Close", color = c.blue)
            }
        }
    )
}
