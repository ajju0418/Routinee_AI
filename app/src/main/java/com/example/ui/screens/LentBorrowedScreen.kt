package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NorthEast
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SouthWest
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.LentBorrowedEntity
import com.example.ui.RoutineeUiState
import com.example.ui.theme.NavyHeroEnd
import com.example.ui.theme.NavyHeroStart
import com.example.ui.theme.RoutineeBlue
import com.example.ui.theme.RoutineeCanvas
import com.example.ui.theme.RoutineeCardBorder
import com.example.ui.theme.RoutineeCardWhite
import com.example.ui.theme.RoutineeCyanBorder
import com.example.ui.theme.RoutineeCyanSoft
import com.example.ui.theme.RoutineeCyanTeal
import com.example.ui.theme.RoutineeFieldBg
import com.example.ui.theme.RoutineeGreen
import com.example.ui.theme.RoutineeInkMuted
import com.example.ui.theme.RoutineeInkPrimary
import com.example.ui.theme.RoutineeInkSecondary
import com.example.ui.theme.RoutineeRed
import com.example.ui.theme.RoutineeRedBorder
import com.example.ui.theme.RoutineeRedSoft
import com.example.util.CurrencyFormatter
import com.example.util.DateUtil

@Composable
fun LentBorrowedScreen(
    state: RoutineeUiState,
    onBack: () -> Unit,
    onAddRecord: (String, Double, String, Long, Long?, String) -> Unit,
    onUpdateRecord: (LentBorrowedEntity) -> Unit,
    onRecordPartPayment: (LentBorrowedEntity, Double) -> Unit,
    onToggleSettled: (LentBorrowedEntity) -> Unit,
    onDeleteRecord: (Long) -> Unit
) {
    val context = LocalContext.current
    var showNewSheet by remember { mutableStateOf(false) }
    var sheetInitialType by remember { mutableStateOf("LENT") }
    var editingRecord by remember { mutableStateOf<LentBorrowedEntity?>(null) }
    var partPayTarget by remember { mutableStateOf<LentBorrowedEntity?>(null) }

    val willGet = state.totalYouWillGet
    val owe = state.totalYouOwe
    val net = state.netLentBalance
    val totalGross = (willGet + owe).coerceAtLeast(1.0)
    val lentFraction = if (willGet + owe == 0.0) 0f else (willGet / totalGross).toFloat()

    val statusBadge = when {
        willGet == 0.0 && owe == 0.0 -> "All square"
        net > 0 -> "You'll get back"
        net < 0 -> "Net you owe"
        else -> "Balanced"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RoutineeCanvas)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header with circular white back button + title + subtitle
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onBack)
                        .testTag("lent_back_button"),
                    shape = CircleShape,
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
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = "Lent & Borrowed",
                        style = MaterialTheme.typography.headlineMedium,
                        color = RoutineeInkPrimary
                    )
                    Text(
                        text = "Money between you and friends",
                        style = MaterialTheme.typography.bodyMedium,
                        color = RoutineeInkMuted
                    )
                }
            }
        }

        // Deep Midnight-Indigo Hero Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                shadowElevation = 6.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(NavyHeroStart, NavyHeroEnd)))
                ) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.06f),
                            radius = size.width * 0.34f,
                            center = Offset(size.width * 0.92f, size.height * 0.14f)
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
                                text = "NET BALANCE",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.2.sp),
                                color = Color.White.copy(alpha = 0.65f)
                            )
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = Color.White.copy(alpha = 0.14f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.85f))
                                    )
                                    Text(
                                        text = statusBadge,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.95f)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = CurrencyFormatter.format(net, state.currency),
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontSize = 36.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                        LinearProgressIndicator(
                            progress = { lentFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape),
                            color = RoutineeBlue,
                            trackColor = if (willGet + owe == 0.0) Color.White.copy(alpha = 0.14f) else Color(0xFFFB7185),
                            strokeCap = StrokeCap.Round
                        )

                        Spacer(modifier = Modifier.height(16.dp))
                        // Inner translucent 2-column stats tray
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White.copy(alpha = 0.08f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(RoutineeBlue)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "You'll get",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.78f)
                                        )
                                    }
                                    Text(
                                        text = CurrencyFormatter.format(willGet, state.currency),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 12.dp)
                                        .width(1.dp)
                                        .height(20.dp)
                                        .background(Color.White.copy(alpha = 0.14f))
                                )

                                Row(
                                    modifier = Modifier.weight(1f),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFFFB7185))
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "You owe",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.78f)
                                        )
                                    }
                                    Text(
                                        text = CurrencyFormatter.format(owe, state.currency),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Two Action Cards Side-by-Side (Screenshot 13)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                LentActionCard(
                    title = "I lent",
                    subtitle = "They pay you back",
                    icon = Icons.Outlined.ArrowUpward,
                    accent = RoutineeCyanTeal,
                    softBg = RoutineeCyanSoft,
                    tag = "lent_action_card",
                    onClick = {
                        sheetInitialType = "LENT"
                        showNewSheet = true
                    },
                    modifier = Modifier.weight(1f)
                )
                LentActionCard(
                    title = "I borrowed",
                    subtitle = "You pay them back",
                    icon = Icons.Outlined.ArrowDownward,
                    accent = RoutineeRed,
                    softBg = RoutineeRedSoft,
                    tag = "borrowed_action_card",
                    onClick = {
                        sheetInitialType = "BORROWED"
                        showNewSheet = true
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (state.lentBorrowed.isEmpty()) {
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
                            .padding(horizontal = 26.dp, vertical = 34.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // 3 overlapping pastel icon badges matching Screenshot 13
                        Box(
                            modifier = Modifier.height(60.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                modifier = Modifier
                                    .offset(x = (-42).dp, y = 4.dp)
                                    .size(44.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = RoutineeCyanSoft
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.NorthEast,
                                        contentDescription = null,
                                        tint = RoutineeCyanTeal,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Surface(
                                modifier = Modifier
                                    .offset(x = 42.dp, y = 4.dp)
                                    .size(44.dp),
                                shape = RoundedCornerShape(14.dp),
                                color = RoutineeRedSoft
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.SouthWest,
                                        contentDescription = null,
                                        tint = RoutineeRed,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Surface(
                                modifier = Modifier.size(54.dp),
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFFEEEBFA),
                                shadowElevation = 2.dp
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Group,
                                        contentDescription = null,
                                        tint = Color(0xFF5B4BDB),
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = "Never forget who owes what",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = RoutineeInkPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Log money you lend or borrow, track part-payments, get a reminder on the payback day and nudge friends in one tap.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = RoutineeInkMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Privacy footer outside below empty state card (Screenshot 13)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = RoutineeInkMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Private to you · not counted in spending or your monthly \"Left\"",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                        color = RoutineeInkMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            items(state.lentBorrowed, key = { it.id }) { record ->
                val isLent = record.type == "LENT"
                val accent = if (isLent) RoutineeCyanTeal else RoutineeRed
                val softBg = if (isLent) RoutineeCyanSoft else RoutineeRedSoft
                val remaining = (record.amount - record.paidAmount).coerceAtLeast(0.0)
                val paidRatio = if (record.amount > 0) (record.paidAmount / record.amount).toFloat().coerceIn(0f, 1f) else 0f

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = RoutineeCardWhite,
                    border = BorderStroke(1.dp, if (record.isSettled) RoutineeCardBorder else accent.copy(alpha = 0.25f)),
                    shadowElevation = 2.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(softBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = record.personName.take(2).uppercase(),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = accent
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = record.personName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = RoutineeInkPrimary
                                    )
                                    val sub = buildString {
                                        append(if (isLent) "You lent" else "You borrowed")
                                        append(" · ${DateUtil.relativeDateLabel(record.dateEpochDay)}")
                                        if (record.paybackEpochDay != null && !record.isSettled) {
                                            append(" · Due ${DateUtil.shortDayMonth(record.paybackEpochDay)}")
                                        }
                                    }
                                    Text(sub, style = MaterialTheme.typography.bodySmall, color = RoutineeInkMuted)
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = CurrencyFormatter.format(if (record.isSettled) record.amount else remaining, state.currency),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (record.isSettled) RoutineeInkMuted else accent
                                )
                                Text(
                                    text = if (record.isSettled) "Settled" else "remaining",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    color = if (record.isSettled) RoutineeGreen else RoutineeInkMuted
                                )
                            }
                        }

                        if (record.note.isNotBlank()) {
                            Text(
                                text = record.note,
                                style = MaterialTheme.typography.bodySmall,
                                color = RoutineeInkSecondary
                            )
                        }

                        if (record.paidAmount > 0 && !record.isSettled) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Paid ${CurrencyFormatter.format(record.paidAmount, state.currency)} of ${CurrencyFormatter.format(record.amount, state.currency)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = RoutineeInkMuted
                                )
                                LinearProgressIndicator(
                                    progress = { paidRatio },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(CircleShape),
                                    color = accent,
                                    trackColor = Color(0xFFEDF1EF),
                                    strokeCap = StrokeCap.Round
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (!record.isSettled) {
                                OutlinedButton(
                                    onClick = { partPayTarget = record },
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Part-pay", style = MaterialTheme.typography.labelMedium)
                                }
                                Button(
                                    onClick = { onToggleSettled(record) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Outlined.CheckCircle, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Settle", style = MaterialTheme.typography.labelMedium)
                                }
                                if (isLent) {
                                    IconButton(
                                        onClick = {
                                            val msg = "Hi ${record.personName}, friendly reminder about ${CurrencyFormatter.format(remaining, state.currency)}${if (record.note.isNotBlank()) " (${record.note})" else ""}. Thanks!"
                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, msg)
                                            }
                                            context.startActivity(Intent.createChooser(intent, "Nudge ${record.personName}"))
                                        },
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Icon(Icons.Outlined.Share, contentDescription = "Nudge friend", tint = RoutineeCyanTeal, modifier = Modifier.size(18.dp))
                                    }
                                }
                            } else {
                                TextButton(onClick = { onToggleSettled(record) }) {
                                    Text("Reopen", color = RoutineeCyanTeal)
                                }
                                Spacer(modifier = Modifier.weight(1f))
                            }
                            IconButton(
                                onClick = {
                                    editingRecord = record
                                    showNewSheet = true
                                },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Outlined.Edit, contentDescription = "Edit record", tint = RoutineeInkSecondary, modifier = Modifier.size(17.dp))
                            }
                            IconButton(
                                onClick = { onDeleteRecord(record.id) },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete", tint = RoutineeInkMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNewSheet) {
        NewLentBorrowedSheet(
            currency = state.currency,
            initialType = sheetInitialType,
            existing = editingRecord,
            onDismiss = {
                editingRecord = null
                showNewSheet = false
            },
            onSave = { type, amt, person, dateDay, paybackDay, note ->
                val target = editingRecord
                if (target == null) {
                    onAddRecord(type, amt, person, dateDay, paybackDay, note)
                } else {
                    onUpdateRecord(
                        target.copy(
                            type = type,
                            amount = amt,
                            personName = person,
                            dateEpochDay = dateDay,
                            paybackEpochDay = paybackDay,
                            note = note.trim()
                        )
                    )
                }
                editingRecord = null
                showNewSheet = false
            }
        )
    }

    partPayTarget?.let { target ->
        val remaining = (target.amount - target.paidAmount).coerceAtLeast(0.0)
        var payInput by remember { mutableStateOf("") }
        val amt = payInput.toDoubleOrNull() ?: 0.0
        AlertDialog(
            onDismissRequest = { partPayTarget = null },
            title = { Text("Record Part-Payment") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Remaining for ${target.personName}: ${CurrencyFormatter.format(remaining, state.currency)}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = payInput,
                        onValueChange = { payInput = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Amount paid (${state.currency})") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRecordPartPayment(target, amt)
                        partPayTarget = null
                    },
                    enabled = amt > 0.0,
                    colors = ButtonDefaults.buttonColors(containerColor = RoutineeCyanTeal)
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { partPayTarget = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun LentActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    softBg: Color,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(22.dp),
        color = RoutineeCardWhite,
        border = BorderStroke(1.dp, RoutineeCardBorder),
        shadowElevation = 3.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(softBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = RoutineeInkPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = RoutineeInkMuted
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewLentBorrowedSheet(
    currency: String,
    initialType: String,
    existing: LentBorrowedEntity? = null,
    onDismiss: () -> Unit,
    onSave: (String, Double, String, Long, Long?, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var type by remember(existing) { mutableStateOf(existing?.type ?: initialType) }
    var amountText by remember(existing) {
        mutableStateOf(if (existing != null) existing.amount.toLong().toString() else "")
    }
    var personName by remember(existing) { mutableStateOf(existing?.personName ?: "") }
    var dateEpochDay by remember(existing) { mutableLongStateOf(existing?.dateEpochDay ?: DateUtil.todayEpochDay()) }
    var paybackOption by remember(existing) {
        mutableStateOf(if (existing?.paybackEpochDay != null) "CUSTOM" else "NONE")
    }
    var customPaybackEpochDay by remember(existing) { mutableStateOf(existing?.paybackEpochDay) }
    var note by remember(existing) { mutableStateOf(existing?.note ?: "") }
    var showDatePicker by remember { mutableStateOf(false) }
    var showPaybackDatePicker by remember { mutableStateOf(false) }

    val isLent = type == "LENT"
    val accent = if (isLent) RoutineeCyanTeal else RoutineeRed
    val softTint = if (isLent) RoutineeCyanSoft else RoutineeRedSoft
    val borderTint = if (isLent) RoutineeCyanBorder else RoutineeRedBorder
    val parsedAmt = amountText.toDoubleOrNull() ?: 0.0
    val today = DateUtil.todayEpochDay()

    val paybackDay: Long? = when (paybackOption) {
        "1W" -> dateEpochDay + 7
        "2W" -> dateEpochDay + 14
        "1M" -> dateEpochDay + 30
        "CUSTOM" -> customPaybackEpochDay
        else -> null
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (existing == null) "New record" else "Edit record",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = RoutineeInkPrimary
                )
                Surface(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onDismiss),
                    shape = CircleShape,
                    color = RoutineeFieldBg
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Close, contentDescription = "Close", tint = RoutineeInkPrimary, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Segmented Tray Toggle: I lent | I borrowed (Screenshots 8 & 11)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = RoutineeFieldBg
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(13.dp))
                            .clickable { type = "LENT" },
                        shape = RoundedCornerShape(13.dp),
                        color = if (isLent) RoutineeCyanTeal else Color.Transparent
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ArrowUpward,
                                contentDescription = null,
                                tint = if (isLent) Color.White else RoutineeCyanTeal,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "I lent",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (isLent) Color.White else RoutineeInkPrimary
                            )
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(13.dp))
                            .clickable { type = "BORROWED" },
                        shape = RoundedCornerShape(13.dp),
                        color = if (!isLent) RoutineeRed else Color.Transparent
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ArrowDownward,
                                contentDescription = null,
                                tint = if (!isLent) Color.White else RoutineeRed,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "I borrowed",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (!isLent) Color.White else RoutineeInkPrimary
                            )
                        }
                    }
                }
            }

            // Large Rounded Tinted Amount Box (Screenshots 8 & 11)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp),
                shape = RoundedCornerShape(20.dp),
                color = softTint,
                border = BorderStroke(1.5.dp, borderTint)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = currency,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    BasicTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' }.take(10) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        textStyle = MaterialTheme.typography.displayMedium.copy(
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Bold,
                            color = accent
                        ),
                        cursorBrush = SolidColor(accent),
                        decorationBox = { inner ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (amountText.isEmpty()) {
                                    Text(
                                        text = "0",
                                        fontSize = 34.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = accent.copy(alpha = 0.42f)
                                    )
                                }
                                inner()
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("lent_amount_input")
                    )
                }
            }

            // Person Name field
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isLent) "Who did you lend to?" else "Who did you borrow from?",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = RoutineeInkSecondary
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = RoutineeFieldBg,
                    border = BorderStroke(1.dp, RoutineeCardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PersonOutline,
                            contentDescription = null,
                            tint = RoutineeInkMuted,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        BasicTextField(
                            value = personName,
                            onValueChange = { personName = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = RoutineeInkPrimary),
                            cursorBrush = SolidColor(accent),
                            decorationBox = { inner ->
                                Box {
                                    if (personName.isEmpty()) {
                                        Text("Name", style = MaterialTheme.typography.bodyLarge, color = RoutineeInkMuted)
                                    }
                                    inner()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("lent_name_input")
                        )
                    }
                }
            }

            // Date quick picks
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Date",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = RoutineeInkSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "Today" to today,
                        "Yesterday" to (today - 1)
                    ).forEach { (lbl, day) ->
                        val active = dateEpochDay == day
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { dateEpochDay = day },
                            shape = RoundedCornerShape(50),
                            color = if (active) accent else RoutineeCardWhite,
                            border = if (active) null else BorderStroke(1.dp, RoutineeCardBorder)
                        ) {
                            Text(
                                text = lbl,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) Color.White else RoutineeInkPrimary,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                            )
                        }
                    }
                    val customDateActive = dateEpochDay != today && dateEpochDay != today - 1
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { showDatePicker = true },
                        shape = RoundedCornerShape(50),
                        color = if (customDateActive) accent else RoutineeCardWhite,
                        border = if (customDateActive) null else BorderStroke(1.dp, RoutineeCardBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarToday,
                                contentDescription = null,
                                tint = if (customDateActive) Color.White else RoutineeInkSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (customDateActive) DateUtil.shortDayMonth(dateEpochDay) else "Pick date",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (customDateActive) Color.White else RoutineeInkPrimary
                            )
                        }
                    }
                }
            }

            // Payback quick picks
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (isLent) "When should they pay back?" else "When will you pay back?",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = RoutineeInkSecondary
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("NONE" to "No date", "1W" to "1 week", "2W" to "2 weeks", "1M" to "1 month").forEach { (key, lbl) ->
                        val active = paybackOption == key
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { paybackOption = key },
                            shape = RoundedCornerShape(50),
                            color = if (active) accent else RoutineeCardWhite,
                            border = if (active) null else BorderStroke(1.dp, RoutineeCardBorder)
                        ) {
                            Text(
                                text = lbl,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) Color.White else RoutineeInkPrimary,
                                modifier = Modifier.padding(horizontal = 15.dp, vertical = 10.dp)
                            )
                        }
                    }
                    val customActive = paybackOption == "CUSTOM"
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { showPaybackDatePicker = true },
                        shape = RoundedCornerShape(50),
                        color = if (customActive) accent else RoutineeCardWhite,
                        border = if (customActive) null else BorderStroke(1.dp, RoutineeCardBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarToday,
                                contentDescription = null,
                                tint = if (customActive) Color.White else RoutineeInkSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (customActive && customPaybackEpochDay != null) DateUtil.shortDayMonth(customPaybackEpochDay!!) else "Pick date",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (customActive) Color.White else RoutineeInkPrimary
                            )
                        }
                    }
                }
            }

            // Note input
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Note",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = RoutineeInkSecondary
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = RoutineeFieldBg,
                    border = BorderStroke(1.dp, RoutineeCardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.EditNote,
                            contentDescription = null,
                            tint = RoutineeInkMuted,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        BasicTextField(
                            value = note,
                            onValueChange = { note = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = RoutineeInkPrimary),
                            cursorBrush = SolidColor(accent),
                            decorationBox = { inner ->
                                Box {
                                    if (note.isEmpty()) {
                                        Text(
                                            text = "e.g. Movie tickets, rent share",
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = RoutineeInkMuted
                                        )
                                    }
                                    inner()
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            val ready = parsedAmt > 0.0 && personName.isNotBlank()
            Button(
                onClick = { onSave(type, parsedAmt, personName.trim(), dateEpochDay, paybackDay, note) },
                enabled = ready,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("lent_save_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = accent,
                    contentColor = Color.White,
                    disabledContainerColor = Color(0xFFEBEFF2),
                    disabledContentColor = RoutineeInkMuted
                )
            ) {
                Text(
                    text = if (ready) "Save Record" else "Enter amount and name",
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
                }) { Text("OK", color = accent) }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = pickerState) }
    }

    if (showPaybackDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateUtil.epochDayToUtcMillis(customPaybackEpochDay ?: (dateEpochDay + 7))
        )
        DatePickerDialog(
            onDismissRequest = { showPaybackDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let {
                        customPaybackEpochDay = DateUtil.epochDayFromMillis(it)
                        paybackOption = "CUSTOM"
                    }
                    showPaybackDatePicker = false
                }) { Text("OK", color = accent) }
            },
            dismissButton = { TextButton(onClick = { showPaybackDatePicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = pickerState) }
    }
}
