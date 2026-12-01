package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PieChartOutline
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.ExpenseEntity
import com.example.ui.RoutineeDestination
import com.example.ui.RoutineeUiState
import com.example.ui.components.CategoryIconBadge
import com.example.ui.components.SectionMicroHeader
import com.example.ui.components.SpendDonutRing
import com.example.ui.theme.BudgetPurpleEnd
import com.example.ui.theme.BudgetPurpleStart
import com.example.ui.theme.ChartSliceColors
import com.example.ui.theme.RoutineeBlue
import com.example.ui.theme.RoutineeCardBorder
import com.example.ui.theme.RoutineeCardWhite
import com.example.ui.theme.RoutineeDivider
import com.example.ui.theme.RoutineeHomeCanvas
import com.example.ui.theme.RoutineeInkMuted
import com.example.ui.theme.RoutineeInkPrimary
import com.example.ui.theme.RoutineeInkSecondary
import com.example.ui.theme.RoutineeRed
import com.example.ui.theme.RoutineeTeal
import com.example.ui.theme.RoutineeTealDark
import com.example.ui.theme.RoutineeTealSoft
import com.example.util.CurrencyFormatter
import com.example.util.DateUtil
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    state: RoutineeUiState,
    onOpenDrawer: () -> Unit,
    onRefresh: () -> Unit,
    onAddExpense: () -> Unit,
    onEditExpense: (ExpenseEntity) -> Unit,
    onNavigate: (RoutineeDestination) -> Unit,
    onSelectWallet: (String) -> Unit,
    onDeleteExpense: (Long) -> Unit
) {
    var walletMenuExpanded by remember { mutableStateOf(false) }
    var showMyMoneySheet by remember { mutableStateOf(false) }
    var inspectingExpense by remember { mutableStateOf<ExpenseEntity?>(null) }
    val pagerState = rememberPagerState(pageCount = { 2 })
    val wallets = remember(state.accounts) {
        (listOf("My Money") + state.accounts.map { it.name }).distinct()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RoutineeHomeCanvas)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top App Bar (Clean personal mode — no Couple toggle)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = onOpenDrawer,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("home_menu_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Menu,
                        contentDescription = stringResource(R.string.cd_open_menu),
                        tint = RoutineeInkPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }

                // Clean personal identity pill
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = RoutineeTeal,
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "pockee",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onRefresh)
                            .testTag("home_refresh_button"),
                        shape = RoundedCornerShape(12.dp),
                        color = RoutineeTealSoft
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = stringResource(R.string.cd_refresh),
                                tint = RoutineeTeal,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onAddExpense)
                            .testTag("home_currency_quick_button"),
                        shape = RoundedCornerShape(12.dp),
                        color = RoutineeTealSoft
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = state.currency,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = RoutineeTeal
                            )
                        }
                    }
                }
            }
        }

        // Greeting + Date + Wallet Selector
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${DateUtil.greetingPrefix()}, ${state.settings.name}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = RoutineeInkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = DateUtil.formattedTodayFull(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = RoutineeInkMuted
                    )
                }

                Box {
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { walletMenuExpanded = true }
                            .testTag("home_wallet_selector"),
                        shape = RoundedCornerShape(20.dp),
                        color = RoutineeTealSoft.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, RoutineeTeal.copy(alpha = 0.16f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AccountBalanceWallet,
                                contentDescription = null,
                                tint = RoutineeTeal,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = state.settings.activeWallet,
                                style = MaterialTheme.typography.labelLarge,
                                color = RoutineeTealDark
                            )
                            Icon(
                                imageVector = Icons.Outlined.KeyboardArrowDown,
                                contentDescription = null,
                                tint = RoutineeTeal,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = walletMenuExpanded,
                        onDismissRequest = { walletMenuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("My Money Overview") },
                            leadingIcon = { Icon(Icons.Outlined.AccountBalanceWallet, contentDescription = null, tint = RoutineeTeal) },
                            onClick = {
                                walletMenuExpanded = false
                                showMyMoneySheet = true
                            }
                        )
                        HorizontalDivider(color = RoutineeDivider)
                        wallets.forEach { wallet ->
                            DropdownMenuItem(
                                text = { Text(wallet) },
                                onClick = {
                                    onSelectWallet(wallet)
                                    walletMenuExpanded = false
                                }
                            )
                        }
                        HorizontalDivider(color = RoutineeDivider)
                        DropdownMenuItem(
                            text = { Text("Manage Accounts & Cards") },
                            leadingIcon = { Icon(Icons.Outlined.AccountBalance, contentDescription = null, tint = RoutineeTeal) },
                            onClick = {
                                walletMenuExpanded = false
                                onNavigate(RoutineeDestination.ACCOUNTS)
                            }
                        )
                    }
                }
            }
        }

        // Swipeable Hero Card + Pager Dots
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                HorizontalPager(
                    state = pagerState,
                    pageSpacing = 12.dp,
                    modifier = Modifier.fillMaxWidth()
                ) { page ->
                    if (page == 0) {
                        SpentThisMonthHeroCard(
                            state = state,
                            onSetupBudgetClick = { onNavigate(RoutineeDestination.BUDGET) }
                        )
                    } else {
                        CashflowSummaryHeroCard(
                            state = state,
                            onIncomeClick = { onNavigate(RoutineeDestination.INCOME) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(2) { idx ->
                        val active = pagerState.currentPage == idx
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (active) 22.dp else 6.dp)
                                .clip(CircleShape)
                                .background(if (active) RoutineeTeal else Color(0xFFD0D9D5))
                        )
                    }
                }
            }
        }

        // 3-Column Quick Stats Row
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = RoutineeCardWhite,
                border = BorderStroke(1.dp, RoutineeCardBorder),
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp, horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    QuickStatColumn(
                        icon = Icons.Outlined.CalendarToday,
                        iconTint = BudgetPurpleStart,
                        value = if (state.totalMonthlyBudget > 0) {
                            CurrencyFormatter.format(state.totalMonthlyBudget, state.currency)
                        } else "—",
                        label = "budget",
                        onClick = { onNavigate(RoutineeDestination.BUDGET) },
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(RoutineeDivider)
                    )
                    QuickStatColumn(
                        icon = Icons.Outlined.Bolt,
                        iconTint = RoutineeRed,
                        value = CurrencyFormatter.format(state.spentToday, state.currency),
                        label = "today",
                        onClick = { onNavigate(RoutineeDestination.HISTORY) },
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(RoutineeDivider)
                    )
                    QuickStatColumn(
                        icon = Icons.Outlined.TrendingUp,
                        iconTint = RoutineeBlue,
                        value = CurrencyFormatter.format(state.avgPerDayThisMonth, state.currency),
                        label = "avg/day",
                        onClick = { onNavigate(RoutineeDestination.ANALYTICS) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // WHERE IT WENT — Categories
        item {
            SectionMicroHeader(
                microLabel = "WHERE IT WENT",
                title = "Categories",
                trailingAction = if (state.thisMonthCategoryBreakdown.isNotEmpty()) {
                    {
                        TextButton(onClick = { onNavigate(RoutineeDestination.ANALYTICS) }) {
                            Text("Analytics >", color = RoutineeTeal)
                        }
                    }
                } else null
            )
        }

        item {
            val breakdown = state.thisMonthCategoryBreakdown
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = RoutineeCardWhite,
                border = BorderStroke(1.dp, RoutineeCardBorder),
                shadowElevation = 2.dp
            ) {
                if (breakdown.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PieChartOutline,
                            contentDescription = null,
                            tint = Color(0xFFD5D2CB),
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "No spending yet",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = RoutineeInkPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tap Add Expense to record your first transaction",
                            style = MaterialTheme.typography.bodySmall,
                            color = RoutineeInkMuted
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Button(
                            onClick = onAddExpense,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RoutineeTealSoft,
                                contentColor = RoutineeTeal
                            ),
                            shape = RoundedCornerShape(22.dp),
                            elevation = ButtonDefaults.buttonElevation(0.dp),
                            modifier = Modifier.testTag("home_empty_add_expense")
                        ) {
                            Text(
                                text = "Add Expense",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        breakdown.take(5).forEachIndexed { idx, cat ->
                            val barColor = ChartSliceColors[idx % ChartSliceColors.size]
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        CategoryIconBadge(
                                            categoryName = cat.categoryName,
                                            fallbackEmoji = cat.emoji,
                                            size = 32.dp,
                                            iconSize = 16.dp,
                                            cornerRadius = 9.dp
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = cat.categoryName,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = RoutineeInkPrimary
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "${cat.percentage.roundToInt()}%",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = RoutineeInkMuted
                                        )
                                    }
                                    Text(
                                        text = CurrencyFormatter.format(cat.amount, state.currency),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = RoutineeInkPrimary
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { (cat.percentage / 100f).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(CircleShape),
                                    color = barColor,
                                    trackColor = Color(0xFFEDF1EF),
                                    strokeCap = StrokeCap.Round
                                )
                            }
                        }
                    }
                }
            }
        }

        // LATEST ACTIVITY — Transactions
        item {
            SectionMicroHeader(
                microLabel = "LATEST ACTIVITY",
                title = "Transactions",
                trailingAction = if (state.expenses.isNotEmpty()) {
                    {
                        TextButton(onClick = { onNavigate(RoutineeDestination.HISTORY) }) {
                            Text("View all >", color = RoutineeTeal)
                        }
                    }
                } else null
            )
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = RoutineeCardWhite,
                border = BorderStroke(1.dp, RoutineeCardBorder),
                shadowElevation = 2.dp
            ) {
                if (state.expenses.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ReceiptLong,
                            contentDescription = null,
                            tint = Color(0xFFD5D2CB),
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No transactions yet",
                            style = MaterialTheme.typography.bodyMedium,
                            color = RoutineeInkMuted
                        )
                    }
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        state.expenses.take(5).forEachIndexed { idx, expense ->
                            ExpenseTransactionRow(
                                expense = expense,
                                currency = state.currency,
                                onClick = { inspectingExpense = expense }
                            )
                            if (idx < state.expenses.take(5).lastIndex) {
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

        // Quick-Add Dashed Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(RoutineeCardWhite)
                    .clickable(onClick = onAddExpense)
                    .testTag("home_quick_add_card")
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawRoundRect(
                        color = Color(0xFFC8D6D1),
                        style = Stroke(
                            width = 1.4.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                        ),
                        cornerRadius = CornerRadius(22.dp.toPx(), 22.dp.toPx())
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(46.dp),
                        shape = RoundedCornerShape(14.dp),
                        color = RoutineeTealSoft
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.GridView,
                                contentDescription = null,
                                tint = RoutineeTeal,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Quick-add expense",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = RoutineeInkPrimary
                        )
                        Text(
                            text = "Log expenses in one tap with custom keypad",
                            style = MaterialTheme.typography.bodySmall,
                            color = RoutineeInkMuted
                        )
                    }
                    Surface(
                        modifier = Modifier.size(36.dp),
                        shape = CircleShape,
                        color = RoutineeTealSoft
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = stringResource(R.string.cd_add_expense),
                                tint = RoutineeTeal,
                                modifier = Modifier.size(20.dp)
                            )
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
                    Text("Date: ${DateUtil.relativeDateLabel(expense.dateEpochDay)}", style = MaterialTheme.typography.bodyMedium)
                    if (expense.paymentMethod.isNotBlank()) {
                        val methodDesc = if (expense.accountName.isNotBlank()) "${expense.paymentMethod} · ${expense.accountName}" else expense.paymentMethod
                        Text("Paid by: $methodDesc", style = MaterialTheme.typography.bodyMedium)
                    } else if (expense.accountName.isNotBlank()) {
                        Text("Account: ${expense.accountName}", style = MaterialTheme.typography.bodyMedium)
                    }
                    Text("Wallet: ${expense.wallet}", style = MaterialTheme.typography.bodyMedium)
                    if (expense.note.isNotBlank()) {
                        Text("Note: ${expense.note}", style = MaterialTheme.typography.bodyMedium)
                    }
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

    if (showMyMoneySheet) {
        MyMoneySummarySheet(
            state = state,
            onDismiss = { showMyMoneySheet = false },
            onNavigate = { dest ->
                showMyMoneySheet = false
                onNavigate(dest)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MyMoneySummarySheet(
    state: RoutineeUiState,
    onDismiss: () -> Unit,
    onNavigate: (RoutineeDestination) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val left = (state.monthlyActiveIncome - state.spentThisMonth).coerceAtLeast(0.0)
    val links = listOf(
        Triple("Income", "Monthly salary & deposits", RoutineeDestination.INCOME to Icons.Outlined.Payments),
        Triple("My Savings", "All-time savings & rate", RoutineeDestination.SAVINGS to Icons.Outlined.Savings),
        Triple("Accounts & Cards", "Banks, cards, UPI & balances", RoutineeDestination.ACCOUNTS to Icons.Outlined.AccountBalance),
        Triple("Lent & Borrowed", "Money with friends", RoutineeDestination.LENT_BORROWED to Icons.Outlined.SwapHoriz),
        Triple("Goals", "Savings & milestone targets", RoutineeDestination.GOALS to Icons.Outlined.Bolt),
        Triple("Analytics", "Full month & trend report", RoutineeDestination.ANALYTICS to Icons.Outlined.BarChart)
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(RoutineeTealSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.AccountBalanceWallet, contentDescription = null, tint = RoutineeTeal, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("My Money", style = MaterialTheme.typography.headlineSmall, color = RoutineeInkPrimary)
                        Text(DateUtil.myMoneyMonthRangeLabel(), style = MaterialTheme.typography.bodySmall, color = RoutineeInkMuted)
                    }
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Outlined.Close, contentDescription = "Close") }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = RoutineeTealSoft.copy(alpha = 0.6f),
                border = BorderStroke(1.dp, RoutineeTeal.copy(alpha = 0.16f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MyMoneyStat("INCOME", CurrencyFormatter.format(state.monthlyActiveIncome, state.currency), RoutineeTealDark)
                    MyMoneyStat("SPENT", CurrencyFormatter.format(state.spentThisMonth, state.currency), RoutineeRed)
                    MyMoneyStat("SAVED", CurrencyFormatter.format(state.totalSavingsThisMonth, state.currency), RoutineeTeal)
                    MyMoneyStat("LEFT", CurrencyFormatter.format(left, state.currency), BudgetPurpleStart)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                links.forEach { (title, sub, pair) ->
                    val (dest, icon) = pair
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onNavigate(dest) },
                        shape = RoundedCornerShape(16.dp),
                        color = RoutineeCardWhite,
                        border = BorderStroke(1.dp, RoutineeCardBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(RoutineeTealSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(icon, contentDescription = null, tint = RoutineeTeal, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = RoutineeInkPrimary)
                                Text(sub, style = MaterialTheme.typography.bodySmall, color = RoutineeInkMuted)
                            }
                            Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = RoutineeInkMuted)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MyMoneyStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = RoutineeInkMuted)
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = color)
    }
}

@Composable
private fun SpentThisMonthHeroCard(
    state: RoutineeUiState,
    onSetupBudgetClick: () -> Unit
) {
    val usedPct = state.budgetUsedPercent
    val badgeText = when {
        usedPct == null -> "• No budget set"
        usedPct > 100f -> "• Over budget"
        usedPct > 80f -> "• Near limit"
        else -> "• On track"
    }
    val badgeBg = when {
        usedPct == null -> RoutineeTealSoft
        usedPct > 100f -> Color(0xFFFFEBEE)
        usedPct > 80f -> Color(0xFFFFF6E5)
        else -> RoutineeTealSoft
    }
    val badgeFg = when {
        usedPct == null -> RoutineeTeal
        usedPct > 100f -> RoutineeRed
        usedPct > 80f -> Color(0xFFB45309)
        else -> RoutineeTeal
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSetupBudgetClick),
        shape = RoundedCornerShape(24.dp),
        color = RoutineeCardWhite,
        border = BorderStroke(1.dp, RoutineeCardBorder),
        shadowElevation = 3.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(RoutineeCardWhite, Color(0xFFF3FAF7))
                    )
                )
                .padding(20.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Spent this month",
                        style = MaterialTheme.typography.titleMedium,
                        color = RoutineeInkSecondary
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = badgeBg
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelMedium,
                            color = badgeFg,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = CurrencyFormatter.format(state.spentThisMonth, state.currency),
                            style = MaterialTheme.typography.displayMedium,
                            color = RoutineeInkPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        val hintText = if (state.totalMonthlyBudget > 0) {
                            val left = (state.totalMonthlyBudget - state.spentThisMonth).coerceAtLeast(0.0)
                            "${CurrencyFormatter.format(left, state.currency)} left of ${CurrencyFormatter.format(state.totalMonthlyBudget, state.currency)}"
                        } else {
                            "Set a budget or add income to track pace"
                        }
                        Text(
                            text = hintText,
                            style = MaterialTheme.typography.bodySmall,
                            color = RoutineeInkMuted,
                            maxLines = 2
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    SpendDonutRing(usedPercent = usedPct)
                }
            }
        }
    }
}

