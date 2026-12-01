package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.local.GoalEntity
import com.example.data.local.HabitEntity
import com.example.data.local.TaskEntity
import com.example.ui.HabitWithStats
import com.example.ui.theme.RoutineeAmber
import com.example.ui.theme.RoutineeAmberSoft
import com.example.ui.theme.RoutineeCardBorder
import com.example.ui.theme.RoutineeCardWhite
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
import com.example.ui.theme.TaskPurpleStart
import com.example.util.CurrencyFormatter
import com.example.util.DateUtil

val HABIT_CATEGORIES = listOf("Health", "Learning", "Finance", "Productivity", "Personal", "General")
val TASK_PRIORITIES = listOf("Low", "Medium", "High")
val TASK_CATEGORIES = listOf("Bills", "Finance", "Work", "Home", "Personal", "Health")

private data class PresetHabitSpec(
    val title: String,
    val emoji: String,
    val category: String,
    val accentHex: Long
)

private val PRESET_HABITS = listOf(
    PresetHabitSpec("Drink 2L water", "💧", "Health", 0xFF0284A8L),
    PresetHabitSpec("Walk 8,000 steps", "🏃", "Health", 0xFF0D7C66L),
    PresetHabitSpec("Sleep by 11 PM", "🛌", "Health", 0xFF6C3FC5L),
    PresetHabitSpec("Track every expense", "💰", "Finance", 0xFF0D7C66L),
    PresetHabitSpec("No impulse spending", "🛡️", "Finance", 0xFFEC4899L),
    PresetHabitSpec("Read 20 minutes", "📖", "Learning", 0xFFF5A623L),
    PresetHabitSpec("Practice a skill", "✍️", "Learning", 0xFF4F46E5L),
    PresetHabitSpec("Plan tomorrow's 3 tasks", "🎯", "Productivity", 0xFF6C3FC5L),
    PresetHabitSpec("Meditate 10 minutes", "🧘", "Personal", 0xFF10B981L)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddOrEditTaskSheet(
    existing: TaskEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Long?, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember(existing) { mutableStateOf(existing?.title ?: "") }
    var description by remember(existing) { mutableStateOf(existing?.description ?: "") }
    var priority by remember(existing) { mutableStateOf(existing?.priority ?: "Medium") }
    var dueDateEpochDay by remember(existing) { mutableStateOf(existing?.dueDateEpochDay) }
    var category by remember(existing) { mutableStateOf(existing?.category ?: "") }
    var showDueDatePicker by remember { mutableStateOf(false) }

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
                    text = if (existing == null) "New Task" else "Edit Task",
                    style = MaterialTheme.typography.headlineSmall,
                    color = RoutineeInkPrimary
                )
                IconButton(onClick = onDismiss) { Icon(Icons.Outlined.Close, contentDescription = "Close") }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Task name") },
                placeholder = { Text("e.g. Pay electricity bill") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("task_title_input")
            )

            Text("PRIORITY", style = MaterialTheme.typography.labelSmall, color = RoutineeInkMuted)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TASK_PRIORITIES.forEach { p ->
                    val sel = priority == p
                    val tint = when (p) {
                        "High" -> RoutineeRed
                        "Medium" -> RoutineeAmber
                        else -> RoutineeTeal
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { priority = p },
                        shape = RoundedCornerShape(14.dp),
                        color = if (sel) tint.copy(alpha = 0.14f) else RoutineeFieldBg,
                        border = BorderStroke(1.dp, if (sel) tint else RoutineeCardBorder)
                    ) {
                        Text(
                            text = p,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (sel) tint else RoutineeInkPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        )
                    }
                }
            }

            Text("DUE DATE · OPTIONAL", style = MaterialTheme.typography.labelSmall, color = RoutineeInkMuted)
            val today = DateUtil.todayEpochDay()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    null to "No date",
                    today to "Today",
                    (today + 1) to "Tomorrow"
                ).forEach { (dayVal, lbl) ->
                    val active = dueDateEpochDay == dayVal
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { dueDateEpochDay = dayVal },
                        shape = RoundedCornerShape(16.dp),
                        color = if (active) TaskPurpleStart else RoutineeFieldBg,
                        border = if (active) null else BorderStroke(1.dp, RoutineeCardBorder)
                    ) {
                        Text(
                            text = lbl,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) Color.White else RoutineeInkPrimary,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                        )
                    }
                }
                val isCustomDue = dueDateEpochDay != null && dueDateEpochDay != today && dueDateEpochDay != today + 1
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { showDueDatePicker = true },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isCustomDue) TaskPurpleStart else RoutineeFieldBg,
                    border = if (isCustomDue) null else BorderStroke(1.dp, RoutineeCardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Outlined.CalendarToday,
                            contentDescription = null,
                            tint = if (isCustomDue) Color.White else RoutineeInkSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isCustomDue) DateUtil.shortDayMonth(dueDateEpochDay!!) else "Pick date",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isCustomDue) Color.White else RoutineeInkPrimary
                        )
                    }
                }
            }

            Text("CATEGORY · OPTIONAL", style = MaterialTheme.typography.labelSmall, color = RoutineeInkMuted)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TASK_CATEGORIES.forEach { cat ->
                    val sel = category == cat
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { category = if (sel) "" else cat },
                        shape = RoundedCornerShape(16.dp),
                        color = if (sel) RoutineeTealSoft else RoutineeFieldBg,
                        border = BorderStroke(1.dp, if (sel) RoutineeTeal else RoutineeCardBorder)
                    ) {
                        Text(
                            text = cat,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (sel) RoutineeTealDark else RoutineeInkPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Notes (optional)") },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { onSave(title.trim(), description.trim(), priority, dueDateEpochDay, category) },
                enabled = title.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("task_save_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TaskPurpleStart)
            ) {
                Text(
                    if (existing == null) "Create Task" else "Update Task",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }

    if (showDueDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateUtil.epochDayToUtcMillis(dueDateEpochDay ?: DateUtil.todayEpochDay())
        )
        DatePickerDialog(
            onDismissRequest = { showDueDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { dueDateEpochDay = DateUtil.epochDayFromMillis(it) }
                    showDueDatePicker = false
                }) { Text("OK", color = TaskPurpleStart) }
            },
            dismissButton = { TextButton(onClick = { showDueDatePicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = pickerState) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddOrEditHabitSheet(
    existing: HabitEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, Long, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember(existing) { mutableStateOf(existing?.title ?: "") }
    var category by remember(existing) { mutableStateOf(existing?.category ?: HABIT_CATEGORIES.first()) }
    val emojis = listOf("🔥", "💧", "🏃", "📖", "🧘", "💰", "🥗", "🛌", "✍️", "🎯")
    val colors = listOf(0xFF0D7C66L, 0xFF6C3FC5L, 0xFFF5A623L, 0xFFEC4899L, 0xFF38BDF8L)
    var chosenEmoji by remember(existing) { mutableStateOf(existing?.emoji ?: emojis.first()) }
    var chosenColor by remember(existing) { mutableLongStateOf(existing?.accentHex ?: colors.first()) }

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
                    if (existing == null) "New Daily Habit" else "Edit Habit",
                    style = MaterialTheme.typography.headlineSmall,
                    color = RoutineeInkPrimary
                )
                IconButton(onClick = onDismiss) { Icon(Icons.Outlined.Close, contentDescription = "Close") }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Habit name") },
                placeholder = { Text("e.g. No impulse spending, Walk 8k steps") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("habit_title_input")
            )

            Text("CATEGORY", style = MaterialTheme.typography.labelSmall, color = RoutineeInkMuted)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HABIT_CATEGORIES.forEach { cat ->
                    val sel = category == cat
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { category = cat },
                        shape = RoundedCornerShape(16.dp),
                        color = if (sel) Color(chosenColor).copy(alpha = 0.14f) else RoutineeFieldBg,
                        border = BorderStroke(1.dp, if (sel) Color(chosenColor) else RoutineeCardBorder)
                    ) {
                        Text(
                            text = cat,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (sel) Color(chosenColor) else RoutineeInkPrimary,
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Text("ICON", style = MaterialTheme.typography.labelSmall, color = RoutineeInkMuted)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                emojis.forEach { emoji ->
                    Surface(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { chosenEmoji = emoji },
                        shape = RoundedCornerShape(12.dp),
                        color = if (chosenEmoji == emoji) RoutineeTealSoft else Color(0xFFF3F4F6),
                        border = if (chosenEmoji == emoji) BorderStroke(1.5.dp, RoutineeTeal) else null
                    ) {
                        Box(contentAlignment = Alignment.Center) { Text(emoji, fontSize = 20.sp) }
                    }
                }
            }

            Text("COLOR", style = MaterialTheme.typography.labelSmall, color = RoutineeInkMuted)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                colors.forEach { hex ->
                    val c = Color(hex)
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(c)
                            .clickable { chosenColor = hex },
                        contentAlignment = Alignment.Center
                    ) {
                        if (chosenColor == hex) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            Button(
                onClick = { onSave(title.trim(), chosenEmoji, chosenColor, category) },
                enabled = title.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("habit_save_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(chosenColor))
            ) {
                Text(
                    if (existing == null) "Start Habit" else "Update Habit",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoAddHabitsSheet(
    existingTitles: Set<String>,
    onDismiss: () -> Unit,
    onAddBulk: (List<HabitEntity>) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var filterCat by remember { mutableStateOf("All") }
    val selectedIndices = remember { mutableStateListOf<Int>() }

    val visibleSpecs = remember(filterCat) {
        PRESET_HABITS.mapIndexedNotNull { idx, spec ->
            if (filterCat == "All" || spec.category == filterCat) idx to spec else null
        }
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(RoutineeTealSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = RoutineeTeal, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Auto-add Habits", style = MaterialTheme.typography.headlineSmall, color = RoutineeInkPrimary)
                        Text("Pick proven daily routines", style = MaterialTheme.typography.bodySmall, color = RoutineeInkMuted)
                    }
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Outlined.Close, contentDescription = "Close") }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                (listOf("All") + PRESET_HABITS.map { it.category }.distinct()).forEach { cat ->
                    val sel = filterCat == cat
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { filterCat = cat },
                        shape = RoundedCornerShape(16.dp),
                        color = if (sel) RoutineeTeal else RoutineeFieldBg,
                        border = if (sel) null else BorderStroke(1.dp, RoutineeCardBorder)
                    ) {
                        Text(
                            text = cat,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (sel) Color.White else RoutineeInkPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            visibleSpecs.forEach { (idx, spec) ->
                val alreadyAdded = existingTitles.any { it.equals(spec.title, ignoreCase = true) }
                val checked = idx in selectedIndices
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(enabled = !alreadyAdded) {
                            if (checked) selectedIndices.remove(idx) else selectedIndices.add(idx)
                        },
                    shape = RoundedCornerShape(16.dp),
                    color = if (checked) RoutineeTealSoft else RoutineeCardWhite,
                    border = BorderStroke(1.dp, if (checked) RoutineeTeal else RoutineeCardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked || alreadyAdded,
                            enabled = !alreadyAdded,
                            onCheckedChange = {
                                if (!alreadyAdded) {
                                    if (checked) selectedIndices.remove(idx) else selectedIndices.add(idx)
                                }
                            },
                            colors = CheckboxDefaults.colors(checkedColor = RoutineeTeal)
                        )
                        Text(spec.emoji, fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(spec.title, style = MaterialTheme.typography.titleSmall, color = RoutineeInkPrimary)
                            Text(if (alreadyAdded) "${spec.category} · Already added" else spec.category, style = MaterialTheme.typography.bodySmall, color = RoutineeInkMuted)
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val toCreate = selectedIndices.mapNotNull { idx ->
                        val spec = PRESET_HABITS.getOrNull(idx) ?: return@mapNotNull null
                        HabitEntity(
                            title = spec.title,
                            emoji = spec.emoji,
                            accentHex = spec.accentHex,
                            category = spec.category
                        )
                    }
                    onAddBulk(toCreate)
                    onDismiss()
                },
                enabled = selectedIndices.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RoutineeTeal)
            ) {
                Text("Add Selected (${selectedIndices.size})", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}

@Composable
fun HabitCalendarModal(
    item: HabitWithStats,
    loggedDays: Set<Long>,
    onToggleDate: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val today = DateUtil.todayEpochDay()
    val currentYM = remember { DateUtil.currentYearMonth() }
    var year by remember { mutableStateOf(currentYM.first) }
    var month by remember { mutableStateOf(currentYM.second) }

    val daysInMonth = DateUtil.daysInMonth(year, month)
    val startOffset = DateUtil.firstDayOfWeekOfMonth(year, month) // 0=Sun..6=Sat
    val monthCompletedCount = (1..daysInMonth).count { day ->
        DateUtil.epochDayOf(year, month, day) in loggedDays
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = RoutineeCardWhite,
            shadowElevation = 8.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Teal Hero Header matching Habit Calendar screenshot
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(RoutineeTeal)
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("HABIT CALENDAR", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                            Text(
                                "${item.habit.emoji} ${item.habit.title}",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Outlined.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            val (ny, nm) = DateUtil.shiftYearMonth(year, month, -1)
                            year = ny
                            month = nm
                        }) {
                            Icon(Icons.Outlined.ChevronLeft, contentDescription = "Previous month", tint = Color.White)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(DateUtil.monthYearLabel(year, month), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                            Text("$monthCompletedCount / $daysInMonth days checked", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.82f))
                        }
                        IconButton(onClick = {
                            val (ny, nm) = DateUtil.shiftYearMonth(year, month, 1)
                            year = ny
                            month = nm
                        }) {
                            Icon(Icons.Outlined.ChevronRight, contentDescription = "Next month", tint = Color.White)
                        }
                    }
                }

                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Weekday headers Sun-Sat
                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("S", "M", "T", "W", "T", "F", "S").forEach { d ->
                            Text(
                                text = d,
                                style = MaterialTheme.typography.labelSmall,
                                color = RoutineeInkMuted,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Calendar Grid
                    val totalCells = startOffset + daysInMonth
                    val rowCount = (totalCells + 6) / 7
                    for (r in 0 until rowCount) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            for (c in 0 until 7) {
                                val cellIdx = r * 7 + c
                                val dayNum = cellIdx - startOffset + 1
                                if (dayNum !in 1..daysInMonth) {
                                    Spacer(modifier = Modifier.weight(1f).aspectRatio(1f))
                                } else {
                                    val epochDay = DateUtil.epochDayOf(year, month, dayNum)
                                    val isFuture = epochDay > today
                                    val isToday = epochDay == today
                                    val isDone = epochDay in loggedDays
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(CircleShape)
                                            .clickable(enabled = !isFuture) { onToggleDate(epochDay) }
                                            .testTag("calendar_day_$dayNum"),
                                        shape = CircleShape,
                                        color = when {
                                            isDone -> RoutineeTeal
                                            isToday -> RoutineeTealSoft
                                            else -> Color.Transparent
                                        },
                                        border = if (isToday && !isDone) BorderStroke(1.5.dp, RoutineeTeal) else null
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = dayNum.toString(),
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontWeight = if (isDone || isToday) FontWeight.Bold else FontWeight.Medium
                                                ),
                                                color = when {
                                                    isDone -> Color.White
                                                    isFuture -> RoutineeInkMuted.copy(alpha = 0.45f)
                                                    isToday -> RoutineeTealDark
                                                    else -> RoutineeInkPrimary
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = RoutineeDivider)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.LocalFireDepartment, contentDescription = null, tint = RoutineeAmber, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Current: ${item.currentStreak}d", style = MaterialTheme.typography.labelLarge, color = RoutineeInkPrimary)
                        }
                        Text("Best: ${item.bestStreak}d", style = MaterialTheme.typography.labelLarge, color = RoutineeTeal)
                    }
                    Text(
                        text = "Tap any date up to today to toggle completion & recalculate streaks.",
                        style = MaterialTheme.typography.bodySmall,
                        color = RoutineeInkMuted
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddOrEditGoalSheet(
    currency: String,
    existing: GoalEntity?,
    onDismiss: () -> Unit,
    onSave: (String, Double, Long?, String, Long) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember(existing) { mutableStateOf(existing?.title ?: "") }
    var targetText by remember(existing) {
        mutableStateOf(existing?.targetAmount?.toLong()?.toString() ?: "")
    }
    var targetDateEpochDay by remember(existing) { mutableStateOf(existing?.targetDateEpochDay) }
    val emojis = listOf("🎯", "✈️", "🏠", "💻", "🚗", "💍", "🎓", "🏦", "📱", "🎁")
    val colors = listOf(0xFF6C3FC5L, 0xFF0D7C66L, 0xFF0284A8L, 0xFFEC4899L, 0xFFD97706L)
    var chosenEmoji by remember(existing) { mutableStateOf(existing?.emoji ?: emojis.first()) }
    var chosenColor by remember(existing) { mutableLongStateOf(existing?.accentHex ?: colors.first()) }
    var showDatePicker by remember { mutableStateOf(false) }

    val targetAmt = targetText.toDoubleOrNull() ?: 0.0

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
                Text(if (existing == null) "Set New Goal" else "Edit Goal", style = MaterialTheme.typography.headlineSmall, color = RoutineeInkPrimary)
                IconButton(onClick = onDismiss) { Icon(Icons.Outlined.Close, contentDescription = "Close") }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Goal title (e.g. Emergency Fund, Japan Trip)") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("goal_title_input")
            )

            OutlinedTextField(
                value = targetText,
                onValueChange = { targetText = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Target amount ($currency)") },
                prefix = { Text("$currency ") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("goal_target_input")
            )

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { showDatePicker = true },
                shape = RoundedCornerShape(16.dp),
                color = RoutineeFieldBg,
                border = BorderStroke(1.dp, RoutineeCardBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = Color(chosenColor), modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = targetDateEpochDay?.let { "Target: ${DateUtil.relativeDateLabel(it)}" } ?: "Target date (optional)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = RoutineeInkPrimary
                        )
                    }
                    if (targetDateEpochDay != null) {
                        Text(
                            text = "Clear",
                            style = MaterialTheme.typography.labelMedium,
                            color = RoutineeRed,
                            modifier = Modifier.clickable { targetDateEpochDay = null }
                        )
                    }
                }
            }

            Text("ICON", style = MaterialTheme.typography.labelSmall, color = RoutineeInkMuted)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                emojis.forEach { emoji ->
                    Surface(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { chosenEmoji = emoji },
                        shape = RoundedCornerShape(12.dp),
                        color = if (chosenEmoji == emoji) Color(chosenColor).copy(alpha = 0.16f) else RoutineeFieldBg,
                        border = if (chosenEmoji == emoji) BorderStroke(1.5.dp, Color(chosenColor)) else null
                    ) {
                        Box(contentAlignment = Alignment.Center) { Text(emoji, fontSize = 20.sp) }
                    }
                }
            }

            Text("ACCENT", style = MaterialTheme.typography.labelSmall, color = RoutineeInkMuted)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                colors.forEach { hex ->
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(hex))
                            .clickable { chosenColor = hex },
                        contentAlignment = Alignment.Center
                    ) {
                        if (chosenColor == hex) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            Button(
                onClick = { onSave(title.trim(), targetAmt, targetDateEpochDay, chosenEmoji, chosenColor) },
                enabled = title.isNotBlank() && targetAmt > 0.0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("goal_save_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(chosenColor))
            ) {
                Text(if (existing == null) "Create Goal" else "Update Goal", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = DateUtil.epochDayToUtcMillis(targetDateEpochDay ?: (DateUtil.todayEpochDay() + 30))
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { targetDateEpochDay = DateUtil.epochDayFromMillis(it) }
                    showDatePicker = false
                }) { Text("OK", color = Color(chosenColor)) }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) { DatePicker(state = pickerState) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContributeGoalSheet(
    goal: GoalEntity,
    currency: String,
    onDismiss: () -> Unit,
    onContribute: (Double, Long, String, Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var alsoRecordSavings by remember { mutableStateOf(true) }
    val amt = amountText.toDoubleOrNull() ?: 0.0
    val left = (goal.targetAmount - goal.savedAmount).coerceAtLeast(0.0)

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
                Column {
                    Text("${goal.emoji} ${goal.title}", style = MaterialTheme.typography.headlineSmall, color = RoutineeInkPrimary)
                    Text(
                        "${CurrencyFormatter.format(left, currency)} remaining to target",
                        style = MaterialTheme.typography.bodySmall,
                        color = RoutineeInkMuted
                    )
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Outlined.Close, contentDescription = "Close") }
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Contribution amount ($currency)") },
                prefix = { Text("$currency ") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("goal_contribute_amount")
            )

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (optional)") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = RoutineeFieldBg
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Also record in My Savings", style = MaterialTheme.typography.titleSmall, color = RoutineeInkPrimary)
                        Text("Counts toward your monthly savings & rate", style = MaterialTheme.typography.bodySmall, color = RoutineeInkMuted)
                    }
                    Switch(
                        checked = alsoRecordSavings,
                        onCheckedChange = { alsoRecordSavings = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = RoutineeTeal)
                    )
                }
            }

            Button(
                onClick = { onContribute(amt, DateUtil.todayEpochDay(), note, alsoRecordSavings) },
                enabled = amt > 0.0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("goal_contribute_save"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(goal.accentHex))
            ) {
                Text("Add to Goal", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}
