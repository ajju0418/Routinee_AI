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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.BudgetEntity
import com.example.data.local.DefaultCategories
import com.example.ui.RoutineeDestination
import com.example.ui.RoutineeUiState
import com.example.ui.components.CategoryIconBadge
import com.example.ui.components.CategoryVisuals
import com.example.ui.theme.BudgetPurpleEnd
import com.example.ui.theme.BudgetPurpleMid
import com.example.ui.theme.BudgetPurpleStart
import com.example.ui.theme.RoutineeAmber
import com.example.ui.theme.RoutineeBlue
import com.example.ui.theme.RoutineeCanvas
import com.example.ui.theme.RoutineeCardBorder
import com.example.ui.theme.RoutineeCardWhite
import com.example.ui.theme.RoutineeCoralOrange
import com.example.ui.theme.RoutineeCoralPink
import com.example.ui.theme.RoutineeDivider
import com.example.ui.theme.RoutineeFieldBg
import com.example.ui.theme.RoutineeInkMuted
import com.example.ui.theme.RoutineeInkPrimary
import com.example.ui.theme.RoutineeInkSecondary
import com.example.ui.theme.RoutineeMintBright
import com.example.ui.theme.RoutineeRed
import com.example.ui.theme.RoutineeTeal
import com.example.ui.theme.RoutineeTealDark
import com.example.ui.theme.RoutineeTealSoft
import com.example.util.CurrencyFormatter
import kotlin.math.roundToInt