@Composable
private fun CashflowSummaryHeroCard(
    state: RoutineeUiState,
    onIncomeClick: () -> Unit
) {
    val income = state.monthlyActiveIncome
    val remaining = (income - state.spentThisMonth).coerceAtLeast(0.0)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onIncomeClick),
        shape = RoundedCornerShape(24.dp),
        shadowElevation = 3.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(BudgetPurpleStart, BudgetPurpleEnd)))
                .padding(20.dp)
        ) {
            Text(
                text = "MONTHLY CASHFLOW",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = CurrencyFormatter.format(remaining, state.currency),
                style = MaterialTheme.typography.displayMedium,
                color = Color.White
            )
            Text(
                text = "Estimated remaining this month",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.8f)
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("INCOME", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
                    Text(
                        CurrencyFormatter.format(income, state.currency),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
                Column {
                    Text("SPENT", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
                    Text(
                        CurrencyFormatter.format(state.spentThisMonth, state.currency),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
                Column {
                    Text("SAVED", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
                    Text(
                        CurrencyFormatter.format(state.totalSavingsThisMonth, state.currency),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickStatColumn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    value: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = iconTint,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = RoutineeInkPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = RoutineeInkMuted
        )
    }
}

@Composable
fun ExpenseTransactionRow(
    expense: ExpenseEntity,
    currency: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CategoryIconBadge(
            categoryName = expense.categoryName,
            fallbackEmoji = expense.categoryEmoji,
            size = 44.dp,
            iconSize = 20.dp,
            cornerRadius = 14.dp
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = expense.note.ifBlank { expense.categoryName },
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = RoutineeInkPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "${expense.categoryName} · ${DateUtil.relativeDateLabel(expense.dateEpochDay)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = RoutineeInkMuted
                )
                if (expense.paymentMethod.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFF1F4F3)
                    ) {
                        Text(
                            text = expense.paymentMethod,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold),
                            color = RoutineeInkSecondary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "-${CurrencyFormatter.format(expense.amount, currency)}",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = RoutineeInkPrimary
        )
    }
}
