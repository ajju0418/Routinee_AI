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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.TaskEntity
import com.example.ui.HabitWithStats
import com.example.ui.RoutineeUiState
import com.example.ui.components.TaskProgressRing
import com.example.ui.theme.RoutineeAmber
import com.example.ui.theme.RoutineeAmberSoft
import com.example.ui.theme.RoutineeBlue
import com.example.ui.theme.RoutineeCanvas
import com.example.ui.theme.RoutineeCardBorder
import com.example.ui.theme.RoutineeCardWhite
import com.example.ui.theme.RoutineeCoralPink
import com.example.ui.theme.RoutineeGreen
import com.example.ui.theme.RoutineeInkMuted
import com.example.ui.theme.RoutineeInkPrimary
import com.example.ui.theme.RoutineeMintBright
import com.example.ui.theme.RoutineeTeal
import com.example.ui.theme.RoutineeTealDark
import com.example.ui.theme.RoutineeTealSoft
import com.example.ui.theme.TaskPurpleEnd
import com.example.ui.theme.TaskPurpleStart
import com.example.util.DateUtil

@Composable
fun TasksHabitsScreen(
    state: RoutineeUiState,
    onAddTask: (String, String) -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onAddHabit: (String, String, Long) -> Unit,
    onToggleHabitToday: (Long) -> Unit,
    onDeleteHabit: (Long) -> Unit
) {
    var activeTab by remember { mutableStateOf("TASKS") } // TASKS | HABITS
    var taskFilter by remember { mutableStateOf("All") } // All | Active | Closed
    var showAddTaskSheet by remember { mutableStateOf(false) }
    var showAddHabitSheet by remember { mutableStateOf(false) }

    val totalTasks = state.tasks.size
    val doneTasks = state.tasks.count { it.isCompleted }
    val activeTasks = totalTasks - doneTasks
    val taskPct = if (totalTasks == 0) 0f else (doneTasks * 100f / totalTasks)

    val totalHabits = state.habitsWithStats.size
    val doneHabitsToday = state.habitsWithStats.count { it.completedToday }
    val bestHabitStreak = state.habitsWithStats.maxOfOrNull { it.bestStreak } ?: 0
    val habitPct = if (totalHabits == 0) 0f else (doneHabitsToday * 100f / totalHabits)

    val filteredTasks = remember(state.tasks, taskFilter) {
        when (taskFilter) {
            "Active" -> state.tasks.filter { !it.isCompleted }
            "Closed" -> state.tasks.filter { it.isCompleted }
            else -> state.tasks
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RoutineeCanvas)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Royal Purple Gradient Hero Card directly at top (Screenshot 9)
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                shadowElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(TaskPurpleStart, TaskPurpleEnd)))
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(RoutineeBlue)
                            )
                            Text(
                                text = if (activeTab == "TASKS") "TASK TRACKER" else "DAILY HABITS",
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }

                        // Rounded-square hot-pink + button (Screenshot 9)
                        Surface(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    if (activeTab == "TASKS") showAddTaskSheet = true else showAddHabitSheet = true
                                }
                                .testTag("tasks_habits_add_fab"),
                            shape = RoundedCornerShape(14.dp),
                            color = RoutineeCoralPink,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                            shadowElevation = 4.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Add,
                                    contentDescription = if (activeTab == "TASKS") "Add task" else "Add habit",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TaskProgressRing(
                            percent = if (activeTab == "TASKS") taskPct else habitPct,
                            size = 92.dp
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (activeTab == "TASKS") "Tasks" else "Habits",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (activeTab == "TASKS") "completed this session" else "checked in today",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.75f)
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            // Translucent inner 3-col metrics box with vertical dividers (Screenshot 9)
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.10f)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp, horizontal = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (activeTab == "TASKS") {
                                        HeaderStatItem(totalTasks.toString(), "Total", Color.White, Modifier.weight(1f))
                                        VerticalStatDivider()
                                        HeaderStatItem(activeTasks.toString(), "Active", RoutineeBlue, Modifier.weight(1f))
                                        VerticalStatDivider()
                                        HeaderStatItem(doneTasks.toString(), "Done", RoutineeMintBright, Modifier.weight(1f))
                                    } else {
                                        HeaderStatItem(totalHabits.toString(), "Habits", Color.White, Modifier.weight(1f))
                                        VerticalStatDivider()
                                        HeaderStatItem("$doneHabitsToday/$totalHabits", "Today", RoutineeBlue, Modifier.weight(1f))
                                        VerticalStatDivider()
                                        HeaderStatItem("${bestHabitStreak}d", "Best", RoutineeMintBright, Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    // Translucent Segmented Tab Tray matching Screenshot 9
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.Black.copy(alpha = 0.22f))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        HeroSegmentTab(
                            label = "Tasks",
                            icon = Icons.Outlined.CheckBox,
                            selected = activeTab == "TASKS",
                            tag = "tab_tasks",
                            onClick = { activeTab = "TASKS" },
                            modifier = Modifier.weight(1f)
                        )
                        HeroSegmentTab(
                            label = "Habits",
                            icon = Icons.Outlined.LocalFireDepartment,
                            selected = activeTab == "HABITS",
                            tag = "tab_habits",
                            onClick = { activeTab = "HABITS" },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        if (activeTab == "TASKS") {
            // Task Filter Pills matching Screenshot 9
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TaskFilterChip(
                        label = "All",
                        count = totalTasks,
                        icon = Icons.Outlined.GridView,
                        active = taskFilter == "All",
                        onClick = { taskFilter = "All" }
                    )
                    TaskFilterChip(
                        label = "Active",
                        count = activeTasks,
                        icon = Icons.Outlined.RadioButtonUnchecked,
                        active = taskFilter == "Active",
                        onClick = { taskFilter = "Active" }
                    )
                    TaskFilterChip(
                        label = "Closed",
                        count = doneTasks,
                        icon = Icons.Outlined.CheckCircle,
                        active = taskFilter == "Closed",
                        onClick = { taskFilter = "Closed" }
                    )
                }
            }

            if (filteredTasks.isEmpty()) {
                item {
                    DashedOpenEmptyState(
                        title = if (state.tasks.isEmpty()) "No tasks yet" else "No $taskFilter tasks",
                        subtitle = "Tap + to create your first task",
                        onAction = { showAddTaskSheet = true }
                    )
                }
            } else {
                items(filteredTasks, key = { it.id }) { task ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = RoutineeCardWhite,
                        border = BorderStroke(1.dp, RoutineeCardBorder),
                        shadowElevation = 1.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleTask(task) }
                                .padding(horizontal = 10.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = task.isCompleted,
                                onCheckedChange = { onToggleTask(task) },
                                colors = CheckboxDefaults.colors(checkedColor = RoutineeGreen)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = task.title,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                    ),
                                    color = if (task.isCompleted) RoutineeInkMuted else RoutineeInkPrimary
                                )
                                if (task.description.isNotBlank()) {
                                    Text(
                                        text = task.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = RoutineeInkMuted
                                    )
                                }
                            }
                            IconButton(onClick = { onDeleteTask(task.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete task", tint = RoutineeInkMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        } else {
            // HABITS TAB
            if (state.habitsWithStats.isEmpty()) {
                item {
                    DashedOpenEmptyState(
                        title = "No habits yet",
                        subtitle = "Tap + to build a daily habit and track streaks",
                        onAction = { showAddHabitSheet = true }
                    )
                }
            } else {
                items(state.habitsWithStats, key = { it.habit.id }) { item ->
                    HabitTrackerCard(
                        item = item,
                        onToggleToday = { onToggleHabitToday(item.habit.id) },
                        onDelete = { onDeleteHabit(item.habit.id) }
                    )
                }
            }
        }
    }

    if (showAddTaskSheet) {
        AddTaskSheet(
            onDismiss = { showAddTaskSheet = false },
            onSave = { title, desc ->
                onAddTask(title, desc)
                showAddTaskSheet = false
            }
        )
    }

    if (showAddHabitSheet) {
        AddHabitSheet(
            onDismiss = { showAddHabitSheet = false },
            onSave = { title, emoji, accent ->
                onAddHabit(title, emoji, accent)
                showAddHabitSheet = false
            }
        )
    }
}