@Composable
fun BudgetScreen(
    state: RoutineeUiState,
    onOpenDrawer: () -> Unit,
    onNavigate: (RoutineeDestination) -> Unit,
    onSaveQuickSetup: (List<Triple<String, String, Double>>) -> Unit,
    onUpsertSingleBudget: (String, String, Double) -> Unit,
    onDeleteBudget: (Long) -> Unit
) {
    var showQuickSetup by remember { mutableStateOf(false) }
    var showSingleBudgetDialog by remember { mutableStateOf(false) }
    var editingBudget by remember { mutableStateOf<BudgetEntity?>(null) }

    val totalBudget = state.totalMonthlyBudget
    val totalSpent = state.spentThisMonth
    val left = (totalBudget - totalSpent).coerceAtLeast(0.0)
    val usedPct = if (totalBudget > 0) ((totalSpent / totalBudget) * 100.0).toFloat() else 0f

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RoutineeCanvas)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Deep Royal Purple Monthly Budget Hero Card (Matches Screenshot 12)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(BudgetPurpleStart, BudgetPurpleMid, BudgetPurpleEnd)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.8f),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "MONTHLY BUDGET",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.82f)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = CurrencyFormatter.format(totalBudget, state.currency),
                                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White
                            )
                        }
                        // Rounded-square action buttons (Matches Screenshot 12)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { showQuickSetup = true }
                                    .testTag("budget_header_quick_setup"),
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Bolt,
                                        contentDescription = "Quick Setup",
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Surface(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        editingBudget = null
                                        showSingleBudgetDialog = true
                                    }
                                    .testTag("budget_header_add"),
                                shape = RoundedCornerShape(12.dp),
                                color = RoutineeCoralPink
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Add,
                                        contentDescription = "Add budget",
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${usedPct.roundToInt()}% used",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Text(
                            text = "${CurrencyFormatter.format(left, state.currency)} left",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    Spacer(modifier = Modifier.height(7.dp))
                    LinearProgressIndicator(
                        progress = { (usedPct / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(CircleShape),
                        color = if (usedPct > 100f) RoutineeCoralPink else RoutineeMintBright,
                        trackColor = Color.White.copy(alpha = 0.2f),
                        strokeCap = StrokeCap.Round
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    // Translucent inner 3-column metrics box with vertical dividers (Matches Screenshot 12!)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.11f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            BudgetHeaderMetric(
                                value = state.budgets.size.toString(),
                                label = "BUDGETS",
                                valueColor = RoutineeBlue,
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(28.dp)
                                    .background(Color.White.copy(alpha = 0.16f))
                            )
                            BudgetHeaderMetric(
                                value = CurrencyFormatter.format(totalSpent, state.currency),
                                label = "SPENT",
                                valueColor = RoutineeCoralOrange,
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(28.dp)
                                    .background(Color.White.copy(alpha = 0.16f))
                            )
                            BudgetHeaderMetric(
                                value = CurrencyFormatter.format(left, state.currency),
                                label = "LEFT",
                                valueColor = RoutineeMintBright,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        if (state.budgets.isEmpty()) {
            // Open canvas empty state matching Screenshot 12
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 56.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(RoutineeTealSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AccountBalanceWallet,
                            contentDescription = null,
                            tint = RoutineeTeal,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "No budgets yet",
                        style = MaterialTheme.typography.headlineSmall,
                        color = RoutineeInkPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Create a budget to track spending by category.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = RoutineeInkMuted,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = { showQuickSetup = true },
                        colors = ButtonDefaults.buttonColors(containerColor = RoutineeTealDark),
                        shape = RoundedCornerShape(18.dp),
                        contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                        modifier = Modifier.testTag("budget_empty_quick_setup")
                    ) {
                        Icon(Icons.Outlined.Bolt, contentDescription = null, modifier = Modifier.size(19.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Quick Setup", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    TextButton(
                        onClick = {
                            editingBudget = null
                            showSingleBudgetDialog = true
                        },
                        modifier = Modifier.testTag("budget_create_one_link")
                    ) {
                        Text("or create one budget", color = RoutineeTeal, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        } else {
            items(state.budgets, key = { it.id }) { budget ->
                val spent = state.spentForCategoryThisMonth(budget.categoryName)
                val ratio = if (budget.monthlyLimit > 0) (spent / budget.monthlyLimit).toFloat() else 0f
                val remaining = budget.monthlyLimit - spent
                val progressColor = when {
                    ratio > 1f -> RoutineeRed
                    ratio > 0.8f -> RoutineeAmber
                    else -> RoutineeTeal
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable {
                            editingBudget = budget
                            showSingleBudgetDialog = true
                        },
                    shape = RoundedCornerShape(20.dp),
                    color = RoutineeCardWhite,
                    border = BorderStroke(1.dp, RoutineeCardBorder),
                    shadowElevation = 2.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CategoryIconBadge(
                                    categoryName = budget.categoryName,
                                    fallbackEmoji = budget.categoryEmoji,
                                    size = 42.dp,
                                    iconSize = 20.dp,
                                    cornerRadius = 12.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = budget.categoryName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = RoutineeInkPrimary
                                    )
                                    Text(
                                        text = "${CurrencyFormatter.format(spent, state.currency)} of ${CurrencyFormatter.format(budget.monthlyLimit, state.currency)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = RoutineeInkMuted
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = if (remaining >= 0) "${CurrencyFormatter.format(remaining, state.currency)} left"
                                    else "${CurrencyFormatter.format(-remaining, state.currency)} over",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (remaining >= 0) RoutineeTeal else RoutineeRed
                                )
                                IconButton(
                                    onClick = { onDeleteBudget(budget.id) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = "Delete budget",
                                        tint = RoutineeInkMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { ratio.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(CircleShape),
                            color = progressColor,
                            trackColor = Color(0xFFEDF1EF),
                            strokeCap = StrokeCap.Round
                        )
                    }
                }
            }
        }
    }

    if (showQuickSetup) {
        QuickSetupBudgetsSheet(
            state = state,
            onDismiss = { showQuickSetup = false },
            onAddIncomeClick = {
                showQuickSetup = false
                onNavigate(RoutineeDestination.INCOME)
            },
            onSaveAll = { entries ->
                onSaveQuickSetup(entries)
                showQuickSetup = false
            }
        )
    }

    if (showSingleBudgetDialog) {
        AddOrEditBudgetSheet(
            existing = editingBudget,
            state = state,
            onDismiss = { showSingleBudgetDialog = false },
            onSave = { cat, emoji, amt ->
                onUpsertSingleBudget(cat, emoji, amt)
                showSingleBudgetDialog = false
            }
        )
    }
}

@Composable
private fun BudgetHeaderMetric(
    value: String,
    label: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = valueColor
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = Color.White.copy(alpha = 0.72f)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickSetupBudgetsSheet(
    state: RoutineeUiState,
    onDismiss: () -> Unit,
    onAddIncomeClick: () -> Unit,
    onSaveAll: (List<Triple<String, String, Double>>) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val setupCategories = remember(state.categories, state.budgets) {
        val list = mutableListOf<Pair<String, String>>()
        DefaultCategories.quickSetupDefaults.forEach { list += it }
        state.categories.forEach { c ->
            if (list.none { it.first.equals(c.name, ignoreCase = true) } && c.name != "More") {
                list += c.name to c.emoji
            }
        }
        state.budgets.forEach { b ->
            if (list.none { it.first.equals(b.categoryName, ignoreCase = true) }) {
                list += b.categoryName to b.categoryEmoji
            }
        }
        list
    }

    val inputs = remember {
        mutableStateMapOf<String, String>().apply {
            setupCategories.forEach { (name, _) ->
                val existing = state.budgets.firstOrNull { it.categoryName.equals(name, ignoreCase = true) }
                put(name, existing?.monthlyLimit?.toLong()?.toString() ?: "")
            }
        }
    }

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Sheet Header matching Screenshot 14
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
                        Icon(Icons.Outlined.Bolt, contentDescription = null, tint = RoutineeTeal, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Quick Setup", style = MaterialTheme.typography.headlineSmall, color = RoutineeInkPrimary)
                        Text(
                            "Fill amounts · one tap saves all",
                            style = MaterialTheme.typography.bodySmall,
                            color = RoutineeInkMuted
                        )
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

            // Soft gray-blue income prompt banner (Matches Screenshot 14)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onAddIncomeClick),
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFF3F6F9),
                border = BorderStroke(1.dp, Color(0xFFE5EAF0))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Outlined.AccountBalanceWallet, contentDescription = null, tint = RoutineeTeal, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (state.monthlyActiveIncome > 0) {
                                "Monthly income: ${CurrencyFormatter.format(state.monthlyActiveIncome, state.currency)}"
                            } else {
                                "Add income to see how much you can budget"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = RoutineeInkSecondary
                        )
                    }
                    Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = RoutineeInkMuted, modifier = Modifier.size(18.dp))
                }
            }

            // Grouped white card holding category rows (Matches Screenshot 14)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFFFAFBFD),
                border = BorderStroke(1.dp, RoutineeCardBorder)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    setupCategories.forEachIndexed { idx, (catName, emoji) ->
                        val value = inputs[catName] ?: ""
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CategoryIconBadge(
                                categoryName = catName,
                                fallbackEmoji = emoji,
                                size = 36.dp,
                                iconSize = 18.dp,
                                cornerRadius = 10.dp
                            )
                            Text(
                                text = catName,
                                style = MaterialTheme.typography.titleSmall,
                                color = RoutineeInkPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                modifier = Modifier
                                    .width(126.dp)
                                    .height(42.dp),
                                shape = RoundedCornerShape(12.dp),
                                color = RoutineeCardWhite,
                                border = BorderStroke(1.dp, RoutineeCardBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = state.currency,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = RoutineeInkMuted
                                    )
                                    BasicTextField(
                                        value = value,
                                        onValueChange = { str ->
                                            inputs[catName] = str.filter { it.isDigit() || it == '.' }
                                        },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        textStyle = MaterialTheme.typography.titleSmall.copy(
                                            color = RoutineeInkPrimary,
                                            textAlign = TextAlign.End
                                        ),
                                        cursorBrush = SolidColor(RoutineeTeal),
                                        decorationBox = { inner ->
                                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                                                if (value.isEmpty()) {
                                                    Text("0", style = MaterialTheme.typography.titleSmall, color = Color(0xFFB8C2CC))
                                                }
                                                inner()
                                            }
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(RoutineeFieldBg)
                                    .clickable { inputs[catName] = "" },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "Clear $catName",
                                    tint = RoutineeInkMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        if (idx < setupCategories.lastIndex) {
                            HorizontalDivider(color = RoutineeDivider, modifier = Modifier.padding(horizontal = 14.dp))
                        }
                    }
                }
            }

            val hasAnyValue = inputs.values.any { (it.toDoubleOrNull() ?: 0.0) > 0.0 }
            Button(
                onClick = {
                    val payload = setupCategories.map { (name, emoji) ->
                        val amt = inputs[name]?.toDoubleOrNull() ?: 0.0
                        Triple(name, emoji, amt)
                    }
                    onSaveAll(payload)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("budget_quick_setup_save_all"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (hasAnyValue) RoutineeTeal else Color(0xFF94D2C7),
                    contentColor = Color.White
                )
            ) {
                Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save All", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddOrEditBudgetSheet(
    existing: BudgetEntity?,
    state: RoutineeUiState,
    onDismiss: () -> Unit,
    onSave: (String, String, Double) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val allCategoryOptions = remember(state.categories) {
        val list = state.categories.filter { it.name != "More" }.toMutableList()
        DefaultCategories.extendedPresets.forEach { ext ->
            if (list.none { it.name.equals(ext.name, ignoreCase = true) }) {
                list += ext
            }
        }
        list
    }
    var categoryName by remember(existing) { mutableStateOf(existing?.categoryName ?: "Food") }
    var amountText by remember(existing) { mutableStateOf(existing?.monthlyLimit?.toLong()?.toString() ?: "") }
    val amt = amountText.toDoubleOrNull() ?: 0.0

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(if (existing == null) "NEW BUDGET" else "EDIT BUDGET", style = MaterialTheme.typography.labelSmall, color = RoutineeTeal)
                    Text(if (existing == null) "Add Budget" else "Edit ${existing.categoryName}", style = MaterialTheme.typography.headlineSmall, color = RoutineeInkPrimary)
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

            // Budget Amount card with Monthly reset pill & quick amounts (matches Add Budget screenshot)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFFFAFBFD),
                border = BorderStroke(1.dp, RoutineeCardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("BUDGET AMOUNT", style = MaterialTheme.typography.labelSmall, color = RoutineeInkMuted)
                        Surface(shape = RoundedCornerShape(12.dp), color = RoutineeTealSoft) {
                            Text(
                                text = "Monthly reset",
                                style = MaterialTheme.typography.labelSmall,
                                color = RoutineeTealDark,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(state.currency, style = MaterialTheme.typography.headlineMedium, color = RoutineeTeal)
                        Spacer(modifier = Modifier.width(8.dp))
                        BasicTextField(
                            value = amountText,
                            onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            textStyle = MaterialTheme.typography.displayMedium.copy(color = RoutineeInkPrimary),
                            cursorBrush = SolidColor(RoutineeTeal),
                            decorationBox = { inner ->
                                if (amountText.isEmpty()) {
                                    Text("0", style = MaterialTheme.typography.displayMedium, color = Color(0xFFBFC8D4))
                                }
                                inner()
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1000 to "1k", 2000 to "2k", 5000 to "5k", 10000 to "10k").forEach { (valNum, shortLbl) ->
                            val selectedQuick = amountText == valNum.toString()
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { amountText = valNum.toString() },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selectedQuick) RoutineeTeal else RoutineeCardWhite,
                                border = BorderStroke(1.dp, if (selectedQuick) RoutineeTeal else RoutineeCardBorder)
                            ) {
                                Text(
                                    text = "${state.currency}$shortLbl",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selectedQuick) Color.White else RoutineeInkPrimary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (existing == null) {
                Text("SELECT CATEGORY", style = MaterialTheme.typography.labelSmall, color = RoutineeInkMuted)
                val rows = allCategoryOptions.chunked(3)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { row ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { cat ->
                                val selected = categoryName.equals(cat.name, ignoreCase = true)
                                val visual = CategoryVisuals.styleFor(cat.name, cat.tintHex)
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { categoryName = cat.name },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) RoutineeTeal else visual.bgColor,
                                    border = if (selected) BorderStroke(1.5.dp, RoutineeTealDark) else null
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        CategoryIconBadge(
                                            categoryName = cat.name,
                                            fallbackEmoji = cat.emoji,
                                            size = 30.dp,
                                            iconSize = 16.dp,
                                            cornerRadius = 9.dp,
                                            selected = selected
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = cat.name,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) Color.White else RoutineeInkPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            repeat(3 - row.size) { Spacer(modifier = Modifier.weight(1f)) }
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val emoji = existing?.categoryEmoji
                        ?: allCategoryOptions.firstOrNull { it.name.equals(categoryName, ignoreCase = true) }?.emoji
                        ?: DefaultCategories.emojiFor(categoryName)
                    onSave(categoryName.trim(), emoji, amt)
                },
                enabled = categoryName.isNotBlank() && amt > 0.0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RoutineeTeal)
            ) {
                Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (existing == null) "Save Budget" else "Update Budget", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}
