package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.CurrencyRupee
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.RoutineeDestination
import com.example.ui.RoutineeUiState
import com.example.ui.theme.IncomeIndigoPrimary
import com.example.ui.theme.IncomeIndigoSoft
import com.example.ui.theme.RoutineeAmber
import com.example.ui.theme.RoutineeAmberSoft
import com.example.ui.theme.RoutineeCardBorder
import com.example.ui.theme.RoutineeCardWhite
import com.example.ui.theme.RoutineeDivider
import com.example.ui.theme.RoutineeDrawerBg
import com.example.ui.theme.RoutineeFieldBg
import com.example.ui.theme.RoutineeInkMuted
import com.example.ui.theme.RoutineeInkPrimary
import com.example.ui.theme.RoutineeRed
import com.example.ui.theme.RoutineeRedSoft
import com.example.ui.theme.RoutineeTeal
import com.example.ui.theme.RoutineeTealSoft
import com.example.util.CurrencyFormatter

private val LavenderInk = Color(0xFF6D28D9)
private val LavenderBorder = Color(0xFFC4B5FD)

private data class CurrencyOption(val symbol: String, val code: String, val name: String)

private val SUPPORTED_CURRENCIES = listOf(
    CurrencyOption("₹", "INR", "Indian Rupee"),
    CurrencyOption("$", "USD", "US Dollar"),
    CurrencyOption("€", "EUR", "Euro"),
    CurrencyOption("£", "GBP", "British Pound"),
    CurrencyOption("د.إ", "AED", "UAE Dirham"),
    CurrencyOption("S$", "SGD", "Singapore Dollar"),
    CurrencyOption("A$", "AUD", "Australian Dollar"),
    CurrencyOption("C$", "CAD", "Canadian Dollar"),
    CurrencyOption("¥", "JPY", "Japanese Yen"),
    CurrencyOption("CHF", "CHF", "Swiss Franc"),
    CurrencyOption("NZ$", "NZD", "New Zealand Dollar"),
    CurrencyOption("RM", "MYR", "Malaysian Ringgit"),
    CurrencyOption("฿", "THB", "Thai Baht"),
    CurrencyOption("﷼", "SAR", "Saudi Riyal"),
    CurrencyOption("₩", "KRW", "South Korean Won"),
    CurrencyOption("R$", "BRL", "Brazilian Real"),
    CurrencyOption("R", "ZAR", "South African Rand")
)

