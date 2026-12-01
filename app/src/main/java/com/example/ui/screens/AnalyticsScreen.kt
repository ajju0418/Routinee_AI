package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.PieChartOutline
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.RoutineeUiState
import com.example.ui.components.CategoryIconBadge
import com.example.ui.components.InteractiveCategoryDonutChart
import com.example.ui.components.MonthlyTrendBarChart
import com.example.ui.theme.AnalyticsBg
import com.example.ui.theme.AnalyticsBorder
import com.example.ui.theme.AnalyticsHeroEnd
import com.example.ui.theme.AnalyticsHeroStart
import com.example.ui.theme.AnalyticsPurpleText
import com.example.ui.theme.AnalyticsSurface
import com.example.ui.theme.AnalyticsSurfaceElevated
import com.example.ui.theme.AnalyticsTextPrimary
import com.example.ui.theme.AnalyticsTextSecondary
import com.example.ui.theme.ChartSliceColors
import com.example.util.CurrencyFormatter
import com.example.util.DateUtil
import kotlin.math.roundToInt

private data class AnalyticsTabItem(
    val key: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun AnalyticsScreen(
    state: RoutineeUiState,
    onBack: () -> Unit,
    onShiftMonth: (Int) -> Unit,
    onRefresh: () -> Unit,
    onManageAccounts: () -> Unit = {}
) {
    var selectedTab by remember { mutableStateOf("Overview") }
    var selectedSliceIdx by remember(state.analyticsYear, state.analyticsMonth) { mutableStateOf<Int?>(null) }

    val spent = state.spentInMonth(state.analyticsYear, state.analyticsMonth)
    val income = state.incomeInMonth(state.analyticsYear, state.analyticsMonth)
    val saved = state.savedInMonth(state.analyticsYear, state.analyticsMonth)
    val breakdown = remember(state.expenses, state.analyticsYear, state.analyticsMonth) {
        state.categoryBreakdownFor(state.analyticsYear, state.analyticsMonth)
    }
    val methodBreakdown = remember(state.expenses, state.analyticsYear, state.analyticsMonth) {
        state.paymentMethodBreakdownFor(state.analyticsYear, state.analyticsMonth)
    }
    val accountBreakdown = remember(state.expenses, state.accounts, state.analyticsYear, state.analyticsMonth) {
        state.accountBreakdownFor(state.analyticsYear, state.analyticsMonth)
    }
    val taggedRatio = remember(state.expenses, state.analyticsYear, state.analyticsMonth) {
        state.taggedExpenseRatioFor(state.analyticsYear, state.analyticsMonth)
    }
    val trends = remember(state.expenses, state.incomes, state.savings, state.analyticsYear, state.analyticsMonth) {
        state.last6MonthsTrend()
    }

    val tabs = remember {
        listOf(
            AnalyticsTabItem("Overview", "Overview", Icons.Filled.GridView),
            AnalyticsTabItem("Money", "Money", Icons.Outlined.SwapVert),
            AnalyticsTabItem("Spending", "Spending", Icons.Outlined.PieChartOutline),
            AnalyticsTabItem("Accounts", "Accounts", Icons.Outlined.AccountBalance),
            AnalyticsTabItem("Trends", "Trends", Icons.Outlined.CalendarMonth)
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(AnalyticsBg)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Dark Header matching Screenshot 7
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onBack)
                            .testTag("analytics_back_button"),
                        shape = CircleShape,
                        color = AnalyticsSurface,
                        border = BorderStroke(1.dp, AnalyticsBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.ChevronLeft,
                                contentDescription = stringResource(R.string.cd_back),
                                tint = AnalyticsTextPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "${state.settings.name}'s insights",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = AnalyticsPurpleText
                        )
                        Text(
                            text = "Analytics",
                            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
                            color = AnalyticsTextPrimary
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onRefresh)
                        .testTag("analytics_refresh_button"),
                    shape = CircleShape,
                    color = AnalyticsSurface,
                    border = BorderStroke(1.dp, AnalyticsBorder)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = "Refresh",
                            tint = AnalyticsTextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Horizontal Tabs (Crisp Vector Icons, All Unlocked)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.forEach { tab ->
                    val active = selectedTab == tab.key
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .clickable { selectedTab = tab.key },
                        shape = RoundedCornerShape(24.dp),
                        color = if (active) Color.White else AnalyticsSurface,
                        border = if (active) null else BorderStroke(1.dp, AnalyticsBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 15.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = null,
                                tint = if (active) AnalyticsBg else AnalyticsTextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = if (active) AnalyticsBg else AnalyticsTextSecondary
                            )
                        }
                    }
                }
            }
        }

        // Month Navigator matching Screenshot 7
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = AnalyticsSurface,
                border = BorderStroke(1.dp, AnalyticsBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onShiftMonth(-1) },
                        shape = RoundedCornerShape(12.dp),
                        color = AnalyticsSurfaceElevated
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.ChevronLeft,
                                contentDescription = "Previous month",
                                tint = AnalyticsTextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = DateUtil.monthYearLabel(state.analyticsYear, state.analyticsMonth),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = AnalyticsTextPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = DateUtil.monthRangeLabel(state.analyticsYear, state.analyticsMonth),
                            style = MaterialTheme.typography.bodySmall,
                            color = AnalyticsTextSecondary
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onShiftMonth(1) },
                        shape = RoundedCornerShape(12.dp),
                        color = AnalyticsSurfaceElevated
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.ChevronRight,
                                contentDescription = "Next month",
                                tint = AnalyticsTextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // Indigo-to-Violet Hero Card with Subtle Circular Ornaments (Screenshot 7)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                shadowElevation = 6.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(AnalyticsHeroStart, AnalyticsHeroEnd)))
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.08f),
                            radius = size.width * 0.34f,
                            center = Offset(size.width * 0.92f, size.height * 0.12f)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.05f),
                            radius = size.width * 0.25f,
                            center = Offset(size.width * 0.12f, size.height * 0.95f)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "SPENT THIS MONTH",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                            color = Color.White.copy(alpha = 0.72f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = CurrencyFormatter.format(spent, state.currency),
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontSize = 36.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = DateUtil.monthYearLabel(state.analyticsYear, state.analyticsMonth),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.75f)
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            AnalyticsHeroStat("Income", CurrencyFormatter.format(income, state.currency), Color(0xFF818CF8))
                            AnalyticsHeroStat("Spent", CurrencyFormatter.format(spent, state.currency), Color(0xFFFB7185))
                            AnalyticsHeroStat("Saved", CurrencyFormatter.format(saved, state.currency), Color(0xFF34D399))
                        }
                    }
                }
            }
        }

        // Unlocked Interactive Donut Breakdown
        if (selectedTab == "Overview" || selectedTab == "Spending") {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = AnalyticsSurface,
                    border = BorderStroke(1.dp, AnalyticsBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("This month", style = MaterialTheme.typography.titleLarge, color = AnalyticsTextPrimary)
                                Text("Tap a slice for details", style = MaterialTheme.typography.bodySmall, color = AnalyticsTextSecondary)
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        InteractiveCategoryDonutChart(
                            slices = breakdown,
                            selectedIndex = selectedSliceIdx,
                            currency = state.currency,
                            onSliceSelected = { selectedSliceIdx = it }
                        )

                        if (breakdown.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(18.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                breakdown.forEachIndexed { idx, cat ->
                                    val color = ChartSliceColors[idx % ChartSliceColors.size]
                                    val highlighted = selectedSliceIdx == idx
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (highlighted) AnalyticsSurfaceElevated else Color.Transparent)
                                            .clickable { selectedSliceIdx = if (highlighted) null else idx }
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(9.dp)
                                                .clip(CircleShape)
                                                .background(color)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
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
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                            color = AnalyticsTextPrimary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "${cat.percentage.roundToInt()}%",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = AnalyticsTextSecondary
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = CurrencyFormatter.format(cat.amount, state.currency),
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = AnalyticsTextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Unlocked 6-Month Trends Chart
        if (selectedTab == "Overview" || selectedTab == "Trends") {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = AnalyticsSurface,
                    border = BorderStroke(1.dp, AnalyticsBorder)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("6-Month Trends", style = MaterialTheme.typography.titleLarge, color = AnalyticsTextPrimary)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("● Income", style = MaterialTheme.typography.bodySmall, color = Color(0xFF34D399))
                                Text("● Spent", style = MaterialTheme.typography.bodySmall, color = Color(0xFF818CF8))
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        MonthlyTrendBarChart(points = trends)
                    }
                }
            }
        }

        // Unlocked Money & Habits Pulse
        if (selectedTab == "Money" || selectedTab == "Overview") {
            item {
                val netCashflow = income - spent
                val savingsRate = if (income > 0) ((saved / income) * 100.0).roundToInt() else 0
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = AnalyticsSurface,
                    border = BorderStroke(1.dp, AnalyticsBorder)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Money & Habits Pulse", style = MaterialTheme.typography.titleLarge, color = AnalyticsTextPrimary)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Net Cashflow", style = MaterialTheme.typography.bodySmall, color = AnalyticsTextSecondary)
                                Text(
                                    CurrencyFormatter.format(netCashflow, state.currency),
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = if (netCashflow >= 0) Color(0xFF34D399) else Color(0xFFFB7185)
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Savings Rate", style = MaterialTheme.typography.bodySmall, color = AnalyticsTextSecondary)
                                Text(
                                    "$savingsRate%",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = AnalyticsPurpleText
                                )
                            }
                        }
                        HorizontalDivider(color = AnalyticsBorder)
                        val doneTasks = state.tasks.count { it.isCompleted }
                        val bestStreak = state.habitsWithStats.maxOfOrNull { it.bestStreak } ?: 0
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Tasks completed: $doneTasks / ${state.tasks.size}",
                                style = MaterialTheme.typography.bodySmall,
                                color = AnalyticsTextSecondary
                            )
                            Text(
                                "Best habit streak: ${bestStreak}d",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color(0xFFFBBF24)
                            )
                        }
                    }
                }
            }
        }

        // Top Spending Insight
        if (selectedTab == "Spending" && breakdown.isNotEmpty()) {
            item {
                val top = breakdown.first()
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = AnalyticsSurface,
                    border = BorderStroke(1.dp, AnalyticsBorder)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Top Spending Insight", style = MaterialTheme.typography.titleLarge, color = AnalyticsTextPrimary)
                        Text(
                            text = "${top.categoryName} accounts for ${top.percentage.roundToInt()}% (${CurrencyFormatter.format(top.amount, state.currency)}) across ${top.count} transaction(s).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AnalyticsTextSecondary
                        )
                        LinearProgressIndicator(
                            progress = { (top.percentage / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape),
                            color = AnalyticsPurpleText,
                            trackColor = AnalyticsSurfaceElevated,
                            strokeCap = StrokeCap.Round
                        )
                    }
                }
            }
        }

        // Dedicated Accounts & Payment Method Tab
        if (selectedTab == "Accounts") {
            item {
                val billsPaid = state.cardBillsPaidInMonth(state.analyticsYear, state.analyticsMonth)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = AnalyticsSurface,
                    border = BorderStroke(1.dp, AnalyticsBorder)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Cash vs Credit Cards", style = MaterialTheme.typography.titleLarge, color = AnalyticsTextPrimary)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("Bank Cash", style = MaterialTheme.typography.bodySmall, color = AnalyticsTextSecondary)
                                Text(CurrencyFormatter.format(state.totalAccountsNetBalance, state.currency), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFF34D399))
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Cards Due", style = MaterialTheme.typography.bodySmall, color = AnalyticsTextSecondary)
                                Text(CurrencyFormatter.format(state.totalCreditCardDue, state.currency), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFFFB7185))
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Net Free Cash", style = MaterialTheme.typography.bodySmall, color = AnalyticsTextSecondary)
                                Text(CurrencyFormatter.format(state.netFreeCash, state.currency), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = AnalyticsPurpleText)
                            }
                        }
                        if (billsPaid > 0.0) {
                            HorizontalDivider(color = AnalyticsBorder)
                            Text(
                                text = "Card bills paid this month: ${CurrencyFormatter.format(billsPaid, state.currency)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = AnalyticsTextSecondary
                            )
                        }
                        if (state.creditCardAccounts.isNotEmpty()) {
                            HorizontalDivider(color = AnalyticsBorder)
                            state.creditCardAccounts.forEach { card ->
                                val ratio = state.creditCardUtilizationRatio(card)
                                val pct = (ratio * 100f).roundToInt()
                                val due = state.creditCardTotalDue(card).coerceAtLeast(0.0)
                                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${card.name} (${pct}% used)", style = MaterialTheme.typography.bodySmall, color = AnalyticsTextPrimary)
                                        Text(
                                            "${CurrencyFormatter.format(due, state.currency)} / ${CurrencyFormatter.format(card.creditLimit, state.currency)}",
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                            color = AnalyticsTextSecondary
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { ratio },
                                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                                        color = if (pct >= 70) Color(0xFFFB7185) else if (pct >= 30) Color(0xFFFBBF24) else Color(0xFF34D399),
                                        trackColor = AnalyticsSurfaceElevated,
                                        strokeCap = StrokeCap.Round
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                val taggedPct = (taggedRatio * 100f).roundToInt()
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = AnalyticsSurface,
                    border = BorderStroke(1.dp, AnalyticsBorder)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Account Tagging", style = MaterialTheme.typography.titleLarge, color = AnalyticsTextPrimary)
                                Text("$taggedPct% of transactions tagged this month", style = MaterialTheme.typography.bodySmall, color = AnalyticsTextSecondary)
                            }
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(onClick = onManageAccounts),
                                shape = RoundedCornerShape(14.dp),
                                color = AnalyticsSurfaceElevated,
                                border = BorderStroke(1.dp, AnalyticsBorder)
                            ) {
                                Text(
                                    text = "Manage",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AnalyticsPurpleText,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                        LinearProgressIndicator(
                            progress = { taggedRatio.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(CircleShape),
                            color = Color(0xFF34D399),
                            trackColor = AnalyticsSurfaceElevated,
                            strokeCap = StrokeCap.Round
                        )
                    }
                }
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = AnalyticsSurface,
                    border = BorderStroke(1.dp, AnalyticsBorder)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("By Payment Method", style = MaterialTheme.typography.titleLarge, color = AnalyticsTextPrimary)
                        if (methodBreakdown.isEmpty()) {
                            Text("No expenses logged for this month yet.", style = MaterialTheme.typography.bodySmall, color = AnalyticsTextSecondary)
                        } else {
                            methodBreakdown.forEachIndexed { idx, item ->
                                val barColor = ChartSliceColors[idx % ChartSliceColors.size]
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("${item.accountName} (${item.count})", style = MaterialTheme.typography.bodyMedium, color = AnalyticsTextPrimary)
                                        Text(
                                            "${CurrencyFormatter.format(item.amount, state.currency)} · ${item.percentage.roundToInt()}%",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = AnalyticsTextPrimary
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { (item.percentage / 100f).coerceIn(0f, 1f) },
                                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                                        color = barColor,
                                        trackColor = AnalyticsSurfaceElevated,
                                        strokeCap = StrokeCap.Round
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = AnalyticsSurface,
                    border = BorderStroke(1.dp, AnalyticsBorder)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("By Account / Card", style = MaterialTheme.typography.titleLarge, color = AnalyticsTextPrimary)
                        if (accountBreakdown.isEmpty()) {
                            Text(
                                "Link your Bank Accounts, Cards, or UPI handles when adding expenses to see per-account analytics.",
                                style = MaterialTheme.typography.bodySmall,
                                color = AnalyticsTextSecondary
                            )
                        } else {
                            accountBreakdown.forEachIndexed { idx, item ->
                                val barColor = ChartSliceColors[(idx + 2) % ChartSliceColors.size]
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("${item.accountName} (${item.count})", style = MaterialTheme.typography.bodyMedium, color = AnalyticsTextPrimary)
                                        Text(
                                            CurrencyFormatter.format(item.amount, state.currency),
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = AnalyticsTextPrimary
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { (item.percentage / 100f).coerceIn(0f, 1f) },
                                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                                        color = barColor,
                                        trackColor = AnalyticsSurfaceElevated,
                                        strokeCap = StrokeCap.Round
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

@Composable
private fun AnalyticsHeroStat(label: String, value: String, dotColor: Color) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.78f))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
    }
}
