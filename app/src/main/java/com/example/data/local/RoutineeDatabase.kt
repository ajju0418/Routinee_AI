package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ExpenseEntity::class,
        CategoryEntity::class,
        BudgetEntity::class,
        IncomeEntity::class,
        SavingsEntity::class,
        LentBorrowedEntity::class,
        TaskEntity::class,
        HabitEntity::class,
        HabitLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class RoutineeDatabase : RoomDatabase() {
    abstract fun dao(): RoutineeDao

    companion object {
        @Volatile
        private var INSTANCE: RoutineeDatabase? = null

        fun getInstance(context: Context): RoutineeDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RoutineeDatabase::class.java,
                    "routinee_offline.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