@Composable
private fun VerticalStatDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(24.dp)
            .background(Color.White.copy(alpha = 0.14f))
    )
}

@Composable
private fun HeaderStatItem(
    value: String,
    label: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = valueColor
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
            color = Color.White.copy(alpha = 0.72f)
        )
    }
}

@Composable
private fun HeroSegmentTab(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) Color.White.copy(alpha = 0.22f) else Color.Transparent
    ) {
        Row(
            modifier = Modifier.padding(vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else Color.White.copy(alpha = 0.75f),
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(7.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) Color.White else Color.White.copy(alpha = 0.78f)
            )
        }
    }
}

@Composable
private fun TaskFilterChip(
    label: String,
    count: Int,
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = if (active) RoutineeTealDark else RoutineeCardWhite,
        border = if (active) null else BorderStroke(1.dp, RoutineeTeal.copy(alpha = 0.18f)),
        shadowElevation = if (active) 3.dp else 1.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (active) Color.White else RoutineeInkMuted,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (active) Color.White else RoutineeInkPrimary
            )
            Surface(
                shape = CircleShape,
                color = if (active) Color.White.copy(alpha = 0.18f) else Color(0xFFF1F4F3)
            ) {
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (active) Color.White else RoutineeInkMuted,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun DashedOpenEmptyState(
    title: String,
    subtitle: String,
    onAction: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onAction)
            .padding(vertical = 56.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(76.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = Color(0xFFC5D5D0),
                    style = Stroke(
                        width = 1.6.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    )
                )
            }
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(RoutineeTealSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = RoutineeTeal,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = RoutineeInkPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = RoutineeInkMuted
        )
    }
}

