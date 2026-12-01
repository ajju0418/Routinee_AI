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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.ViewCompact
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AccountEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.DefaultCategories
import com.example.data.local.ExpenseEntity
import com.example.ui.components.CategoryIconBadge
import com.example.ui.components.CategoryVisuals
import com.example.ui.theme.IncomeIndigoPrimary
import com.example.ui.theme.IncomeIndigoSoft
import com.example.ui.theme.RoutineeAmber
import com.example.ui.theme.RoutineeCardBorder
import com.example.ui.theme.RoutineeCardWhite
import com.example.ui.theme.RoutineeCyanTeal
import com.example.ui.theme.RoutineeDivider
import com.example.ui.theme.RoutineeFieldBg
import com.example.ui.theme.RoutineeGreen
import com.example.ui.theme.RoutineeInkMuted
import com.example.ui.theme.RoutineeInkPrimary
import com.example.ui.theme.RoutineeInkSecondary
import com.example.ui.theme.RoutineeRed
import com.example.ui.theme.RoutineeRedSoft
import com.example.ui.theme.RoutineeTeal
import com.example.ui.theme.RoutineeTealDark
import com.example.ui.theme.RoutineeTealSoft
import com.example.util.DateUtil

private data class PaymentMethodSpec(
    val label: String,
    val icon: ImageVector,
    val tint: Color
)

