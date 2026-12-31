package com.zykrave.kikaispec.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.zykrave.kikaispec.core.model.AccentPreset
import com.zykrave.kikaispec.core.model.DashboardCardType
import com.zykrave.kikaispec.core.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "kikaispec_prefs")

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val accentPreset: AccentPreset = AccentPreset.RED,
    val useDynamicAccent: Boolean = false,
    val samplingIntervalMs: Long = 1500L,
    val historyWindowSeconds: Int = 60,
    val visibleDashboardCards: List<DashboardCardType> = DashboardCardType.entries,
    val dashboardCardOrder: List<DashboardCardType> = DashboardCardType.entries,
    val backgroundRecordHistory: Boolean = true,
    val backgroundIntervalMs: Long = 5000L,
    val shizukuEnabled: Boolean = false
)

class PreferencesManager(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_PRESET = stringPreferencesKey("accent_preset")
        val USE_DYNAMIC_ACCENT = booleanPreferencesKey("use_dynamic_accent")
        val SAMPLING_INTERVAL_MS = longPreferencesKey("sampling_interval_ms")
        val HISTORY_WINDOW_SEC = intPreferencesKey("history_window_sec")
        val VISIBLE_CARDS = stringPreferencesKey("visible_cards")
        val CARD_ORDER = stringPreferencesKey("card_order")
        val BG_RECORD_HISTORY = booleanPreferencesKey("bg_record_history")
        val BG_INTERVAL_MS = longPreferencesKey("bg_interval_ms")
        val SHIZUKU_ENABLED = booleanPreferencesKey("shizuku_enabled")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val theme = prefs[Keys.THEME_MODE]?.let { name ->
            ThemeMode.entries.firstOrNull { it.name == name }
        } ?: ThemeMode.LIGHT

        val accent = prefs[Keys.ACCENT_PRESET]?.let { key ->
            when (key) {
                "crimson" -> AccentPreset.RED
                "cyan" -> AccentPreset.TEAL
                "emerald" -> AccentPreset.GREEN
                else -> AccentPreset.entries.firstOrNull { it.key == key }
            }
        } ?: AccentPreset.RED

        val interval = (prefs[Keys.SAMPLING_INTERVAL_MS] ?: 1500L).coerceIn(500L, 10_000L)
        val window = (prefs[Keys.HISTORY_WINDOW_SEC] ?: 60).coerceIn(30, 300)

        val defaultOrder = DashboardCardType.entries
        val order = prefs[Keys.CARD_ORDER]?.split(",")?.mapNotNull { key ->
            DashboardCardType.entries.firstOrNull { it.key == key }
        }?.distinct()?.let { parsed ->
            parsed + defaultOrder.filterNot { it in parsed }
        } ?: defaultOrder

        val visible = prefs[Keys.VISIBLE_CARDS]?.split(",")?.mapNotNull { key ->
            DashboardCardType.entries.firstOrNull { it.key == key }
        }?.distinct() ?: defaultOrder

        UserPreferences(
            themeMode = theme,
            accentPreset = accent,
            useDynamicAccent = prefs[Keys.USE_DYNAMIC_ACCENT] ?: false,
            samplingIntervalMs = interval,
            historyWindowSeconds = window,
            visibleDashboardCards = visible,
            dashboardCardOrder = order,
            backgroundRecordHistory = prefs[Keys.BG_RECORD_HISTORY] ?: true,
            backgroundIntervalMs = (prefs[Keys.BG_INTERVAL_MS] ?: 5000L).coerceIn(2000L, 60_000L),
            shizukuEnabled = prefs[Keys.SHIZUKU_ENABLED] ?: false
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAccentPreset(preset: AccentPreset) {
        context.dataStore.edit { it[Keys.ACCENT_PRESET] = preset.key }
    }

    suspend fun setUseDynamicAccent(enabled: Boolean) {
        context.dataStore.edit { it[Keys.USE_DYNAMIC_ACCENT] = enabled }
    }

    suspend fun setSamplingIntervalMs(intervalMs: Long) {
        context.dataStore.edit { it[Keys.SAMPLING_INTERVAL_MS] = intervalMs.coerceIn(500L, 10_000L) }
    }

    suspend fun setHistoryWindowSeconds(seconds: Int) {
        context.dataStore.edit { it[Keys.HISTORY_WINDOW_SEC] = seconds.coerceIn(30, 300) }
    }

    suspend fun toggleCardVisibility(card: DashboardCardType) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.VISIBLE_CARDS]?.split(",")?.mapNotNull { k ->
                DashboardCardType.entries.firstOrNull { it.key == k }
            }?.toMutableList() ?: DashboardCardType.entries.toMutableList()
            if (card in current) {
                if (current.size > 1) current.remove(card)
            } else {
                current.add(card)
            }
            prefs[Keys.VISIBLE_CARDS] = current.joinToString(",") { it.key }
        }
    }

    suspend fun moveCard(card: DashboardCardType, delta: Int) {
        context.dataStore.edit { prefs ->
            val defaultOrder = DashboardCardType.entries
            val current = prefs[Keys.CARD_ORDER]?.split(",")?.mapNotNull { k ->
                DashboardCardType.entries.firstOrNull { it.key == k }
            }?.distinct()?.toMutableList() ?: defaultOrder.toMutableList()
            defaultOrder.filterNot { it in current }.forEach { current.add(it) }

            val idx = current.indexOf(card)
            val newIdx = (idx + delta).coerceIn(0, current.lastIndex)
            if (idx >= 0 && idx != newIdx) {
                current.removeAt(idx)
                current.add(newIdx, card)
                prefs[Keys.CARD_ORDER] = current.joinToString(",") { it.key }
            }
        }
    }

    suspend fun setBackgroundRecordHistory(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BG_RECORD_HISTORY] = enabled }
    }

    suspend fun setBackgroundIntervalMs(intervalMs: Long) {
        context.dataStore.edit { it[Keys.BG_INTERVAL_MS] = intervalMs.coerceIn(2000L, 60_000L) }
    }

    suspend fun setShizukuEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHIZUKU_ENABLED] = enabled }
    }
}
