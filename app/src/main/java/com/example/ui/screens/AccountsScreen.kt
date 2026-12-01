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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.AccountEntity
import com.example.data.local.AccountTransferEntity
import com.example.ui.RoutineeUiState
import com.example.ui.theme.BudgetPurpleEnd
import com.example.ui.theme.BudgetPurpleStart
import com.example.ui.theme.IncomeIndigoPrimary
import com.example.ui.theme.IncomeIndigoSoft
import com.example.ui.theme.NavyHeroEnd
import com.example.ui.theme.NavyHeroStart
import com.example.ui.theme.RoutineeAmber
import com.example.ui.theme.RoutineeAmberSoft
import com.example.ui.theme.RoutineeCanvas
import com.example.ui.theme.RoutineeCardBorder
import com.example.ui.theme.RoutineeCardWhite
import com.example.ui.theme.RoutineeCoralOrange
import com.example.ui.theme.RoutineeCoralPink
import com.example.ui.theme.RoutineeFieldBg
import com.example.ui.theme.RoutineeGreen
import com.example.ui.theme.RoutineeGreenSoft
import com.example.ui.theme.RoutineeInkMuted
import com.example.ui.theme.RoutineeInkPrimary
import com.example.ui.theme.RoutineeInkSecondary
import com.example.ui.theme.RoutineeMintBright
import com.example.ui.theme.RoutineeRed
import com.example.ui.theme.RoutineeRedSoft
import com.example.ui.theme.RoutineeTeal
import com.example.ui.theme.RoutineeTealDark
import com.example.ui.theme.RoutineeTealSoft
import com.example.util.CurrencyFormatter
import com.example.util.DateUtil
import kotlin.math.roundToInt

private data class AccountTypeSpec(
    val key: String,
    val label: String,
    val icon: ImageVector
)

private val ACCOUNT_TYPES = listOf(
    AccountTypeSpec("BANK", "Bank", Icons.Outlined.AccountBalance),
    AccountTypeSpec("CREDIT_CARD", "Credit Card", Icons.Outlined.CreditCard),
    AccountTypeSpec("UPI", "UPI", Icons.Outlined.Smartphone),
    AccountTypeSpec("WALLET", "Wallet", Icons.Outlined.AccountBalanceWallet),
    AccountTypeSpec("CASH", "Cash", Icons.Outlined.Payments)
)

private val ACCOUNT_ACCENTS = listOf(
    0xFF0E7361L,
    0xFF4F46E5L,
    0xFF0284A8L,
    0xFFDB2777L,
    0xFFD97706L
)

fun accountTypeIcon(type: String): ImageVector {
    return when {
        type.equals("CARD", ignoreCase = true) || type.equals("CREDIT_CARD", ignoreCase = true) -> Icons.Outlined.CreditCard
        else -> ACCOUNT_TYPES.firstOrNull { it.key.equals(type, ignoreCase = true) }?.icon
            ?: Icons.Outlined.AccountBalance
    }
}

