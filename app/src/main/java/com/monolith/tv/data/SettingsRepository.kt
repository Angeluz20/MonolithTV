package com.monolith.tv.data

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

interface SettingsRepository {
    val settings: Flow<LauncherSettings>
    suspend fun update(change: (LauncherSettings) -> LauncherSettings)
}

private val Context.dataStore by preferencesDataStore(name = "launcher")

class SettingsRepositoryImpl(private val context: Context) : SettingsRepository {
    override val settings: Flow<LauncherSettings> = context.dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it.toSettings() }

    override suspend fun update(change: (LauncherSettings) -> LauncherSettings) {
        context.dataStore.edit { it.write(change(it.toSettings())) }
    }

    private fun androidx.datastore.preferences.core.Preferences.toSettings() = LauncherSettings(
        gridMode = GridMode.entries.firstOrNull { it.name == this[GRID] } ?: GridMode.LARGE,
        showAppLabels = this[LABELS] ?: true,
        themePreset = ThemePreset.entries.firstOrNull { it.name == this[THEME] } ?: ThemePreset.OLED_BLACK,
        chosen = this[CHOSEN],
        order = this[ORDER]?.split(SEPARATOR).orEmpty(),
        cardStyle = CardStyle.entries.firstOrNull { it.name == this[STYLE] } ?: CardStyle.ICON,
    )

    private fun MutablePreferences.write(settings: LauncherSettings) {
        this[GRID] = settings.gridMode.name
        this[LABELS] = settings.showAppLabels
        this[THEME] = settings.themePreset.name
        this[STYLE] = settings.cardStyle.name
        if (settings.order.isNotEmpty()) this[ORDER] = settings.order.joinToString(SEPARATOR)
        settings.chosen?.let { this[CHOSEN] = it }
    }

    private companion object {
        val GRID = stringPreferencesKey("gridMode")
        val LABELS = booleanPreferencesKey("showAppLabels")
        val THEME = stringPreferencesKey("themePreset")
        val CHOSEN = stringSetPreferencesKey("chosenApps")
        val STYLE = stringPreferencesKey("cardStyle")
        val ORDER = stringPreferencesKey("appOrder")
        const val SEPARATOR = "|"
    }
}
