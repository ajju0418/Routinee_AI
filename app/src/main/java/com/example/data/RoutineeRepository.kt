package com.example.data

import androidx.room.withTransaction
import com.example.data.local.BudgetEntity
import com.example.data.local.CategoryEntity
import com.example.data.local.DefaultCategories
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
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

class RoutineeRepository(
    private val db: RoutineeDatabase,
    private val settingsStore: UserSettingsStore
) {
    private val dao = db.dao()

    val expenses: Flow<List<ExpenseEntity>> = dao.observeExpenses()
    val categories: Flow<List<CategoryEntity>> = dao.observeCategories()
    val budgets: Flow<List<BudgetEntity>> = dao.observeBudgets()
    val incomes: Flow<List<IncomeEntity>> = dao.observeIncomes()
    val savings: Flow<List<SavingsEntity>> = dao.observeSavings()
    val lentBorrowed: Flow<List<LentBorrowedEntity>> = dao.observeLentBorrowed()
    val tasks: Flow<List<TaskEntity>> = dao.observeTasks()
    val habits: Flow<List<HabitEntity>> = dao.observeHabits()
    val habitLogs: Flow<List<HabitLogEntity>> = dao.observeHabitLogs()
    val userSettings: Flow<UserProfileSettings> = settingsStore.settingsFlow

    suspend fun ensureDefaultCategories() {
        if (dao.countCategories() == 0) {
            dao.insertCategories(DefaultCategories.presets)
        }
    }

    // Expenses & Categories
    suspend fun addExpense(expense: ExpenseEntity) = dao.insertExpense(expense)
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

    // Incomes
    suspend fun addIncome(income: IncomeEntity) = dao.insertIncome(income)
    suspend fun toggleIncomeActive(income: IncomeEntity) =
        dao.updateIncome(income.copy(isActive = !income.isActive))
    suspend fun deleteIncome(id: Long) = dao.deleteIncome(id)

    // Savings
    suspend fun addSaving(saving: SavingsEntity) = dao.insertSaving(saving)
    suspend fun deleteSaving(id: Long) = dao.deleteSaving(id)

    // Lent & Borrowed
    suspend fun addLentBorrowed(record: LentBorrowedEntity) = dao.insertLentBorrowed(record)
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
    suspend fun addTask(title: String, description: String) {
        dao.insertTask(TaskEntity(title = title.trim(), description = description.trim()))
    }
    suspend fun toggleTask(task: TaskEntity) =
        dao.updateTask(task.copy(isCompleted = !task.isCompleted))
    suspend fun deleteTask(id: Long) = dao.deleteTask(id)

    // Habits
    suspend fun addHabit(title: String, emoji: String, accentHex: Long) {
        dao.insertHabit(HabitEntity(title = title.trim(), emoji = emoji, accentHex = accentHex))
    }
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
            dao.clearSavings()
            dao.clearLentBorrowed()
            dao.clearTasks()
            dao.clearHabitLogs()
            dao.clearHabits()
            dao.clearCategories()
            dao.insertCategories(DefaultCategories.presets)
        }
    }

    // Portable JSON Backup Export
    suspend fun exportBackupJson(): String {
        val settings = settingsStore.getSnapshot()
        val root = JSONObject().apply {
            put("app", "Routinee")
            put("version", 1)
            put("exportedAt", System.currentTimeMillis())
            put("settings", JSONObject().apply {
                put("name", settings.name)
                put("email", settings.email)
                put("currencySymbol", settings.currencySymbol)
                put("activeWallet", settings.activeWallet)
                put("memberSince", settings.memberSince)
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
                        put("name", i.name)
                        put("type", i.type)
                        put("amount", i.amount)
                        put("payDay", i.payDay)
                        put("startFrom", i.startFrom)
                        put("isActive", i.isActive)
                        put("dateEpochDay", i.dateEpochDay)
                        put("createdAt", i.createdAt)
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

    // Portable JSON Backup Restore
    suspend fun importBackupJson(rawJson: String): Result<String> = runCatching {
        val root = JSONObject(rawJson)
        if (root.optString("app") != "Routinee") {
            error("Not a valid Routinee backup file")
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

        val parsedExpenses = mutableListOf<ExpenseEntity>()
        root.optJSONArray("expenses")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                parsedExpenses += ExpenseEntity(
                    amount = o.getDouble("amount"),
                    categoryName = o.getString("categoryName"),
                    categoryEmoji = o.optString("categoryEmoji", "🏷️"),
                    dateEpochDay = o.getLong("dateEpochDay"),
                    paymentMethod = o.optString("paymentMethod", ""),
                    note = o.optString("note", ""),
                    wallet = o.optString("wallet", "My Money"),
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

        val parsedIncomes = mutableListOf<IncomeEntity>()
        root.optJSONArray("incomes")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                parsedIncomes += IncomeEntity(
                    name = o.getString("name"),
                    type = o.optString("type", "MONTHLY"),
                    amount = o.getDouble("amount"),
                    payDay = o.optInt("payDay", 1),
                    startFrom = o.optString("startFrom", "THIS_MONTH"),
                    isActive = o.optBoolean("isActive", true),
                    dateEpochDay = o.optLong("dateEpochDay", 0L),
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
                    paybackEpochDay = if (o.has("paybackEpochDay")) o.getLong("paybackEpochDay") else null,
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
            dao.clearIncomes()
            dao.clearSavings()
            dao.clearLentBorrowed()
            dao.clearTasks()
            dao.clearHabitLogs()
            dao.clearHabits()
            dao.clearCategories()

            dao.insertCategories(if (parsedCategories.isEmpty()) DefaultCategories.presets else parsedCategories)
            dao.insertExpenses(parsedExpenses)
            dao.upsertBudgets(parsedBudgets)
            dao.insertIncomes(parsedIncomes)
            dao.insertSavings(parsedSavings)
            dao.insertLentBorrowedAll(parsedLent)
            dao.insertTasks(parsedTasks)

            val idMap = mutableMapOf<Long, Long>()
            parsedHabits.forEach { (oldId, habit) ->
                val newId = dao.insertHabit(habit)
                idMap[oldId] = newId
            }
            val mappedLogs = parsedHabitLogs.mapNotNull { (oldHabitId, epochDay) ->
                val newId = idMap[oldHabitId] ?: return@mapNotNull null
                HabitLogEntity(habitId = newId, dateEpochDay = epochDay)
            }
            dao.insertHabitLogs(mappedLogs)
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

        "Restored ${parsedExpenses.size} expenses, ${parsedBudgets.size} budgets, ${parsedTasks.size} tasks & ${parsedHabits.size} habits"
    }
}