@Composable
fun AccountsScreen(
    state: RoutineeUiState,
    onBack: () -> Unit,
    onAddAccount: (String, String, String, Double, Long, Double, Int, Int?) -> Unit,
    onUpdateAccount: (AccountEntity) -> Unit,
    onDeleteAccount: (Long) -> Unit,
    onRecordTransfer: (String, AccountEntity, AccountEntity, Double, Long, String) -> Unit,
    onDeleteTransfer: (Long) -> Unit
) {
    var activeTab by remember { mutableStateOf("ACCOUNTS") } // ACCOUNTS | CREDIT_CARDS
    var showAddSheet by remember { mutableStateOf(false) }
    var editingAccount by remember { mutableStateOf<AccountEntity?>(null) }

    var showTransferSheet by remember { mutableStateOf(false) }
    var transferInitialMode by remember { mutableStateOf("CARD_BILL") }
    var transferToCard by remember { mutableStateOf<AccountEntity?>(null) }
    var transferFromBank by remember { mutableStateOf<AccountEntity?>(null) }

    var miniStatementAccount by remember { mutableStateOf<AccountEntity?>(null) }

    val sortedCreditCards = remember(state.creditCardAccounts, state.expenses, state.accountTransfers) {
        state.creditCardAccounts.sortedWith(
            compareByDescending<AccountEntity> { state.creditCardTotalDue(it) > 0.0 }
                .thenBy { DateUtil.daysUntilDue(it.dueDayOfMonth) }
        )
    }

    val cardBillPayments = remember(state.accountTransfers) {
        state.accountTransfers.filter { it.type == "CARD_BILL" }
    }

    val dueSoonCards = remember(sortedCreditCards, state.expenses, state.accountTransfers) {
        sortedCreditCards.filter {
            state.creditCardTotalDue(it) > 0.0 && DateUtil.daysUntilDue(it.dueDayOfMonth) <= 5
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RoutineeCanvas)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = RoutineeInkPrimary
                    )
                }
                Text(
                    text = "Accounts & Cards",
                    style = MaterialTheme.typography.titleLarge,
                    color = RoutineeInkPrimary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (state.accounts.size >= 2) {
                        Surface(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .clickable {
                                    transferInitialMode = if (activeTab == "CREDIT_CARDS") "CARD_BILL" else "BANK_TRANSFER"
                                    transferToCard = null
                                    transferFromBank = null
                                    showTransferSheet = true
                                }
                                .testTag("accounts_transfer_button"),
                            shape = CircleShape,
                            color = IncomeIndigoSoft
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Outlined.SwapHoriz, contentDescription = "Transfer or pay card bill", tint = IncomeIndigoPrimary, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .clickable {
                                editingAccount = null
                                showAddSheet = true
                            }
                            .testTag("accounts_add_button"),
                        shape = CircleShape,
                        color = RoutineeTeal
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Add, contentDescription = "Add account or card", tint = Color.White, modifier = Modifier.size(21.dp))
                        }
                    }
                }
            }
        }

        // Net Free Cash & Credit Hero Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                shadowElevation = 5.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(NavyHeroStart, BudgetPurpleStart, BudgetPurpleEnd)))
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.08f),
                            radius = size.width * 0.34f,
                            center = Offset(size.width * 0.92f, size.height * 0.14f)
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = if (activeTab == "CREDIT_CARDS") "TOTAL CREDIT CARD DUE" else "NET FREE CASH (BANKS − CARDS)",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                            color = Color.White.copy(alpha = 0.78f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = CurrencyFormatter.format(
                                if (activeTab == "CREDIT_CARDS") state.totalCreditCardDue else state.netFreeCash,
                                state.currency
                            ),
                            style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White.copy(alpha = 0.12f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AccountHeroMetric(
                                    CurrencyFormatter.format(state.totalAccountsNetBalance, state.currency),
                                    "BANK CASH",
                                    RoutineeMintBright,
                                    Modifier.weight(1f)
                                )
                                Box(modifier = Modifier.width(1.dp).height(26.dp).background(Color.White.copy(alpha = 0.16f)))
                                AccountHeroMetric(
                                    CurrencyFormatter.format(state.totalCreditCardDue, state.currency),
                                    "CARDS DUE",
                                    RoutineeCoralOrange,
                                    Modifier.weight(1f)
                                )
                                Box(modifier = Modifier.width(1.dp).height(26.dp).background(Color.White.copy(alpha = 0.16f)))
                                AccountHeroMetric(
                                    CurrencyFormatter.format(state.totalCreditCardAvailable, state.currency),
                                    "CREDIT AVAIL",
                                    Color.White,
                                    Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        // Segmented Tab Switcher: Accounts | Credit Cards
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.Black.copy(alpha = 0.22f))
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf(
                                Triple("ACCOUNTS", "Accounts (${state.bankAssetAccounts.size})", Icons.Outlined.AccountBalance),
                                Triple("CREDIT_CARDS", "Credit Cards (${state.creditCardAccounts.size})", Icons.Outlined.CreditCard)
                            ).forEach { (key, label, icon) ->
                                val selected = activeTab == key
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { activeTab = key }
                                        .testTag("accounts_tab_${key.lowercase()}"),
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) Color.White.copy(alpha = 0.22f) else Color.Transparent
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 9.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontSize = 12.5.sp,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = if (selected) Color.White else Color.White.copy(alpha = 0.78f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (activeTab == "CREDIT_CARDS") {
            // Upcoming Bills Alert Strip
            if (dueSoonCards.isNotEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = RoutineeAmberSoft,
                        border = BorderStroke(1.dp, RoutineeAmber.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${dueSoonCards.size} card bill(s) due within 5 days",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFF92400E)
                                )
                                Text(
                                    text = dueSoonCards.joinToString(" · ") { "${it.name} (${DateUtil.ordinalDay(it.dueDayOfMonth)})" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFB45309)
                                )
                            }
                            Text(
                                text = "Pay",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFF92400E),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        transferInitialMode = "CARD_BILL"
                                        transferToCard = dueSoonCards.first()
                                        transferFromBank = null
                                        showTransferSheet = true
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            if (sortedCreditCards.isEmpty()) {
                item {
                    EmptyAccountsStateCard(
                        icon = Icons.Outlined.CreditCard,
                        title = "No credit cards added yet",
                        subtitle = "Add your 4 credit cards with their credit limits, due dates, and billing cycle days to track utilization & pay bills cleanly.",
                        ctaLabel = "Add Credit Card",
                        onClick = {
                            editingAccount = AccountEntity(name = "", type = "CREDIT_CARD")
                            showAddSheet = true
                        }
                    )
                }
            } else {
                items(sortedCreditCards, key = { it.id }) { card ->
                    CreditCardTile(
                        card = card,
                        state = state,
                        onOpenStatement = { miniStatementAccount = card },
                        onPayBill = {
                            transferInitialMode = "CARD_BILL"
                            transferToCard = card
                            transferFromBank = null
                            showTransferSheet = true
                        },
                        onEdit = {
                            editingAccount = card
                            showAddSheet = true
                        },
                        onDelete = { onDeleteAccount(card.id) }
                    )
                }
            }

            if (cardBillPayments.isNotEmpty()) {
                item {
                    Text("CARD BILL PAYMENTS LOG", style = MaterialTheme.typography.labelSmall, color = RoutineeInkMuted)
                }
                items(cardBillPayments, key = { "bill_${it.id}" }) { tr ->
                    TransferHistoryRowCard(
                        transfer = tr,
                        currency = state.currency,
                        onDelete = { onDeleteTransfer(tr.id) }
                    )
                }
            }
        } else {
            // ACCOUNTS TAB (Bank, UPI, Wallet, Cash)
            if (state.bankAssetAccounts.isEmpty()) {
                item {
                    EmptyAccountsStateCard(
                        icon = Icons.Outlined.AccountBalance,
                        title = "No bank or cash accounts yet",
                        subtitle = "Add your bank accounts, UPI handles, or wallets to track balances and pay credit card bills.",
                        ctaLabel = "Add Bank / Account",
                        onClick = {
                            editingAccount = null
                            showAddSheet = true
                        }
                    )
                }
            } else {
                items(state.bankAssetAccounts, key = { it.id }) { account ->
                    BankAssetTile(
                        account = account,
                        state = state,
                        onOpenStatement = { miniStatementAccount = account },
                        onTransferOrPay = {
                            transferInitialMode = if (state.creditCardAccounts.isNotEmpty()) "CARD_BILL" else "BANK_TRANSFER"
                            transferFromBank = account
                            transferToCard = null
                            showTransferSheet = true
                        },
                        onEdit = {
                            editingAccount = account
                            showAddSheet = true
                        },
                        onDelete = { onDeleteAccount(account.id) }
                    )
                }
            }

            if (state.accountTransfers.isNotEmpty()) {
                item {
                    Text("RECENT TRANSFERS & BILL DEDUCTIONS", style = MaterialTheme.typography.labelSmall, color = RoutineeInkMuted)
                }
                items(state.accountTransfers.take(15), key = { "tr_${it.id}" }) { tr ->
                    TransferHistoryRowCard(
                        transfer = tr,
                        currency = state.currency,
                        onDelete = { onDeleteTransfer(tr.id) }
                    )
                }
            }
        }
    }

    if (showAddSheet) {
        AddEditAccountSheet(
            currency = state.currency,
            existing = editingAccount,
            defaultIsCreditCard = activeTab == "CREDIT_CARDS",
            onDismiss = {
                editingAccount = null
                showAddSheet = false
            },
            onSave = { name, type, lastFour, balance, accentHex, limit, dueDay, stmtDay ->
                val target = editingAccount
                if (target == null || target.id == 0L) {
                    onAddAccount(name, type, lastFour, balance, accentHex, limit, dueDay, stmtDay)
                } else {
                    onUpdateAccount(
                        target.copy(
                            name = name,
                            type = type,
                            lastFour = lastFour,
                            openingBalance = balance,
                            accentHex = accentHex,
                            creditLimit = limit,
                            dueDayOfMonth = dueDay,
                            statementDayOfMonth = stmtDay
                        )
                    )
                }
                editingAccount = null
                showAddSheet = false
            }
        )
    }

    if (showTransferSheet) {
        TransferOrPayBillSheet(
            state = state,
            initialMode = transferInitialMode,
            preselectedToCard = transferToCard,
            preselectedFromBank = transferFromBank,
            onDismiss = { showTransferSheet = false },
            onConfirmTransfer = { type, src, dst, amt, day, note ->
                onRecordTransfer(type, src, dst, amt, day, note)
                showTransferSheet = false
            }
        )
    }

    miniStatementAccount?.let { acc ->
        AccountMiniStatementSheet(
            account = acc,
            state = state,
            onDismiss = { miniStatementAccount = null },
            onPayBillClick = if (state.isCreditCard(acc)) {
                {
                    miniStatementAccount = null
                    transferInitialMode = "CARD_BILL"
                    transferToCard = acc
                    transferFromBank = null
                    showTransferSheet = true
                }
            } else null,
            onDeleteTransfer = onDeleteTransfer
        )
    }
}

@Composable
private fun CreditCardTile(
    card: AccountEntity,
    state: RoutineeUiState,
    onOpenStatement: () -> Unit,
    onPayBill: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val accent = Color(card.accentHex)
    val totalDue = state.creditCardTotalDue(card).coerceAtLeast(0.0)
    val stmtDue = state.creditCardStatementDue(card)
    val unbilled = state.creditCardUnbilledSpend(card)
    val available = state.creditCardAvailableLimit(card)
    val utilRatio = state.creditCardUtilizationRatio(card)
    val utilPct = (utilRatio * 100f).roundToInt()
    val daysLeft = DateUtil.daysUntilDue(card.dueDayOfMonth)

    val utilColor = when {
        utilPct >= 70 -> RoutineeRed
        utilPct >= 30 -> RoutineeAmber
        else -> RoutineeGreen
    }
    val dueLabel = when {
        totalDue <= 0.0 -> "No due"
        daysLeft == 0 -> "Due today"
        daysLeft == 1 -> "Due tomorrow"
        else -> "Due in ${daysLeft}d · ${DateUtil.ordinalDay(card.dueDayOfMonth)}"
    }
    val dueBadgeBg = when {
        totalDue <= 0.0 -> RoutineeGreenSoft
        daysLeft <= 5 -> RoutineeRedSoft
        else -> IncomeIndigoSoft
    }
    val dueBadgeFg = when {
        totalDue <= 0.0 -> RoutineeGreen
        daysLeft <= 5 -> RoutineeRed
        else -> IncomeIndigoPrimary
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onOpenStatement)
            .testTag("credit_card_tile_${card.id}"),
        shape = RoundedCornerShape(22.dp),
        color = RoutineeCardWhite,
        border = BorderStroke(1.dp, RoutineeCardBorder),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.CreditCard, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(card.name, style = MaterialTheme.typography.titleMedium, color = RoutineeInkPrimary)
                        if (card.lastFour.isNotBlank()) {
                            Text("••${card.lastFour}", style = MaterialTheme.typography.bodySmall, color = RoutineeInkMuted)
                        }
                    }
                    Surface(shape = RoundedCornerShape(8.dp), color = dueBadgeBg) {
                        Text(
                            text = dueLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = dueBadgeFg,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = CurrencyFormatter.format(totalDue, state.currency),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (totalDue > 0.0) RoutineeRed else RoutineeGreen
                    )
                    Text("total due", style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp), color = RoutineeInkMuted)
                }
            }

            if (card.creditLimit > 0.0) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            text = "Utilization $utilPct% · Limit ${CurrencyFormatter.format(card.creditLimit, state.currency)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = RoutineeInkMuted
                        )
                        Text(
                            text = "${CurrencyFormatter.format(available, state.currency)} avail",
                            style = MaterialTheme.typography.labelMedium,
                            color = RoutineeTealDark
                        )
                    }
                    LinearProgressIndicator(
                        progress = { utilRatio },
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                        color = utilColor,
                        trackColor = Color(0xFFEDF1EF),
                        strokeCap = StrokeCap.Round
                    )
                }
            }

            if (card.statementDayOfMonth != null) {
                Surface(shape = RoundedCornerShape(12.dp), color = RoutineeFieldBg) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Billed due: ${CurrencyFormatter.format(stmtDue, state.currency)}",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = RoutineeInkPrimary
                        )
                        Text(
                            "Unbilled: ${CurrencyFormatter.format(unbilled, state.currency)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = RoutineeInkMuted
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onPayBill,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = IncomeIndigoPrimary),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pay Bill", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = onOpenStatement,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text("Statement", style = MaterialTheme.typography.labelMedium)
                }
                IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Outlined.Edit, contentDescription = "Edit card", tint = RoutineeInkSecondary, modifier = Modifier.size(17.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete card", tint = RoutineeInkMuted, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun BankAssetTile(
    account: AccountEntity,
    state: RoutineeUiState,
    onOpenStatement: () -> Unit,
    onTransferOrPay: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val accent = Color(account.accentHex)
    val monthSpend = state.accountSpendThisMonth(account.id)
    val billPaid = state.accountTransfers.filter { it.fromAccountId == account.id && it.type == "CARD_BILL" }.sumOf { it.amount }
    val balance = state.bankAccountBalance(account)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onOpenStatement)
            .testTag("bank_account_tile_${account.id}"),
        shape = RoundedCornerShape(20.dp),
        color = RoutineeCardWhite,
        border = BorderStroke(1.dp, RoutineeCardBorder),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(accountTypeIcon(account.type), contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(account.name, style = MaterialTheme.typography.titleMedium, color = RoutineeInkPrimary)
                        Surface(shape = RoundedCornerShape(8.dp), color = accent.copy(alpha = 0.12f)) {
                            Text(
                                text = account.type,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = accent,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    val sub = buildString {
                        if (account.lastFour.isNotBlank()) append("•••• ${account.lastFour} · ")
                        append("Spent ${CurrencyFormatter.format(monthSpend, state.currency)}")
                        if (billPaid > 0.0) append(" · Bills ${CurrencyFormatter.format(billPaid, state.currency)}")
                    }
                    Text(sub, style = MaterialTheme.typography.bodySmall, color = RoutineeInkMuted)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = CurrencyFormatter.format(balance, state.currency),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (balance >= 0) RoutineeTealDark else RoutineeRed
                    )
                    Text("balance", style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp), color = RoutineeInkMuted)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onTransferOrPay,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Transfer / Pay Card", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = onOpenStatement,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("Activity", style = MaterialTheme.typography.labelMedium)
                }
                IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Outlined.Edit, contentDescription = "Edit account", tint = RoutineeInkSecondary, modifier = Modifier.size(17.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete account", tint = RoutineeInkMuted, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun TransferHistoryRowCard(
    transfer: AccountTransferEntity,
    currency: String,
    onDelete: () -> Unit
) {
    val isBill = transfer.type == "CARD_BILL"
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = RoutineeCardWhite,
        border = BorderStroke(1.dp, RoutineeCardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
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
                Text(
                    text = "${transfer.fromAccountName} → ${transfer.toAccountName}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = RoutineeInkPrimary
                )
                Text(
                    text = "${if (isBill) "Card bill paid" else "Transfer"} · ${DateUtil.relativeDateLabel(transfer.dateEpochDay)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = RoutineeInkMuted
                )
            }
            Text(
                text = CurrencyFormatter.format(transfer.amount, currency),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = if (isBill) IncomeIndigoPrimary else RoutineeTealDark
            )
            IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete transfer", tint = RoutineeInkMuted, modifier = Modifier.size(17.dp))
            }
        }
    }
}

