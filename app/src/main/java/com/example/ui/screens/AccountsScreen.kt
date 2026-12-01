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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import com.example.ui.RoutineeUiState
import com.example.ui.theme.BudgetPurpleEnd
import com.example.ui.theme.BudgetPurpleStart
import com.example.ui.theme.IncomeIndigoPrimary
import com.example.ui.theme.NavyHeroEnd
import com.example.ui.theme.NavyHeroStart
import com.example.ui.theme.RoutineeAmber
import com.example.ui.theme.RoutineeCanvas
import com.example.ui.theme.RoutineeCardBorder
import com.example.ui.theme.RoutineeCardWhite
import com.example.ui.theme.RoutineeCoralPink
import com.example.ui.theme.RoutineeCyanTeal
import com.example.ui.theme.RoutineeFieldBg
import com.example.ui.theme.RoutineeGreen
import com.example.ui.theme.RoutineeInkMuted
import com.example.ui.theme.RoutineeInkPrimary
import com.example.ui.theme.RoutineeInkSecondary
import com.example.ui.theme.RoutineeMintBright
import com.example.ui.theme.RoutineeRed
import com.example.ui.theme.RoutineeTeal
import com.example.ui.theme.RoutineeTealDark
import com.example.ui.theme.RoutineeTealSoft
import com.example.util.CurrencyFormatter

private data class AccountTypeSpec(
    val key: String,
    val label: String,
    val icon: ImageVector
)

private val ACCOUNT_TYPES = listOf(
    AccountTypeSpec("BANK", "Bank", Icons.Outlined.AccountBalance),
    AccountTypeSpec("CARD", "Card", Icons.Outlined.CreditCard),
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
    return ACCOUNT_TYPES.firstOrNull { it.key.equals(type, ignoreCase = true) }?.icon
        ?: Icons.Outlined.AccountBalance
}

