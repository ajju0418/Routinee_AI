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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.SwapHoriz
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AccountEntity
import com.example.data.local.AccountTransferEntity
import com.example.data.local.ExpenseEntity
import com.example.ui.RoutineeUiState
import com.example.ui.theme.BudgetPurpleStart
import com.example.ui.theme.IncomeIndigoPrimary
import com.example.ui.theme.IncomeIndigoSoft
import com.example.ui.theme.RoutineeAmber
import com.example.ui.theme.RoutineeAmberSoft
import com.example.ui.theme.RoutineeCardBorder
import com.example.ui.theme.RoutineeCardWhite
import com.example.ui.theme.RoutineeDivider
import com.example.ui.theme.RoutineeFieldBg
import com.example.ui.theme.RoutineeGreen
import com.example.ui.theme.RoutineeGreenSoft
import com.example.ui.theme.RoutineeInkMuted
import com.example.ui.theme.RoutineeInkPrimary
import com.example.ui.theme.RoutineeInkSecondary
import com.example.ui.theme.RoutineeRed
import com.example.ui.theme.RoutineeRedSoft
import com.example.ui.theme.RoutineeTeal
import com.example.ui.theme.RoutineeTealDark
import com.example.ui.theme.RoutineeTealSoft
import com.example.util.CurrencyFormatter
import com.example.util.DateUtil
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransferOrPayBillSheet(
    state: RoutineeUiState,
    initialMode: String = "CARD_BILL", // CARD_BILL | BANK_TRANSFER
    preselectedToCard: AccountEntity? = null,
    preselectedFromBank: AccountEntity? = null,
    onDismiss: () -> Unit,
    onConfirmTransfer: (String, AccountEntity, AccountEntity, Double, Long, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val bankAssets = state.bankAssetAccounts
    val creditCards = state.creditCardAccounts

    var mode by remember(initialMode) {
        mutableStateOf(
            if (initialMode == "CARD_BILL" && creditCards.isNotEmpty()) "CARD_BILL"
            else if (bankAssets.size >= 2) "BANK_TRANSFER"
            else initialMode
        )
    }
    var fromAccount by remember(preselectedFromBank, bankAssets) {
        mutableStateOf(preselectedFromBank ?: bankAssets.firstOrNull())
    }
    var toAccount by remember(mode, preselectedToCard, creditCards, bankAssets) {
        mutableStateOf(
            if (mode == "CARD_BILL") {
                preselectedToCard ?: creditCards.firstOrNull()
            } else {
                bankAssets.firstOrNull { it.id != (preselectedFromBank ?: bankAssets.firstOrNull())?.id }
            }
        )
    }

    val targetCard = if (mode == "CARD_BILL") toAccount else null
    val stmtDue = targetCard?.let { state.creditCardStatementDue(it) } ?: 0.0
    val totalDue = targetCard?.let { state.creditCardTotalDue(it).coerceAtLeast(0.0) } ?: 0.0

    var amountText by remember(targetCard) {
        val suggested = if (stmtDue > 0.0) stmtDue else totalDue
        mutableStateOf(if (suggested > 0.0) suggested.roundToLong().toString() else "")
    }
    var dateEpochDay by remember { mutableLongStateOf(DateUtil.todayEpochDay()) }
    var note by remember(mode, toAccount) {
        mutableStateOf(
            if (mode == "CARD_BILL" && toAccount != null) "Bill payment · ${toAccount!!.name}" else ""
        )
    }
    var showDatePicker by remember { mutableStateOf(false) }

    val parsedAmt = amountText.toDoubleOrNull() ?: 0.0
    val canSubmit = fromAccount != null && toAccount != null && fromAccount!!.id != toAccount!!.id && parsedAmt > 0.0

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
                .verticalScroll(rememberScrollState())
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
                            .background(IncomeIndigoSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (mode == "CARD_BILL") Icons.Outlined.CreditCard else Icons.Outlined.SwapHoriz,
                            contentDescription = null,
                            tint = IncomeIndigoPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (mode == "CARD_BILL") "Pay Credit Card Bill" else "Transfer Between Accounts",
                            style = MaterialTheme.typography.headlineSmall,
                            color = RoutineeInkPrimary
                        )
                        Text(
                            text = "Updates both logs · not counted in monthly spend",
                            style = MaterialTheme.typography.bodySmall,
                            color = RoutineeInkMuted
                        )
                    }
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Outlined.Close, contentDescription = "Close") }
            }

            // Mode Segmented Switcher
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = RoutineeFieldBg
            ) {
                Row(modifier = Modifier.padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("CARD_BILL" to "Pay Card Bill", "BANK_TRANSFER" to "Bank Transfer").forEach { (key, lbl) ->
                        val active = mode == key
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    mode = key
                                    toAccount = if (key == "CARD_BILL") {
                                        preselectedToCard ?: creditCards.firstOrNull()
                                    } else {
                                        bankAssets.firstOrNull { it.id != fromAccount?.id }
                                    }
                                    note = if (key == "CARD_BILL" && toAccount != null) "Bill payment · ${toAccount!!.name}" else ""
                                },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) RoutineeCardWhite else Color.Transparent,
                            shadowElevation = if (active) 1.dp else 0.dp
                        ) {
                            Text(
                                text = lbl,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) IncomeIndigoPrimary else RoutineeInkMuted,
                                modifier = Modifier.padding(vertical = 10.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }

            // FROM Account Selector (Bank / UPI / Cash)
            Text("PAY FROM (SOURCE ACCOUNT)", style = MaterialTheme.typography.labelSmall, color = RoutineeInkMuted)
            if (bankAssets.isEmpty()) {
                Text(
                    "Add a Bank Account first to pay bills or transfer money.",
                    style = MaterialTheme.typography.bodySmall,
                    color = RoutineeRed
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    bankAssets.forEach { acc ->
                        val sel = fromAccount?.id == acc.id
                        val bal = state.bankAccountBalance(acc)
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    fromAccount = acc
                                    if (mode == "BANK_TRANSFER" && toAccount?.id == acc.id) {
                                        toAccount = bankAssets.firstOrNull { it.id != acc.id }
                                    }
                                },
                            shape = RoundedCornerShape(16.dp),
                            color = if (sel) RoutineeTealSoft else RoutineeFieldBg,
                            border = BorderStroke(1.dp, if (sel) RoutineeTeal else RoutineeCardBorder)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp)) {
                                Text(
                                    text = if (acc.lastFour.isNotBlank()) "${acc.name} ••${acc.lastFour}" else acc.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (sel) RoutineeTealDark else RoutineeInkPrimary
                                )
                                Text(
                                    text = "Bal: ${CurrencyFormatter.format(bal, state.currency)}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    color = if (bal >= 0) RoutineeInkMuted else RoutineeRed
                                )
                            }
                        }
                    }
                }
            }

            // TO Selector (Credit Card or Target Bank)
            val destinationCandidates = if (mode == "CARD_BILL") creditCards else bankAssets.filter { it.id != fromAccount?.id }
            Text(
                text = if (mode == "CARD_BILL") "TO CREDIT CARD" else "TO DESTINATION ACCOUNT",
                style = MaterialTheme.typography.labelSmall,
                color = RoutineeInkMuted
            )
            if (destinationCandidates.isEmpty()) {
                Text(
                    text = if (mode == "CARD_BILL") "Add a Credit Card first to record a bill payment." else "Add a second bank/wallet account to transfer between accounts.",
                    style = MaterialTheme.typography.bodySmall,
                    color = RoutineeRed
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    destinationCandidates.forEach { dest ->
                        val sel = toAccount?.id == dest.id
                        val sub = if (mode == "CARD_BILL") {
                            "Due: ${CurrencyFormatter.format(state.creditCardTotalDue(dest).coerceAtLeast(0.0), state.currency)}"
                        } else {
                            "Bal: ${CurrencyFormatter.format(state.bankAccountBalance(dest), state.currency)}"
                        }
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    toAccount = dest
                                    if (mode == "CARD_BILL") {
                                        val due = state.creditCardStatementDue(dest).takeIf { it > 0 }
                                            ?: state.creditCardTotalDue(dest).coerceAtLeast(0.0)
                                        if (due > 0.0) amountText = due.roundToLong().toString()
                                        note = "Bill payment · ${dest.name}"
                                    }
                                },
                            shape = RoundedCornerShape(16.dp),
                            color = if (sel) IncomeIndigoSoft else RoutineeFieldBg,
                            border = BorderStroke(1.dp, if (sel) IncomeIndigoPrimary else RoutineeCardBorder)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp)) {
                                Text(
                                    text = if (dest.lastFour.isNotBlank()) "${dest.name} ••${dest.lastFour}" else dest.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (sel) IncomeIndigoPrimary else RoutineeInkPrimary
                                )
                                Text(sub, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = RoutineeInkMuted)
                            }
                        }
                    }
                }
            }

            if (mode == "CARD_BILL" && targetCard != null && (stmtDue > 0.0 || totalDue > 0.0)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (stmtDue > 0.0 && targetCard.statementDayOfMonth != null) {
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { amountText = stmtDue.roundToLong().toString() },
                            shape = RoundedCornerShape(14.dp),
                            color = RoutineeAmberSoft,
                            border = BorderStroke(1.dp, RoutineeAmber.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = "Statement Due (${CurrencyFormatter.format(stmtDue, state.currency)})",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFB45309),
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                            )
                        }
                    }
                    if (totalDue > 0.0) {
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { amountText = totalDue.roundToLong().toString() },
                            shape = RoundedCornerShape(14.dp),
                            color = IncomeIndigoSoft,
                            border = BorderStroke(1.dp, IncomeIndigoPrimary.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = "Full Due (${CurrencyFormatter.format(totalDue, state.currency)})",
                                style = MaterialTheme.typography.labelMedium,
                                color = IncomeIndigoPrimary,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Amount (${state.currency})") },
                prefix = { Text("${state.currency} ") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("transfer_amount_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { showDatePicker = true }
                    .background(RoutineeFieldBg)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = IncomeIndigoPrimary, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Date: ${DateUtil.relativeDateLabel(dateEpochDay)}", style = MaterialTheme.typography.bodyMedium, color = RoutineeInkPrimary)
                }
                Text("Change", style = MaterialTheme.typography.labelMedium, color = IncomeIndigoPrimary)
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (optional)") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val src = fromAccount ?: return@Button
                    val dst = toAccount ?: return@Button
                    val finalType = if (mode == "CARD_BILL") "CARD_BILL" else if (dst.type == "CASH") "ATM_CASH" else "BANK_TRANSFER"
                    onConfirmTransfer(finalType, src, dst, parsedAmt, dateEpochDay, note)
                },
                enabled = canSubmit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("transfer_submit_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (mode == "CARD_BILL") IncomeIndigoPrimary else RoutineeTeal)
            ) {
                Text(
                    text = if (mode == "CARD_BILL") "Pay Card Bill" else "Record Transfer",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = DateUtil.epochDayToUtcMillis(dateEpochDay))
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { dateEpochDay = DateUtil.epochDayFromMillis(it) }
                    showDatePicker = false
                }) { Text("OK", color = IncomeIndigoPrimary) }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = pickerState) }
    }
}

