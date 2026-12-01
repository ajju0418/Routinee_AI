package com.example.data

import androidx.room.withTransaction
import com.example.data.local.AccountEntity
import com.example.data.local.AccountTransferEntity
import com.example.data.local.BudgetEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.DefaultCategories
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
import java.util.Calendar
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToLong

class RoutineeRepository(
    private val db: RoutineeDatabase,
    private val settingsStore: UserSettingsStore
) {
    private val dao = db.dao()

    val expenses: Flow<List<ExpenseEntity>> = dao.observeExpenses()
    val categories: Flow<List<CategoryEntity>> = dao.observeCategories()
    val budgets: Flow<List<BudgetEntity>> = dao.observeBudgets()
    val incomes: Flow<List<IncomeEntity>> = dao.observeIncomes()
    val incomeLogs: Flow<List<IncomeLogEntity>> = dao.observeIncomeLogs()
    val savings: Flow<List<SavingsEntity>> = dao.observeSavings()
    val lentBorrowed: Flow<List<LentBorrowedEntity>> = dao.observeLentBorrowed()
    val tasks: Flow<List<TaskEntity>> = dao.observeTasks()
    val habits: Flow<List<HabitEntity>> = dao.observeHabits()
    val habitLogs: Flow<List<HabitLogEntity>> = dao.observeHabitLogs()
    val accounts: Flow<List<AccountEntity>> = dao.observeAccounts()
    val accountTransfers: Flow<List<AccountTransferEntity>> = dao.observeAccountTransfers()
    val goals: Flow<List<GoalEntity>> = dao.observeGoals()
    val goalContributions: Flow<List<GoalContributionEntity>> = dao.observeGoalContributions()
    val userSettings: Flow<UserProfileSettings> = settingsStore.settingsFlow

    suspend fun ensureDefaultCategories() {
        if (dao.countCategories() == 0) {
            dao.insertCategories(DefaultCategories.presets)
        }
    }

    // Expenses & Categories
    suspend fun addExpense(expense: ExpenseEntity) = dao.insertExpense(expense)
    suspend fun updateExpense(expense: ExpenseEntity) = dao.updateExpense(expense)
    suspend fun deleteExpense(id: Long) = dao.deleteExpense(id)

    suspend fun addCustomCategory(name: String, emoji: String, tintHex: Long = 0xFFE6F4F0) {
        val trimmed = name.trim()
        if (trimmed.isNotEmpty()) {
            dao.insertCategory(
                CategoryEntity(
                    name = trimmed,
                    emoji = emoji.ifBlank { "🏷️" },
                    tintHex = tintHex,
                    isCustom = true
                )
            )
        }
    }

    suspend fun updateCustomCategory(category: CategoryEntity) {
        dao.updateCategory(category.copy(name = category.name.trim()))
    }

    suspend fun deleteCategory(id: Long) = dao.deleteCategory(id)

    // Accounts & Transfers / Card Bills
    suspend fun addAccount(account: AccountEntity): Long = dao.insertAccount(account)
    suspend fun updateAccount(account: AccountEntity) = dao.updateAccount(account)
    suspend fun deleteAccount(id: Long) = dao.deleteAccount(id)

    suspend fun recordAccountTransfer(
        type: String,
        fromAccount: AccountEntity,
        toAccount: AccountEntity,
        amount: Double,
        dateEpochDay: Long,
        note: String
    ): Long {
        if (amount <= 0.0) return -1L
        return db.withTransaction {
            dao.insertAccountTransfer(
                AccountTransferEntity(
                    type = type,
                    fromAccountId = fromAccount.id,
                    fromAccountName = fromAccount.name,
                    toAccountId = toAccount.id,
                    toAccountName = toAccount.name,
                    amount = amount,
                    dateEpochDay = dateEpochDay,
                    note = note.trim()
                )
            )
        }
    }

    suspend fun deleteAccountTransfer(id: Long) = dao.deleteAccountTransfer(id)

    // Budgets
    suspend fun upsertBudget(categoryName: String, emoji: String, amount: Double) {
        if (amount > 0) {
            dao.upsertBudget(
                BudgetEntity(
                    categoryName = categoryName.trim(),
                    categoryEmoji = emoji,
                    monthlyLimit = amount
                )
            )
        } else {
            dao.deleteBudgetByCategory(categoryName.trim())
        }
    }

    suspend fun saveQuickSetupBudgets(entries: List<Triple<String, String, Double>>) {
        db.withTransaction {
            entries.forEach { (cat, emoji, limit) ->
                if (limit > 0) {
                    dao.upsertBudget(
                        BudgetEntity(
                            categoryName = cat,
                            categoryEmoji = emoji,
                            monthlyLimit = limit
                        )
                    )
                } else {
                    dao.deleteBudgetByCategory(cat)
                }
            }
        }
    }

    suspend fun deleteBudget(id: Long) = dao.deleteBudget(id)

    // Incomes & Payday Auto-Save Automation
    suspend fun addIncome(income: IncomeEntity): Long = dao.insertIncome(income)
    suspend fun updateIncome(income: IncomeEntity) = dao.updateIncome(income)
    suspend fun toggleIncomeActive(income: IncomeEntity) =
        dao.updateIncome(income.copy(isActive = !income.isActive))
    suspend fun deleteIncome(id: Long) = dao.deleteIncome(id)

    /**
     * Checks active MONTHLY incomes and idempotently records an IncomeLogEntity
     * (plus an AUTO SavingsEntity if autoSavePercent > 0) once per (incomeId, yearMonth)
     * whenever the clamped payday for the target month has been reached or startFrom == "THIS_MONTH".
     */
    suspend fun processDuePaydays(todayEpochDay: Long = DateUtil.todayEpochDay()): Int {
        val cal = DateUtil.epochDayToCalendar(todayEpochDay)
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH)
        val dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
        val currentYmKey = DateUtil.yearMonthKey(year, month)
        val maxDayInMonth = DateUtil.daysInMonth(year, month)

        var processedCount = 0
        db.withTransaction {
            val activeMonthly = dao.getIncomesSnapshot().filter { it.type == "MONTHLY" && it.isActive }
            for (income in activeMonthly) {
                if (income.lastProcessedYearMonth >= currentYmKey) continue
                if (dao.countIncomeLogForMonth(income.id, currentYmKey) > 0) continue

                val createdYmKey = DateUtil.yearMonthKeyOf(income.dateEpochDay)
                if (income.startFrom == "NEXT_PAYDAY" && createdYmKey == currentYmKey) {
                    continue
                }

                val clampedPayDay = income.payDay.coerceIn(1, maxDayInMonth)
                val shouldProcess = (income.startFrom == "THIS_MONTH") || (dayOfMonth >= clampedPayDay)
                if (!shouldProcess) continue

                val payDateEpochDay = DateUtil.epochDayOf(year, month, clampedPayDay)
                val pct = income.autoSavePercent.coerceIn(0.0, 100.0)
                val autoSaved = if (pct > 0.0) {
                    ((income.amount * pct / 100.0) * 100.0).roundToLong() / 100.0
                } else 0.0

                val logId = dao.insertIncomeLog(
                    IncomeLogEntity(
                        incomeId = income.id,
                        incomeName = income.name,
                        amount = income.amount,
                        autoSavedAmount = autoSaved,
                        yearMonth = currentYmKey,
                        payDateEpochDay = payDateEpochDay
                    )
                )
                if (logId != -1L) {
                    dao.updateIncome(income.copy(lastProcessedYearMonth = currentYmKey))
                    if (autoSaved > 0.0) {
                        val pctLabel = if (pct % 1.0 == 0.0) "${pct.toInt()}%" else "${pct}%"
                        dao.insertSaving(
                            SavingsEntity(
                                amount = autoSaved,
                                type = "AUTO",
                                dateEpochDay = payDateEpochDay,
                                note = "Auto-save ($pctLabel) · ${income.name}"
                            )
                        )
                    }
                    processedCount++
                }
            }
        }
        return processedCount
    }

    // Savings
    suspend fun addSaving(saving: SavingsEntity) = dao.insertSaving(saving)
    suspend fun updateSaving(saving: SavingsEntity) = dao.updateSaving(saving)
    suspend fun deleteSaving(id: Long) = dao.deleteSaving(id)

    // Goals & Contributions
    suspend fun addGoal(goal: GoalEntity): Long = dao.insertGoal(goal)
    suspend fun updateGoal(goal: GoalEntity) = dao.updateGoal(goal)
    suspend fun toggleGoalCompleted(goal: GoalEntity) =
        dao.updateGoal(goal.copy(isCompleted = !goal.isCompleted))

    suspend fun addGoalContribution(
        goal: GoalEntity,
        amount: Double,
        dateEpochDay: Long,
        note: String,
        alsoRecordSavings: Boolean
    ) {
        if (amount <= 0.0) return
        db.withTransaction {
            val newSaved = goal.savedAmount + amount
            val completed = goal.isCompleted || newSaved >= goal.targetAmount - 0.005
            dao.insertGoalContribution(
                GoalContributionEntity(
                    goalId = goal.id,
                    amount = amount,
                    dateEpochDay = dateEpochDay,
                    note = note.trim()
                )
            )
            dao.updateGoal(goal.copy(savedAmount = newSaved, isCompleted = completed))
            if (alsoRecordSavings) {
                dao.insertSaving(
                    SavingsEntity(
                        amount = amount,
                        type = "MANUAL",
                        dateEpochDay = dateEpochDay,
                        note = if (note.isNotBlank()) "Goal: ${goal.title} · ${note.trim()}" else "Goal: ${goal.title}"
                    )
                )
            }
        }
    }

    suspend fun deleteGoal(id: Long) {
        db.withTransaction {
            dao.deleteGoalContributionsForGoal(id)
            dao.deleteGoal(id)
        }
    }

    // Lent & Borrowed
    suspend fun addLentBorrowed(record: LentBorrowedEntity) = dao.insertLentBorrowed(record)
    suspend fun updateLentBorrowed(record: LentBorrowedEntity) = dao.updateLentBorrowed(record)
    suspend fun recordPartPayment(record: LentBorrowedEntity, payment: Double) {
        val newPaid = (record.paidAmount + payment).coerceAtMost(record.amount)
        val settled = newPaid >= record.amount - 0.005
        dao.updateLentBorrowed(record.copy(paidAmount = newPaid, isSettled = settled))
    }
    suspend fun toggleSettled(record: LentBorrowedEntity) {
        val newSettled = !record.isSettled
        dao.updateLentBorrowed(
            record.copy(
                isSettled = newSettled,
                paidAmount = if (newSettled) record.amount else 0.0
            )
        )
    }
    suspend fun deleteLentBorrowed(id: Long) = dao.deleteLentBorrowed(id)

    // Tasks
    suspend fun addTask(
        title: String,
        description: String,
        priority: String = "Medium",
        dueDateEpochDay: Long? = null,
        category: String = ""
    ) {
        dao.insertTask(
            TaskEntity(
                title = title.trim(),
                description = description.trim(),
                priority = priority,
                dueDateEpochDay = dueDateEpochDay,
                category = category
            )
        )
    }
    suspend fun updateTask(task: TaskEntity) = dao.updateTask(task)
    suspend fun toggleTask(task: TaskEntity) =
        dao.updateTask(task.copy(isCompleted = !task.isCompleted))
    suspend fun deleteTask(id: Long) = dao.deleteTask(id)

    // Habits
    suspend fun addHabit(title: String, emoji: String, accentHex: Long, category: String = "General") {
        dao.insertHabit(
            HabitEntity(
                title = title.trim(),
                emoji = emoji,
                accentHex = accentHex,
                category = category.ifBlank { "General" }
            )
        )
    }

    suspend fun addHabitsBulk(habits: List<HabitEntity>) {
        if (habits.isNotEmpty()) {
            dao.insertHabits(habits)
        }
    }

    suspend fun updateHabit(habit: HabitEntity) = dao.updateHabit(habit)

    suspend fun toggleHabitCheckIn(habitId: Long, epochDay: Long) {
        if (dao.isHabitLoggedOnDay(habitId, epochDay) > 0) {
            dao.deleteHabitLog(habitId, epochDay)
        } else {
            dao.insertHabitLog(HabitLogEntity(habitId = habitId, dateEpochDay = epochDay))
        }
    }

    suspend fun deleteHabit(id: Long) {
        db.withTransaction {
            dao.deleteHabitLogsForHabit(id)
            dao.deleteHabit(id)
        }
    }

    // Settings
    suspend fun updateProfile(name: String, email: String) = settingsStore.updateProfile(name, email)
    suspend fun updateCurrency(symbol: String) = settingsStore.updateCurrency(symbol)
    suspend fun updateWallet(wallet: String) = settingsStore.updateWallet(wallet)

    // Clear all local data
    suspend fun clearAllUserData() {
        db.withTransaction {
            dao.clearExpenses()
            dao.clearBudgets()
            dao.clearIncomes()
            dao.clearIncomeLogs()
            dao.clearSavings()
            dao.clearLentBorrowed()
            dao.clearTasks()
            dao.clearHabitLogs()
            dao.clearHabits()
            dao.clearAccountTransfers()
            dao.clearAccounts()
            dao.clearGoalContributions()
            dao.clearGoals()
            dao.clearCategories()
            dao.insertCategories(DefaultCategories.presets)
        }
    }

    // CSV Export
    fun exportExpensesCsv(expenses: List<ExpenseEntity>, currencySymbol: String): String {
        val sb = StringBuilder()
        sb.append("Date,Category,Amount,Currency,PaymentMethod,Account,Wallet,Note\n")
        expenses.forEach { e ->
            sb.append(csvEscape(DateUtil.formatIsoDate(e.dateEpochDay))).append(',')
            sb.append(csvEscape(e.categoryName)).append(',')
            sb.append(String.format(java.util.Locale.US, "%.2f", e.amount)).append(',')
            sb.append(csvEscape(currencySymbol)).append(',')
            sb.append(csvEscape(e.paymentMethod)).append(',')
            sb.append(csvEscape(e.accountName)).append(',')
            sb.append(csvEscape(e.wallet)).append(',')
            sb.append(csvEscape(e.note)).append('\n')
        }
        return sb.toString()
    }

    private fun csvEscape(raw: String): String {
        val needsQuote = raw.contains(',') || raw.contains('"') || raw.contains('\n') || raw.contains('\r')
        if (!needsQuote) return raw
        return "\"${raw.replace("\"", "\"\"")}\""
    }

    // Portable JSON Backup Export (v3)
    suspend fun exportBackupJson(): String {
        val settings = settingsStore.getSnapshot()
        val root = JSONObject().apply {
            put("app", "pockee")
            put("version", 3)
            put("exportedAt", System.currentTimeMillis())
            put("settings", JSONObject().apply {
                put("name", settings.name)
                put("email", settings.email)
                put("currencySymbol", settings.currencySymbol)
                put("activeWallet", settings.activeWallet)
                put("memberSince", settings.memberSince)
            })
            put("accounts", JSONArray().apply {
                dao.getAccountsSnapshot().forEach { a ->
                    put(JSONObject().apply {
                        put("id", a.id)
                        put("name", a.name)
                        put("type", a.type)
                        put("lastFour", a.lastFour)
                        put("openingBalance", a.openingBalance)
                        put("accentHex", a.accentHex)
                        put("creditLimit", a.creditLimit)
                        put("dueDayOfMonth", a.dueDayOfMonth)
                        if (a.statementDayOfMonth != null) put("statementDayOfMonth", a.statementDayOfMonth)
                        put("createdAt", a.createdAt)
                    })
                }
            })
            put("accountTransfers", JSONArray().apply {
                dao.getAccountTransfersSnapshot().forEach { t ->
                    put(JSONObject().apply {
                        put("type", t.type)
                        put("fromAccountId", t.fromAccountId)
                        put("fromAccountName", t.fromAccountName)
                        put("toAccountId", t.toAccountId)
                        put("toAccountName", t.toAccountName)
                        put("amount", t.amount)
                        put("dateEpochDay", t.dateEpochDay)
                        put("note", t.note)
                        put("createdAt", t.createdAt)
                    })
                }
            })
            put("categories", JSONArray().apply {
                dao.getCategoriesSnapshot().forEach { c ->
                    put(JSONObject().apply {
                        put("name", c.name)
                        put("emoji", c.emoji)
                        put("tintHex", c.tintHex)
                        put("isCustom", c.isCustom)
                    })
                }
            })
            put("expenses", JSONArray().apply {
                dao.getExpensesSnapshot().forEach { e ->
                    put(JSONObject().apply {
                        put("amount", e.amount)
                        put("categoryName", e.categoryName)
                        put("categoryEmoji", e.categoryEmoji)
                        put("dateEpochDay", e.dateEpochDay)
                        put("paymentMethod", e.paymentMethod)
                        put("note", e.note)
                        put("wallet", e.wallet)
                        if (e.accountId != null) put("accountId", e.accountId)
                        put("accountName", e.accountName)
                        put("createdAt", e.createdAt)
                    })
                }
            })
            put("budgets", JSONArray().apply {
                dao.getBudgetsSnapshot().forEach { b ->
                    put(JSONObject().apply {
                        put("categoryName", b.categoryName)
                        put("categoryEmoji", b.categoryEmoji)
                        put("monthlyLimit", b.monthlyLimit)
                    })
                }
            })
            put("incomes", JSONArray().apply {
                dao.getIncomesSnapshot().forEach { i ->
                    put(JSONObject().apply {
                        put("id", i.id)
                        put("name", i.name)
                        put("type", i.type)
                        put("amount", i.amount)
                        put("payDay", i.payDay)
                        put("startFrom", i.startFrom)
                        put("isActive", i.isActive)
                        put("dateEpochDay", i.dateEpochDay)
                        put("autoSavePercent", i.autoSavePercent)
                        put("lastProcessedYearMonth", i.lastProcessedYearMonth)
                        put("createdAt", i.createdAt)
                    })
                }
            })
            put("incomeLogs", JSONArray().apply {
                dao.getIncomeLogsSnapshot().forEach { l ->
                    put(JSONObject().apply {
                        put("incomeId", l.incomeId)
                        put("incomeName", l.incomeName)
                        put("amount", l.amount)
                        put("autoSavedAmount", l.autoSavedAmount)
                        put("yearMonth", l.yearMonth)
                        put("payDateEpochDay", l.payDateEpochDay)
                        put("createdAt", l.createdAt)
                    })
                }
            })
            put("savings", JSONArray().apply {
                dao.getSavingsSnapshot().forEach { s ->
                    put(JSONObject().apply {
                        put("amount", s.amount)
                        put("type", s.type)
                        put("dateEpochDay", s.dateEpochDay)
                        put("note", s.note)
                        put("createdAt", s.createdAt)
                    })
                }
            })
            put("goals", JSONArray().apply {
                dao.getGoalsSnapshot().forEach { g ->
                    put(JSONObject().apply {
                        put("id", g.id)
                        put("title", g.title)
                        put("targetAmount", g.targetAmount)
                        put("savedAmount", g.savedAmount)
                        if (g.targetDateEpochDay != null) put("targetDateEpochDay", g.targetDateEpochDay)
                        put("emoji", g.emoji)
                        put("accentHex", g.accentHex)
                        put("isCompleted", g.isCompleted)
                        put("createdAt", g.createdAt)
                    })
                }
            })
            put("goalContributions", JSONArray().apply {
                dao.getGoalContributionsSnapshot().forEach { gc ->
                    put(JSONObject().apply {
                        put("goalId", gc.goalId)
                        put("amount", gc.amount)
                        put("dateEpochDay", gc.dateEpochDay)
                        put("note", gc.note)
                        put("createdAt", gc.createdAt)
                    })
                }
            })
            put("lentBorrowed", JSONArray().apply {
                dao.getLentBorrowedSnapshot().forEach { lb ->
                    put(JSONObject().apply {
                        put("type", lb.type)
                        put("amount", lb.amount)
                        put("paidAmount", lb.paidAmount)
                        put("personName", lb.personName)
                        put("dateEpochDay", lb.dateEpochDay)
                        if (lb.paybackEpochDay != null) put("paybackEpochDay", lb.paybackEpochDay)
                        put("note", lb.note)
                        put("isSettled", lb.isSettled)
                        put("createdAt", lb.createdAt)
                    })
                }
            })
            put("tasks", JSONArray().apply {
                dao.getTasksSnapshot().forEach { t ->
                    put(JSONObject().apply {
                        put("title", t.title)
                        put("description", t.description)
                        put("isCompleted", t.isCompleted)
                        put("priority", t.priority)
                        if (t.dueDateEpochDay != null) put("dueDateEpochDay", t.dueDateEpochDay)
                        put("category", t.category)
                        put("createdAt", t.createdAt)
                    })
                }
            })
            put("habits", JSONArray().apply {
                dao.getHabitsSnapshot().forEach { h ->
                    put(JSONObject().apply {
                        put("id", h.id)
                        put("title", h.title)
                        put("emoji", h.emoji)
                        put("accentHex", h.accentHex)
                        put("category", h.category)
                        put("createdAt", h.createdAt)
                    })
                }
            })
            put("habitLogs", JSONArray().apply {
                dao.getHabitLogsSnapshot().forEach { l ->
                    put(JSONObject().apply {
                        put("habitId", l.habitId)
                        put("dateEpochDay", l.dateEpochDay)
                    })
                }
            })
        }
        return root.toString(2)
    }

    // Portable JSON Backup Restore (Supports both "pockee" v2 and legacy "Routinee" v1 backups)
    suspend fun importBackupJson(rawJson: String): Result<String> = runCatching {
        val root = JSONObject(rawJson)
        val appTag = root.optString("app")
        if (appTag != "pockee" && appTag != "Routinee") {
            error("Not a valid pockee or Routinee backup file")
        }

        val parsedAccounts = mutableListOf<Pair<Long, AccountEntity>>()
        root.optJSONArray("accounts")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val oldId = o.optLong("id", i.toLong() + 1)
                parsedAccounts += oldId to AccountEntity(
                    name = o.getString("name"),
                    type = o.optString("type", "BANK"),
                    lastFour = o.optString("lastFour", ""),
                    openingBalance = o.optDouble("openingBalance", 0.0),
                    accentHex = o.optLong("accentHex", 0xFF0E7361),
                    creditLimit = o.optDouble("creditLimit", 0.0),
                    dueDayOfMonth = o.optInt("dueDayOfMonth", 5),
                    statementDayOfMonth = if (o.has("statementDayOfMonth") && !o.isNull("statementDayOfMonth")) o.getInt("statementDayOfMonth") else null,
                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                )
            }
        }

        val parsedTransfersRaw = mutableListOf<AccountTransferEntity>()
        root.optJSONArray("accountTransfers")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                parsedTransfersRaw += AccountTransferEntity(
                    type = o.optString("type", "CARD_BILL"),
                    fromAccountId = o.getLong("fromAccountId"),
                    fromAccountName = o.optString("fromAccountName", ""),
                    toAccountId = o.getLong("toAccountId"),
                    toAccountName = o.optString("toAccountName", ""),
                    amount = o.getDouble("amount"),
                    dateEpochDay = o.getLong("dateEpochDay"),
                    note = o.optString("note", ""),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                )
            }
        }

        val parsedCategories = mutableListOf<CategoryEntity>()
        root.optJSONArray("categories")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                parsedCategories += CategoryEntity(
                    name = o.getString("name"),
                    emoji = o.optString("emoji", "🏷️"),
                    tintHex = o.optLong("tintHex", 0xFFE6F4F0),
                    isCustom = o.optBoolean("isCustom", false)
                )
            }
        }

        val parsedExpensesRaw = mutableListOf<Pair<Long?, ExpenseEntity>>()
        root.optJSONArray("expenses")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val oldAccountId = if (o.has("accountId") && !o.isNull("accountId")) o.getLong("accountId") else null
                parsedExpensesRaw += oldAccountId to ExpenseEntity(
                    amount = o.getDouble("amount"),
                    categoryName = o.getString("categoryName"),
                    categoryEmoji = o.optString("categoryEmoji", "🏷️"),
                    dateEpochDay = o.getLong("dateEpochDay"),
                    paymentMethod = o.optString("paymentMethod", ""),
                    note = o.optString("note", ""),
                    wallet = o.optString("wallet", "My Money"),
                    accountId = null,
                    accountName = o.optString("accountName", ""),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                )
            }
        }

        val parsedBudgets = mutableListOf<BudgetEntity>()
        root.optJSONArray("budgets")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                parsedBudgets += BudgetEntity(
                    categoryName = o.getString("categoryName"),
                    categoryEmoji = o.optString("categoryEmoji", "🏷️"),
                    monthlyLimit = o.getDouble("monthlyLimit")
                )
            }
        }

        val parsedIncomesRaw = mutableListOf<Pair<Long, IncomeEntity>>()
        root.optJSONArray("incomes")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val oldId = o.optLong("id", i.toLong() + 1)
                parsedIncomesRaw += oldId to IncomeEntity(
                    name = o.getString("name"),
                    type = o.optString("type", "MONTHLY"),
                    amount = o.getDouble("amount"),
                    payDay = o.optInt("payDay", 1),
                    startFrom = o.optString("startFrom", "THIS_MONTH"),
                    isActive = o.optBoolean("isActive", true),
                    dateEpochDay = o.optLong("dateEpochDay", 0L),
                    autoSavePercent = o.optDouble("autoSavePercent", 0.0),
                    lastProcessedYearMonth = o.optInt("lastProcessedYearMonth", 0),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                )
            }
        }

        val parsedIncomeLogsRaw = mutableListOf<IncomeLogEntity>()
        root.optJSONArray("incomeLogs")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                parsedIncomeLogsRaw += IncomeLogEntity(
                    incomeId = o.getLong("incomeId"),
                    incomeName = o.optString("incomeName", ""),
                    amount = o.getDouble("amount"),
                    autoSavedAmount = o.optDouble("autoSavedAmount", 0.0),
                    yearMonth = o.getInt("yearMonth"),
                    payDateEpochDay = o.getLong("payDateEpochDay"),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                )
            }
        }

        val parsedSavings = mutableListOf<SavingsEntity>()
        root.optJSONArray("savings")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                parsedSavings += SavingsEntity(
                    amount = o.getDouble("amount"),
                    type = o.optString("type", "MANUAL"),
                    dateEpochDay = o.getLong("dateEpochDay"),
                    note = o.optString("note", ""),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                )
            }
        }

        val parsedGoalsRaw = mutableListOf<Pair<Long, GoalEntity>>()
        root.optJSONArray("goals")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val oldId = o.optLong("id", i.toLong() + 1)
                parsedGoalsRaw += oldId to GoalEntity(
                    title = o.getString("title"),
                    targetAmount = o.getDouble("targetAmount"),
                    savedAmount = o.optDouble("savedAmount", 0.0),
                    targetDateEpochDay = if (o.has("targetDateEpochDay") && !o.isNull("targetDateEpochDay")) o.getLong("targetDateEpochDay") else null,
                    emoji = o.optString("emoji", "🎯"),
                    accentHex = o.optLong("accentHex", 0xFF6C3FC5),
                    isCompleted = o.optBoolean("isCompleted", false),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                )
            }
        }

        val parsedGoalContributionsRaw = mutableListOf<GoalContributionEntity>()
        root.optJSONArray("goalContributions")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                parsedGoalContributionsRaw += GoalContributionEntity(
                    goalId = o.getLong("goalId"),
                    amount = o.getDouble("amount"),
                    dateEpochDay = o.getLong("dateEpochDay"),
                    note = o.optString("note", ""),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                )
            }
        }

        val parsedLent = mutableListOf<LentBorrowedEntity>()
        root.optJSONArray("lentBorrowed")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                parsedLent += LentBorrowedEntity(
                    type = o.getString("type"),
                    amount = o.getDouble("amount"),
                    paidAmount = o.optDouble("paidAmount", 0.0),
                    personName = o.getString("personName"),
                    dateEpochDay = o.getLong("dateEpochDay"),
                    paybackEpochDay = if (o.has("paybackEpochDay") && !o.isNull("paybackEpochDay")) o.getLong("paybackEpochDay") else null,
                    note = o.optString("note", ""),
                    isSettled = o.optBoolean("isSettled", false),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                )
            }
        }

        val parsedTasks = mutableListOf<TaskEntity>()
        root.optJSONArray("tasks")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                parsedTasks += TaskEntity(
                    title = o.getString("title"),
                    description = o.optString("description", ""),
                    isCompleted = o.optBoolean("isCompleted", false),
                    priority = o.optString("priority", "Medium"),
                    dueDateEpochDay = if (o.has("dueDateEpochDay") && !o.isNull("dueDateEpochDay")) o.getLong("dueDateEpochDay") else null,
                    category = o.optString("category", ""),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                )
            }
        }

        val parsedHabits = mutableListOf<Pair<Long, HabitEntity>>()
        root.optJSONArray("habits")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val oldId = o.optLong("id", i.toLong() + 1)
                parsedHabits += oldId to HabitEntity(
                    title = o.getString("title"),
                    emoji = o.optString("emoji", "🔥"),
                    accentHex = o.optLong("accentHex", 0xFF0D7C66),
                    category = o.optString("category", "General"),
                    createdAt = o.optLong("createdAt", System.currentTimeMillis())
                )
            }
        }

        val parsedHabitLogs = mutableListOf<Pair<Long, Long>>()
        root.optJSONArray("habitLogs")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                parsedHabitLogs += o.getLong("habitId") to o.getLong("dateEpochDay")
            }
        }

        db.withTransaction {
            dao.clearExpenses()
            dao.clearBudgets()
            dao.clearIncomeLogs()
            dao.clearIncomes()
            dao.clearSavings()
            dao.clearGoalContributions()
            dao.clearGoals()
            dao.clearLentBorrowed()
            dao.clearTasks()
            dao.clearHabitLogs()
            dao.clearHabits()
            dao.clearAccountTransfers()
            dao.clearAccounts()
            dao.clearCategories()

            dao.insertCategories(if (parsedCategories.isEmpty()) DefaultCategories.presets else parsedCategories)

            val accountIdMap = mutableMapOf<Long, Long>()
            parsedAccounts.forEach { (oldId, acc) ->
                accountIdMap[oldId] = dao.insertAccount(acc)
            }

            val mappedTransfers = parsedTransfersRaw.mapNotNull { t ->
                val newFrom = accountIdMap[t.fromAccountId] ?: return@mapNotNull null
                val newTo = accountIdMap[t.toAccountId] ?: return@mapNotNull null
                t.copy(fromAccountId = newFrom, toAccountId = newTo)
            }
            dao.insertAccountTransfers(mappedTransfers)

            val mappedExpenses = parsedExpensesRaw.map { (oldAccId, exp) ->
                exp.copy(accountId = oldAccId?.let { accountIdMap[it] })
            }
            dao.insertExpenses(mappedExpenses)
            dao.upsertBudgets(parsedBudgets)

            val incomeIdMap = mutableMapOf<Long, Long>()
            parsedIncomesRaw.forEach { (oldId, inc) ->
                incomeIdMap[oldId] = dao.insertIncome(inc)
            }
            val mappedIncomeLogs = parsedIncomeLogsRaw.map { log ->
                log.copy(incomeId = incomeIdMap[log.incomeId] ?: log.incomeId)
            }
            dao.insertIncomeLogs(mappedIncomeLogs)

            dao.insertSavings(parsedSavings)

            val goalIdMap = mutableMapOf<Long, Long>()
            parsedGoalsRaw.forEach { (oldId, goal) ->
                goalIdMap[oldId] = dao.insertGoal(goal)
            }
            val mappedContributions = parsedGoalContributionsRaw.mapNotNull { gc ->
                val newGoalId = goalIdMap[gc.goalId] ?: return@mapNotNull null
                gc.copy(goalId = newGoalId)
            }
            dao.insertGoalContributions(mappedContributions)

            dao.insertLentBorrowedAll(parsedLent)
            dao.insertTasks(parsedTasks)

            val habitIdMap = mutableMapOf<Long, Long>()
            parsedHabits.forEach { (oldId, habit) ->
                habitIdMap[oldId] = dao.insertHabit(habit)
            }
            val mappedHabitLogs = parsedHabitLogs.mapNotNull { (oldHabitId, epochDay) ->
                val newId = habitIdMap[oldHabitId] ?: return@mapNotNull null
                HabitLogEntity(habitId = newId, dateEpochDay = epochDay)
            }
            dao.insertHabitLogs(mappedHabitLogs)
        }

        root.optJSONObject("settings")?.let { s ->
            settingsStore.restoreSettings(
                UserProfileSettings(
                    name = s.optString("name", "Ajay"),
                    email = s.optString("email", ""),
                    currencySymbol = s.optString("currencySymbol", "₹"),
                    activeWallet = s.optString("activeWallet", "My Money"),
                    memberSince = s.optString("memberSince", "November 2026")
                )
            )
        }

        "Restored ${parsedExpensesRaw.size} expenses, ${parsedBudgets.size} budgets, ${parsedAccounts.size} accounts, ${parsedGoalsRaw.size} goals & ${parsedHabits.size} habits"
    }
}