@Composable
fun AccountsScreen(
    state: RoutineeUiState,
    onBack: () -> Unit,
    onAddAccount: (String, String, String, Double, Long) -> Unit,
    onUpdateAccount: (AccountEntity) -> Unit,
    onDeleteAccount: (Long) -> Unit
) {
    var showSheet by remember { mutableStateOf(false) }
    var editingAccount by remember { mutableStateOf<AccountEntity?>(null) }

    val totalMonthLinkedSpend = state.accounts.sumOf { state.accountSpendThisMonth(it.id) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RoutineeCanvas)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = RoutineeInkPrimary
                    )
                }
                Text(
                    text = "Accounts & Cards",
                    style = MaterialTheme.typography.titleLarge,
                    color = RoutineeInkPrimary,
                    modifier = Modifier.align(Alignment.Center)
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(38.dp)
                        .clip(CircleShape)
                        .clickable {
                            editingAccount = null
                            showSheet = true
                        }
                        .testTag("accounts_add_button"),
                    shape = CircleShape,
                    color = RoutineeTeal
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Add, contentDescription = "Add account", tint = Color.White, modifier = Modifier.size(21.dp))
                    }
                }
            }
        }

        // Royal Indigo & Navy Hero Summary Card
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
                            text = "TOTAL ACCOUNT BALANCE",
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                            color = Color.White.copy(alpha = 0.78f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = CurrencyFormatter.format(state.totalAccountsNetBalance, state.currency),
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
                                AccountHeroMetric(state.accounts.size.toString(), "ACCOUNTS", Color.White, Modifier.weight(1f))
                                Box(modifier = Modifier.width(1.dp).height(26.dp).background(Color.White.copy(alpha = 0.16f)))
                                AccountHeroMetric(
                                    CurrencyFormatter.format(state.totalAccountsOpeningBalance, state.currency),
                                    "OPENING",
                                    RoutineeMintBright,
                                    Modifier.weight(1f)
                                )
                                Box(modifier = Modifier.width(1.dp).height(26.dp).background(Color.White.copy(alpha = 0.16f)))
                                AccountHeroMetric(
                                    CurrencyFormatter.format(totalMonthLinkedSpend, state.currency),
                                    "THIS MONTH",
                                    RoutineeAmber,
                                    Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (state.accounts.isEmpty()) {
            item {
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
                            .padding(horizontal = 24.dp, vertical = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(RoutineeTealSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.AccountBalance, contentDescription = null, tint = RoutineeTeal, modifier = Modifier.size(30.dp))
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No accounts or cards yet",
                            style = MaterialTheme.typography.titleLarge,
                            color = RoutineeInkPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Add your bank accounts, credit cards, UPI handles, or cash wallets to tag transactions cleanly.",
                            style = MaterialTheme.typography.bodySmall,
                            color = RoutineeInkMuted,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = {
                                editingAccount = null
                                showSheet = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = RoutineeTeal),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.testTag("accounts_empty_add")
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Account or Card")
                        }
                    }
                }
            }
        } else {
            items(state.accounts, key = { it.id }) { account ->
                val accent = Color(account.accentHex)
                val allTimeSpend = state.accountSpendAllTime(account.id)
                val monthSpend = state.accountSpendThisMonth(account.id)
                val netBalance = account.openingBalance - allTimeSpend

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = RoutineeCardWhite,
                    border = BorderStroke(1.dp, RoutineeCardBorder),
                    shadowElevation = 2.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(accent.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = accountTypeIcon(account.type),
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = account.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = RoutineeInkPrimary
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = accent.copy(alpha = 0.12f)
                                    ) {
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
                                    append("Spent ${CurrencyFormatter.format(monthSpend, state.currency)} this month")
                                }
                                Text(sub, style = MaterialTheme.typography.bodySmall, color = RoutineeInkMuted)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = CurrencyFormatter.format(netBalance, state.currency),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (netBalance >= 0) RoutineeTealDark else RoutineeRed
                                )
                                Text("balance", style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp), color = RoutineeInkMuted)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    editingAccount = account
                                    showSheet = true
                                },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Outlined.Edit, contentDescription = "Edit account", tint = RoutineeInkSecondary, modifier = Modifier.size(18.dp))
                            }
                            IconButton(
                                onClick = { onDeleteAccount(account.id) },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete account", tint = RoutineeInkMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSheet) {
        AddEditAccountSheet(
            currency = state.currency,
            existing = editingAccount,
            onDismiss = { showSheet = false },
            onSave = { name, type, lastFour, balance, accentHex ->
                val target = editingAccount
                if (target == null) {
                    onAddAccount(name, type, lastFour, balance, accentHex)
                } else {
                    onUpdateAccount(
                        target.copy(
                            name = name,
                            type = type,
                            lastFour = lastFour,
                            openingBalance = balance,
                            accentHex = accentHex
                        )
                    )
                }
                showSheet = false
            }
        )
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
    onDismiss: () -> Unit,
    onSave: (String, String, String, Double, Long) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember(existing) { mutableStateOf(existing?.name ?: "") }
    var type by remember(existing) { mutableStateOf(existing?.type ?: "BANK") }
    var lastFour by remember(existing) { mutableStateOf(existing?.lastFour ?: "") }
    var balanceText by remember(existing) {
        mutableStateOf(
            if (existing != null && existing.openingBalance != 0.0) existing.openingBalance.toLong().toString() else ""
        )
    }
    var accentHex by remember(existing) { mutableLongStateOf(existing?.accentHex ?: ACCOUNT_ACCENTS.first()) }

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
                Text(
                    text = if (existing == null) "Add Account or Card" else "Edit Account",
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
                label = { Text("Account / Card name (e.g. HDFC Savings, Coral Card)") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("account_name_input")
            )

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
                    onSave(name.trim(), type, lastFour.trim(), bal, accentHex)
                },
                enabled = name.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("account_save_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RoutineeTeal)
            ) {
                Text(if (existing == null) "Save Account" else "Update Account", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}