@Composable
fun SettingsScreen(
    state: RoutineeUiState,
    onBack: () -> Unit,
    onNavigate: (RoutineeDestination) -> Unit,
    onUpdateProfile: (String, String) -> Unit,
    onUpdateCurrency: (String) -> Unit,
    onRequestExportJson: ((String) -> Unit) -> Unit,
    onRequestExportCsv: () -> String,
    onImportJson: (String) -> Unit,
    onClearAllData: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    var showEditProfile by remember { mutableStateOf(false) }
    var showClearConfirm by remember { mutableStateOf(false) }
    var showCurrencyPicker by remember { mutableStateOf(false) }
    var pendingExportJson by remember { mutableStateOf<String?>(null) }
    var pendingExportCsv by remember { mutableStateOf<String?>(null) }

    // Zero-permission SAF JSON Export launcher
    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val json = pendingExportJson
        pendingExportJson = null
        if (uri != null && json != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
            }.fold(
                onSuccess = { onShowMessage("Backup exported successfully") },
                onFailure = { onShowMessage("Failed to save backup file") }
            )
        }
    }

    // Zero-permission SAF CSV Export launcher
    val createCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        val csv = pendingExportCsv
        pendingExportCsv = null
        if (uri != null && csv != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(csv.toByteArray(Charsets.UTF_8))
                }
            }.fold(
                onSuccess = { onShowMessage("Expenses CSV exported") },
                onFailure = { onShowMessage("Failed to save CSV file") }
            )
        }
    }

    // Zero-permission SAF JSON Restore launcher
    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
            }.fold(
                onSuccess = { content ->
                    if (!content.isNullOrBlank()) {
                        onImportJson(content)
                    } else {
                        onShowMessage("Selected file is empty")
                    }
                },
                onFailure = { onShowMessage("Could not read backup file") }
            )
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RoutineeDrawerBg)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header with Elevated Rounded-Square Back Button + Centered Bold Title (Screenshot 10)
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onBack)
                        .align(Alignment.CenterStart)
                        .testTag("settings_back_button"),
                    shape = RoundedCornerShape(14.dp),
                    color = RoutineeCardWhite,
                    shadowElevation = 2.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.ChevronLeft,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = RoutineeInkPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = RoutineeInkPrimary,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }

        // Profile Card (Screenshot 10)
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
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        modifier = Modifier.size(76.dp),
                        shape = CircleShape,
                        color = IncomeIndigoSoft,
                        border = BorderStroke(2.dp, LavenderBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = state.settings.initials,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold
                                ),
                                color = LavenderInk
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = state.settings.name,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = RoutineeInkPrimary
                        )
                        Surface(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .clickable { showEditProfile = true }
                                .testTag("settings_edit_profile"),
                            shape = RoundedCornerShape(9.dp),
                            color = IncomeIndigoSoft,
                            border = BorderStroke(1.dp, Color(0xFFDDD6FE))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = "Edit profile",
                                    tint = LavenderInk,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                    if (state.settings.email.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = state.settings.email,
                            style = MaterialTheme.typography.bodyMedium,
                            color = RoutineeInkMuted
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = RoutineeFieldBg,
                        border = BorderStroke(1.dp, RoutineeCardBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarToday,
                                contentDescription = null,
                                tint = RoutineeInkMuted,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Since ${state.settings.memberSince}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = RoutineeInkMuted
                            )
                        }
                    }
                }
            }
        }

        // 4-Column Stats Card with Vertical Dividers & Exact Colored Counts (Screenshot 10)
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
                        .padding(vertical = 18.dp, horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SettingsStatItem(state.habitsWithStats.size.toString(), "HABITS", RoutineeTeal, Modifier.weight(1f))
                    SettingsStatDivider()
                    SettingsStatItem(state.goals.size.toString(), "GOALS", RoutineeRed, Modifier.weight(1f))
                    SettingsStatDivider()
                    SettingsStatItem(state.tasks.size.toString(), "TASKS", LavenderInk, Modifier.weight(1f))
                    SettingsStatDivider()
                    SettingsStatItem(
                        value = if (state.totalSavingsAllTime > 0) CurrencyFormatter.format(state.totalSavingsAllTime, state.currency) else "—",
                        label = "SAVED",
                        color = RoutineeTeal,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // DATA & BACKUP Section
        item {
            Text(
                text = "DATA & BACKUP",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                color = RoutineeInkMuted,
                modifier = Modifier.padding(start = 4.dp)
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
                Column {
                    SettingsActionRow(
                        icon = Icons.Outlined.CloudUpload,
                        iconTint = RoutineeTeal,
                        iconBg = RoutineeTealSoft,
                        title = "Export Backup (JSON)",
                        subtitle = "Save all offline finance, goal, task & habit data to a file",
                        tag = "settings_export_json",
                        onClick = {
                            onRequestExportJson { json ->
                                pendingExportJson = json
                                createDocumentLauncher.launch("pockee_backup.json")
                            }
                        }
                    )
                    HorizontalDivider(color = RoutineeDivider, modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsActionRow(
                        icon = Icons.Outlined.FileDownload,
                        iconTint = RoutineeAmber,
                        iconBg = RoutineeAmberSoft,
                        title = "Export Expenses (CSV)",
                        subtitle = "Download all expenses for Excel or Google Sheets",
                        tag = "settings_export_csv",
                        onClick = {
                            pendingExportCsv = onRequestExportCsv()
                            createCsvLauncher.launch("pockee_expenses.csv")
                        }
                    )
                    HorizontalDivider(color = RoutineeDivider, modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsActionRow(
                        icon = Icons.Outlined.CloudDownload,
                        iconTint = IncomeIndigoPrimary,
                        iconBg = IncomeIndigoSoft,
                        title = "Restore Backup (JSON)",
                        subtitle = "Import a previously saved pockee or Routinee backup file",
                        tag = "settings_import_json",
                        onClick = {
                            openDocumentLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                        }
                    )
                    HorizontalDivider(color = RoutineeDivider, modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsActionRow(
                        icon = Icons.Outlined.DeleteForever,
                        iconTint = RoutineeRed,
                        iconBg = RoutineeRedSoft,
                        title = "Clear All Data",
                        subtitle = "Reset all transactions, budgets, tasks & habits",
                        tag = "settings_clear_data",
                        onClick = { showClearConfirm = true }
                    )
                }
            }
        }

        // PREFERENCES Section (Clean personal edition — no Partner/Couple/Subscription)
        item {
            Text(
                text = "PREFERENCES",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                color = RoutineeInkMuted,
                modifier = Modifier.padding(start = 4.dp)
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
                Column {
                    SettingsActionRow(
                        icon = Icons.Outlined.AccountBalance,
                        iconTint = RoutineeTeal,
                        iconBg = RoutineeTealSoft,
                        title = "Bank Accounts & Cards",
                        subtitle = "${state.accounts.size} linked account(s) & cards",
                        tag = "settings_accounts",
                        onClick = { onNavigate(RoutineeDestination.ACCOUNTS) }
                    )
                    HorizontalDivider(color = RoutineeDivider, modifier = Modifier.padding(horizontal = 16.dp))
                    SettingsActionRow(
                        icon = Icons.Outlined.BarChart,
                        iconTint = LavenderInk,
                        iconBg = IncomeIndigoSoft,
                        title = "Analytics",
                        subtitle = "Your full performance report",
                        tag = "settings_analytics",
                        onClick = { onNavigate(RoutineeDestination.ANALYTICS) }
                    )
                    HorizontalDivider(color = RoutineeDivider, modifier = Modifier.padding(horizontal = 16.dp))
                    val activeCurrencyInfo = SUPPORTED_CURRENCIES.firstOrNull { it.symbol == state.currency }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showCurrencyPicker = true }
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .testTag("settings_currency_row"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(RoutineeAmberSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.CurrencyRupee, contentDescription = null, tint = RoutineeAmber, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column {
                                Text("Currency", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = RoutineeInkPrimary)
                                Text(
                                    activeCurrencyInfo?.let { "${it.symbol} · ${it.code} (${it.name})" } ?: state.currency,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = RoutineeInkMuted
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = RoutineeTealSoft
                        ) {
                            Text(
                                text = "${state.currency}  ▾",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = RoutineeTeal,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                    HorizontalDivider(color = RoutineeDivider, modifier = Modifier.padding(horizontal = 16.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(RoutineeFieldBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.Info, contentDescription = null, tint = RoutineeInkMuted, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text("pockee Personal Edition", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = RoutineeInkPrimary)
                            Text("v2.0.1 · 100% offline local storage · All features unlocked", style = MaterialTheme.typography.bodySmall, color = RoutineeInkMuted)
                        }
                    }
                }
            }
        }
    }

    if (showEditProfile) {
        var nameInput by remember { mutableStateOf(state.settings.name) }
        var emailInput by remember { mutableStateOf(state.settings.email) }
        AlertDialog(
            onDismissRequest = { showEditProfile = false },
            title = { Text("Edit Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Your Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text("Email (optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateProfile(nameInput, emailInput)
                        showEditProfile = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoutineeTeal)
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfile = false }) { Text("Cancel") }
            }
        )
    }

    if (showCurrencyPicker) {
        var currencySearch by remember { mutableStateOf("") }
        val filteredCurrencies = remember(currencySearch) {
            val q = currencySearch.trim().lowercase()
            if (q.isEmpty()) SUPPORTED_CURRENCIES else SUPPORTED_CURRENCIES.filter {
                it.code.lowercase().contains(q) || it.name.lowercase().contains(q) || it.symbol.lowercase().contains(q)
            }
        }
        AlertDialog(
            onDismissRequest = { showCurrencyPicker = false },
            title = { Text("Select Currency") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = currencySearch,
                        onValueChange = { currencySearch = it },
                        placeholder = { Text("Search INR, USD, EUR...") },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Column(
                        modifier = Modifier
                            .height(280.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        filteredCurrencies.forEach { opt ->
                            val selected = state.currency == opt.symbol
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        onUpdateCurrency(opt.symbol)
                                        showCurrencyPicker = false
                                    },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) RoutineeTealSoft else RoutineeFieldBg
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text(opt.symbol, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = RoutineeTeal)
                                        Column {
                                            Text(opt.code, style = MaterialTheme.typography.labelLarge, color = RoutineeInkPrimary)
                                            Text(opt.name, style = MaterialTheme.typography.bodySmall, color = RoutineeInkMuted)
                                        }
                                    }
                                    if (selected) {
                                        Icon(Icons.Outlined.Check, contentDescription = null, tint = RoutineeTeal, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCurrencyPicker = false }) { Text("Close", color = RoutineeTeal) }
            }
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            title = { Text("Clear all local data?") },
            text = { Text("This removes all saved expenses, accounts, budgets, incomes, savings, goals, lent/borrowed records, tasks, and habits from this device. Consider exporting a JSON backup first.") },
            confirmButton = {
                Button(
                    onClick = {
                        onClearAllData()
                        showClearConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RoutineeRed)
                ) { Text("Clear Everything") }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SettingsStatDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(30.dp)
            .background(RoutineeDivider)
    )
}

@Composable
private fun SettingsStatItem(
    value: String,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold
            ),
            color = color,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 0.8.sp),
            color = RoutineeInkMuted
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    title: String,
    subtitle: String,
    tag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = RoutineeInkPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = RoutineeInkMuted)
        }
        Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = RoutineeInkMuted)
    }
}
