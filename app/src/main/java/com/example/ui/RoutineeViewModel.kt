package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.RoutineeRepository
import com.example.data.local.AccountEntity
import com.example.data.local.AccountTransferEntity
import com.example.data.local.BudgetEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.ExpenseEntity
import com.example.data.local.GoalContributionEntity
import com.example.data.local.GoalEntity
import com.example.data.local.HabitEntity
import com.example.data.local.HabitLogEntity
import com.example.data.local.IncomeEntity
import com.example.data.local.IncomeLogEntity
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
    ACCOUNTS,
    INCOME,
    SAVINGS,
    LENT_BORROWED,
    ANALYTICS,
    TASKS,
    GOALS,
    SETTINGS
}

data class CategorySpendSummary(
    val categoryName: String,
    val emoji: String,
    val amount: Double,
    val count: Int,
    val percentage: Float
)

data class AccountSpendSummary(
    val accountId: Long?,
    val accountName: String,
    val accountType: String,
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
    val incomeLogs: List<IncomeLogEntity> = emptyList(),
    val savings: List<SavingsEntity> = emptyList(),
    val lentBorrowed: List<LentBorrowedEntity> = emptyList(),
    val tasks: List<TaskEntity> = emptyList(),
    val habitsWithStats: List<HabitWithStats> = emptyList(),
    val habitLogsByHabitId: Map<Long, Set<Long>> = emptyMap(),
    val accounts: List<AccountEntity> = emptyList(),
    val accountTransfers: List<AccountTransferEntity> = emptyList(),
    val goals: List<GoalEntity> = emptyList(),
    val goalContributions: List<GoalContributionEntity> = emptyList(),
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

    fun isCreditCard(account: AccountEntity): Boolean =
        account.type.equals("CREDIT_CARD", ignoreCase = true) || account.type.equals("CARD", ignoreCase = true)

    val bankAssetAccounts: List<AccountEntity>
        get() = accounts.filter { !isCreditCard(it) }

    val creditCardAccounts: List<AccountEntity>
        get() = accounts.filter { isCreditCard(it) }

    val totalAccountsOpeningBalance: Double
        get() = bankAssetAccounts.sumOf { it.openingBalance }

    fun accountSpendAllTime(accountId: Long): Double =
        expenses.filter { it.accountId == accountId }.sumOf { it.amount }

    fun accountSpendThisMonth(accountId: Long): Double =
        thisMonthExpenses.filter { it.accountId == accountId }.sumOf { it.amount }

    fun transfersOutOf(accountId: Long): Double =
        accountTransfers.filter { it.fromAccountId == accountId }.sumOf { it.amount }

    fun transfersInto(accountId: Long): Double =
        accountTransfers.filter { it.toAccountId == accountId }.sumOf { it.amount }

    /** Net cash available in an asset account (Bank, UPI, Wallet, Cash). */
    fun bankAccountBalance(account: AccountEntity): Double =
        account.openingBalance - accountSpendAllTime(account.id) - transfersOutOf(account.id) + transfersInto(account.id)

    /** Total unpaid balance on a Credit Card (initial due + all card swipes - all card bill payments). */
    fun creditCardTotalDue(card: AccountEntity): Double =
        card.openingBalance + accountSpendAllTime(card.id) - transfersInto(card.id)

    /** Unbilled card purchases strictly after the most recent statement closing day. */
    fun creditCardUnbilledSpend(card: AccountEntity, todayEpochDay: Long = today): Double {
        val stmtDay = card.statementDayOfMonth ?: return 0.0
        val closeDay = DateUtil.lastStatementCloseEpochDay(stmtDay, todayEpochDay)
        val rawUnbilled = expenses.filter { it.accountId == card.id && it.dateEpochDay > closeDay }.sumOf { it.amount }
        val due = creditCardTotalDue(card).coerceAtLeast(0.0)
        return rawUnbilled.coerceAtMost(due)
    }

    /** Statement bill currently due (Total Due minus Unbilled Spend). */
    fun creditCardStatementDue(card: AccountEntity, todayEpochDay: Long = today): Double {
        val due = creditCardTotalDue(card).coerceAtLeast(0.0)
        if (card.statementDayOfMonth == null) return due
        val unbilled = creditCardUnbilledSpend(card, todayEpochDay)
        return (due - unbilled).coerceAtLeast(0.0)
    }

    fun creditCardAvailableLimit(card: AccountEntity): Double {
        val due = creditCardTotalDue(card).coerceAtLeast(0.0)
        return (card.creditLimit - due).coerceAtLeast(0.0)
    }

    fun creditCardUtilizationRatio(card: AccountEntity): Float {
        if (card.creditLimit <= 0.0) return 0f
        val due = creditCardTotalDue(card).coerceAtLeast(0.0)
        return (due / card.creditLimit).toFloat().coerceIn(0f, 1f)
    }

    val totalAccountsNetBalance: Double
        get() = bankAssetAccounts.sumOf { bankAccountBalance(it) }

    val totalCreditCardDue: Double
        get() = creditCardAccounts.sumOf { creditCardTotalDue(it).coerceAtLeast(0.0) }

    val totalCreditCardLimit: Double
        get() = creditCardAccounts.sumOf { it.creditLimit.coerceAtLeast(0.0) }

    val totalCreditCardAvailable: Double
        get() = creditCardAccounts.sumOf { creditCardAvailableLimit(it) }

    val netFreeCash: Double
        get() = totalAccountsNetBalance - totalCreditCardDue

    fun cardBillsPaidInMonth(year: Int, month: Int): Double =
        accountTransfers.filter {
            it.type == "CARD_BILL" && DateUtil.yearMonthOf(it.dateEpochDay) == (year to month)
        }.sumOf { it.amount }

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

    fun paymentMethodBreakdownFor(year: Int, month: Int): List<AccountSpendSummary> {
        val monthItems = expenses.filter { DateUtil.yearMonthOf(it.dateEpochDay) == (year to month) }
        val total = monthItems.sumOf { it.amount }
        if (total <= 0.0) return emptyList()
        return monthItems.groupBy { it.paymentMethod.ifBlank { "Untagged" } }
            .map { (method, list) ->
                val sum = list.sumOf { it.amount }
                AccountSpendSummary(
                    accountId = null,
                    accountName = method,
                    accountType = method.uppercase(),
                    amount = sum,
                    count = list.size,
                    percentage = ((sum / total) * 100.0).toFloat()
                )
            }
            .sortedByDescending { it.amount }
    }

    fun accountBreakdownFor(year: Int, month: Int): List<AccountSpendSummary> {
        val monthItems = expenses.filter { DateUtil.yearMonthOf(it.dateEpochDay) == (year to month) }
        val total = monthItems.sumOf { it.amount }
        if (total <= 0.0) return emptyList()
        val accountMap = accounts.associateBy { it.id }
        return monthItems.groupBy { it.accountId to (it.accountName.ifBlank { it.paymentMethod.ifBlank { "Unlinked" } }) }
            .map { (key, list) ->
                val sum = list.sumOf { it.amount }
                val acc = key.first?.let { accountMap[it] }
                AccountSpendSummary(
                    accountId = key.first,
                    accountName = acc?.name ?: key.second,
                    accountType = acc?.type ?: list.first().paymentMethod.ifBlank { "OTHER" },
                    amount = sum,
                    count = list.size,
                    percentage = ((sum / total) * 100.0).toFloat()
                )
            }
            .sortedByDescending { it.amount }
    }

    fun taggedExpenseRatioFor(year: Int, month: Int): Float {
        val monthItems = expenses.filter { DateUtil.yearMonthOf(it.dateEpochDay) == (year to month) }
        if (monthItems.isEmpty()) return 0f
        val tagged = monthItems.count { it.accountId != null || it.paymentMethod.isNotBlank() }
        return tagged.toFloat() / monthItems.size.toFloat()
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

    private val financePart3 = combine(
        repository.accounts,
        repository.accountTransfers,
        repository.goals,
        repository.goalContributions,
        repository.incomeLogs
    ) { accounts, transfers, goals, goalContributions, incomeLogs ->
        FinanceSlice3(accounts, transfers, goals, goalContributions, incomeLogs)
    }

    val uiState: StateFlow<RoutineeUiState> = combine(
        financePart1,
        financePart2,
        financePart3,
        _analyticsYearMonth
    ) { p1, p2, p3, ym ->
        val logsByHabit = p2.habitLogs.groupBy { it.habitId }.mapValues { (_, list) ->
            list.map { it.dateEpochDay }.toSet()
        }
        RoutineeUiState(
            settings = p1.settings,
            expenses = p1.expenses,
            categories = p1.categories,
            budgets = p1.budgets,
            incomes = p1.incomes,
            incomeLogs = p3.incomeLogs,
            savings = p2.savings,
            lentBorrowed = p2.lentBorrowed,
            tasks = p2.tasks,
            habitsWithStats = computeHabitStats(p2.habits, p2.habitLogs),
            habitLogsByHabitId = logsByHabit,
            accounts = p3.accounts,
            accountTransfers = p3.accountTransfers,
            goals = p3.goals,
            goalContributions = p3.goalContributions,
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
            val processed = repository.processDuePaydays()
            if (processed > 0) {
                emitToast("Processed $processed due payday credit(s)")
            }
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
        viewModelScope.launch {
            val processed = repository.processDuePaydays()
            if (processed > 0) {
                emitToast("Synced $processed payday credit(s) & updated totals")
            } else {
                emitToast("All offline totals are up to date")
            }
        }
    }

    // Expenses & Categories
    fun addExpense(
        amount: Double,
        categoryName: String,
        categoryEmoji: String,
        dateEpochDay: Long,
        paymentMethod: String,
        note: String,
        accountId: Long? = null,
        accountName: String = ""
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
                    wallet = uiState.value.settings.activeWallet,
                    accountId = accountId,
                    accountName = accountName
                )
            )
            emitToast("Expense saved")
        }
    }

    fun updateExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.updateExpense(expense)
            emitToast("Expense updated")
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
            emitToast("Category \"${name.trim()}\" added")
        }
    }

    fun updateCustomCategory(category: CategoryEntity) {
        viewModelScope.launch {
            repository.updateCustomCategory(category)
            emitToast("Category updated")
        }
    }

    fun deleteCustomCategory(id: Long) {
        viewModelScope.launch {
            repository.deleteCategory(id)
            emitToast("Category removed")
        }
    }

    // Accounts & Card Bill Transfers
    fun addAccount(
        name: String,
        type: String,
        lastFour: String,
        openingBalance: Double,
        accentHex: Long,
        creditLimit: Double = 0.0,
        dueDayOfMonth: Int = 5,
        statementDayOfMonth: Int? = null
    ) {
        viewModelScope.launch {
            repository.addAccount(
                AccountEntity(
                    name = name.trim(),
                    type = type,
                    lastFour = lastFour.trim(),
                    openingBalance = openingBalance,
                    accentHex = accentHex,
                    creditLimit = creditLimit,
                    dueDayOfMonth = dueDayOfMonth,
                    statementDayOfMonth = statementDayOfMonth
                )
            )
            emitToast(if (type == "CREDIT_CARD") "Credit card added" else "Account added")
        }
    }

    fun updateAccount(account: AccountEntity) {
        viewModelScope.launch {
            repository.updateAccount(account.copy(name = account.name.trim(), lastFour = account.lastFour.trim()))
            emitToast("Account updated")
        }
    }

    fun deleteAccount(id: Long) {
        viewModelScope.launch {
            repository.deleteAccount(id)
            emitToast("Account deleted")
        }
    }

    fun recordAccountTransfer(
        type: String,
        fromAccount: AccountEntity,
        toAccount: AccountEntity,
        amount: Double,
        dateEpochDay: Long,
        note: String
    ) {
        viewModelScope.launch {
            repository.recordAccountTransfer(type, fromAccount, toAccount, amount, dateEpochDay, note)
            val msg = when (type) {
                "CARD_BILL" -> "Paid ${toAccount.name} bill from ${fromAccount.name}"
                "ATM_CASH" -> "Withdrew cash from ${fromAccount.name}"
                else -> "Transferred to ${toAccount.name}"
            }
            emitToast(msg)
        }
    }

    fun deleteAccountTransfer(id: Long) {
        viewModelScope.launch {
            repository.deleteAccountTransfer(id)
            emitToast("Transfer removed")
        }
    }

    // Budgets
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

    // Incomes
    fun addIncome(
        name: String,
        type: String,
        amount: Double,
        payDay: Int,
        startFrom: String,
        dateEpochDay: Long,
        autoSavePercent: Double = 0.0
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
                    dateEpochDay = dateEpochDay,
                    autoSavePercent = autoSavePercent.coerceIn(0.0, 100.0)
                )
            )
            val processed = repository.processDuePaydays()
            emitToast(if (processed > 0) "Income added & credited" else "Income added")
        }
    }

    fun updateIncome(income: IncomeEntity) {
        viewModelScope.launch {
            repository.updateIncome(income.copy(name = income.name.trim()))
            emitToast("Income updated")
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

    // Savings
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

    fun updateSaving(saving: SavingsEntity) {
        viewModelScope.launch {
            repository.updateSaving(saving.copy(note = saving.note.trim()))
            emitToast("Savings entry updated")
        }
    }

    fun deleteSaving(id: Long) {
        viewModelScope.launch {
            repository.deleteSaving(id)
            emitToast("Savings entry deleted")
        }
    }

    // Goals
    fun addGoal(
        title: String,
        targetAmount: Double,
        targetDateEpochDay: Long?,
        emoji: String,
        accentHex: Long
    ) {
        viewModelScope.launch {
            repository.addGoal(
                GoalEntity(
                    title = title.trim(),
                    targetAmount = targetAmount,
                    targetDateEpochDay = targetDateEpochDay,
                    emoji = emoji,
                    accentHex = accentHex
                )
            )
            emitToast("Goal created")
        }
    }

    fun updateGoal(goal: GoalEntity) {
        viewModelScope.launch {
            repository.updateGoal(goal.copy(title = goal.title.trim()))
            emitToast("Goal updated")
        }
    }

    fun addGoalContribution(
        goal: GoalEntity,
        amount: Double,
        dateEpochDay: Long,
        note: String,
        alsoRecordSavings: Boolean
    ) {
        viewModelScope.launch {
            repository.addGoalContribution(goal, amount, dateEpochDay, note, alsoRecordSavings)
            emitToast("Added to ${goal.title}")
        }
    }

    fun toggleGoalCompleted(goal: GoalEntity) {
        viewModelScope.launch {
            repository.toggleGoalCompleted(goal)
            emitToast(if (!goal.isCompleted) "Goal marked achieved!" else "Goal reopened")
        }
    }

    fun deleteGoal(id: Long) {
        viewModelScope.launch {
            repository.deleteGoal(id)
            emitToast("Goal deleted")
        }
    }

    // Lent & Borrowed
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

    fun updateLentBorrowed(record: LentBorrowedEntity) {
        viewModelScope.launch {
            repository.updateLentBorrowed(record.copy(personName = record.personName.trim(), note = record.note.trim()))
            emitToast("Record updated")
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

    // Tasks
    fun addTask(
        title: String,
        description: String,
        priority: String = "Medium",
        dueDateEpochDay: Long? = null,
        category: String = ""
    ) {
        viewModelScope.launch {
            repository.addTask(title, description, priority, dueDateEpochDay, category)
            emitToast("Task created")
        }
    }

    fun updateTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.updateTask(task.copy(title = task.title.trim(), description = task.description.trim()))
            emitToast("Task updated")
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

    // Habits
    fun addHabit(title: String, emoji: String, accentHex: Long, category: String = "General") {
        viewModelScope.launch {
            repository.addHabit(title, emoji, accentHex, category)
            emitToast("Habit added")
        }
    }

    fun addHabitsBulk(habits: List<HabitEntity>) {
        viewModelScope.launch {
            repository.addHabitsBulk(habits)
            emitToast("Added ${habits.size} habit(s)")
        }
    }

    fun updateHabit(habit: HabitEntity) {
        viewModelScope.launch {
            repository.updateHabit(habit.copy(title = habit.title.trim()))
            emitToast("Habit updated")
        }
    }

    fun toggleHabitToday(habitId: Long) {
        viewModelScope.launch {
            repository.toggleHabitCheckIn(habitId, DateUtil.todayEpochDay())
        }
    }

    fun toggleHabitOnDate(habitId: Long, epochDay: Long) {
        viewModelScope.launch {
            repository.toggleHabitCheckIn(habitId, epochDay)
        }
    }

    fun deleteHabit(id: Long) {
        viewModelScope.launch {
            repository.deleteHabit(id)
            emitToast("Habit removed")
        }
    }

    // Profile & Export / Restore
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

    fun generateExpensesCsv(expenses: List<ExpenseEntity>): String {
        return repository.exportExpensesCsv(expenses, uiState.value.currency)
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

    companion object {
        fun computeHabitStats(
            habits: List<HabitEntity>,
            logs: List<HabitLogEntity>,
            todayEpochDay: Long = DateUtil.todayEpochDay()
        ): List<HabitWithStats> {
            val logsByHabit = logs.groupBy { it.habitId }.mapValues { (_, list) ->
                list.map { it.dateEpochDay }.toSet()
            }
            return habits.map { habit ->
                val days = logsByHabit[habit.id].orEmpty()
                val completedToday = todayEpochDay in days

                // Current streak: consecutive days ending today (or yesterday if not checked in yet today)
                var currentStreak = 0
                var cursor = if (completedToday) todayEpochDay else todayEpochDay - 1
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

                val last7 = (6 downTo 0).map { offset -> (todayEpochDay - offset) in days }
                HabitWithStats(
                    habit = habit,
                    completedToday = completedToday,
                    currentStreak = currentStreak,
                    bestStreak = bestStreak,
                    last7Days = last7
                )
            }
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

    private data class FinanceSlice3(
        val accounts: List<AccountEntity>,
        val accountTransfers: List<AccountTransferEntity>,
        val goals: List<GoalEntity>,
        val goalContributions: List<GoalContributionEntity>,
        val incomeLogs: List<IncomeLogEntity>
    )
}
