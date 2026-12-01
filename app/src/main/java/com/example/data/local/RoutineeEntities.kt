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
    val createdAt: Long = System.currentTimeMillis(),
    val accountId: Long? = null,
    val accountName: String = ""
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
    val createdAt: Long = System.currentTimeMillis(),
    val autoSavePercent: Double = 0.0,
    val lastProcessedYearMonth: Int = 0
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
    val createdAt: Long = System.currentTimeMillis(),
    val priority: String = "Medium", // "Low", "Medium", "High"
    val dueDateEpochDay: Long? = null,
    val category: String = ""
)

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val emoji: String = "🔥",
    val accentHex: Long = 0xFF0D7C66,
    val createdAt: Long = System.currentTimeMillis(),
    val category: String = "General"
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

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String, // "BANK", "CREDIT_CARD", "CARD", "UPI", "CASH", "WALLET"
    val lastFour: String = "",
    val openingBalance: Double = 0.0,
    val accentHex: Long = 0xFF0E7361,
    val createdAt: Long = System.currentTimeMillis(),
    val creditLimit: Double = 0.0,
    val dueDayOfMonth: Int = 5,
    val statementDayOfMonth: Int? = null
)

@Entity(
    tableName = "account_transfers",
    indices = [
        Index(value = ["fromAccountId"]),
        Index(value = ["toAccountId"])
    ]
)
data class AccountTransferEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // "CARD_BILL", "BANK_TRANSFER", "ATM_CASH"
    val fromAccountId: Long,
    val fromAccountName: String,
    val toAccountId: Long,
    val toAccountName: String,
    val amount: Double,
    val dateEpochDay: Long,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val targetAmount: Double,
    val savedAmount: Double = 0.0,
    val targetDateEpochDay: Long? = null,
    val emoji: String = "🎯",
    val accentHex: Long = 0xFF6C3FC5,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "goal_contributions",
    indices = [Index(value = ["goalId"])]
)
data class GoalContributionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val goalId: Long,
    val amount: Double,
    val dateEpochDay: Long,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "income_logs",
    indices = [Index(value = ["incomeId", "yearMonth"], unique = true)]
)
data class IncomeLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val incomeId: Long,
    val incomeName: String,
    val amount: Double,
    val autoSavedAmount: Double = 0.0,
    val yearMonth: Int,
    val payDateEpochDay: Long,
    val createdAt: Long = System.currentTimeMillis()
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

    val extendedPresets: List<CategoryEntity> = listOf(
        CategoryEntity(name = "Rent", emoji = "🏠", tintHex = 0xFFEEF1FF),
        CategoryEntity(name = "Travel", emoji = "✈️", tintHex = 0xFFFEF6E4),
        CategoryEntity(name = "Clothing", emoji = "👕", tintHex = 0xFFFCEBF3),
        CategoryEntity(name = "Education", emoji = "🎓", tintHex = 0xFFE6F6FA),
        CategoryEntity(name = "Subscriptions", emoji = "📱", tintHex = 0xFFF1F3F5),
        CategoryEntity(name = "Family", emoji = "👨‍👩‍👧", tintHex = 0xFFFEF3E6),
        CategoryEntity(name = "Others", emoji = "⋯", tintHex = 0xFFF2F4F7)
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
            ?: extendedPresets.firstOrNull { it.name.equals(name, ignoreCase = true) }?.emoji
            ?: quickSetupDefaults.firstOrNull { it.first.equals(name, ignoreCase = true) }?.second
            ?: "🏷️"
    }
}
