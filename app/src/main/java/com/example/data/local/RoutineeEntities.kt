package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val categoryName: String,
    val categoryEmoji: String,
    val dateEpochDay: Long,
    val paymentMethod: String = "",
    val note: String = "",
    val wallet: String = "My Money",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "categories",
    indices = [Index(value = ["name"], unique = true)]
)
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val emoji: String,
    val tintHex: Long,
    val isCustom: Boolean = false
)

@Entity(
    tableName = "budgets",
    indices = [Index(value = ["categoryName"], unique = true)]
)
data class BudgetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val categoryName: String,
    val categoryEmoji: String,
    val monthlyLimit: Double
)

@Entity(tableName = "incomes")
data class IncomeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String, // "MONTHLY" or "ONE_TIME"
    val amount: Double,
    val payDay: Int = 1, // 1..31
    val startFrom: String = "THIS_MONTH", // "THIS_MONTH" or "NEXT_PAYDAY"
    val isActive: Boolean = true,
    val dateEpochDay: Long,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "savings")
data class SavingsEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val type: String = "MANUAL", // "AUTO" or "MANUAL"
    val dateEpochDay: Long,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "lent_borrowed")
data class LentBorrowedEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // "LENT" or "BORROWED"
    val amount: Double,
    val paidAmount: Double = 0.0,
    val personName: String,
    val dateEpochDay: Long,
    val paybackEpochDay: Long? = null,
    val note: String = "",
    val isSettled: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val emoji: String = "🔥",
    val accentHex: Long = 0xFF0D7C66,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "habit_logs",
    indices = [Index(value = ["habitId", "dateEpochDay"], unique = true)]
)
data class HabitLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val habitId: Long,
    val dateEpochDay: Long
)

object DefaultCategories {
    val presets: List<CategoryEntity> = listOf(
        CategoryEntity(name = "Food", emoji = "🍴", tintHex = 0xFFE7F3EE),
        CategoryEntity(name = "Groceries", emoji = "🛒", tintHex = 0xFFE8F5E9),
        CategoryEntity(name = "Shopping", emoji = "🛍️", tintHex = 0xFFEBF2FE),
        CategoryEntity(name = "Transport", emoji = "🚌", tintHex = 0xFFE5F4FA),
        CategoryEntity(name = "Bills", emoji = "⚡", tintHex = 0xFFF1EBFE),
        CategoryEntity(name = "Entertainment", emoji = "🎬", tintHex = 0xFFFDEBF3),
        CategoryEntity(name = "Healthcare", emoji = "🏥", tintHex = 0xFFFEECEC),
        CategoryEntity(name = "Fuel", emoji = "⛽", tintHex = 0xFFFEF1E6),
        CategoryEntity(name = "More", emoji = "⋯", tintHex = 0xFFF1F3F5)
    )

    val quickSetupDefaults: List<Pair<String, String>> = listOf(
        "Food" to "🍴",
        "Groceries" to "🛒",
        "Shopping" to "🛍️",
        "Travel" to "✈️",
        "Bills" to "⚡",
        "Rent" to "🏠"
    )

    fun emojiFor(name: String): String {
        return presets.firstOrNull { it.name.equals(name, ignoreCase = true) }?.emoji
            ?: quickSetupDefaults.firstOrNull { it.first.equals(name, ignoreCase = true) }?.second
            ?: "🏷️"
    }
}
