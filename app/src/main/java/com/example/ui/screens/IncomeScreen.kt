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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.IncomeEntity
import com.example.ui.RoutineeUiState
import com.example.ui.theme.IncomeIndigoEnd
import com.example.ui.theme.IncomeIndigoPrimary
import com.example.ui.theme.IncomeIndigoSoft
import com.example.ui.theme.IncomeIndigoStart
import com.example.ui.theme.RoutineeCanvas
import com.example.ui.theme.RoutineeCardBorder
import com.example.ui.theme.RoutineeCardWhite
import com.example.ui.theme.RoutineeFieldBg
import com.example.ui.theme.RoutineeInkMuted
import com.example.ui.theme.RoutineeInkPrimary
import com.example.ui.theme.RoutineeInkSecondary
import com.example.ui.theme.RoutineeTeal
import com.example.util.CurrencyFormatter
import com.example.util.DateUtil

@Composable
fun IncomeScreen(
    state: RoutineeUiState,
    onBack: () -> Unit,
    onAddIncome: (String, String, Double, Int, String, Long, Double) -> Unit,
    onUpdateIncome: (IncomeEntity) -> Unit,
    onToggleActive: (IncomeEntity) -> Unit,
    onDeleteIncome: (Long) -> Unit
) {
    var selectedTab by remember { mutableStateOf("MONTHLY") } // MONTHLY | ONE_TIME | HISTORY
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("All") }
    var showAddSheet by remember { mutableStateOf(false) }
    var editingIncome by remember { mutableStateOf<IncomeEntity?>(null) }

    val monthlyList = state.incomes.filter { it.type == "MONTHLY" }
    val oneTimeList = state.incomes.filter { it.type == "ONE_TIME" }

    val visibleList = remember(state.incomes, selectedTab, searchQuery, statusFilter) {
        val base = when (selectedTab) {
            "MONTHLY" -> monthlyList
            "ONE_TIME" -> oneTimeList
            else -> emptyList()
        }
        base.filter { inc ->
            val matchQuery = searchQuery.isBlank() || inc.name.contains(searchQuery.trim(), ignoreCase = true)
            val matchStatus = when (statusFilter) {
                "Active" -> inc.isActive
                "Paused" -> !inc.isActive
                else -> true
            }
            matchQuery && matchStatus
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RoutineeCanvas)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Bar: Back arrow + Centered "My incomes" + Circular Indigo "+" (Matches Screenshot 18)
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = RoutineeInkPrimary)
                }
                Text(
                    text = "My incomes",
                    style = MaterialTheme.typography.titleLarge,
                    color = RoutineeInkPrimary,
                    modifier = Modifier.align(Alignment.Center)
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable { showAddSheet = true }
                        .testTag("income_top_add"),
                    shape = CircleShape,
                    color = IncomeIndigoPrimary
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Add, contentDescription = "Add income", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }

        // Lavender-Indigo Hero Card with White Pill "+ Add" (Matches Screenshot 18)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                shadowElevation = 4.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(IncomeIndigoStart, IncomeIndigoEnd)))
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.08f),
                            radius = 90.dp.toPx(),
                            center = Offset(size.width - 10.dp.toPx(), size.height)
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Comes in every month",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = Color.White.copy(alpha = 0.9f)
                            )
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { showAddSheet = true }
                                    .testTag("income_header_add"),
                                shape = RoundedCornerShape(18.dp),
                                color = Color.White
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Outlined.Add, contentDescription = null, tint = RoutineeInkPrimary, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("Add", style = MaterialTheme.typography.labelLarge, color = RoutineeInkPrimary)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = CurrencyFormatter.format(state.monthlyActiveIncome, state.currency),
                            style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "${CurrencyFormatter.format(state.oneTimeIncomeLast12Months, state.currency)} one-time in the last 12 months",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        // Segmented Monthly / One-time Track (Matches Screenshot 18)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFEEF0F5)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IncomeSegmentedTab(
                        label = "Monthly",
                        count = monthlyList.size,
                        icon = Icons.Outlined.SwapHoriz,
                        selected = selectedTab == "MONTHLY",
                        onClick = { selectedTab = "MONTHLY" },
                        modifier = Modifier.weight(1f)
                    )
                    IncomeSegmentedTab(
                        label = "One-time",
                        count = oneTimeList.size,
                        icon = Icons.Outlined.Bolt,
                        selected = selectedTab == "ONE_TIME",
                        onClick = { selectedTab = "ONE_TIME" },
                        modifier = Modifier.weight(1f)
                    )
                    IncomeSegmentedTab(
                        label = "History",
                        count = state.incomeLogs.size,
                        icon = Icons.Outlined.History,
                        selected = selectedTab == "HISTORY",
                        onClick = { selectedTab = "HISTORY" },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // White Search Bar
        if (selectedTab != "HISTORY") {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(if (selectedTab == "MONTHLY") "Search monthly income" else "Search one-time income", color = RoutineeInkMuted) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = RoutineeInkMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = RoutineeCardWhite,
                        unfocusedContainerColor = RoutineeCardWhite,
                        focusedBorderColor = IncomeIndigoPrimary,
                        unfocusedBorderColor = RoutineeCardBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Filter Pills: Solid Black active "All" (Matches Screenshot 18)
        if (selectedTab == "MONTHLY") {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All", "Active", "Paused").forEach { filter ->
                        val active = statusFilter == filter
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { statusFilter = filter },
                            shape = RoundedCornerShape(20.dp),
                            color = if (active) RoutineeInkPrimary else RoutineeCardWhite,
                            border = if (active) null else BorderStroke(1.dp, RoutineeCardBorder)
                        ) {
                            Text(
                                text = filter,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) Color.White else RoutineeInkPrimary,
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }
        }

        if (selectedTab == "HISTORY") {
            if (state.incomeLogs.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = RoutineeCardWhite,
                        border = BorderStroke(1.dp, RoutineeCardBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 38.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(IncomeIndigoSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.History, contentDescription = null, tint = IncomeIndigoPrimary, modifier = Modifier.size(28.dp))
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text("No payday credits yet", style = MaterialTheme.typography.titleLarge, color = RoutineeInkPrimary)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Automatic payday credits and auto-save deductions appear here each month.",
                                style = MaterialTheme.typography.bodySmall,
                                color = RoutineeInkMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(state.incomeLogs, key = { it.id }) { log ->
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
                                    .background(IncomeIndigoSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = IncomeIndigoPrimary, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(log.incomeName, style = MaterialTheme.typography.titleMedium, color = RoutineeInkPrimary)
                                Text(
                                    text = DateUtil.relativeDateLabel(log.payDateEpochDay),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = RoutineeInkMuted
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "+${CurrencyFormatter.format(log.amount, state.currency)}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = RoutineeTeal
                                )
                                if (log.autoSavedAmount > 0.0) {
                                    Text(
                                        text = "Auto-saved ${CurrencyFormatter.format(log.autoSavedAmount, state.currency)}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                        color = IncomeIndigoPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else if (visibleList.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = RoutineeCardWhite,
                    border = BorderStroke(1.dp, RoutineeCardBorder),
                    shadowElevation = 1.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 38.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(IncomeIndigoSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.WorkOutline,
                                contentDescription = null,
                                tint = IncomeIndigoPrimary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (selectedTab == "MONTHLY") "No monthly income yet" else "No one-time income yet",
                            style = MaterialTheme.typography.titleLarge,
                            color = RoutineeInkPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Add your salary once. It's added every payday and your month starts that day.",
                            style = MaterialTheme.typography.bodySmall,
                            color = RoutineeInkMuted,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = { showAddSheet = true },
                            colors = ButtonDefaults.buttonColors(containerColor = IncomeIndigoPrimary),
                            shape = RoundedCornerShape(24.dp),
                            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 13.dp),
                            modifier = Modifier.testTag("income_empty_add")
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (selectedTab == "MONTHLY") "Add monthly income" else "Add one-time income",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        } else {
            items(visibleList, key = { it.id }) { income ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = RoutineeCardWhite,
                    border = BorderStroke(1.dp, RoutineeCardBorder),
                    shadowElevation = 1.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (income.isActive) IncomeIndigoSoft else RoutineeFieldBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when {
                                    income.name.contains("Salary", true) -> Icons.Outlined.WorkOutline
                                    income.name.contains("Free", true) -> Icons.Outlined.Computer
                                    income.name.contains("Rent", true) -> Icons.Outlined.Key
                                    else -> Icons.Outlined.Storefront
                                },
                                contentDescription = null,
                                tint = if (income.isActive) IncomeIndigoPrimary else RoutineeInkMuted,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = income.name,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (income.isActive) RoutineeInkPrimary else RoutineeInkMuted
                            )
                            Text(
                                text = if (income.type == "MONTHLY") {
                                    val autoTag = if (income.autoSavePercent > 0) " · Auto-save ${income.autoSavePercent.toInt()}%" else ""
                                    "Every ${DateUtil.ordinalDay(income.payDay)} · ${if (income.isActive) "Active" else "Paused"}$autoTag"
                                } else {
                                    "One-time · ${DateUtil.relativeDateLabel(income.dateEpochDay)}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = RoutineeInkMuted
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = CurrencyFormatter.format(income.amount, state.currency),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (income.isActive) RoutineeTeal else RoutineeInkMuted
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (income.type == "MONTHLY") {
                                    Switch(
                                        checked = income.isActive,
                                        onCheckedChange = { onToggleActive(income) },
                                        colors = SwitchDefaults.colors(checkedTrackColor = IncomeIndigoPrimary)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        editingIncome = income
                                        showAddSheet = true
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(Icons.Outlined.Edit, contentDescription = "Edit income", tint = RoutineeInkSecondary, modifier = Modifier.size(17.dp))
                                }
                                IconButton(
                                    onClick = { onDeleteIncome(income.id) },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete income", tint = RoutineeInkMuted, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        AddIncomeSheet(
            currency = state.currency,
            initialType = if (selectedTab == "ONE_TIME") "ONE_TIME" else "MONTHLY",
            existing = editingIncome,
            onDismiss = {
                editingIncome = null
                showAddSheet = false
            },
            onSave = { name, type, amount, payDay, startFrom, autoSavePct ->
                val target = editingIncome
                if (target == null) {
                    onAddIncome(name, type, amount, payDay, startFrom, DateUtil.todayEpochDay(), autoSavePct)
                } else {
                    onUpdateIncome(
                        target.copy(
                            name = name,
                            type = type,
                            amount = amount,
                            payDay = payDay,
                            startFrom = startFrom,
                            autoSavePercent = autoSavePct
                        )
                    )
                }
                editingIncome = null
                showAddSheet = false
            }
        )
    }
}

@Composable
private fun IncomeSegmentedTab(
    label: String,
    count: Int,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(13.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(13.dp),
        color = if (selected) RoutineeCardWhite else Color.Transparent,
        shadowElevation = if (selected) 2.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) IncomeIndigoPrimary else RoutineeInkMuted,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) IncomeIndigoPrimary else RoutineeInkMuted
            )
            Spacer(modifier = Modifier.width(6.dp))
            Surface(
                shape = CircleShape,
                color = if (selected) IncomeIndigoSoft else Color(0xFFE3E6EE)
            ) {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                    color = if (selected) IncomeIndigoPrimary else RoutineeInkMuted,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddIncomeSheet(
    currency: String,
    initialType: String,
    existing: IncomeEntity? = null,
    onDismiss: () -> Unit,
    onSave: (String, String, Double, Int, String, Double) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var type by remember(existing) { mutableStateOf(existing?.type ?: initialType) }
    var name by remember(existing) { mutableStateOf(existing?.name ?: "Salary") }
    var amountText by remember(existing) {
        mutableStateOf(
            if (existing != null) existing.amount.toLong().toString() else ""
        )
    }
    var payDay by remember(existing) { mutableIntStateOf(existing?.payDay ?: 30) }
    var startFrom by remember(existing) { mutableStateOf(existing?.startFrom ?: "THIS_MONTH") }
    var autoSaveText by remember(existing) {
        mutableStateOf(
            if (existing != null && existing.autoSavePercent > 0.0) existing.autoSavePercent.toInt().toString() else ""
        )
    }
    val presets = listOf(
        "Salary" to Icons.Outlined.WorkOutline,
        "Freelance" to Icons.Outlined.Computer,
        "Business" to Icons.Outlined.Storefront,
        "Rent" to Icons.Outlined.Key
    )

    val parsedAmt = amountText.toDoubleOrNull() ?: 0.0
    val parsedAutoSavePct = (autoSaveText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 100.0)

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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Sheet Header matching Screenshot 16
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
                            .background(IncomeIndigoSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.AccountBalanceWallet, contentDescription = null, tint = IncomeIndigoPrimary, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(if (existing == null) "Add Income" else "Edit Income", style = MaterialTheme.typography.headlineSmall, color = RoutineeInkPrimary)
                        Text("Monthly or one-time · save a part", style = MaterialTheme.typography.bodySmall, color = RoutineeInkMuted)
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(RoutineeFieldBg)
                ) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close", tint = RoutineeInkSecondary, modifier = Modifier.size(18.dp))
                }
            }

            // Segmented Toggle
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = RoutineeFieldBg
            ) {
                Row(modifier = Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("MONTHLY" to "Monthly income", "ONE_TIME" to "One-time").forEach { (key, lbl) ->
                        val sel = type == key
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { type = key },
                            shape = RoundedCornerShape(12.dp),
                            color = if (sel) RoutineeCardWhite else Color.Transparent,
                            shadowElevation = if (sel) 2.dp else 0.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (key == "MONTHLY") Icons.Outlined.SwapHoriz else Icons.Outlined.Bolt,
                                    contentDescription = null,
                                    tint = if (sel) IncomeIndigoPrimary else RoutineeInkMuted,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    lbl,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (sel) IncomeIndigoPrimary else RoutineeInkMuted
                                )
                            }
                        }
                    }
                }
            }

            // INCOME NAME + Presets + Soft Gray Input (Matches Screenshot 16)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("INCOME NAME", style = MaterialTheme.typography.labelSmall, color = RoutineeInkMuted)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.forEach { (preset, icon) ->
                        val active = name.equals(preset, ignoreCase = true)
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { name = preset },
                            shape = RoundedCornerShape(20.dp),
                            color = if (active) IncomeIndigoSoft else RoutineeCardWhite,
                            border = BorderStroke(1.dp, if (active) IncomeIndigoPrimary else RoutineeCardBorder)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(icon, contentDescription = null, tint = if (active) IncomeIndigoPrimary else RoutineeInkSecondary, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(preset, style = MaterialTheme.typography.labelLarge, color = if (active) IncomeIndigoPrimary else RoutineeInkPrimary)
                            }
                        }
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = RoutineeFieldBg,
                    border = BorderStroke(1.dp, RoutineeCardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(IncomeIndigoSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.WorkOutline, contentDescription = null, tint = IncomeIndigoPrimary, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        BasicTextField(
                            value = name,
                            onValueChange = { name = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.titleMedium.copy(color = RoutineeInkPrimary),
                            cursorBrush = SolidColor(IncomeIndigoPrimary),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Huge Centered Amount Entry (Matches Screenshot 16!)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (type == "MONTHLY") "EVERY MONTH" else "AMOUNT",
                    style = MaterialTheme.typography.labelSmall,
                    color = RoutineeInkMuted
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = currency,
                        style = MaterialTheme.typography.headlineLarge,
                        color = RoutineeInkMuted
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    BasicTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        textStyle = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 42.sp,
                            color = RoutineeInkPrimary,
                            textAlign = TextAlign.Center
                        ),
                        cursorBrush = SolidColor(IncomeIndigoPrimary),
                        decorationBox = { inner ->
                            Box(contentAlignment = Alignment.Center) {
                                if (amountText.isEmpty()) {
                                    Text(
                                        text = "0",
                                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 42.sp),
                                        color = Color(0xFFBFC8D4)
                                    )
                                }
                                inner()
                            }
                        },
                        modifier = Modifier
                            .width(170.dp)
                            .testTag("income_amount_input")
                    )
                }
            }

            if (type == "MONTHLY") {
                // Swipeable Pay Day Tray (Matches Screenshot 16)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("PAY DAY", style = MaterialTheme.typography.labelSmall, color = RoutineeInkMuted)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = RoutineeFieldBg
                    ) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            items((1..31).toList()) { day ->
                                val selected = day == payDay
                                val suffix = DateUtil.ordinalDay(day).removePrefix(day.toString())
                                Column(
                                    modifier = Modifier
                                        .size(width = 56.dp, height = 56.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (selected) IncomeIndigoPrimary else Color.Transparent)
                                        .clickable { payDay = day },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = day.toString(),
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (selected) Color.White else RoutineeInkPrimary
                                    )
                                    Text(
                                        text = suffix,
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                        color = if (selected) Color.White.copy(alpha = 0.85f) else RoutineeInkMuted
                                    )
                                }
                            }
                        }
                    }
                    Text(
                        text = "Swipe to pick · added on the ${DateUtil.ordinalDay(payDay)} every month (last day in shorter months)",
                        style = MaterialTheme.typography.bodySmall,
                        color = RoutineeInkMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // START FROM bordered card (Matches Screenshot 16)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFFAFBFD),
                    border = BorderStroke(1.dp, RoutineeCardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("START FROM", style = MaterialTheme.typography.labelSmall, color = RoutineeInkMuted)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            listOf(
                                Triple("THIS_MONTH", "This month", Icons.Outlined.CalendarToday),
                                Triple("NEXT_PAYDAY", "Next payday", Icons.Outlined.Schedule)
                            ).forEach { (key, lbl, icon) ->
                                val sel = startFrom == key
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { startFrom = key },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (sel) IncomeIndigoPrimary else RoutineeCardWhite,
                                    border = if (sel) null else BorderStroke(1.dp, RoutineeCardBorder)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 12.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(icon, contentDescription = null, tint = if (sel) Color.White else RoutineeInkSecondary, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(lbl, style = MaterialTheme.typography.labelLarge, color = if (sel) Color.White else RoutineeInkPrimary)
                                    }
                                }
                            }
                        }
                        Text(
                            text = if (startFrom == "THIS_MONTH") "This month's income is added right away." else "Starts automatically on your next payday.",
                            style = MaterialTheme.typography.bodySmall,
                            color = RoutineeInkMuted
                        )
                    }
                }

                // Auto-save every payday section
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFFAFBFD),
                    border = BorderStroke(1.dp, RoutineeCardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Savings, contentDescription = null, tint = RoutineeTeal, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("AUTO-SAVE EVERY PAYDAY", style = MaterialTheme.typography.labelSmall, color = RoutineeInkMuted)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("0" to "Off", "10" to "10%", "20" to "20%", "30" to "30%").forEach { (valStr, lbl) ->
                                val active = (valStr == "0" && parsedAutoSavePct == 0.0) || (valStr != "0" && autoSaveText == valStr)
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { autoSaveText = if (valStr == "0") "" else valStr },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (active) IncomeIndigoPrimary else RoutineeCardWhite,
                                    border = if (active) null else BorderStroke(1.dp, RoutineeCardBorder)
                                ) {
                                    Text(
                                        text = lbl,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (active) Color.White else RoutineeInkPrimary,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = autoSaveText,
                            onValueChange = { str ->
                                val clean = str.filter { it.isDigit() }
                                val num = clean.toIntOrNull()
                                autoSaveText = if (num != null && num > 100) "100" else clean
                            },
                            label = { Text("Custom % (0–100)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (parsedAutoSavePct > 0.0 && parsedAmt > 0.0) {
                            val autoAmt = parsedAmt * parsedAutoSavePct / 100.0
                            Text(
                                text = "${CurrencyFormatter.format(autoAmt, currency)} auto-saved to My Savings every payday",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = RoutineeTeal
                            )
                        }
                    }
                }
            }

            Button(
                onClick = { onSave(name.trim(), type, parsedAmt, payDay, startFrom, parsedAutoSavePct) },
                enabled = name.isNotBlank() && parsedAmt > 0.0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("income_save_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = IncomeIndigoPrimary,
                    disabledContainerColor = Color(0xFFA7A0EB),
                    disabledContentColor = Color.White.copy(alpha = 0.85f)
                )
            ) {
                Icon(Icons.Outlined.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when {
                        existing != null -> "Update Income"
                        type == "MONTHLY" -> "Add monthly income"
                        else -> "Add one-time income"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}