private sealed class StatementEntry(val epochDay: Long, val sortTime: Long) {
    class ExpenseItem(val expense: ExpenseEntity) : StatementEntry(expense.dateEpochDay, expense.createdAt)
    class TransferItem(val transfer: AccountTransferEntity, val isIncoming: Boolean) : StatementEntry(transfer.dateEpochDay, transfer.createdAt)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountMiniStatementSheet(
    account: AccountEntity,
    state: RoutineeUiState,
    onDismiss: () -> Unit,
    onPayBillClick: (() -> Unit)?,
    onDeleteTransfer: (Long) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isCard = state.isCreditCard(account)
    val accent = Color(account.accentHex)

    val entries = remember(state.expenses, state.accountTransfers, account.id) {
        val expItems = state.expenses.filter { it.accountId == account.id }.map { StatementEntry.ExpenseItem(it) }
        val trItems = state.accountTransfers.mapNotNull { t ->
            when (account.id) {
                t.toAccountId -> StatementEntry.TransferItem(t, isIncoming = true)
                t.fromAccountId -> StatementEntry.TransferItem(t, isIncoming = false)
                else -> null
            }
        }
        (expItems + trItems).sortedWith(compareByDescending<StatementEntry> { it.epochDay }.thenByDescending { it.sortTime })
    }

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
                .verticalScroll(rememberScrollState())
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
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(accent.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(accountTypeIcon(account.type), contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (account.lastFour.isNotBlank()) "${account.name} · ••${account.lastFour}" else account.name,
                            style = MaterialTheme.typography.headlineSmall,
                            color = RoutineeInkPrimary
                        )
                        Text(
                            text = if (isCard) "Credit Card Mini-Statement" else "Account Mini-Statement",
                            style = MaterialTheme.typography.bodySmall,
                            color = RoutineeInkMuted
                        )
                    }
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Outlined.Close, contentDescription = "Close") }
            }

            // Summary strip
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = RoutineeFieldBg,
                border = BorderStroke(1.dp, RoutineeCardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp, horizontal = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    if (isCard) {
                        val totalDue = state.creditCardTotalDue(account).coerceAtLeast(0.0)
                        val avail = state.creditCardAvailableLimit(account)
                        MiniStatementMetric("TOTAL DUE", CurrencyFormatter.format(totalDue, state.currency), if (totalDue > 0) RoutineeRed else RoutineeGreen)
                        MiniStatementMetric("AVAILABLE", CurrencyFormatter.format(avail, state.currency), RoutineeTeal)
                        MiniStatementMetric("DUE DAY", DateUtil.ordinalDay(account.dueDayOfMonth), BudgetPurpleStart)
                    } else {
                        val bal = state.bankAccountBalance(account)
                        val spent = state.accountSpendThisMonth(account.id)
                        val paidBills = state.accountTransfers.filter { it.fromAccountId == account.id && it.type == "CARD_BILL" }.sumOf { it.amount }
                        MiniStatementMetric("BALANCE", CurrencyFormatter.format(bal, state.currency), if (bal >= 0) RoutineeTealDark else RoutineeRed)
                        MiniStatementMetric("THIS MONTH", CurrencyFormatter.format(spent, state.currency), RoutineeInkPrimary)
                        MiniStatementMetric("CARD BILLS", CurrencyFormatter.format(paidBills, state.currency), IncomeIndigoPrimary)
                    }
                }
            }

            if (isCard && onPayBillClick != null) {
                Button(
                    onClick = onPayBillClick,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = IncomeIndigoPrimary),
                    contentPadding = PaddingValues(vertical = 12.dp)
                ) {
                    Icon(Icons.Outlined.Payments, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pay Credit Card Bill", style = MaterialTheme.typography.labelLarge)
                }
            }

            Text("LEDGER ACTIVITY (${entries.size})", style = MaterialTheme.typography.labelSmall, color = RoutineeInkMuted)

            if (entries.isEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = RoutineeFieldBg
                ) {
                    Text(
                        text = "No transactions or transfers recorded for this account yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = RoutineeInkMuted,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = RoutineeCardWhite,
                    border = BorderStroke(1.dp, RoutineeCardBorder)
                ) {
                    Column {
                        entries.forEachIndexed { idx, entry ->
                            when (entry) {
                                is StatementEntry.ExpenseItem -> {
                                    val exp = entry.expense
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(RoutineeRedSoft),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Outlined.ArrowUpward, contentDescription = null, tint = RoutineeRed, modifier = Modifier.size(17.dp))
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(exp.note.ifBlank { exp.categoryName }, style = MaterialTheme.typography.titleSmall, color = RoutineeInkPrimary)
                                            Text("${exp.categoryName} · ${DateUtil.relativeDateLabel(exp.dateEpochDay)}", style = MaterialTheme.typography.bodySmall, color = RoutineeInkMuted)
                                        }
                                        Text(
                                            text = "-${CurrencyFormatter.format(exp.amount, state.currency)}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = RoutineeInkPrimary
                                        )
                                    }
                                }

                                is StatementEntry.TransferItem -> {
                                    val tr = entry.transfer
                                    val isBillCreditToCard = isCard && entry.isIncoming
                                    val badgeColor = if (entry.isIncoming) RoutineeGreenSoft else IncomeIndigoSoft
                                    val tintColor = if (entry.isIncoming) RoutineeGreen else IncomeIndigoPrimary
                                    val title = when {
                                        tr.type == "CARD_BILL" && isCard -> "Bill Paid via ${tr.fromAccountName}"
                                        tr.type == "CARD_BILL" -> "Paid ${tr.toAccountName} Bill"
                                        entry.isIncoming -> "Transfer from ${tr.fromAccountName}"
                                        else -> "Transfer to ${tr.toAccountName}"
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(badgeColor),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (entry.isIncoming) Icons.Outlined.ArrowDownward else Icons.Outlined.AccountBalance,
                                                contentDescription = null,
                                                tint = tintColor,
                                                modifier = Modifier.size(17.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(title, style = MaterialTheme.typography.titleSmall, color = RoutineeInkPrimary)
                                            Text(
                                                "${if (isBillCreditToCard) "Limit restored" else "Transfer"} · ${DateUtil.relativeDateLabel(tr.dateEpochDay)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = RoutineeInkMuted
                                            )
                                        }
                                        Text(
                                            text = "${if (entry.isIncoming) "+" else "-"}${CurrencyFormatter.format(tr.amount, state.currency)}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = tintColor
                                        )
                                        IconButton(onClick = { onDeleteTransfer(tr.id) }, modifier = Modifier.size(30.dp)) {
                                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete transfer", tint = RoutineeInkMuted, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                            if (idx < entries.lastIndex) {
                                HorizontalDivider(color = RoutineeDivider, modifier = Modifier.padding(horizontal = 14.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniStatementMetric(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = RoutineeInkMuted)
        Spacer(modifier = Modifier.height(3.dp))
        Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = color)
    }
}
