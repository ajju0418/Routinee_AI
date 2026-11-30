package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.RoutineeRepository
import com.example.data.local.BudgetEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.ExpenseEntity
import com.example.data.local.HabitEntity
import com.example.data.local.HabitLogEntity
import com.example.data.local.IncomeEntity
import com.example.data.local.LentBorrowedEntity
import com.example.data.local.RoutineeDatabase
import com.example.data.local.SavingsEntity
import com.example.data.local.TaskEntity
import com.example.data.preferences.UserProfileSettings
import com.example.data.preferences.UserSettingsStore
import com.example.util.DateUtil
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class RoutineeDestination {
    HOME,
    HISTORY,
    BUDGET,
    INCOME,
    SAVINGS,
    LENT_BORROWED,
    ANALYTICS,
    TASKS,
    SETTINGS
}

data class CategorySpendSummary(
    val categoryName: String,
    val emoji: String,
    val amount: Double,
    val count: Int,
    val percentage: Float
)

data class HabitWithStats(
    val habit: HabitEntity,
    val completedToday: Boolean,
    val currentStreak: Int,
    val bestStreak: Int,
    val last7Days: List<Boolean> // oldest -> today
)

data class MonthlyTrendPoint(
    val label: String,
    val spent: Double,
    val income: Double,
    val saved: Double
)

data class RoutineeUiState(
    val settings: UserProfileSettings = UserProfileSettings(),
    val expenses: List<ExpenseEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val budgets: List<BudgetEntity> = emptyList(),
    val incomes: List<IncomeEntity> = emptyList(),
    val savings: List<SavingsEntity> = emptyList(),
    val lentBorrowed: List<LentBorrowedEntity> = emptyList(),
    val tasks: List<TaskEntity> = emptyList(),
    val habitsWithStats: List<HabitWithStats> = emptyList(),
    val analyticsYear: Int = DateUtil.currentYearMonth().first,
    val analyticsMonth: Int = DateUtil.currentYearMonth().second
) {
    val currency: String get() = settings.currencySymbol

    private val currentYM = DateUtil.currentYearMonth()
    private val today = DateUtil.todayEpochDay()

    val thisMonthExpenses: List<ExpenseEntity>
        get() = expenses.filter { DateUtil.yearMonthOf(it.dateEpochDay) == currentYM }

    val spentThisMonth: Double
        get() = thisMonthExpenses.sumOf { it.amount }

    val spentToday: Double
        get() = expenses.filter { it.dateEpochDay == today }.sumOf { it.amount }

    val avgPerDayThisMonth: Double
        get() {
            val day = DateUtil.dayOfMonthToday().coerceAtLeast(1)
            return spentThisMonth / day
        }

    val totalMonthlyBudget: Double
        get() = budgets.sumOf { it.monthlyLimit }

    val budgetUsedPercent: Float?
        get() = if (totalMonthlyBudget > 0) ((spentThisMonth / totalMonthlyBudget) * 100.0).toFloat() else null

    val monthlyActiveIncome: Double
        get() = incomes.filter { it.type == "MONTHLY" && it.isActive }.sumOf { it.amount }

    val oneTimeIncomeLast12Months: Double
        get() {
            val cutoff = today - 365
            return incomes.filter { it.type == "ONE_TIME" && it.dateEpochDay >= cutoff }.sumOf { it.amount }
        }

    val totalSavingsAllTime: Double
        get() = savings.sumOf { it.amount }

    val totalSavingsThisMonth: Double
        get() = savings.filter { DateUtil.yearMonthOf(it.dateEpochDay) == currentYM }.sumOf { it.amount }

    val totalSavingsLast30Days: Double
        get() = savings.filter { it.dateEpochDay >= today - 30 }.sumOf { it.amount }

    val totalYouWillGet: Double
        get() = lentBorrowed.filter { it.type == "LENT" && !it.isSettled }
            .sumOf { (it.amount - it.paidAmount).coerceAtLeast(0.0) }

    val totalYouOwe: Double
        get() = lentBorrowed.filter { it.type == "BORROWED" && !it.isSettled }
            .sumOf { (it.amount - it.paidAmount).coerceAtLeast(0.0) }

    val netLentBalance: Double
        get() = totalYouWillGet - totalYouOwe

    fun categoryBreakdownFor(year: Int, month: Int): List<CategorySpendSummary> {
        val monthItems = expenses.filter { DateUtil.yearMonthOf(it.dateEpochDay) == (year to month) }
        val total = monthItems.sumOf { it.amount }
        if (total <= 0.0) return emptyList()
        return monthItems.groupBy { it.categoryName }
            .map { (cat, list) ->
                val sum = list.sumOf { it.amount }
                CategorySpendSummary(
                    categoryName = cat,
                    emoji = list.first().categoryEmoji,
                    amount = sum,
                    count = list.size,
                    percentage = ((sum / total) * 100.0).toFloat()
                )
            }
            .sortedByDescending { it.amount }
    }

    val thisMonthCategoryBreakdown: List<CategorySpendSummary>
        get() = categoryBreakdownFor(currentYM.first, currentYM.second)

    fun spentForCategoryThisMonth(categoryName: String): Double {
        return thisMonthExpenses
            .filter { it.categoryName.equals(categoryName, ignoreCase = true) }
            .sumOf { it.amount }
    }

    fun spentInMonth(year: Int, month: Int): Double =
        expenses.filter { DateUtil.yearMonthOf(it.dateEpochDay) == (year to month) }.sumOf { it.amount }

    fun incomeInMonth(year: Int, month: Int): Double {
        val oneTime = incomes.filter {
            it.type == "ONE_TIME" && DateUtil.yearMonthOf(it.dateEpochDay) == (year to month)
        }.sumOf { it.amount }
        return monthlyActiveIncome + oneTime
    }

    fun savedInMonth(year: Int, month: Int): Double =
        savings.filter { DateUtil.yearMonthOf(it.dateEpochDay) == (year to month) }.sumOf { it.amount }

    fun last6MonthsTrend(): List<MonthlyTrendPoint> {
        return (-5..0).map { offset ->
            val (y, m) = DateUtil.shiftYearMonth(analyticsYear, analyticsMonth, offset)
            MonthlyTrendPoint(
                label = DateUtil.shortMonthLabel(y, m),
                spent = spentInMonth(y, m),
                income = incomeInMonth(y, m),
                saved = savedInMonth(y, m)
            )
        }
    }
}

class RoutineeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = RoutineeRepository(
        db = RoutineeDatabase.getInstance(application),
        settingsStore = UserSettingsStore(application)
    )

    private val _currentDestination = MutableStateFlow(RoutineeDestination.HOME)
    val currentDestination: StateFlow<RoutineeDestination> = _currentDestination.asStateFlow()

    private val _analyticsYearMonth = MutableStateFlow(DateUtil.currentYearMonth())

    private val _snackbarEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarEvents: SharedFlow<String> = _snackbarEvents.asSharedFlow()

    private val financePart1 = combine(
        repository.userSettings,
        repository.expenses,
        repository.categories,
        repository.budgets,
        repository.incomes
    ) { settings, expenses, categories, budgets, incomes ->
        FinanceSlice1(settings, expenses, categories, budgets, incomes)
    }

    private val financePart2 = combine(
        repository.savings,
        repository.lentBorrowed,
        repository.tasks,
        repository.habits,
        repository.habitLogs
    ) { savings, lent, tasks, habits, logs ->
        FinanceSlice2(savings, lent, tasks, habits, logs)
    }

    val uiState: StateFlow<RoutineeUiState> = combine(
        financePart1,
        financePart2,
        _analyticsYearMonth
    ) { p1, p2, ym ->
        RoutineeUiState(
            settings = p1.settings,
            expenses = p1.expenses,
            categories = p1.categories,
            budgets = p1.budgets,
            incomes = p1.incomes,
            savings = p2.savings,
            lentBorrowed = p2.lentBorrowed,
            tasks = p2.tasks,
            habitsWithStats = computeHabitStats(p2.habits, p2.habitLogs),
            analyticsYear = ym.first,
            analyticsMonth = ym.second
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RoutineeUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureDefaultCategories()
        }
    }

    fun navigateTo(destination: RoutineeDestination) {
        _currentDestination.value = destination
    }

    fun navigateBackToHome() {
        _currentDestination.value = RoutineeDestination.HOME
    }

    fun shiftAnalyticsMonth(delta: Int) {
        val (y, m) = _analyticsYearMonth.value
        _analyticsYearMonth.value = DateUtil.shiftYearMonth(y, m, delta)
    }

    fun refreshSummaryFeedback() {
        emitToast("All offline totals are up to date")
    }

    fun addExpense(
        amount: Double,
        categoryName: String,
        categoryEmoji: String,
        dateEpochDay: Long,
        paymentMethod: String,
        note: String
    ) {
        viewModelScope.launch {
            repository.addExpense(
                ExpenseEntity(
                    amount = amount,
                    categoryName = categoryName,
                    categoryEmoji = categoryEmoji,
                    dateEpochDay = dateEpochDay,
                    paymentMethod = paymentMethod,
                    note = note.trim(),
                    wallet = uiState.value.settings.activeWallet
                )
            )
            emitToast("Expense saved")
        }
    }

    fun deleteExpense(id: Long) {
        viewModelScope.launch {
            repository.deleteExpense(id)
            emitToast("Transaction deleted")
        }
    }

    fun addCustomCategory(name: String, emoji: String, tintHex: Long) {
        viewModelScope.launch {
            repository.addCustomCategory(name, emoji, tintHex)
            emitToast("Category \"$name\" added")
        }
    }

    fun upsertBudget(categoryName: String, emoji: String, amount: Double) {
        viewModelScope.launch {
            repository.upsertBudget(categoryName, emoji, amount)
            emitToast("Budget saved for $categoryName")
        }
    }

    fun saveQuickSetupBudgets(entries: List<Triple<String, String, Double>>) {
        viewModelScope.launch {
            repository.saveQuickSetupBudgets(entries)
            val count = entries.count { it.third > 0 }
            emitToast(if (count > 0) "Saved $count monthly budgets" else "Budgets updated")
        }
    }

    fun deleteBudget(id: Long) {
        viewModelScope.launch {
            repository.deleteBudget(id)
            emitToast("Budget removed")
        }
    }

    fun addIncome(
        name: String,
        type: String,
        amount: Double,
        payDay: Int,
        startFrom: String,
        dateEpochDay: Long
    ) {
        viewModelScope.launch {
            repository.addIncome(
                IncomeEntity(
                    name = name.trim(),
                    type = type,
                    amount = amount,
                    payDay = payDay,
                    startFrom = startFrom,
                    isActive = true,
                    dateEpochDay = dateEpochDay
                )
            )
            emitToast("Income added")
        }
    }

    fun toggleIncomeActive(income: IncomeEntity) {
        viewModelScope.launch {
            repository.toggleIncomeActive(income)
        }
    }

    fun deleteIncome(id: Long) {
        viewModelScope.launch {
            repository.deleteIncome(id)
            emitToast("Income removed")
        }
    }

    fun addSaving(amount: Double, type: String, dateEpochDay: Long, note: String) {
        viewModelScope.launch {
            repository.addSaving(
                SavingsEntity(
                    amount = amount,
                    type = type,
                    dateEpochDay = dateEpochDay,
                    note = note.trim()
                )
            )
            emitToast("Savings entry added")
        }
    }

    fun deleteSaving(id: Long) {
        viewModelScope.launch {
            repository.deleteSaving(id)
            emitToast("Savings entry deleted")
        }
    }

    fun addLentBorrowed(
        type: String,
        amount: Double,
        personName: String,
        dateEpochDay: Long,
        paybackEpochDay: Long?,
        note: String
    ) {
        viewModelScope.launch {
            repository.addLentBorrowed(
                LentBorrowedEntity(
                    type = type,
                    amount = amount,
                    personName = personName.trim(),
                    dateEpochDay = dateEpochDay,
                    paybackEpochDay = paybackEpochDay,
                    note = note.trim()
                )
            )
            emitToast(if (type == "LENT") "Lent record added" else "Borrowed record added")
        }
    }

    fun recordPartPayment(record: LentBorrowedEntity, payment: Double) {
        viewModelScope.launch {
            repository.recordPartPayment(record, payment)
            emitToast("Part-payment recorded")
        }
    }

    fun toggleSettled(record: LentBorrowedEntity) {
        viewModelScope.launch {
            repository.toggleSettled(record)
            emitToast(if (!record.isSettled) "Marked as settled" else "Reopened record")
        }
    }

    fun deleteLentBorrowed(id: Long) {
        viewModelScope.launch {
            repository.deleteLentBorrowed(id)
            emitToast("Record deleted")
        }
    }

    fun addTask(title: String, description: String) {
        viewModelScope.launch {
            repository.addTask(title, description)
            emitToast("Task created")
        }
    }

    fun toggleTask(task: TaskEntity) {
        viewModelScope.launch { repository.toggleTask(task) }
    }

    fun deleteTask(id: Long) {
        viewModelScope.launch {
            repository.deleteTask(id)
            emitToast("Task deleted")
        }
    }

    fun addHabit(title: String, emoji: String, accentHex: Long) {
        viewModelScope.launch {
            repository.addHabit(title, emoji, accentHex)
            emitToast("Habit added")
        }
    }

    fun toggleHabitToday(habitId: Long) {
        viewModelScope.launch {
            repository.toggleHabitCheckIn(habitId, DateUtil.todayEpochDay())
        }
    }

    fun deleteHabit(id: Long) {
        viewModelScope.launch {
            repository.deleteHabit(id)
            emitToast("Habit removed")
        }
    }

    fun updateProfile(name: String, email: String) {
        viewModelScope.launch {
            repository.updateProfile(name, email)
            emitToast("Profile updated")
        }
    }

    fun updateCurrency(symbol: String) {
        viewModelScope.launch {
            repository.updateCurrency(symbol)
            emitToast("Currency updated to $symbol")
        }
    }

    fun updateWallet(wallet: String) {
        viewModelScope.launch {
            repository.updateWallet(wallet)
        }
    }

    fun exportBackup(onReady: (String) -> Unit) {
        viewModelScope.launch {
            val json = repository.exportBackupJson()
            onReady(json)
        }
    }

    fun importBackup(rawJson: String) {
        viewModelScope.launch {
            val result = repository.importBackupJson(rawJson)
            result.fold(
                onSuccess = { msg -> emitToast(msg) },
                onFailure = { err -> emitToast("Restore failed: ${err.message ?: "Invalid file"}") }
            )
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllUserData()
            emitToast("All local data cleared")
        }
    }

    fun emitToast(message: String) {
        _snackbarEvents.tryEmit(message)
    }

    private fun computeHabitStats(
        habits: List<HabitEntity>,
        logs: List<HabitLogEntity>
    ): List<HabitWithStats> {
        val today = DateUtil.todayEpochDay()
        val logsByHabit = logs.groupBy { it.habitId }.mapValues { (_, list) ->
            list.map { it.dateEpochDay }.toSet()
        }
        return habits.map { habit ->
            val days = logsByHabit[habit.id].orEmpty()
            val completedToday = today in days

            // Current streak: consecutive days ending today (or yesterday if not checked in yet today)
            var currentStreak = 0
            var cursor = if (completedToday) today else today - 1
            while (cursor in days) {
                currentStreak++
                cursor--
            }

            // Best streak across all logged days
            var bestStreak = 0
            if (days.isNotEmpty()) {
                val sorted = days.sorted()
                var run = 1
                bestStreak = 1
                for (i in 1 until sorted.size) {
                    if (sorted[i] == sorted[i - 1] + 1L) {
                        run++
                        if (run > bestStreak) bestStreak = run
                    } else {
                        run = 1
                    }
                }
            }

            val last7 = (6 downTo 0).map { offset -> (today - offset) in days }
            HabitWithStats(
                habit = habit,
                completedToday = completedToday,
                currentStreak = currentStreak,
                bestStreak = bestStreak,
                last7Days = last7
            )
        }
    }

    private data class FinanceSlice1(
        val settings: UserProfileSettings,
        val expenses: List<ExpenseEntity>,
        val categories: List<CategoryEntity>,
        val budgets: List<BudgetEntity>,
        val incomes: List<IncomeEntity>
    )

    private data class FinanceSlice2(
        val savings: List<SavingsEntity>,
        val lentBorrowed: List<LentBorrowedEntity>,
        val tasks: List<TaskEntity>,
        val habits: List<HabitEntity>,
        val habitLogs: List<HabitLogEntity>
    )
}