private val PAYMENT_METHODS = listOf(
    PaymentMethodSpec("Cash", Icons.Outlined.Payments, RoutineeGreen),
    PaymentMethodSpec("Card", Icons.Outlined.CreditCard, IncomeIndigoPrimary),
    PaymentMethodSpec("UPI", Icons.Outlined.Smartphone, RoutineeCyanTeal),
    PaymentMethodSpec("Bank", Icons.Outlined.AccountBalance, RoutineeTeal),
    PaymentMethodSpec("Wallet", Icons.Outlined.AccountBalanceWallet, RoutineeAmber)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseSheet(
    categories: List<CategoryEntity>,
    accounts: List<AccountEntity>,
    currency: String,
    editingExpense: ExpenseEntity? = null,
    onDismiss: () -> Unit,
    onSaveExpense: (Double, String, String, Long, String, String, Long?, String) -> Unit,
    onUpdateExpense: (ExpenseEntity) -> Unit,
    onAddCustomCategory: (String, String, Long) -> Unit,
    onUpdateCustomCategory: (CategoryEntity) -> Unit,
    onDeleteCustomCategory: (Long) -> Unit,
    onNavigateToAccounts: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val initialAmountStr = remember(editingExpense) {
        if (editingExpense == null) "" else {
            val whole = editingExpense.amount.toLong()
            if (kotlin.math.abs(editingExpense.amount - whole) < 0.005) whole.toString() else editingExpense.amount.toString()
        }
    }
    var amountInput by remember(editingExpense) { mutableStateOf(initialAmountStr) }
    var selectedCategory by remember(editingExpense, categories) {
        mutableStateOf(
            editingExpense?.let { exp ->
                categories.firstOrNull { it.name.equals(exp.categoryName, ignoreCase = true) }
                    ?: CategoryEntity(name = exp.categoryName, emoji = exp.categoryEmoji, tintHex = 0xFFE6F4F1)
            }
        )
    }
    var dateEpochDay by remember(editingExpense) { mutableLongStateOf(editingExpense?.dateEpochDay ?: DateUtil.todayEpochDay()) }
    var selectedPayment by remember(editingExpense) { mutableStateOf(editingExpense?.paymentMethod ?: "") }
    var selectedAccountId by remember(editingExpense) { mutableStateOf(editingExpense?.accountId) }
    var selectedAccountName by remember(editingExpense) { mutableStateOf(editingExpense?.accountName ?: "") }
    var note by remember(editingExpense) { mutableStateOf(editingExpense?.note ?: "") }
    var showNumpad by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showMoreCategoriesSheet by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }
    var showCategoryEditorDialog by remember { mutableStateOf(false) }
    var compactQuickMode by remember { mutableStateOf(false) }

    val parsedAmount = amountInput.toDoubleOrNull() ?: 0.0
    val isReady = parsedAmount > 0.0 && selectedCategory != null
    val isEditing = editingExpense != null

    fun appendKey(key: String) {
        when (key) {
            "DEL" -> if (amountInput.isNotEmpty()) amountInput = amountInput.dropLast(1)
            "." -> if (!amountInput.contains(".")) {
                amountInput = if (amountInput.isEmpty()) "0." else "$amountInput."
            }
            else -> {
                val dotIdx = amountInput.indexOf('.')
                if (dotIdx != -1 && amountInput.length - dotIdx > 2) return
                if (amountInput.length >= 10) return
                amountInput = if (amountInput == "0") key else amountInput + key
            }
        }
    }

    fun submit(closeAfter: Boolean) {
        val cat = selectedCategory ?: return
        if (parsedAmount <= 0.0) return
        if (editingExpense != null) {
            onUpdateExpense(
                editingExpense.copy(
                    amount = parsedAmount,
                    categoryName = cat.name,
                    categoryEmoji = cat.emoji,
                    dateEpochDay = dateEpochDay,
                    paymentMethod = selectedPayment,
                    note = note.trim(),
                    accountId = selectedAccountId,
                    accountName = selectedAccountName
                )
            )
            onDismiss()
        } else {
            onSaveExpense(
                parsedAmount,
                cat.name,
                cat.emoji,
                dateEpochDay,
                selectedPayment,
                note,
                selectedAccountId,
                selectedAccountName
            )
            if (closeAfter) {
                onDismiss()
            } else {
                amountInput = ""
                note = ""
                showNumpad = false
            }
        }
    }

    val matchingAccounts = remember(accounts, selectedPayment) {
        when (selectedPayment.uppercase()) {
            "CARD" -> accounts.filter {
                it.type.equals("CREDIT_CARD", ignoreCase = true) ||
                    it.type.equals("CARD", ignoreCase = true) ||
                    it.type.equals("BANK", ignoreCase = true)
            }
            "UPI" -> accounts.filter { it.type.equals("UPI", ignoreCase = true) || it.type.equals("BANK", ignoreCase = true) }
            "BANK" -> accounts.filter { it.type.equals("BANK", ignoreCase = true) }
            "WALLET" -> accounts.filter { it.type.equals("WALLET", ignoreCase = true) || it.type.equals("CASH", ignoreCase = true) }
            else -> emptyList()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (!compactQuickMode) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                ) {
                    drawCircle(
                        color = Color(0xFFFCE7F3).copy(alpha = 0.55f),
                        radius = 74.dp.toPx(),
                        center = Offset(size.width - 28.dp.toPx(), 16.dp.toPx())
                    )
                    drawCircle(
                        color = Color(0xFFE6F4F1).copy(alpha = 0.65f),
                        radius = 38.dp.toPx(),
                        center = Offset(size.width - 84.dp.toPx(), 64.dp.toPx())
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = if (isEditing) "EDIT TRANSACTION" else "QUICK ENTRY",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (compactQuickMode) IncomeIndigoPrimary else RoutineeTeal
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isEditing) "Edit Expense" else "Add Expense",
                            style = MaterialTheme.typography.headlineLarge,
                            color = RoutineeInkPrimary
                        )
                        if (!compactQuickMode) {
                            Text(
                                text = "Pick a category below",
                                style = MaterialTheme.typography.bodySmall,
                                color = RoutineeInkMuted
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = {
                                compactQuickMode = !compactQuickMode
                                if (compactQuickMode && selectedCategory == null) {
                                    selectedCategory = categories.firstOrNull()
                                }
                            },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (compactQuickMode) IncomeIndigoSoft else RoutineeFieldBg)
                                .testTag("expense_toggle_compact")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ViewCompact,
                                contentDescription = "Switch quick entry layout",
                                tint = if (compactQuickMode) IncomeIndigoPrimary else RoutineeInkSecondary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(RoutineeFieldBg)
                                .testTag("expense_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Close",
                                tint = RoutineeInkSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (compactQuickMode) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        shadowElevation = 4.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(listOf(Color(0xFF5647EB), Color(0xFF7B61FF)))
                                )
                                .padding(18.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { showMoreCategoriesSheet = true },
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.White.copy(alpha = 0.18f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val catName = selectedCategory?.name ?: "Food"
                                        val style = CategoryVisuals.styleFor(catName)
                                        if (style.icon != null) {
                                            Icon(style.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                        }
                                        Text(
                                            text = "$catName ▾",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Color.White
                                        )
                                    }
                                }
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { showDatePicker = true },
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.White.copy(alpha = 0.18f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "${DateUtil.relativeDateLabel(dateEpochDay)} ▾",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(22.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Text(
                                    text = currency,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White.copy(alpha = if (amountInput.isEmpty()) 0.6f else 0.9f),
                                    modifier = Modifier.padding(bottom = 5.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = amountInput.ifEmpty { "0" },
                                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 46.sp),
                                    color = Color.White.copy(alpha = if (amountInput.isEmpty()) 0.65f else 1f)
                                )
                            }
                            Spacer(modifier = Modifier.height(20.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.14f))
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.EditNote,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.75f),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                BasicTextField(
                                    value = note,
                                    onValueChange = { note = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = Color.White),
                                    cursorBrush = SolidColor(Color.White),
                                    decorationBox = { inner ->
                                        if (note.isEmpty()) {
                                            Text("Add a note", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.7f))
                                        }
                                        inner()
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { compactQuickMode = false },
                            shape = RoundedCornerShape(14.dp),
                            color = IncomeIndigoSoft
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.GridView, contentDescription = "All categories", tint = IncomeIndigoPrimary, modifier = Modifier.size(18.dp))
                            }
                        }
                        categories.filter { it.name != "More" }.forEach { cat ->
                            val active = selectedCategory?.name.equals(cat.name, ignoreCase = true)
                            val style = CategoryVisuals.styleFor(cat.name)
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { selectedCategory = cat },
                                shape = RoundedCornerShape(18.dp),
                                color = if (active) IncomeIndigoPrimary else RoutineeCardWhite,
                                border = if (active) null else BorderStroke(1.dp, RoutineeCardBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (style.icon != null) {
                                        Icon(
                                            imageVector = style.icon,
                                            contentDescription = null,
                                            tint = if (active) Color.White else style.iconColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else {
                                        Text(cat.emoji, fontSize = 14.sp)
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        cat.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (active) Color.White else RoutineeInkPrimary
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Paid by", style = MaterialTheme.typography.bodySmall, color = RoutineeInkMuted)
                        Spacer(modifier = Modifier.width(10.dp))
                        PaymentChipRow(
                            selected = selectedPayment,
                            onSelect = { method ->
                                if (selectedPayment == method) {
                                    selectedPayment = ""
                                    selectedAccountId = null
                                    selectedAccountName = ""
                                } else {
                                    selectedPayment = method
                                    selectedAccountId = null
                                    selectedAccountName = ""
                                }
                            }
                        )
                    }
                    if (selectedPayment in listOf("Card", "UPI", "Bank", "Wallet")) {
                        Spacer(modifier = Modifier.height(10.dp))
                        AccountSubChipRow(
                            accounts = matchingAccounts,
                            selectedAccountId = selectedAccountId,
                            onSelectAccount = { acc ->
                                if (selectedAccountId == acc.id) {
                                    selectedAccountId = null
                                    selectedAccountName = ""
                                } else {
                                    selectedAccountId = acc.id
                                    selectedAccountName = acc.name
                                }
                            },
                            onAddAccountClick = {
                                onDismiss()
                                onNavigateToAccounts()
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    CustomNumberPadGrid(onKey = ::appendKey, lightStyle = true)
                } else {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { showNumpad = true }
                            .testTag("expense_amount_card"),
                        shape = RoundedCornerShape(20.dp),
                        color = RoutineeCardWhite,
                        border = BorderStroke(
                            width = if (showNumpad) 1.5.dp else 1.dp,
                            color = if (showNumpad) RoutineeTeal else RoutineeCardBorder
                        ),
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 18.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("AMOUNT", style = MaterialTheme.typography.labelSmall, color = RoutineeInkMuted)
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = currency,
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = if (amountInput.isEmpty()) Color(0xFFB7C0C8) else RoutineeTeal,
                                        modifier = Modifier.padding(bottom = 3.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = amountInput.ifEmpty { "0" },
                                        style = MaterialTheme.typography.displayLarge,
                                        color = if (amountInput.isEmpty()) Color(0xFFB7C0C8) else RoutineeInkPrimary
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = RoutineeTealSoft,
                                border = BorderStroke(1.dp, RoutineeTeal.copy(alpha = 0.22f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Outlined.Edit, contentDescription = null, tint = RoutineeTeal, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("Tap", style = MaterialTheme.typography.labelLarge, color = RoutineeTeal)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Category Grid Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("CATEGORY", style = MaterialTheme.typography.labelSmall, color = RoutineeInkMuted)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { showMoreCategoriesSheet = true },
                                shape = RoundedCornerShape(16.dp),
                                color = RoutineeFieldBg
                            ) {
                                Text(
                                    text = "Manage",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = RoutineeInkSecondary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        editingCategory = null
                                        showCategoryEditorDialog = true
                                    }
                                    .testTag("expense_add_category_button"),
                                shape = RoundedCornerShape(16.dp),
                                color = RoutineeTealSoft,
                                border = BorderStroke(1.dp, RoutineeTeal.copy(alpha = 0.2f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Outlined.Add, contentDescription = "Add category", tint = RoutineeTeal, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("New", style = MaterialTheme.typography.labelMedium, color = RoutineeTeal)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    val rows = categories.chunked(3)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowItems.forEach { cat ->
                                    val isMoreTile = cat.name.equals("More", ignoreCase = true)
                                    val isSelected = !isMoreTile && selectedCategory?.name.equals(cat.name, ignoreCase = true)
                                    val visual = CategoryVisuals.styleFor(cat.name, cat.tintHex)
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(18.dp))
                                            .clickable {
                                                if (isMoreTile) {
                                                    showMoreCategoriesSheet = true
                                                } else {
                                                    selectedCategory = cat
                                                }
                                            }
                                            .testTag("category_tile_${cat.name.lowercase()}"),
                                        shape = RoundedCornerShape(18.dp),
                                        color = if (isSelected) RoutineeTeal else visual.bgColor,
                                        border = if (isSelected) BorderStroke(1.5.dp, RoutineeTealDark) else null
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 15.dp, horizontal = 6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            CategoryIconBadge(
                                                categoryName = cat.name,
                                                fallbackEmoji = cat.emoji,
                                                size = 34.dp,
                                                iconSize = 18.dp,
                                                cornerRadius = 10.dp,
                                                selected = isSelected,
                                                tintBgOverride = if (isSelected) Color.White.copy(alpha = 0.2f) else visual.iconColor.copy(alpha = 0.12f)
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text = cat.name,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (isSelected) Color.White else RoutineeInkPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                repeat(3 - rowItems.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    // Show chosen extended category banner if picked via More
                    if (selectedCategory != null && categories.none { it.name.equals(selectedCategory?.name, ignoreCase = true) }) {
                        Spacer(modifier = Modifier.height(10.dp))
                        val picked = selectedCategory!!
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = RoutineeTealSoft,
                            border = BorderStroke(1.dp, RoutineeTeal.copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CategoryIconBadge(picked.name, picked.emoji, size = 26.dp, iconSize = 14.dp, cornerRadius = 8.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Selected: ${picked.name}", style = MaterialTheme.typography.labelLarge, color = RoutineeTealDark)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Text("DATE", style = MaterialTheme.typography.labelSmall, color = RoutineeInkMuted)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showDatePicker = true }
                            .padding(vertical = 14.dp)
                            .testTag("expense_date_picker"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = RoutineeTeal, modifier = Modifier.size(19.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(DateUtil.relativeDateLabel(dateEpochDay), style = MaterialTheme.typography.titleMedium, color = RoutineeInkPrimary)
                        }
                        Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = null, tint = RoutineeInkMuted)
                    }
                    HorizontalDivider(color = RoutineeDivider)

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("PAID BY · OPTIONAL", style = MaterialTheme.typography.labelSmall, color = RoutineeInkMuted)
                    Spacer(modifier = Modifier.height(10.dp))
                    PaymentChipRow(
                        selected = selectedPayment,
                        onSelect = { method ->
                            if (selectedPayment == method) {
                                selectedPayment = ""
                                selectedAccountId = null
                                selectedAccountName = ""
                            } else {
                                selectedPayment = method
                                selectedAccountId = null
                                selectedAccountName = ""
                            }
                        }
                    )

                    if (selectedPayment in listOf("Card", "UPI", "Bank", "Wallet")) {
                        Spacer(modifier = Modifier.height(10.dp))
                        AccountSubChipRow(
                            accounts = matchingAccounts,
                            selectedAccountId = selectedAccountId,
                            onSelectAccount = { acc ->
                                if (selectedAccountId == acc.id) {
                                    selectedAccountId = null
                                    selectedAccountName = ""
                                } else {
                                    selectedAccountId = acc.id
                                    selectedAccountName = acc.name
                                }
                            },
                            onAddAccountClick = {
                                onDismiss()
                                onNavigateToAccounts()
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Text("NOTE", style = MaterialTheme.typography.labelSmall, color = RoutineeInkMuted)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Outlined.EditNote, contentDescription = null, tint = RoutineeTeal, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        BasicTextField(
                            value = note,
                            onValueChange = { note = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = RoutineeInkPrimary),
                            cursorBrush = SolidColor(RoutineeTeal),
                            decorationBox = { inner ->
                                if (note.isEmpty()) {
                                    Text("Add a note (optional)", style = MaterialTheme.typography.bodyLarge, color = RoutineeInkMuted)
                                }
                                inner()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("expense_note_input")
                        )
                    }
                    HorizontalDivider(color = RoutineeDivider)
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!isEditing) {
                        Surface(
                            modifier = Modifier
                                .weight(0.42f)
                                .height(52.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(enabled = isReady) { submit(closeAfter = false) }
                                .testTag("expense_add_and_next"),
                            shape = RoundedCornerShape(18.dp),
                            color = if (isReady) RoutineeTealSoft else RoutineeFieldBg,
                            border = BorderStroke(1.dp, if (isReady) RoutineeTeal.copy(alpha = 0.4f) else RoutineeCardBorder)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AddCircleOutline,
                                    contentDescription = null,
                                    tint = if (isReady) RoutineeTeal else RoutineeInkMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Add & Next",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isReady) RoutineeTealDark else RoutineeInkMuted,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { submit(closeAfter = true) },
                        enabled = isReady,
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (compactQuickMode) IncomeIndigoPrimary else RoutineeTeal,
                            contentColor = Color.White,
                            disabledContainerColor = Color(0xFFE8ECF0),
                            disabledContentColor = RoutineeInkMuted
                        ),
                        contentPadding = PaddingValues(vertical = 14.dp, horizontal = 12.dp),
                        modifier = Modifier
                            .weight(if (isEditing) 1f else 0.58f)
                            .height(52.dp)
                            .testTag("expense_save_button")
                    ) {
                        Text(
                            text = when {
                                isReady -> if (isEditing) "Update Expense" else "Save Expense"
                                compactQuickMode -> "Enter amount"
                                parsedAmount <= 0.0 && selectedCategory == null -> "Enter amount & category"
                                parsedAmount <= 0.0 -> "Enter amount"
                                else -> "Pick a category"
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }

    if (showNumpad) {
        val padState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showNumpad = false },
            sheetState = padState,
            containerColor = RoutineeCardWhite,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = currency,
                        style = MaterialTheme.typography.headlineMedium,
                        color = if (amountInput.isEmpty()) Color(0xFFB7C0C8) else RoutineeTeal,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = amountInput.ifEmpty { "0" },
                        style = MaterialTheme.typography.displayLarge.copy(fontSize = 44.sp),
                        color = if (amountInput.isEmpty()) Color(0xFFB7C0C8) else RoutineeInkPrimary
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = RoutineeDivider)
                Spacer(modifier = Modifier.height(16.dp))
                CustomNumberPadGrid(onKey = ::appendKey, lightStyle = false)
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { showNumpad = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("numpad_done_button"),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = RoutineeTealDark)
                ) {
                    Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Done", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                }
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateUtil.epochDayToUtcMillis(dateEpochDay)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let {
                        dateEpochDay = DateUtil.epochDayFromMillis(it)
                    }
                    showDatePicker = false
                }) { Text("OK", color = RoutineeTeal) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showMoreCategoriesSheet) {
        SelectAndManageCategoriesSheet(
            savedCategories = categories,
            onDismiss = { showMoreCategoriesSheet = false },
            onSelectCategory = { picked ->
                selectedCategory = picked
                showMoreCategoriesSheet = false
            },
            onCreateNewClick = {
                editingCategory = null
                showCategoryEditorDialog = true
            },
            onEditCustom = { cat ->
                editingCategory = cat
                showCategoryEditorDialog = true
            },
            onDeleteCustom = { id ->
                if (selectedCategory?.id == id) selectedCategory = null
                onDeleteCustomCategory(id)
            }
        )
    }

    if (showCategoryEditorDialog) {
        AddOrEditCustomCategoryDialog(
            existing = editingCategory,
            onDismiss = { showCategoryEditorDialog = false },
            onSave = { name, emoji, tintHex ->
                val target = editingCategory
                if (target == null) {
                    onAddCustomCategory(name, emoji, tintHex)
                } else {
                    onUpdateCustomCategory(target.copy(name = name, emoji = emoji, tintHex = tintHex))
                }
                showCategoryEditorDialog = false
            }
        )
    }
}

@Composable
private fun AccountSubChipRow(
    accounts: List<AccountEntity>,
    selectedAccountId: Long?,
    onSelectAccount: (AccountEntity) -> Unit,
    onAddAccountClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        accounts.forEach { acc ->
            val sel = selectedAccountId == acc.id
            val label = if (acc.lastFour.isNotBlank()) "${acc.name} ••${acc.lastFour}" else acc.name
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelectAccount(acc) },
                shape = RoundedCornerShape(16.dp),
                color = if (sel) IncomeIndigoSoft else RoutineeFieldBg,
                border = BorderStroke(1.dp, if (sel) IncomeIndigoPrimary else RoutineeCardBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(accountTypeIcon(acc.type), contentDescription = null, tint = if (sel) IncomeIndigoPrimary else Color(acc.accentHex), modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(label, style = MaterialTheme.typography.labelMedium, color = if (sel) IncomeIndigoPrimary else RoutineeInkPrimary)
                }
            }
        }
        Surface(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onAddAccountClick),
            shape = RoundedCornerShape(16.dp),
            color = RoutineeTealSoft,
            border = BorderStroke(1.dp, RoutineeTeal.copy(alpha = 0.28f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, tint = RoutineeTeal, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add account", style = MaterialTheme.typography.labelMedium, color = RoutineeTealDark)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectAndManageCategoriesSheet(
    savedCategories: List<CategoryEntity>,
    onDismiss: () -> Unit,
    onSelectCategory: (CategoryEntity) -> Unit,
    onCreateNewClick: () -> Unit,
    onEditCustom: (CategoryEntity) -> Unit,
    onDeleteCustom: (Long) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val customList = savedCategories.filter { it.isCustom }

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("MORE CATEGORIES", style = MaterialTheme.typography.labelSmall, color = RoutineeTeal)
                    Text("Select Category", style = MaterialTheme.typography.headlineSmall, color = RoutineeInkPrimary)
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Outlined.Close, contentDescription = "Close") }
            }

            if (customList.isNotEmpty()) {
                Text("YOUR CUSTOM CATEGORIES", style = MaterialTheme.typography.labelSmall, color = RoutineeInkMuted)
                customList.forEach { cat ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectCategory(cat) },
                        shape = RoundedCornerShape(16.dp),
                        color = RoutineeFieldBg,
                        border = BorderStroke(1.dp, RoutineeCardBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CategoryIconBadge(cat.name, cat.emoji, size = 36.dp, iconSize = 18.dp, cornerRadius = 10.dp, tintBgOverride = Color(cat.tintHex))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(cat.name, style = MaterialTheme.typography.titleSmall, color = RoutineeInkPrimary, modifier = Modifier.weight(1f))
                            IconButton(onClick = { onEditCustom(cat) }, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Outlined.Edit, contentDescription = "Edit category", tint = RoutineeInkSecondary, modifier = Modifier.size(17.dp))
                            }
                            IconButton(onClick = { onDeleteCustom(cat.id) }, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete category", tint = RoutineeRed, modifier = Modifier.size(17.dp))
                            }
                        }
                    }
                }
            }

            Text("MORE OPTIONS", style = MaterialTheme.typography.labelSmall, color = RoutineeInkMuted)
            DefaultCategories.extendedPresets.forEach { cat ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectCategory(cat) },
                    shape = RoundedCornerShape(16.dp),
                    color = RoutineeCardWhite,
                    border = BorderStroke(1.dp, RoutineeCardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CategoryIconBadge(cat.name, cat.emoji, size = 38.dp, iconSize = 19.dp, cornerRadius = 11.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(cat.name, style = MaterialTheme.typography.titleMedium, color = RoutineeInkPrimary)
                    }
                }
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onCreateNewClick),
                shape = RoundedCornerShape(16.dp),
                color = RoutineeTealSoft,
                border = BorderStroke(1.dp, RoutineeTeal.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 14.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, tint = RoutineeTealDark, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("New category", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = RoutineeTealDark)
                }
            }
        }
    }
}

@Composable
private fun PaymentChipRow(
    selected: String,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PAYMENT_METHODS.forEach { method ->
            val isSelected = selected == method.label
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onSelect(method.label) }
                    .testTag("payment_chip_${method.label.lowercase()}"),
                shape = RoundedCornerShape(20.dp),
                color = if (isSelected) RoutineeTealSoft else RoutineeCardWhite,
                border = BorderStroke(1.dp, if (isSelected) RoutineeTeal else RoutineeCardBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = method.icon,
                        contentDescription = null,
                        tint = if (isSelected) RoutineeTealDark else method.tint,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = method.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) RoutineeTealDark else RoutineeInkPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomNumberPadGrid(
    onKey: (String) -> Unit,
    lightStyle: Boolean
) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf(".", "0", "DEL")
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                row.forEach { key ->
                    val isDel = key == "DEL"
                    val keyBg = when {
                        isDel && !lightStyle -> RoutineeRedSoft
                        lightStyle -> Color(0xFFF7F8FA)
                        else -> Color(0xFFF3F5FA)
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onKey(key) }
                            .testTag("numpad_key_${key.lowercase()}"),
                        shape = RoundedCornerShape(18.dp),
                        color = keyBg
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isDel) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.Backspace,
                                    contentDescription = "Backspace",
                                    tint = if (lightStyle) RoutineeInkSecondary else RoutineeRed,
                                    modifier = Modifier.size(21.dp)
                                )
                            } else {
                                Text(
                                    text = key,
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = RoutineeInkPrimary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddOrEditCustomCategoryDialog(
    existing: CategoryEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, Long) -> Unit
) {
    var name by remember(existing) { mutableStateOf(existing?.name ?: "") }
    val emojiOptions = listOf("☕", "📚", "🎮", "✈️", "🏠", "🐾", "🎁", "💪", "🎵", "🧾", "🌿", "🛍️")
    val tintOptions = listOf(0xFFE6F4F1L, 0xFFEDE9FEL, 0xFFFCE7F3L, 0xFFFEF3C7L, 0xFFE0F2FEL, 0xFFFFEDD5L)
    var chosenEmoji by remember(existing) { mutableStateOf(existing?.emoji ?: emojiOptions.first()) }
    var chosenTint by remember(existing) { mutableLongStateOf(existing?.tintHex ?: tintOptions.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "New Category" else "Edit Category") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Category name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Pick an icon", style = MaterialTheme.typography.labelMedium, color = RoutineeInkMuted)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    emojiOptions.forEach { emoji ->
                        Surface(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { chosenEmoji = emoji },
                            shape = RoundedCornerShape(12.dp),
                            color = if (chosenEmoji == emoji) Color(chosenTint) else RoutineeFieldBg,
                            border = if (chosenEmoji == emoji) BorderStroke(1.5.dp, RoutineeTeal) else null
                        ) {
                            Box(contentAlignment = Alignment.Center) { Text(emoji, fontSize = 20.sp) }
                        }
                    }
                }
                Text("Card tint", style = MaterialTheme.typography.labelMedium, color = RoutineeInkMuted)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    tintOptions.forEach { hex ->
                        val active = chosenTint == hex
                        Surface(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .clickable { chosenTint = hex },
                            shape = CircleShape,
                            color = Color(hex),
                            border = BorderStroke(if (active) 2.dp else 1.dp, if (active) RoutineeTeal else RoutineeCardBorder)
                        ) {}
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onSave(name.trim(), chosenEmoji, chosenTint) },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = RoutineeTeal)
            ) {
                Text(if (existing == null) "Create" else "Update")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
