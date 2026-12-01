package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.SavingsEntity
import com.example.ui.RoutineeDestination
import com.example.ui.RoutineeUiState
import com.example.ui.components.SavingsGrowthLineChart
import com.example.ui.theme.RoutineeAmber
import com.example.ui.theme.RoutineeAmberSoft
import com.example.ui.theme.RoutineeCanvas
import com.example.ui.theme.RoutineeCardBorder
import com.example.ui.theme.RoutineeCardWhite
import com.example.ui.theme.RoutineeFieldBg
import com.example.ui.theme.RoutineeInkMuted
import com.example.ui.theme.RoutineeInkPrimary
import com.example.ui.theme.RoutineeInkSecondary
import com.example.ui.theme.RoutineeTeal
import com.example.ui.theme.RoutineeTealBright
import com.example.ui.theme.RoutineeTealDark
import com.example.ui.theme.RoutineeTealSoft
import com.example.ui.theme.SavingsEmeraldEnd
import com.example.ui.theme.SavingsEmeraldStart
import com.example.ui.theme.SavingsNavyBanner
import com.example.ui.theme.SavingsNavyPill
import com.example.util.CurrencyFormatter
import com.example.util.DateUtil
import kotlin.math.roundToInt

@Composable
fun SavingsScreen(
    state: RoutineeUiState,
    onBack: () -> Unit,
    onNavigate: (RoutineeDestination) -> Unit,
    onAddSaving: (Double, String, Long, String) -> Unit,
    onUpdateSaving: (SavingsEntity) -> Unit,
    onDeleteSaving: (Long) -> Unit
) {
    var periodOption by remember { mutableStateOf("Last 30 days") }
    var periodMenuOpen by remember { mutableStateOf(false) }
    var chartRange by remember { mutableStateOf("1M") }
    var listFilter by remember { mutableStateOf("All") }
    var showAddSheet by remember { mutableStateOf(false) }
    var editingSaving by remember { mutableStateOf<SavingsEntity?>(null) }
    var infoDialogTopic by remember { mutableStateOf<Pair<String, String>?>(null) }

    val periodTotal = when (periodOption) {
        "All time" -> state.totalSavingsAllTime
        "This month" -> state.totalSavingsThisMonth
        else -> state.totalSavingsLast30Days
    }

    val filteredSavings = remember(state.savings, listFilter) {
        when (listFilter) {
            "Auto" -> state.savings.filter { it.type == "AUTO" }
            "Manual" -> state.savings.filter { it.type == "MANUAL" }
            else -> state.savings
        }
    }

    val growthPoints = remember(state.savings, chartRange) {
        val today = DateUtil.todayEpochDay()
        val daysBack = when (chartRange) {
            "7D" -> 6
            "1M" -> 29
            "3M" -> 89
            "6M" -> 179
            else -> 364
        }
        val bucketCount = 7
        val step = (daysBack / (bucketCount - 1)).coerceAtLeast(1)
        (0 until bucketCount).map { idx ->
            val day = if (idx == bucketCount - 1) today else (today - daysBack + idx * step)
            val cumulative = state.savings.filter { it.dateEpochDay <= day }.sumOf { it.amount }
            val label = if (idx == bucketCount - 1) "Today" else DateUtil.shortDayMonth(day)
            label to cumulative
        }
    }

    val savingsRatePct = if (state.monthlyActiveIncome > 0) {
        ((state.totalSavingsThisMonth / state.monthlyActiveIncome) * 100.0).roundToInt()
    } else null

    val formattedWithDec = CurrencyFormatter.format(periodTotal, state.currency, showDecimals = true)
    val dotIdx = formattedWithDec.lastIndexOf('.')
    val wholePart = if (dotIdx > 0) formattedWithDec.substring(0, dotIdx) else formattedWithDec
    val fracPart = if (dotIdx > 0) formattedWithDec.substring(dotIdx) else ".00"

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RoutineeCanvas)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Bar matching Screenshot 15: Back arrow + Centered "My Savings" + Circular Bright Teal "+"
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = RoutineeInkPrimary)
                }
                Text(
                    text = "My Savings",
                    style = MaterialTheme.typography.titleLarge,
                    color = RoutineeInkPrimary,
                    modifier = Modifier.align(Alignment.Center)
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(38.dp)
                        .clip(CircleShape)
                        .clickable { showAddSheet = true }
                        .testTag("savings_add_button"),
                    shape = CircleShape,
                    color = RoutineeTealBright
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Add, contentDescription = "Add saving", tint = Color.White, modifier = Modifier.size(21.dp))
                    }
                }
            }
        }

        // Deep Emerald Forest-Teal Hero Card (Matches Screenshot 15)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(SavingsEmeraldStart, SavingsEmeraldEnd)))
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Total saved", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
                        Box {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { periodMenuOpen = true },
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White.copy(alpha = 0.16f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(periodOption, style = MaterialTheme.typography.labelMedium, color = Color.White)
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                            DropdownMenu(expanded = periodMenuOpen, onDismissRequest = { periodMenuOpen = false }) {
                                listOf("Last 30 days", "This month", "All time").forEach { opt ->
                                    DropdownMenuItem(
                                        text = { Text(opt) },
                                        onClick = {
                                            periodOption = opt
                                            periodMenuOpen = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = wholePart,
                            style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White
                        )
                        Text(
                            text = fracPart,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = if (periodTotal <= 0.0) "No savings in this period" else "${state.savings.size} deposit(s) recorded",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }
            }
        }

        // Your Savings + Income > pill + 2 Side-by-Side Cards (Matches Screenshot 15)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                infoDialogTopic = "Your Savings" to "All manual deposits, goal transfers (when enabled), and automatic payday savings recorded locally on this device."
                            }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Your Savings", style = MaterialTheme.typography.titleLarge, color = RoutineeInkPrimary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.Outlined.Info, contentDescription = "Savings info", tint = RoutineeInkMuted, modifier = Modifier.size(16.dp))
                    }
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onNavigate(RoutineeDestination.INCOME) },
                        shape = RoundedCornerShape(18.dp),
                        color = RoutineeCardWhite,
                        border = BorderStroke(1.dp, RoutineeCardBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Income", style = MaterialTheme.typography.labelLarge, color = RoutineeInkPrimary)
                            Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = RoutineeInkPrimary, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SavingsSummaryTile(
                        icon = Icons.Outlined.AccountBalanceWallet,
                        iconTint = SavingsNavyPill,
                        circleBg = Color(0xFFE9EEFD),
                        label = "All-time",
                        value = CurrencyFormatter.format(state.totalSavingsAllTime, state.currency),
                        onInfoClick = {
                            infoDialogTopic = "All-time Savings" to "The cumulative total of every manual and auto-saved deposit across your entire local history."
                        },
                        modifier = Modifier.weight(1f)
                    )
                    SavingsSummaryTile(
                        icon = Icons.Outlined.CalendarToday,
                        iconTint = Color(0xFFD97706),
                        circleBg = RoutineeAmberSoft,
                        label = "This month",
                        value = CurrencyFormatter.format(state.totalSavingsThisMonth, state.currency),
                        onInfoClick = {
                            infoDialogTopic = "This Month's Savings" to "Sum of all deposits dated in ${DateUtil.currentMonthYearLabel()}, used to compute your monthly savings rate."
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Deep Midnight-Navy CTA Pill Banner (Matches Screenshot 15)
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .clickable { onNavigate(RoutineeDestination.INCOME) },
                shape = RoundedCornerShape(26.dp),
                color = SavingsNavyBanner
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 15.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = RoutineeAmber, modifier = Modifier.size(19.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (savingsRatePct != null) {
                                "You saved $savingsRatePct% of monthly income"
                            } else {
                                "Add income to see your rate"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Income", style = MaterialTheme.typography.labelLarge, color = RoutineeAmber)
                        Spacer(modifier = Modifier.width(2.dp))
                        Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = RoutineeAmber, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Growth Line Chart Card (Matches Screenshot 15)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = RoutineeCardWhite,
                border = BorderStroke(1.dp, RoutineeCardBorder),
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Growth", style = MaterialTheme.typography.titleLarge, color = RoutineeInkPrimary)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFFEEF1F7)
                        ) {
                            Row(
                                modifier = Modifier.padding(3.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                listOf("7D", "1M", "3M", "6M", "1Y").forEach { range ->
                                    val active = chartRange == range
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(11.dp))
                                            .clickable { chartRange = range },
                                        shape = RoundedCornerShape(11.dp),
                                        color = if (active) SavingsNavyPill else Color.Transparent
                                    ) {
                                        Text(
                                            text = range,
                                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.sp),
                                            color = if (active) Color.White else SavingsNavyPill,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (state.savings.isEmpty()) "Your savings growth shows here" else "Cumulative savings trend",
                        style = MaterialTheme.typography.bodySmall,
                        color = RoutineeInkMuted
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    SavingsGrowthLineChart(points = growthPoints, currency = state.currency)
                }
            }
        }

        // Savings Header + Segmented All | Auto | Manual Pill on Right (Matches Screenshot 15)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Savings", style = MaterialTheme.typography.titleLarge, color = RoutineeInkPrimary)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFEEF1F7)
                ) {
                    Row(modifier = Modifier.padding(3.dp)) {
                        listOf("All", "Auto", "Manual").forEach { f ->
                            val active = listFilter == f
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(13.dp))
                                    .clickable { listFilter = f },
                                shape = RoundedCornerShape(13.dp),
                                color = if (active) RoutineeCardWhite else Color.Transparent,
                                shadowElevation = if (active) 1.dp else 0.dp
                            ) {
                                Text(
                                    text = f,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) RoutineeInkPrimary else RoutineeInkMuted,
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (filteredSavings.isEmpty()) {
            // Layered Navy + Gold Rupee Coin Emblem (Matches Screenshot 15!)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(modifier = Modifier.size(84.dp), contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .offset(x = (-14).dp, y = 12.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFEEAB8))
                        )
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .offset(x = 12.dp, y = 6.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF6C244))
                        )
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .offset(x = (-2).dp, y = (-8).dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .padding(3.dp)
                                .clip(CircleShape)
                                .background(SavingsNavyPill),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(state.currency, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tap + above to record a deposit",
                        style = MaterialTheme.typography.bodySmall,
                        color = RoutineeInkMuted
                    )
                }
            }
        } else {
            items(filteredSavings, key = { it.id }) { saving ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = RoutineeCardWhite,
                    border = BorderStroke(1.dp, RoutineeCardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(RoutineeTealSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Savings, contentDescription = null, tint = RoutineeTeal, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = saving.note.ifBlank { if (saving.type == "AUTO") "Auto Savings" else "Manual Deposit" },
                                style = MaterialTheme.typography.titleSmall,
                                color = RoutineeInkPrimary
                            )
                            Text(
                                text = "${saving.type.lowercase().replaceFirstChar { it.uppercase() }} · ${DateUtil.relativeDateLabel(saving.dateEpochDay)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = RoutineeInkMuted
                            )
                        }
                        Text(
                            text = "+${CurrencyFormatter.format(saving.amount, state.currency)}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = RoutineeTeal
                        )
                        IconButton(
                            onClick = {
                                editingSaving = saving
                                showAddSheet = true
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Outlined.Edit, contentDescription = "Edit saving", tint = RoutineeInkSecondary, modifier = Modifier.size(17.dp))
                        }
                        IconButton(onClick = { onDeleteSaving(saving.id) }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete saving", tint = RoutineeInkMuted, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        AddSavingsSheet(
            currency = state.currency,
            existing = editingSaving,
            onDismiss = {
                editingSaving = null
                showAddSheet = false
            },
            onSave = { amt, type, note ->
                val target = editingSaving
                if (target == null) {
                    onAddSaving(amt, type, DateUtil.todayEpochDay(), note)
                } else {
                    onUpdateSaving(target.copy(amount = amt, type = type, note = note))
                }
                editingSaving = null
                showAddSheet = false
            }
        )
    }

    infoDialogTopic?.let { (title, message) ->
        AlertDialog(
            onDismissRequest = { infoDialogTopic = null },
            title = { Text(title) },
            text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(onClick = { infoDialogTopic = null }) {
                    Text("Got it", color = RoutineeTeal)
                }
            }
        )
    }
}

