package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.util.DateUtil
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.routineeDataStore by preferencesDataStore(name = "routinee_settings")

data class UserProfileSettings(
    val name: String = "Ajay",
    val email: String = "ajaybalu9481@gmail.com",
    val currencySymbol: String = "₹",
    val activeWallet: String = "My Money",
    val memberSince: String = DateUtil.currentMonthYearLabel()
) {
    val initials: String
        get() {
            val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            return when {
                parts.isEmpty() -> "AA"
                parts.size == 1 -> parts[0].take(2).uppercase()
                else -> "${parts.first().first()}${parts.last().first()}".uppercase()
            }
        }
}

class UserSettingsStore(private val context: Context) {
    private object Keys {
        val NAME = stringPreferencesKey("user_name")
        val EMAIL = stringPreferencesKey("user_email")
        val CURRENCY = stringPreferencesKey("currency_symbol")
        val WALLET = stringPreferencesKey("active_wallet")
        val MEMBER_SINCE = stringPreferencesKey("member_since")
    }

    val settingsFlow: Flow<UserProfileSettings> = context.routineeDataStore.data.map { prefs ->
        UserProfileSettings(
            name = prefs[Keys.NAME] ?: "Ajay",
            email = prefs[Keys.EMAIL] ?: "ajaybalu9481@gmail.com",
            currencySymbol = prefs[Keys.CURRENCY] ?: "₹",
            activeWallet = prefs[Keys.WALLET] ?: "My Money",
            memberSince = prefs[Keys.MEMBER_SINCE] ?: DateUtil.currentMonthYearLabel()
        )
    }

    suspend fun getSnapshot(): UserProfileSettings = settingsFlow.first()

    suspend fun updateProfile(name: String, email: String) {
        context.routineeDataStore.edit { prefs ->
            prefs[Keys.NAME] = name.trim().ifEmpty { "Ajay" }
            prefs[Keys.EMAIL] = email.trim()
            if (prefs[Keys.MEMBER_SINCE] == null) {
                prefs[Keys.MEMBER_SINCE] = DateUtil.currentMonthYearLabel()
            }
        }
    }

    suspend fun updateCurrency(symbol: String) {
        context.routineeDataStore.edit { prefs ->
            prefs[Keys.CURRENCY] = symbol
        }
    }

    suspend fun updateWallet(wallet: String) {
        context.routineeDataStore.edit { prefs ->
            prefs[Keys.WALLET] = wallet
        }
    }

    suspend fun restoreSettings(settings: UserProfileSettings) {
        context.routineeDataStore.edit { prefs ->
            prefs[Keys.NAME] = settings.name
            prefs[Keys.EMAIL] = settings.email
            prefs[Keys.CURRENCY] = settings.currencySymbol
            prefs[Keys.WALLET] = settings.activeWallet
            prefs[Keys.MEMBER_SINCE] = settings.memberSince
        }
    }
}
