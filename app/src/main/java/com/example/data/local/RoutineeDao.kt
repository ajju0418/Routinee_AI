package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RoutineeDao {
    // Expenses
    @Query("SELECT * FROM expenses ORDER BY dateEpochDay DESC, createdAt DESC")
    fun observeExpenses(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses ORDER BY dateEpochDay DESC, createdAt DESC")
    suspend fun getExpensesSnapshot(): List<ExpenseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpenses(expenses: List<ExpenseEntity>)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteExpense(id: Long)

    @Query("DELETE FROM expenses")
    suspend fun clearExpenses()

    // Categories
    @Query("SELECT * FROM categories ORDER BY id ASC")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM categories ORDER BY id ASC")
    suspend fun getCategoriesSnapshot(): List<CategoryEntity>

    @Query("SELECT COUNT(*) FROM categories")
    suspend fun countCategories(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategories(categories: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: CategoryEntity): Long

    @Query("DELETE FROM categories")
    suspend fun clearCategories()

    // Budgets
    @Query("SELECT * FROM budgets ORDER BY id ASC")
    fun observeBudgets(): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budgets ORDER BY id ASC")
    suspend fun getBudgetsSnapshot(): List<BudgetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBudget(budget: BudgetEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBudgets(budgets: List<BudgetEntity>)

    @Query("DELETE FROM budgets WHERE categoryName = :categoryName")
    suspend fun deleteBudgetByCategory(categoryName: String)

    @Query("DELETE FROM budgets WHERE id = :id")
    suspend fun deleteBudget(id: Long)

    @Query("DELETE FROM budgets")
    suspend fun clearBudgets()

    // Incomes
    @Query("SELECT * FROM incomes ORDER BY createdAt DESC")
    fun observeIncomes(): Flow<List<IncomeEntity>>

    @Query("SELECT * FROM incomes ORDER BY createdAt DESC")
    suspend fun getIncomesSnapshot(): List<IncomeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIncome(income: IncomeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIncomes(incomes: List<IncomeEntity>)

    @Update
    suspend fun updateIncome(income: IncomeEntity)

    @Query("DELETE FROM incomes WHERE id = :id")
    suspend fun deleteIncome(id: Long)

    @Query("DELETE FROM incomes")
    suspend fun clearIncomes()

    // Savings
    @Query("SELECT * FROM savings ORDER BY dateEpochDay DESC, createdAt DESC")
    fun observeSavings(): Flow<List<SavingsEntity>>

    @Query("SELECT * FROM savings ORDER BY dateEpochDay DESC, createdAt DESC")
    suspend fun getSavingsSnapshot(): List<SavingsEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSaving(saving: SavingsEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavings(savings: List<SavingsEntity>)

    @Query("DELETE FROM savings WHERE id = :id")
    suspend fun deleteSaving(id: Long)

    @Query("DELETE FROM savings")
    suspend fun clearSavings()

    // Lent & Borrowed
    @Query("SELECT * FROM lent_borrowed ORDER BY isSettled ASC, dateEpochDay DESC, createdAt DESC")
    fun observeLentBorrowed(): Flow<List<LentBorrowedEntity>>

    @Query("SELECT * FROM lent_borrowed ORDER BY dateEpochDay DESC, createdAt DESC")
    suspend fun getLentBorrowedSnapshot(): List<LentBorrowedEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLentBorrowed(record: LentBorrowedEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLentBorrowedAll(records: List<LentBorrowedEntity>)

    @Update
    suspend fun updateLentBorrowed(record: LentBorrowedEntity)

    @Query("DELETE FROM lent_borrowed WHERE id = :id")
    suspend fun deleteLentBorrowed(id: Long)

    @Query("DELETE FROM lent_borrowed")
    suspend fun clearLentBorrowed()

    // Tasks
    @Query("SELECT * FROM tasks ORDER BY isCompleted ASC, createdAt DESC")
    fun observeTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks ORDER BY createdAt DESC")
    suspend fun getTasksSnapshot(): List<TaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasks(tasks: List<TaskEntity>)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun deleteTask(id: Long)

    @Query("DELETE FROM tasks")
    suspend fun clearTasks()

    // Habits & Logs
    @Query("SELECT * FROM habits ORDER BY createdAt ASC")
    fun observeHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits ORDER BY createdAt ASC")
    suspend fun getHabitsSnapshot(): List<HabitEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabit(habit: HabitEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHabits(habits: List<HabitEntity>)

    @Query("DELETE FROM habits WHERE id = :id")
    suspend fun deleteHabit(id: Long)

    @Query("DELETE FROM habit_logs WHERE habitId = :habitId")
    suspend fun deleteHabitLogsForHabit(habitId: Long)

    @Query("DELETE FROM habits")
    suspend fun clearHabits()

    @Query("SELECT * FROM habit_logs ORDER BY dateEpochDay DESC")
    fun observeHabitLogs(): Flow<List<HabitLogEntity>>

    @Query("SELECT * FROM habit_logs ORDER BY dateEpochDay DESC")
    suspend fun getHabitLogsSnapshot(): List<HabitLogEntity>

    @Query("SELECT COUNT(*) FROM habit_logs WHERE habitId = :habitId AND dateEpochDay = :epochDay")
    suspend fun isHabitLoggedOnDay(habitId: Long, epochDay: Long): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertHabitLog(log: HabitLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertHabitLogs(logs: List<HabitLogEntity>)

    @Query("DELETE FROM habit_logs WHERE habitId = :habitId AND dateEpochDay = :epochDay")
    suspend fun deleteHabitLog(habitId: Long, epochDay: Long)

    @Query("DELETE FROM habit_logs")
    suspend fun clearHabitLogs()
}
