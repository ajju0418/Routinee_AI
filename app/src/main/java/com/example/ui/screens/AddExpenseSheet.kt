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
import com.example.data.local.CategoryEntity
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
    currency: String,
    onDismiss: () -> Unit,
    onSaveExpense: (Double, String, String, Long, String, String) -> Unit,
    onAddCustomCategory: (String, String, Long) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var amountInput by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<CategoryEntity?>(null) }
    var dateEpochDay by remember { mutableLongStateOf(DateUtil.todayEpochDay()) }
    var selectedPayment by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var showNumpad by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var compactQuickMode by remember { mutableStateOf(false) }

    val parsedAmount = amountInput.toDoubleOrNull() ?: 0.0
    val isReady = parsedAmount > 0.0 && selectedCategory != null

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
        onSaveExpense(parsedAmount, cat.name, cat.emoji, dateEpochDay, selectedPayment, note)
        if (closeAfter) {
            onDismiss()
        } else {
            amountInput = ""
            note = ""
            showNumpad = false
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle decorative pastel circles in top-right (matches Screenshots 3 & 4)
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
                            text = "QUICK ENTRY",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (compactQuickMode) IncomeIndigoPrimary else RoutineeTeal
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Add Expense",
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
                    // Compact Quick Entry View (Matches Screenshot 17 pixel-for-pixel!)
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
                            // Translucent note input inside purple card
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
                    // Grid toggle + Horizontal category pills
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
                        categories.forEach { cat ->
                            val active = selectedCategory?.name == cat.name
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
                            onSelect = { selectedPayment = if (selectedPayment == it) "" else it }
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    CustomNumberPadGrid(onKey = ::appendKey, lightStyle = true)
                } else {
                    // Default Category-Grid Sheet (Matches Screenshots 3, 4 & 6!)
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
                                Text(
                                    text = "AMOUNT",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = RoutineeInkMuted
                                )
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
                                    Icon(
                                        imageVector = Icons.Outlined.Edit,
                                        contentDescription = null,
                                        tint = RoutineeTeal,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "Tap",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = RoutineeTeal
                                    )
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
                        Text(
                            text = "CATEGORY",
                            style = MaterialTheme.typography.labelSmall,
                            color = RoutineeInkMuted
                        )
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { showAddCategoryDialog = true }
                                .testTag("expense_add_category_button"),
                            shape = RoundedCornerShape(16.dp),
                            color = RoutineeTealSoft,
                            border = BorderStroke(1.dp, RoutineeTeal.copy(alpha = 0.2f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Add,
                                    contentDescription = "Add category",
                                    tint = RoutineeTeal,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "New",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = RoutineeTeal
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // 3-Column Pastel Category Grid with Crisp Vector Icons (Matches Screenshot 3 & 6)
                    val rows = categories.chunked(3)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowItems.forEach { cat ->
                                    val isSelected = selectedCategory?.name == cat.name
                                    val visual = CategoryVisuals.styleFor(cat.name, cat.tintHex)
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(18.dp))
                                            .clickable { selectedCategory = cat }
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

                    Spacer(modifier = Modifier.height(18.dp))

                    // Clean Borderless Date Row (Matches Screenshot 6)
                    Text(
                        text = "DATE",
                        style = MaterialTheme.typography.labelSmall,
                        color = RoutineeInkMuted
                    )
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
                            Icon(
                                imageVector = Icons.Outlined.CalendarToday,
                                contentDescription = null,
                                tint = RoutineeTeal,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = DateUtil.relativeDateLabel(dateEpochDay),
                                style = MaterialTheme.typography.titleMedium,
                                color = RoutineeInkPrimary
                            )
                        }
                        Icon(
                            imageVector = Icons.Outlined.KeyboardArrowDown,
                            contentDescription = null,
                            tint = RoutineeInkMuted
                        )
                    }
                    HorizontalDivider(color = RoutineeDivider)

                    Spacer(modifier = Modifier.height(16.dp))

                    // Payment Method Row
                    Text(
                        text = "PAID BY · OPTIONAL",
                        style = MaterialTheme.typography.labelSmall,
                        color = RoutineeInkMuted
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    PaymentChipRow(
                        selected = selectedPayment,
                        onSelect = { selectedPayment = if (selectedPayment == it) "" else it }
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Clean Underline Note Field (Matches Screenshot 6)
                    Text(
                        text = "NOTE",
                        style = MaterialTheme.typography.labelSmall,
                        color = RoutineeInkMuted
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.EditNote,
                            contentDescription = null,
                            tint = RoutineeTeal,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        BasicTextField(
                            value = note,
                            onValueChange = { note = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = RoutineeInkPrimary),
                            cursorBrush = SolidColor(RoutineeTeal),
                            decorationBox = { inner ->
                                if (note.isEmpty()) {
                                    Text(
                                        text = "Add a note (optional)",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = RoutineeInkMuted
                                    )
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

                // Bottom Action Buttons (Matches Screenshots 6 & 17)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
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
                            .weight(0.58f)
                            .height(52.dp)
                            .testTag("expense_save_button")
                    ) {
                        Text(
                            text = when {
                                isReady -> "Save Expense"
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

    // Nested Custom Number Pad Bottom Sheet (Matches Screenshot 4)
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

    if (showAddCategoryDialog) {
        AddCustomCategoryDialog(
            onDismiss = { showAddCategoryDialog = false },
            onCreate = { name, emoji ->
                onAddCustomCategory(name, emoji, 0xFFE6F4F1)
                showAddCategoryDialog = false
            }
        )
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
private fun AddCustomCategoryDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    val emojiOptions = listOf("☕", "📚", "🎮", "✈️", "🏠", "🐾", "🎁", "💪", "🎵", "🧾")
    var chosenEmoji by remember { mutableStateOf(emojiOptions.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Category") },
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
                            color = if (chosenEmoji == emoji) RoutineeTealSoft else RoutineeFieldBg,
                            border = if (chosenEmoji == emoji) BorderStroke(1.5.dp, RoutineeTeal) else null
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(emoji, fontSize = 20.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onCreate(name.trim(), chosenEmoji) },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = RoutineeTeal)
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
