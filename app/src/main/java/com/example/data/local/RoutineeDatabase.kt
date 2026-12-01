package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ExpenseEntity::class,
        CategoryEntity::class,
        BudgetEntity::class,
        IncomeEntity::class,
        IncomeLogEntity::class,
        SavingsEntity::class,
        LentBorrowedEntity::class,
        TaskEntity::class,
        HabitEntity::class,
        HabitLogEntity::class,
        AccountEntity::class,
        GoalEntity::class,
        GoalContributionEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class RoutineeDatabase : RoomDatabase() {
    abstract fun dao(): RoutineeDao

    companion object {
        @Volatile
        private var INSTANCE: RoutineeDatabase? = null

        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE expenses ADD COLUMN accountId INTEGER")
                db.execSQL("ALTER TABLE expenses ADD COLUMN accountName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE incomes ADD COLUMN autoSavePercent REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE incomes ADD COLUMN lastProcessedYearMonth INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE tasks ADD COLUMN priority TEXT NOT NULL DEFAULT 'Medium'")
                db.execSQL("ALTER TABLE tasks ADD COLUMN dueDateEpochDay INTEGER")
                db.execSQL("ALTER TABLE tasks ADD COLUMN category TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE habits ADD COLUMN category TEXT NOT NULL DEFAULT 'General'")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS accounts (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        type TEXT NOT NULL,
                        lastFour TEXT NOT NULL,
                        openingBalance REAL NOT NULL,
                        accentHex INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS goals (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        targetAmount REAL NOT NULL,
                        savedAmount REAL NOT NULL,
                        targetDateEpochDay INTEGER,
                        emoji TEXT NOT NULL,
                        accentHex INTEGER NOT NULL,
                        isCompleted INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS goal_contributions (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        goalId INTEGER NOT NULL,
                        amount REAL NOT NULL,
                        dateEpochDay INTEGER NOT NULL,
                        note TEXT NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS index_goal_contributions_goalId ON goal_contributions(goalId)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS income_logs (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        incomeId INTEGER NOT NULL,
                        incomeName TEXT NOT NULL,
                        amount REAL NOT NULL,
                        autoSavedAmount REAL NOT NULL,
                        yearMonth INTEGER NOT NULL,
                        payDateEpochDay INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_income_logs_incomeId_yearMonth ON income_logs(incomeId, yearMonth)")
            }
        }

        fun getInstance(context: Context): RoutineeDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RoutineeDatabase::class.java,
                    "routinee_offline.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
