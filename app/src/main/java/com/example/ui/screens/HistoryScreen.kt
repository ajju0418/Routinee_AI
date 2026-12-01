package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SwapHoriz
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ExpenseEntity
import com.example.ui.RoutineeUiState
import com.example.ui.theme.IncomeIndigoPrimary
import com.example.ui.theme.IncomeIndigoSoft
import com.example.ui.theme.RoutineeCanvas
import com.example.ui.theme.RoutineeCardBorder
import com.example.ui.theme.RoutineeCardWhite
import com.example.ui.theme.RoutineeDivider
import com.example.ui.theme.RoutineeFieldBg
import com.example.ui.theme.RoutineeInkMuted
import com.example.ui.theme.RoutineeInkPrimary
import com.example.ui.theme.RoutineeInkSecondary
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
    onEditExpense: (ExpenseEntity) -> Unit,
    onDeleteExpense: (Long) -> Unit,
    onDeleteTransfer: (Long) -> Unit = {},
    onGenerateCsv: (List<ExpenseEntity>) -> String,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var entryScope by remember { mutableStateOf("EXPENSES") } // EXPENSES | TRANSFERS
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedPaymentFilter by remember { mutableStateOf("All") }
    var showAllMonths by remember { mutableStateOf(true) }
    var filterYM by remember { mutableStateOf(DateUtil.currentYearMonth()) }
    var inspectingExpense by remember { mutableStateOf<ExpenseEntity?>(null) }
    var pendingCsv by remember { mutableStateOf<String?>(null) }

    val createCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        val csv = pendingCsv
        pendingCsv = null
        if (uri != null && csv != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(csv.toByteArray(Charsets.UTF_8))
                }
            }.fold(
                onSuccess = { onShowMessage("CSV exported successfully") },
                onFailure = { onShowMessage("Failed to save CSV file") }
            )
        }
    }

    val availableCategories = remember(state.expenses) {
        listOf("All") + state.expenses.map { it.categoryName }.distinct().sorted()
    }
    val availableMethods = remember(state.expenses) {
        val used = state.expenses.mapNotNull { it.paymentMethod.ifBlank { null } }.distinct().sorted()
        listOf("All") + used
    }

    val filtered = remember(state.expenses, searchQuery, selectedCategory, selectedPaymentFilter, showAllMonths, filterYM) {
        state.expenses.filter { e ->
            val matchMonth = showAllMonths || DateUtil.yearMonthOf(e.dateEpochDay) == filterYM
            val matchCat = selectedCategory == "All" || e.categoryName == selectedCategory
            val matchPay = selectedPaymentFilter == "All" || e.paymentMethod.equals(selectedPaymentFilter, ignoreCase = true)
            val q = searchQuery.trim().lowercase()
            val matchQuery = q.isEmpty() ||
                e.categoryName.lowercase().contains(q) ||
                e.note.lowercase().contains(q) ||
                e.paymentMethod.lowercase().contains(q) ||
                e.accountName.lowercase().contains(q)
            matchMonth && matchCat && matchPay && matchQuery
        }
    }

    val grouped = remember(filtered) {
        filtered.groupBy { it.dateEpochDay }.toList().sortedByDescending { it.first }
    }
    val filteredTransfers = remember(state.accountTransfers, searchQuery, showAllMonths, filterYM) {
        state.accountTransfers.filter { t ->
            val matchMonth = showAllMonths || DateUtil.yearMonthOf(t.dateEpochDay) == filterYM
            val q = searchQuery.trim().lowercase()
            val matchQuery = q.isEmpty() ||
                t.fromAccountName.lowercase().contains(q) ||
                t.toAccountName.lowercase().contains(q) ||
                t.note.lowercase().contains(q)
            matchMonth && matchQuery
        }
    }
    val filteredTotal = filtered.sumOf { it.amount }
    val transfersTotal = filteredTransfers.sumOf { it.amount }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RoutineeCanvas)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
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
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (filtered.isNotEmpty()) {
                        Surface(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    pendingCsv = onGenerateCsv(filtered)
                                    createCsvLauncher.launch("pockee_expenses.csv")
                                }
                                .testTag("history_export_csv"),
                            shape = RoundedCornerShape(12.dp),
                            color = IncomeIndigoSoft
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.FileDownload, contentDescription = "Export CSV", tint = IncomeIndigoPrimary, modifier = Modifier.size(19.dp))
                            }
                        }
                    }
                    Surface(shape = RoundedCornerShape(14.dp), color = RoutineeTealSoft) {
                        Text(
                            text = CurrencyFormatter.format(
                                if (entryScope == "TRANSFERS") transfersTotal else filteredTotal,
                                state.currency
                            ),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = RoutineeTeal,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        // Month Switcher + All Time Toggle
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = RoutineeCardWhite,
                border = BorderStroke(1.dp, RoutineeCardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                showAllMonths = false
                                filterYM = DateUtil.shiftYearMonth(filterYM.first, filterYM.second, -1)
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(Icons.Outlined.ChevronLeft, contentDescription = "Previous month", tint = RoutineeInkPrimary)
                        }
                        Text(
                            text = if (showAllMonths) "All months" else DateUtil.monthYearLabel(filterYM.first, filterYM.second),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = RoutineeInkPrimary,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showAllMonths = false }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                        IconButton(
                            onClick = {
                                showAllMonths = false
                                filterYM = DateUtil.shiftYearMonth(filterYM.first, filterYM.second, 1)
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(Icons.Outlined.ChevronRight, contentDescription = "Next month", tint = RoutineeInkPrimary)
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { showAllMonths = !showAllMonths },
                        shape = RoundedCornerShape(14.dp),
                        color = if (showAllMonths) RoutineeTeal else RoutineeFieldBg
                    ) {
                        Text(
                            text = "All time",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (showAllMonths) Color.White else RoutineeInkSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Search input
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search notes, category, account or UPI...") },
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

        // Expenses | Card Bills & Transfers Toggle
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "EXPENSES" to "Expenses (${filtered.size})",
                    "TRANSFERS" to "Card Bills & Transfers (${filteredTransfers.size})"
                ).forEach { (key, lbl) ->
                    val active = entryScope == key
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { entryScope = key },
                        shape = RoundedCornerShape(16.dp),
                        color = if (active) RoutineeInkPrimary else RoutineeCardWhite,
                        border = if (active) null else BorderStroke(1.dp, RoutineeCardBorder)
                    ) {
                        Text(
                            text = lbl,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) Color.White else RoutineeInkPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        }

        // Category filter chips
        if (entryScope == "EXPENSES" && availableCategories.size > 1) {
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

        // Payment Method Filter Chips
        if (entryScope == "EXPENSES" && availableMethods.size > 1) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    availableMethods.forEach { method ->
                        val active = selectedPaymentFilter == method
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { selectedPaymentFilter = method },
                            shape = RoundedCornerShape(18.dp),
                            color = if (active) IncomeIndigoPrimary else RoutineeCardWhite,
                            border = BorderStroke(1.dp, if (active) IncomeIndigoPrimary else RoutineeCardBorder)
                        ) {
                            Text(
                                text = if (method == "All") "All methods" else method,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) Color.White else RoutineeInkSecondary,
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }

        if (entryScope == "TRANSFERS") {
            if (filteredTransfers.isEmpty()) {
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
                                .padding(vertical = 36.dp, horizontal = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Outlined.SwapHoriz, contentDescription = null, tint = Color(0xFFD0D4D0), modifier = Modifier.size(40.dp))
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("No card bills or transfers yet", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = RoutineeInkPrimary)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                "Card bill payments and bank transfers appear here without inflating monthly spending.",
                                style = MaterialTheme.typography.bodySmall,
                                color = RoutineeInkMuted
                            )
                        }
                    }
                }
            } else {
                items(filteredTransfers.size, key = { "hist_tr_${filteredTransfers[it].id}" }) { idx ->
                    val tr = filteredTransfers[idx]
                    val isBill = tr.type == "CARD_BILL"
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = RoutineeCardWhite,
                        border = BorderStroke(1.dp, RoutineeCardBorder)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isBill) IncomeIndigoSoft else RoutineeTealSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isBill) Icons.Outlined.CreditCard else Icons.Outlined.SwapHoriz,
                                    contentDescription = null,
                                    tint = if (isBill) IncomeIndigoPrimary else RoutineeTeal,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${tr.fromAccountName} → ${tr.toAccountName}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = RoutineeInkPrimary)
                                Text(
                                    "${if (isBill) "Card bill · Not in spend" else "Transfer · Not in spend"} · ${DateUtil.relativeDateLabel(tr.dateEpochDay)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = RoutineeInkMuted
                                )
                            }
                            Text(
                                text = CurrencyFormatter.format(tr.amount, state.currency),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isBill) IncomeIndigoPrimary else RoutineeTeal
                            )
                            IconButton(onClick = { onDeleteTransfer(tr.id) }, modifier = Modifier.size(32.dp)) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete transfer", tint = RoutineeInkMuted, modifier = Modifier.size(17.dp))
                            }
                        }
                    }
                }
            }
        } else if (grouped.isEmpty()) {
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
                    if (expense.paymentMethod.isNotBlank()) {
                        val methodText = if (expense.accountName.isNotBlank()) "${expense.paymentMethod} · ${expense.accountName}" else expense.paymentMethod
                        Text("Paid by: $methodText")
                    } else if (expense.accountName.isNotBlank()) {
                        Text("Account: ${expense.accountName}")
                    }
                    if (expense.note.isNotBlank()) Text("Note: ${expense.note}")
                }
            },
            confirmButton = {
                Row {
                    TextButton(onClick = {
                        onEditExpense(expense)
                        inspectingExpense = null
                    }) {
                        Icon(Icons.Outlined.Edit, contentDescription = null, tint = RoutineeTeal, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit", color = RoutineeTeal)
                    }
                    TextButton(onClick = { inspectingExpense = null }) {
                        Text("Close", color = RoutineeInkSecondary)
                    }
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
