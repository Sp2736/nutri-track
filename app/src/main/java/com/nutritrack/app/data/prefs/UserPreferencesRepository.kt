package com.nutritrack.app.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.nutritrack.app.domain.model.HeightUnit
import com.nutritrack.app.domain.model.ThemeMode
import com.nutritrack.app.domain.model.VolumeUnit
import com.nutritrack.app.domain.model.WeightUnit
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "nutritrack_prefs")

data class AppPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val weightUnit: WeightUnit = WeightUnit.KG,
    val heightUnit: HeightUnit = HeightUnit.CM,
    val volumeUnit: VolumeUnit = VolumeUnit.ML,
    val lastHealthConnectSyncMs: Long = 0L
)

@Singleton
class UserPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val THEME = stringPreferencesKey("theme_mode")
        val WEIGHT_UNIT = stringPreferencesKey("weight_unit")
        val HEIGHT_UNIT = stringPreferencesKey("height_unit")
        val VOLUME_UNIT = stringPreferencesKey("volume_unit")
        val LAST_HC_SYNC = longPreferencesKey("last_hc_sync_ms")
    }

    val preferences: Flow<AppPreferences> = context.dataStore.data.map { prefs ->
        AppPreferences(
            themeMode = runCatching { ThemeMode.valueOf(prefs[Keys.THEME] ?: "") }.getOrDefault(ThemeMode.SYSTEM),
            weightUnit = runCatching { WeightUnit.valueOf(prefs[Keys.WEIGHT_UNIT] ?: "") }.getOrDefault(WeightUnit.KG),
            heightUnit = runCatching { HeightUnit.valueOf(prefs[Keys.HEIGHT_UNIT] ?: "") }.getOrDefault(HeightUnit.CM),
            volumeUnit = runCatching { VolumeUnit.valueOf(prefs[Keys.VOLUME_UNIT] ?: "") }.getOrDefault(VolumeUnit.ML),
            lastHealthConnectSyncMs = prefs[Keys.LAST_HC_SYNC] ?: 0L
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME] = mode.name }
    }

    suspend fun setWeightUnit(unit: WeightUnit) {
        context.dataStore.edit { it[Keys.WEIGHT_UNIT] = unit.name }
    }

    suspend fun setHeightUnit(unit: HeightUnit) {
        context.dataStore.edit { it[Keys.HEIGHT_UNIT] = unit.name }
    }

    suspend fun setVolumeUnit(unit: VolumeUnit) {
        context.dataStore.edit { it[Keys.VOLUME_UNIT] = unit.name }
    }

    suspend fun setLastHealthSync(epochMs: Long) {
        context.dataStore.edit { it[Keys.LAST_HC_SYNC] = epochMs }
    }

    suspend fun clearAll() {
        context.dataStore.edit { it.clear() }
    }
}