@Composable
private fun EmptyAccountsStateCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    ctaLabel: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = RoutineeCardWhite,
        border = BorderStroke(1.dp, RoutineeCardBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 38.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(RoutineeTealSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = RoutineeTeal, modifier = Modifier.size(30.dp))
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(title, style = MaterialTheme.typography.titleLarge, color = RoutineeInkPrimary, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(6.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = RoutineeInkMuted, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(containerColor = RoutineeTeal),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.testTag("accounts_empty_add")
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(ctaLabel)
            }
        }
    }
}

@Composable
private fun AccountHeroMetric(value: String, label: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = color)
        Spacer(modifier = Modifier.height(2.dp))
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = Color.White.copy(alpha = 0.72f))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditAccountSheet(
    currency: String,
    existing: AccountEntity? = null,
    defaultIsCreditCard: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Double, Long, Double, Int, Int?) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val initialType = when {
        existing != null && existing.type == "CARD" -> "CREDIT_CARD"
        existing != null -> existing.type
        defaultIsCreditCard -> "CREDIT_CARD"
        else -> "BANK"
    }
    var name by remember(existing) { mutableStateOf(existing?.name ?: "") }
    var type by remember(existing, defaultIsCreditCard) { mutableStateOf(initialType) }
    var lastFour by remember(existing) { mutableStateOf(existing?.lastFour ?: "") }
    var balanceText by remember(existing) {
        mutableStateOf(
            if (existing != null && existing.openingBalance != 0.0) existing.openingBalance.toLong().toString() else ""
        )
    }
    var creditLimitText by remember(existing) {
        mutableStateOf(
            if (existing != null && existing.creditLimit > 0.0) existing.creditLimit.toLong().toString() else ""
        )
    }
    var dueDayText by remember(existing) {
        mutableStateOf((existing?.dueDayOfMonth ?: 5).toString())
    }
    var statementDayText by remember(existing) {
        mutableStateOf(existing?.statementDayOfMonth?.toString() ?: "")
    }
    var accentHex by remember(existing) { mutableLongStateOf(existing?.accentHex ?: ACCOUNT_ACCENTS.first()) }

    val isCreditCard = type == "CREDIT_CARD"
    val parsedLimit = creditLimitText.toDoubleOrNull() ?: 0.0
    val parsedDueDay = (dueDayText.toIntOrNull() ?: 5).coerceIn(1, 31)
    val parsedStmtDay = statementDayText.toIntOrNull()?.coerceIn(1, 31)
    val ready = name.isNotBlank() && (!isCreditCard || parsedLimit > 0.0)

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
                Text(
                    text = if (existing == null || existing.id == 0L) {
                        if (isCreditCard) "Add Credit Card" else "Add Account"
                    } else {
                        if (isCreditCard) "Edit Credit Card" else "Edit Account"
                    },
                    style = MaterialTheme.typography.headlineSmall,
                    color = RoutineeInkPrimary
                )
                IconButton(onClick = onDismiss) { Icon(Icons.Outlined.Close, contentDescription = "Close") }
            }

            Text("ACCOUNT TYPE", style = MaterialTheme.typography.labelSmall, color = RoutineeInkMuted)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ACCOUNT_TYPES.forEach { spec ->
                    val sel = type == spec.key
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { type = spec.key },
                        shape = RoundedCornerShape(16.dp),
                        color = if (sel) RoutineeTealSoft else RoutineeFieldBg,
                        border = BorderStroke(1.dp, if (sel) RoutineeTeal else RoutineeCardBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(spec.icon, contentDescription = null, tint = if (sel) RoutineeTealDark else RoutineeInkSecondary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(spec.label, style = MaterialTheme.typography.labelLarge, color = if (sel) RoutineeTealDark else RoutineeInkPrimary)
                        }
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = {
                    Text(if (isCreditCard) "Credit card name (e.g. HDFC Millennia, Coral)" else "Account name (e.g. HDFC Savings, SBI)")
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("account_name_input")
            )

            if (isCreditCard) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = creditLimitText,
                        onValueChange = { creditLimitText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Credit Limit ($currency)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(0.55f)
                            .testTag("credit_limit_input")
                    )
                    OutlinedTextField(
                        value = lastFour,
                        onValueChange = { lastFour = it.filter { c -> c.isDigit() }.take(4) },
                        label = { Text("Last 4 digits") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(0.45f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = dueDayText,
                        onValueChange = { str ->
                            val clean = str.filter { it.isDigit() }.take(2)
                            dueDayText = if ((clean.toIntOrNull() ?: 0) > 31) "31" else clean
                        },
                        label = { Text("Bill due day (1–31)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("credit_due_day_input")
                    )
                    OutlinedTextField(
                        value = statementDayText,
                        onValueChange = { str ->
                            val clean = str.filter { it.isDigit() }.take(2)
                            statementDayText = if ((clean.toIntOrNull() ?: 0) > 31) "31" else clean
                        },
                        label = { Text("Statement day (opt)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = balanceText,
                    onValueChange = { balanceText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Current unpaid due ($currency · optional)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = lastFour,
                        onValueChange = { lastFour = it.filter { c -> c.isDigit() }.take(4) },
                        label = { Text("Last 4 digits (optional)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(0.45f)
                    )
                    OutlinedTextField(
                        value = balanceText,
                        onValueChange = { balanceText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Opening ($currency)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(0.55f)
                    )
                }
            }

            Text("COLOR ACCENT", style = MaterialTheme.typography.labelSmall, color = RoutineeInkMuted)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ACCOUNT_ACCENTS.forEach { hex ->
                    val active = accentHex == hex
                    Surface(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .clickable { accentHex = hex },
                        shape = CircleShape,
                        color = Color(hex),
                        border = if (active) BorderStroke(3.dp, RoutineeInkPrimary) else null
                    ) {}
                }
            }

            Button(
                onClick = {
                    val bal = balanceText.toDoubleOrNull() ?: 0.0
                    onSave(
                        name.trim(),
                        type,
                        lastFour.trim(),
                        bal,
                        accentHex,
                        if (isCreditCard) parsedLimit else 0.0,
                        if (isCreditCard) parsedDueDay else 5,
                        if (isCreditCard) parsedStmtDay else null
                    )
                },
                enabled = ready,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("account_save_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (isCreditCard) IncomeIndigoPrimary else RoutineeTeal)
            ) {
                Text(
                    text = if (existing == null || existing.id == 0L) {
                        if (isCreditCard) "Save Credit Card" else "Save Account"
                    } else {
                        "Update"
                    },
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}