@Composable
private fun SavingsSummaryTile(
    icon: ImageVector,
    iconTint: Color,
    circleBg: Color,
    label: String,
    value: String,
    onInfoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onInfoClick),
        shape = RoundedCornerShape(20.dp),
        color = RoutineeCardWhite,
        border = BorderStroke(1.dp, RoutineeCardBorder),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(circleBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(label, style = MaterialTheme.typography.bodyMedium, color = RoutineeInkMuted)
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.Outlined.Info, contentDescription = "$label info", tint = Color(0xFFB8C2CC), modifier = Modifier.size(13.dp))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = RoutineeInkPrimary)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddSavingsSheet(
    currency: String,
    existing: SavingsEntity? = null,
    onDismiss: () -> Unit,
    onSave: (Double, String, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var amountText by remember(existing) {
        mutableStateOf(if (existing != null) existing.amount.toLong().toString() else "")
    }
    var type by remember(existing) { mutableStateOf(existing?.type ?: "MANUAL") }
    var note by remember(existing) { mutableStateOf(existing?.note ?: "") }
    val amt = amountText.toDoubleOrNull() ?: 0.0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = RoutineeCardWhite,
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
                Text(if (existing == null) "Add to Savings" else "Edit Savings Deposit", style = MaterialTheme.typography.headlineSmall, color = RoutineeInkPrimary)
                IconButton(onClick = onDismiss) { Icon(Icons.Outlined.Close, contentDescription = "Close") }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("MANUAL" to "Manual", "AUTO" to "Auto Transfer").forEach { (key, label) ->
                    val sel = type == key
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { type = key },
                        shape = RoundedCornerShape(14.dp),
                        color = if (sel) RoutineeTealSoft else RoutineeFieldBg,
                        border = if (sel) BorderStroke(1.dp, RoutineeTeal) else null
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (sel) RoutineeTealDark else RoutineeInkPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Amount ($currency)") },
                prefix = { Text("$currency ") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (e.g. Emergency fund, SIP)") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { onSave(amt, type, note) },
                enabled = amt > 0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RoutineeTeal)
            ) {
                Text(if (existing == null) "Save Deposit" else "Update Deposit", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}