@Composable
private fun HabitTrackerCard(
    item: HabitWithStats,
    onToggleToday: () -> Unit,
    onDelete: () -> Unit
) {
    val accent = Color(item.habit.accentHex)
    val today = DateUtil.todayEpochDay()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = RoutineeCardWhite,
        border = BorderStroke(1.dp, if (item.completedToday) accent.copy(alpha = 0.45f) else RoutineeCardBorder),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(item.habit.emoji, fontSize = 20.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.habit.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = RoutineeInkPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = RoutineeAmberSoft
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = RoutineeAmber,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "${item.currentStreak}d streak",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                                    color = Color(0xFFB45309)
                                )
                            }
                        }
                        Text(
                            text = "Best ${item.bestStreak}d",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = RoutineeInkMuted,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(if (item.completedToday) accent else Color(0xFFF1F4F3))
                        .clickable(onClick = onToggleToday)
                        .testTag("habit_checkin_${item.habit.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Check in today",
                        tint = if (item.completedToday) Color.White else RoutineeInkMuted,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item.last7Days.forEachIndexed { idx, done ->
                        val epochDay = today - (6 - idx)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(if (done) accent else Color(0xFFEEF1F0)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (done) {
                                    Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = DateUtil.dayLetter(epochDay),
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                color = if (idx == 6) accent else RoutineeInkMuted
                            )
                        }
                    }
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete habit", tint = RoutineeInkMuted, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddTaskSheet(
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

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
                Text("New Task", style = MaterialTheme.typography.headlineSmall, color = RoutineeInkPrimary)
                IconButton(onClick = onDismiss) { Icon(Icons.Outlined.Close, contentDescription = "Close") }
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Task title") },
                placeholder = { Text("e.g. Pay electricity bill") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("task_title_input")
            )
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description (optional)") },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { onSave(title.trim(), description.trim()) },
                enabled = title.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("task_save_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = TaskPurpleStart)
            ) {
                Text("Create Task", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddHabitSheet(
    onDismiss: () -> Unit,
    onSave: (String, String, Long) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    val emojis = listOf("🔥", "💧", "🏃", "📖", "🧘", "💰", "🥗", "🛌", "✍️", "🎯")
    val colors = listOf(0xFF0D7C66L, 0xFF6C3FC5L, 0xFFF5A623L, 0xFFEC4899L, 0xFF38BDF8L)
    var chosenEmoji by remember { mutableStateOf(emojis.first()) }
    var chosenColor by remember { mutableLongStateOf(colors.first()) }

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
                Text("New Daily Habit", style = MaterialTheme.typography.headlineSmall, color = RoutineeInkPrimary)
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
                onClick = { onSave(title.trim(), chosenEmoji, chosenColor) },
                enabled = title.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("habit_save_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(chosenColor))
            ) {
                Text("Start Habit", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}
