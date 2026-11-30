package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ExpenseEntity
import com.example.ui.RoutineeUiState
import com.example.ui.theme.RoutineeCanvas
import com.example.ui.theme.RoutineeCardBorder
import com.example.ui.theme.RoutineeCardWhite
import com.example.ui.theme.RoutineeDivider
import com.example.ui.theme.RoutineeInkMuted
import com.example.ui.theme.RoutineeInkPrimary
import com.example.ui.theme.RoutineeRed
import com.example.ui.theme.RoutineeTeal
import com.example.ui.theme.RoutineeTealSoft
import com.example.util.CurrencyFormatter
import com.example.util.DateUtil

@Composable
fun HistoryScreen(
    state: RoutineeUiState,
    onOpenDrawer: () -> Unit,
    onAddExpense: () -> Unit,
    onDeleteExpense: (Long) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var inspectingExpense by remember { mutableStateOf<ExpenseEntity?>(null) }

    val availableCategories = remember(state.expenses) {
        listOf("All") + state.expenses.map { it.categoryName }.distinct().sorted()
    }

    val filtered = remember(state.expenses, searchQuery, selectedCategory) {
        state.expenses.filter { e ->
            val matchCat = selectedCategory == "All" || e.categoryName == selectedCategory
            val q = searchQuery.trim().lowercase()
            val matchQuery = q.isEmpty() ||
                e.categoryName.lowercase().contains(q) ||
                e.note.lowercase().contains(q) ||
                e.paymentMethod.lowercase().contains(q)
            matchCat && matchQuery
        }
    }

    val grouped = remember(filtered) {
        filtered.groupBy { it.dateEpochDay }.toList().sortedByDescending { it.first }
    }
    val filteredTotal = filtered.sumOf { it.amount }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RoutineeCanvas)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(
                            imageVector = Icons.Outlined.Menu,
                            contentDescription = stringResource(R.string.cd_open_menu),
                            tint = RoutineeInkPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Text("TRANSACTION LEDGER", style = MaterialTheme.typography.labelSmall, color = RoutineeInkMuted)
                        Text("History", style = MaterialTheme.typography.headlineMedium, color = RoutineeInkPrimary)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = RoutineeTealSoft
                ) {
                    Text(
                        text = CurrencyFormatter.format(filteredTotal, state.currency),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = RoutineeTeal,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Search input
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search notes, category or UPI...") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = RoutineeInkMuted) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = RoutineeCardWhite,
                    unfocusedContainerColor = RoutineeCardWhite,
                    focusedBorderColor = RoutineeTeal,
                    unfocusedBorderColor = RoutineeCardBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("history_search_input")
            )
        }

        // Category filter chips
        if (availableCategories.size > 1) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    availableCategories.forEach { cat ->
                        val active = selectedCategory == cat
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { selectedCategory = cat },
                            shape = RoundedCornerShape(18.dp),
                            color = if (active) RoutineeTeal else RoutineeCardWhite,
                            border = BorderStroke(1.dp, if (active) RoutineeTeal else RoutineeCardBorder)
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) Color.White else RoutineeInkPrimary,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        if (grouped.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = RoutineeCardWhite,
                    border = BorderStroke(1.dp, RoutineeCardBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 42.dp, horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ReceiptLong,
                            contentDescription = null,
                            tint = Color(0xFFD0D4D0),
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (state.expenses.isEmpty()) "No transactions yet" else "No matching transactions",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = RoutineeInkPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Your recorded expenses will appear here grouped by day.",
                            style = MaterialTheme.typography.bodySmall,
                            color = RoutineeInkMuted
                        )
                        if (state.expenses.isEmpty()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = onAddExpense,
                                colors = ButtonDefaults.buttonColors(containerColor = RoutineeTeal),
                                shape = RoundedCornerShape(18.dp)
                            ) {
                                Text("Add Expense")
                            }
                        }
                    }
                }
            }
        } else {
            grouped.forEach { (epochDay, dayItems) ->
                val daySum = dayItems.sumOf { it.amount }
                item(key = "day_$epochDay") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = DateUtil.relativeDateLabel(epochDay).uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = RoutineeInkMuted
                            )
                            Text(
                                text = CurrencyFormatter.format(daySum, state.currency),
                                style = MaterialTheme.typography.labelMedium,
                                color = RoutineeInkPrimary
                            )
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = RoutineeCardWhite,
                            border = BorderStroke(1.dp, RoutineeCardBorder),
                            shadowElevation = 1.dp
                        ) {
                            Column {
                                dayItems.forEachIndexed { idx, expense ->
                                    ExpenseTransactionRow(
                                        expense = expense,
                                        currency = state.currency,
                                        onClick = { inspectingExpense = expense }
                                    )
                                    if (idx < dayItems.lastIndex) {
                                        HorizontalDivider(
                                            color = RoutineeDivider,
                                            modifier = Modifier.padding(horizontal = 16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    inspectingExpense?.let { expense ->
        AlertDialog(
            onDismissRequest = { inspectingExpense = null },
            title = { Text("${expense.categoryEmoji} ${expense.categoryName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = CurrencyFormatter.format(expense.amount, state.currency, showDecimals = true),
                        style = MaterialTheme.typography.headlineMedium,
                        color = RoutineeInkPrimary
                    )
                    Text("Date: ${DateUtil.relativeDateLabel(expense.dateEpochDay)}")
                    if (expense.paymentMethod.isNotBlank()) Text("Paid by: ${expense.paymentMethod}")
                    if (expense.note.isNotBlank()) Text("Note: ${expense.note}")
                }
            },
            confirmButton = {
                TextButton(onClick = { inspectingExpense = null }) {
                    Text("Close", color = RoutineeTeal)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    onDeleteExpense(expense.id)
                    inspectingExpense = null
                }) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = RoutineeRed, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Delete", color = RoutineeRed)
                }
            }
        )
    }
}
