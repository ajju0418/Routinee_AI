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
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.GoalEntity
import com.example.data.local.HabitEntity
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
import com.example.ui.theme.TaskPurpleEnd
import com.example.ui.theme.TaskPurpleStart
import com.example.util.CurrencyFormatter
import com.example.util.DateUtil
import kotlin.math.roundToInt

@Composable
fun TasksHabitsScreen(
    state: RoutineeUiState,
    initialTab: String = "TASKS",
    onAddTask: (String, String, String, Long?, String) -> Unit,
    onUpdateTask: (TaskEntity) -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onAddHabit: (String, String, Long, String) -> Unit,
    onAddHabitsBulk: (List<HabitEntity>) -> Unit,
    onUpdateHabit: (HabitEntity) -> Unit,
    onToggleHabitToday: (Long) -> Unit,
    onToggleHabitOnDate: (Long, Long) -> Unit,
    onDeleteHabit: (Long) -> Unit,
    onAddGoal: (String, Double, Long?, String, Long) -> Unit,
    onUpdateGoal: (GoalEntity) -> Unit,
    onContributeGoal: (GoalEntity, Double, Long, String, Boolean) -> Unit,
    onToggleGoalCompleted: (GoalEntity) -> Unit,
    onDeleteGoal: (Long) -> Unit
) {
    var activeTab by remember { mutableStateOf(initialTab) } // TASKS | HABITS | GOALS
    LaunchedEffect(initialTab) {
        activeTab = initialTab
    }

    var taskFilter by remember { mutableStateOf("All") } // All | Active | Closed
    var habitCategoryFilter by remember { mutableStateOf("All") }

    var showTaskSheet by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }

    var showHabitSheet by remember { mutableStateOf(false) }
    var editingHabit by remember { mutableStateOf<HabitEntity?>(null) }
    var showAutoAddHabits by remember { mutableStateOf(false) }
    var calendarHabitId by remember { mutableStateOf<Long?>(null) }

    var showGoalSheet by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<GoalEntity?>(null) }
    var contributingGoal by remember { mutableStateOf<GoalEntity?>(null) }

    val totalTasks = state.tasks.size
    val doneTasks = state.tasks.count { it.isCompleted }
    val activeTasks = totalTasks - doneTasks
    val taskPct = if (totalTasks == 0) 0f else (doneTasks * 100f / totalTasks)

    val totalHabits = state.habitsWithStats.size
    val doneHabitsToday = state.habitsWithStats.count { it.completedToday }
    val bestHabitStreak = state.habitsWithStats.maxOfOrNull { it.bestStreak } ?: 0
    val habitPct = if (totalHabits == 0) 0f else (doneHabitsToday * 100f / totalHabits)

    val totalGoals = state.goals.size
    val achievedGoals = state.goals.count { it.isCompleted }
    val totalGoalSaved = state.goals.sumOf { it.savedAmount }
    val totalGoalTarget = state.goals.sumOf { it.targetAmount }
    val goalPct = if (totalGoalTarget <= 0.0) 0f else ((totalGoalSaved / totalGoalTarget) * 100.0).toFloat().coerceIn(0f, 100f)

    val filteredTasks = remember(state.tasks, taskFilter) {
        when (taskFilter) {
            "Active" -> state.tasks.filter { !it.isCompleted }
            "Closed" -> state.tasks.filter { it.isCompleted }
            else -> state.tasks
        }
    }

    val filteredHabits = remember(state.habitsWithStats, habitCategoryFilter) {
        if (habitCategoryFilter == "All") state.habitsWithStats
        else state.habitsWithStats.filter { it.habit.category.equals(habitCategoryFilter, ignoreCase = true) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RoutineeCanvas)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Royal Purple Gradient Hero Card with 3 segments: Tasks | Habits | Goals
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
                                text = when (activeTab) {
                                    "HABITS" -> "DAILY HABITS"
                                    "GOALS" -> "PERSONAL GOALS"
                                    else -> "TASK TRACKER"
                                },
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.4.sp),
                                color = Color.White.copy(alpha = 0.78f)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (activeTab == "HABITS") {
                                Surface(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { showAutoAddHabits = true }
                                        .testTag("habits_auto_add_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.White.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f))
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Outlined.AutoAwesome, contentDescription = "Preset habits", tint = Color.White, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                            Surface(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        when (activeTab) {
                                            "HABITS" -> {
                                                editingHabit = null
                                                showHabitSheet = true
                                            }
                                            "GOALS" -> {
                                                editingGoal = null
                                                showGoalSheet = true
                                            }
                                            else -> {
                                                editingTask = null
                                                showTaskSheet = true
                                            }
                                        }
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
                                        contentDescription = "Add",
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
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TaskProgressRing(
                            percent = when (activeTab) {
                                "HABITS" -> habitPct
                                "GOALS" -> goalPct
                                else -> taskPct
                            },
                            size = 92.dp
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when (activeTab) {
                                    "HABITS" -> "Habits"
                                    "GOALS" -> "Goals"
                                    else -> "Tasks"
                                },
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = when (activeTab) {
                                    "HABITS" -> "checked in today"
                                    "GOALS" -> "towards targets"
                                    else -> "completed this session"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.75f)
                            )
                            Spacer(modifier = Modifier.height(12.dp))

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
                                    when (activeTab) {
                                        "HABITS" -> {
                                            HeaderStatItem(totalHabits.toString(), "Habits", Color.White, Modifier.weight(1f))
                                            VerticalStatDivider()
                                            HeaderStatItem("$doneHabitsToday/$totalHabits", "Today", RoutineeBlue, Modifier.weight(1f))
                                            VerticalStatDivider()
                                            HeaderStatItem("${bestHabitStreak}d", "Best", RoutineeMintBright, Modifier.weight(1f))
                                        }
                                        "GOALS" -> {
                                            HeaderStatItem(totalGoals.toString(), "Goals", Color.White, Modifier.weight(1f))
                                            VerticalStatDivider()
                                            HeaderStatItem(achievedGoals.toString(), "Done", RoutineeMintBright, Modifier.weight(1f))
                                            VerticalStatDivider()
                                            HeaderStatItem("${goalPct.roundToInt()}%", "Funded", RoutineeBlue, Modifier.weight(1f))
                                        }
                                        else -> {
                                            HeaderStatItem(totalTasks.toString(), "Total", Color.White, Modifier.weight(1f))
                                            VerticalStatDivider()
                                            HeaderStatItem(activeTasks.toString(), "Active", RoutineeBlue, Modifier.weight(1f))
                                            VerticalStatDivider()
                                            HeaderStatItem(doneTasks.toString(), "Done", RoutineeMintBright, Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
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
                        HeroSegmentTab(
                            label = "Goals",
                            icon = Icons.Outlined.Flag,
                            selected = activeTab == "GOALS",
                            tag = "tab_goals",
                            onClick = { activeTab = "GOALS" },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        when (activeTab) {
            "TASKS" -> {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TaskFilterChip("All", totalTasks, Icons.Outlined.GridView, taskFilter == "All") { taskFilter = "All" }
                        TaskFilterChip("Active", activeTasks, Icons.Outlined.RadioButtonUnchecked, taskFilter == "Active") { taskFilter = "Active" }
                        TaskFilterChip("Closed", doneTasks, Icons.Outlined.CheckCircle, taskFilter == "Closed") { taskFilter = "Closed" }
                    }
                }

                if (filteredTasks.isEmpty()) {
                    item {
                        DashedOpenEmptyState(
                            title = if (state.tasks.isEmpty()) "No tasks yet" else "No $taskFilter tasks",
                            subtitle = "Tap + to create your first task",
                            onAction = {
                                editingTask = null
                                showTaskSheet = true
                            }
                        )
                    }
                } else {
                    items(filteredTasks, key = { it.id }) { task ->
                        val priorityColor = when (task.priority) {
                            "High" -> RoutineeRed
                            "Low" -> RoutineeTeal
                            else -> RoutineeAmber
                        }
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
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = task.title,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                                        ),
                                        color = if (task.isCompleted) RoutineeInkMuted else RoutineeInkPrimary
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Surface(shape = RoundedCornerShape(8.dp), color = priorityColor.copy(alpha = 0.12f)) {
                                            Text(
                                                text = task.priority,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                color = priorityColor,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        if (task.category.isNotBlank()) {
                                            Surface(shape = RoundedCornerShape(8.dp), color = RoutineeFieldBg) {
                                                Text(
                                                    text = task.category,
                                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                                    color = RoutineeInkSecondary,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        if (task.dueDateEpochDay != null) {
                                            Text(
                                                text = "Due ${DateUtil.relativeDateLabel(task.dueDateEpochDay)}",
                                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                                color = RoutineeInkMuted
                                            )
                                        }
                                    }
                                    if (task.description.isNotBlank()) {
                                        Text(task.description, style = MaterialTheme.typography.bodySmall, color = RoutineeInkMuted)
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        editingTask = task
                                        showTaskSheet = true
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(Icons.Outlined.Edit, contentDescription = "Edit task", tint = RoutineeInkSecondary, modifier = Modifier.size(17.dp))
                                }
                                IconButton(onClick = { onDeleteTask(task.id) }, modifier = Modifier.size(34.dp)) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete task", tint = RoutineeInkMuted, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            "HABITS" -> {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        (listOf("All") + HABIT_CATEGORIES).forEach { cat ->
                            val active = habitCategoryFilter == cat
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { habitCategoryFilter = cat },
                                shape = RoundedCornerShape(18.dp),
                                color = if (active) RoutineeTealDark else RoutineeCardWhite,
                                border = if (active) null else BorderStroke(1.dp, RoutineeCardBorder)
                            ) {
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) Color.White else RoutineeInkPrimary,
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }

                if (filteredHabits.isEmpty()) {
                    item {
                        DashedOpenEmptyState(
                            title = if (state.habitsWithStats.isEmpty()) "No habits yet" else "No $habitCategoryFilter habits",
                            subtitle = "Tap + to build a habit or ✨ for quick presets",
                            onAction = {
                                editingHabit = null
                                showHabitSheet = true
                            }
                        )
                    }
                } else {
                    items(filteredHabits, key = { it.habit.id }) { item ->
                        HabitTrackerCard(
                            item = item,
                            onOpenCalendar = { calendarHabitId = item.habit.id },
                            onToggleToday = { onToggleHabitToday(item.habit.id) },
                            onEdit = {
                                editingHabit = item.habit
                                showHabitSheet = true
                            },
                            onDelete = { onDeleteHabit(item.habit.id) }
                        )
                    }
                }
            }

            else -> {
                // GOALS TAB
                if (state.goals.isEmpty()) {
                    item {
                        DashedOpenEmptyState(
                            title = "No goals yet",
                            subtitle = "Tap + to set a savings goal and track every contribution",
                            onAction = {
                                editingGoal = null
                                showGoalSheet = true
                            }
                        )
                    }
                } else {
                    items(state.goals, key = { it.id }) { goal ->
                        GoalTrackerCard(
                            goal = goal,
                            currency = state.currency,
                            contributionsCount = state.goalContributions.count { it.goalId == goal.id },
                            onContributeClick = { contributingGoal = goal },
                            onToggleComplete = { onToggleGoalCompleted(goal) },
                            onEdit = {
                                editingGoal = goal
                                showGoalSheet = true
                            },
                            onDelete = { onDeleteGoal(goal.id) }
                        )
                    }
                }
            }
        }
    }

    if (showTaskSheet) {
        AddOrEditTaskSheet(
            existing = editingTask,
            onDismiss = { showTaskSheet = false },
            onSave = { title, desc, priority, dueDate, cat ->
                val target = editingTask
                if (target == null) {
                    onAddTask(title, desc, priority, dueDate, cat)
                } else {
                    onUpdateTask(
                        target.copy(
                            title = title,
                            description = desc,
                            priority = priority,
                            dueDateEpochDay = dueDate,
                            category = cat
                        )
                    )
                }
                showTaskSheet = false
            }
        )
    }

    if (showHabitSheet) {
        AddOrEditHabitSheet(
            existing = editingHabit,
            onDismiss = { showHabitSheet = false },
            onSave = { title, emoji, accent, cat ->
                val target = editingHabit
                if (target == null) {
                    onAddHabit(title, emoji, accent, cat)
                } else {
                    onUpdateHabit(target.copy(title = title, emoji = emoji, accentHex = accent, category = cat))
                }
                showHabitSheet = false
            }
        )
    }

    if (showAutoAddHabits) {
        AutoAddHabitsSheet(
            existingTitles = state.habitsWithStats.map { it.habit.title }.toSet(),
            onDismiss = { showAutoAddHabits = false },
            onAddBulk = onAddHabitsBulk
        )
    }

    calendarHabitId?.let { hid ->
        val habitStats = state.habitsWithStats.firstOrNull { it.habit.id == hid }
        if (habitStats != null) {
            HabitCalendarModal(
                item = habitStats,
                loggedDays = state.habitLogsByHabitId[hid].orEmpty(),
                onToggleDate = { epochDay -> onToggleHabitOnDate(hid, epochDay) },
                onDismiss = { calendarHabitId = null }
            )
        }
    }

    if (showGoalSheet) {
        AddOrEditGoalSheet(
            currency = state.currency,
            existing = editingGoal,
            onDismiss = { showGoalSheet = false },
            onSave = { title, targetAmt, targetDate, emoji, accent ->
                val target = editingGoal
                if (target == null) {
                    onAddGoal(title, targetAmt, targetDate, emoji, accent)
                } else {
                    onUpdateGoal(
                        target.copy(
                            title = title,
                            targetAmount = targetAmt,
                            targetDateEpochDay = targetDate,
                            emoji = emoji,
                            accentHex = accent,
                            isCompleted = target.isCompleted || target.savedAmount >= targetAmt - 0.005
                        )
                    )
                }
                showGoalSheet = false
            }
        )
    }

    contributingGoal?.let { goal ->
        ContributeGoalSheet(
            goal = goal,
            currency = state.currency,
            onDismiss = { contributingGoal = null },
            onContribute = { amt, day, note, alsoSavings ->
                onContributeGoal(goal, amt, day, note, alsoSavings)
                contributingGoal = null
            }
        )
    }
}

@Composable
private fun GoalTrackerCard(
    goal: GoalEntity,
    currency: String,
    contributionsCount: Int,
    onContributeClick: () -> Unit,
    onToggleComplete: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val accent = Color(goal.accentHex)
    val ratio = if (goal.targetAmount > 0.0) (goal.savedAmount / goal.targetAmount).toFloat().coerceIn(0f, 1f) else 0f
    val pct = (ratio * 100f).roundToInt()

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = RoutineeCardWhite,
        border = BorderStroke(1.dp, if (goal.isCompleted) RoutineeGreen.copy(alpha = 0.4f) else RoutineeCardBorder),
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
                    Text(goal.emoji, fontSize = 22.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(goal.title, style = MaterialTheme.typography.titleMedium, color = RoutineeInkPrimary)
                        if (goal.isCompleted) {
                            Surface(shape = RoundedCornerShape(8.dp), color = RoutineeGreen.copy(alpha = 0.14f)) {
                                Text(
                                    "Achieved",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = RoutineeGreen,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    val meta = buildString {
                        append("$contributionsCount deposit(s)")
                        if (goal.targetDateEpochDay != null) {
                            append(" · By ${DateUtil.shortDayMonth(goal.targetDateEpochDay)}")
                        }
                    }
                    Text(meta, style = MaterialTheme.typography.bodySmall, color = RoutineeInkMuted)
                }
                Text(
                    text = "$pct%",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = accent
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "${CurrencyFormatter.format(goal.savedAmount, currency)} saved",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = RoutineeInkPrimary
                    )
                    Text(
                        "Target ${CurrencyFormatter.format(goal.targetAmount, currency)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = RoutineeInkMuted
                    )
                }
                LinearProgressIndicator(
                    progress = { ratio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = if (goal.isCompleted) RoutineeGreen else accent,
                    trackColor = Color(0xFFEDF1EF),
                    strokeCap = StrokeCap.Round
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onContributeClick,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Add Money", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = onToggleComplete,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(if (goal.isCompleted) "Reopen" else "Complete", style = MaterialTheme.typography.labelMedium)
                }
                IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Outlined.Edit, contentDescription = "Edit goal", tint = RoutineeInkSecondary, modifier = Modifier.size(17.dp))
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete goal", tint = RoutineeInkMuted, modifier = Modifier.size(18.dp))
                }
            }
        }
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
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = valueColor)
        Text(label, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = Color.White.copy(alpha = 0.72f))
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
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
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
    onOpenCalendar: () -> Unit,
    onToggleToday: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val accent = Color(item.habit.accentHex)
    val today = DateUtil.todayEpochDay()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onOpenCalendar)
            .testTag("habit_card_${item.habit.id}"),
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
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(item.habit.title, style = MaterialTheme.typography.titleMedium, color = RoutineeInkPrimary)
                        Surface(shape = RoundedCornerShape(8.dp), color = RoutineeFieldBg) {
                            Text(
                                text = item.habit.category,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                color = RoutineeInkSecondary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(shape = RoundedCornerShape(10.dp), color = RoutineeAmberSoft) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Outlined.LocalFireDepartment, contentDescription = null, tint = RoutineeAmber, modifier = Modifier.size(13.dp))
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onOpenCalendar, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Outlined.CalendarMonth, contentDescription = "Habit calendar", tint = RoutineeTeal, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Edit habit", tint = RoutineeInkSecondary, modifier = Modifier.size(17.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete habit", tint = RoutineeInkMuted, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
