package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.RoutineeRepository
import com.example.data.local.AccountEntity
import com.example.data.local.ExpenseEntity
import com.example.data.local.GoalEntity
import com.example.data.local.HabitEntity
import com.example.data.local.HabitLogEntity
import com.example.data.local.IncomeEntity
import com.example.data.local.RoutineeDatabase
import com.example.data.preferences.UserSettingsStore
import com.example.ui.RoutineeViewModel
import com.example.util.DateUtil
import java.io.File
import java.util.Calendar
import kotlinx.coroutines.test.runTest
import org.json.JSONArray
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PockeeFeatureTests {

    private lateinit var context: Context
    private lateinit var db: RoutineeDatabase
    private lateinit var repository: RoutineeRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, RoutineeDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = RoutineeRepository(db, UserSettingsStore(context))
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun `migration 1 to 2 preserves v1 rows and creates v2 tables`() = runTest {
        val dbFile = File(context.cacheDir, "migration_test_${System.nanoTime()}.db")
        dbFile.delete()
        val sqlite = SQLiteDatabase.openOrCreateDatabase(dbFile, null)
        try {
            sqlite.execSQL(
                """
                CREATE TABLE expenses (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    amount REAL NOT NULL,
                    categoryName TEXT NOT NULL,
                    categoryEmoji TEXT NOT NULL,
                    dateEpochDay INTEGER NOT NULL,
                    paymentMethod TEXT NOT NULL,
                    note TEXT NOT NULL,
                    wallet TEXT NOT NULL,
                    createdAt INTEGER NOT NULL
                )
                """.trimIndent()
            )
            sqlite.execSQL("CREATE TABLE categories (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, emoji TEXT NOT NULL, tintHex INTEGER NOT NULL, isCustom INTEGER NOT NULL)")
            sqlite.execSQL("CREATE UNIQUE INDEX index_categories_name ON categories(name)")
            sqlite.execSQL("CREATE TABLE budgets (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, categoryName TEXT NOT NULL, categoryEmoji TEXT NOT NULL, monthlyLimit REAL NOT NULL)")
            sqlite.execSQL("CREATE UNIQUE INDEX index_budgets_categoryName ON budgets(categoryName)")
            sqlite.execSQL("CREATE TABLE incomes (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, type TEXT NOT NULL, amount REAL NOT NULL, payDay INTEGER NOT NULL, startFrom TEXT NOT NULL, isActive INTEGER NOT NULL, dateEpochDay INTEGER NOT NULL, createdAt INTEGER NOT NULL)")
            sqlite.execSQL("CREATE TABLE savings (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, amount REAL NOT NULL, type TEXT NOT NULL, dateEpochDay INTEGER NOT NULL, note TEXT NOT NULL, createdAt INTEGER NOT NULL)")
            sqlite.execSQL("CREATE TABLE lent_borrowed (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, type TEXT NOT NULL, amount REAL NOT NULL, paidAmount REAL NOT NULL, personName TEXT NOT NULL, dateEpochDay INTEGER NOT NULL, paybackEpochDay INTEGER, note TEXT NOT NULL, isSettled INTEGER NOT NULL, createdAt INTEGER NOT NULL)")
            sqlite.execSQL("CREATE TABLE tasks (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, title TEXT NOT NULL, description TEXT NOT NULL, isCompleted INTEGER NOT NULL, createdAt INTEGER NOT NULL)")
            sqlite.execSQL("CREATE TABLE habits (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, title TEXT NOT NULL, emoji TEXT NOT NULL, accentHex INTEGER NOT NULL, createdAt INTEGER NOT NULL)")
            sqlite.execSQL("CREATE TABLE habit_logs (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, habitId INTEGER NOT NULL, dateEpochDay INTEGER NOT NULL)")
            sqlite.execSQL("CREATE UNIQUE INDEX index_habit_logs_habitId_dateEpochDay ON habit_logs(habitId, dateEpochDay)")

            sqlite.execSQL(
                "INSERT INTO expenses (amount, categoryName, categoryEmoji, dateEpochDay, paymentMethod, note, wallet, createdAt) VALUES (250.0, 'Food', '🍴', 20000, 'UPI', 'Lunch', 'My Money', 1000)"
            )
            sqlite.execSQL(
                "INSERT INTO tasks (title, description, isCompleted, createdAt) VALUES ('Pay bill', '', 0, 1000)"
            )
            sqlite.execSQL("PRAGMA user_version = 1")
        } finally {
            sqlite.close()
        }

        val migratedDb = Room.databaseBuilder(context, RoutineeDatabase::class.java, dbFile.absolutePath)
            .addMigrations(RoutineeDatabase.MIGRATION_1_2)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = migratedDb.dao()
            val expenses = dao.getExpensesSnapshot()
            assertEquals(1, expenses.size)
            assertEquals("Lunch", expenses.first().note)
            assertEquals("", expenses.first().accountName)

            val tasks = dao.getTasksSnapshot()
            assertEquals(1, tasks.size)
            assertEquals("Medium", tasks.first().priority)

            // Verify new v2 tables accept inserts cleanly
            val accId = dao.insertAccount(AccountEntity(name = "HDFC Bank", type = "BANK", lastFour = "1234", openingBalance = 10000.0))
            val goalId = dao.insertGoal(GoalEntity(title = "Trip", targetAmount = 50000.0))
            assertTrue(accId > 0)
            assertTrue(goalId > 0)
        } finally {
            migratedDb.close()
            dbFile.delete()
        }
    }

    @Test
    fun `processDuePaydays clamps payday in shorter month and is idempotent`() = runTest {
        val feb1 = DateUtil.epochDayOf(2026, Calendar.FEBRUARY, 1)
        val feb28 = DateUtil.epochDayOf(2026, Calendar.FEBRUARY, 28)

        repository.addIncome(
            IncomeEntity(
                name = "Tech Salary",
                type = "MONTHLY",
                amount = 50000.0,
                payDay = 31, // Clamps to 28 in Feb 2026
                startFrom = "THIS_MONTH",
                isActive = true,
                dateEpochDay = feb1,
                autoSavePercent = 20.0
            )
        )

        val firstRun = repository.processDuePaydays(feb28)
        val secondRun = repository.processDuePaydays(feb28)

        assertEquals(1, firstRun)
        assertEquals(0, secondRun)

        val logs = db.dao().getIncomeLogsSnapshot()
        assertEquals(1, logs.size)
        assertEquals(50000.0, logs.first().amount, 0.01)
        assertEquals(10000.0, logs.first().autoSavedAmount, 0.01)
        assertEquals(feb28, logs.first().payDateEpochDay)

        val savings = db.dao().getSavingsSnapshot()
        assertEquals(1, savings.size)
        assertEquals("AUTO", savings.first().type)
        assertEquals(10000.0, savings.first().amount, 0.01)
    }

    @Test
    fun `goal contribution updates progress auto-completes and records savings`() = runTest {
        val goalId = repository.addGoal(
            GoalEntity(
                title = "Emergency Fund",
                targetAmount = 10000.0,
                savedAmount = 6000.0
            )
        )
        val goal = db.dao().getGoalsSnapshot().first { it.id == goalId }

        repository.addGoalContribution(
            goal = goal,
            amount = 4000.0,
            dateEpochDay = DateUtil.todayEpochDay(),
            note = "Bonus",
            alsoRecordSavings = true
        )

        val updated = db.dao().getGoalsSnapshot().first { it.id == goalId }
        assertEquals(10000.0, updated.savedAmount, 0.01)
        assertTrue(updated.isCompleted)

        val contributions = db.dao().getGoalContributionsSnapshot()
        assertEquals(1, contributions.size)
        assertEquals(4000.0, contributions.first().amount, 0.01)

        val savings = db.dao().getSavingsSnapshot()
        assertEquals(1, savings.size)
        assertEquals(4000.0, savings.first().amount, 0.01)
        assertTrue(savings.first().note.contains("Emergency Fund"))
    }

    @Test
    fun `habit calendar backfill recalculates streaks accurately`() {
        val today = DateUtil.todayEpochDay()
        val habit = HabitEntity(id = 7L, title = "Read 20m", category = "Learning")
        val logs = listOf(
            HabitLogEntity(habitId = 7L, dateEpochDay = today),
            HabitLogEntity(habitId = 7L, dateEpochDay = today - 1),
            HabitLogEntity(habitId = 7L, dateEpochDay = today - 2),
            // Gap on today - 3, plus a 4-day historical run earlier
            HabitLogEntity(habitId = 7L, dateEpochDay = today - 5),
            HabitLogEntity(habitId = 7L, dateEpochDay = today - 6),
            HabitLogEntity(habitId = 7L, dateEpochDay = today - 7),
            HabitLogEntity(habitId = 7L, dateEpochDay = today - 8)
        )

        val stats = RoutineeViewModel.computeHabitStats(listOf(habit), logs, todayEpochDay = today).first()
        assertTrue(stats.completedToday)
        assertEquals(3, stats.currentStreak)
        assertEquals(4, stats.bestStreak)

        // Filling the gap day (today - 3) and (today - 4) merges the two streaks into 9 days!
        val backfilledLogs = logs + listOf(
            HabitLogEntity(habitId = 7L, dateEpochDay = today - 3),
            HabitLogEntity(habitId = 7L, dateEpochDay = today - 4)
        )
        val mergedStats = RoutineeViewModel.computeHabitStats(listOf(habit), backfilledLogs, todayEpochDay = today).first()
        assertEquals(9, mergedStats.currentStreak)
        assertEquals(9, mergedStats.bestStreak)
    }

    @Test
    fun `csv export escapes commas quotes and restores legacy routinee and v2 pockee backups`() = runTest {
        val today = DateUtil.todayEpochDay()
        val accountId = repository.addAccount(AccountEntity(name = "Coral Card", type = "CARD", lastFour = "4321"))
        repository.addExpense(
            ExpenseEntity(
                amount = 450.5,
                categoryName = "Food",
                categoryEmoji = "🍴",
                dateEpochDay = today,
                paymentMethod = "Card",
                note = "Dinner, \"special\"",
                wallet = "My Money",
                accountId = accountId,
                accountName = "Coral Card"
            )
        )

        val csv = repository.exportExpensesCsv(db.dao().getExpensesSnapshot(), "₹")
        assertTrue(csv.contains("Date,Category,Amount,Currency,PaymentMethod,Account,Wallet,Note"))
        assertTrue(csv.contains("\"Dinner, \"\"special\"\"\""))
        assertTrue(csv.contains("Coral Card"))

        val v2Json = repository.exportBackupJson()
        val parsedRoot = JSONObject(v2Json)
        assertEquals("pockee", parsedRoot.getString("app"))
        assertEquals(2, parsedRoot.getInt("version"))

        // Clear DB and restore v2 backup
        repository.clearAllUserData()
        assertTrue(db.dao().getExpensesSnapshot().isEmpty())

        val restoreV2 = repository.importBackupJson(v2Json)
        assertTrue(restoreV2.isSuccess)
        assertEquals(1, db.dao().getExpensesSnapshot().size)
        assertEquals(1, db.dao().getAccountsSnapshot().size)

        // Legacy v1 "Routinee" backup compatibility check
        val legacyJson = JSONObject().apply {
            put("app", "Routinee")
            put("version", 1)
            put("expenses", JSONArray().apply {
                put(JSONObject().apply {
                    put("amount", 99.0)
                    put("categoryName", "Transport")
                    put("categoryEmoji", "🚌")
                    put("dateEpochDay", today)
                    put("paymentMethod", "Cash")
                    put("note", "Metro ticket")
                })
            })
        }.toString()

        val restoreLegacy = repository.importBackupJson(legacyJson)
        assertTrue(restoreLegacy.isSuccess)
        val restoredExpenses = db.dao().getExpensesSnapshot()
        assertEquals(1, restoredExpenses.size)
        assertEquals("Metro ticket", restoredExpenses.first().note)
        assertFalse(restoredExpenses.first().accountName.isNotEmpty())
    }
}
