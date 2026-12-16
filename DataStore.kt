package com.example.myapplication

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_data")

class DataStoreManager (private val context: Context) {
    private val timeKey = intPreferencesKey("time_value")
    private val clicksKey = intPreferencesKey("clicks_value")
    private val moneyKey = doublePreferencesKey("money_value")
    private val cpsKey = doublePreferencesKey("cps_value")
    private val maxCpsKey = doublePreferencesKey("max_cps_value")

    fun timeValue(): Flow<Int> {
        return context.dataStore.data.map { preferences ->
            preferences[timeKey] ?: 0
        }
    }

    suspend fun updateTime(updated: Int) {
        context.dataStore.edit { preferences ->
            preferences[timeKey] = updated
        }
    }

    fun clicksValue(): Flow<Int> {
        return context.dataStore.data.map { preferences ->
            preferences[clicksKey] ?: 0
        }
    }

    suspend fun updateClicks(updated: Int) {
        context.dataStore.edit { preferences ->
            preferences[clicksKey] = updated
        }
    }

    fun moneyValue(): Flow<Double> {
        return context.dataStore.data.map { preferences ->
            preferences[moneyKey] ?: 0.0
        }
    }

    suspend fun updateMoney(updated: Double) {
        context.dataStore.edit { preferences ->
            preferences[moneyKey] = updated
        }
    }

    fun cpsValue(): Flow<Double> {
        return context.dataStore.data.map { preferences ->
            preferences[cpsKey] ?: 0.0
        }
    }

    suspend fun updateCps(updated: Double) {
        context.dataStore.edit { preferences ->
            preferences[cpsKey] = updated
        }
    }
    fun maxCpsValue(): Flow<Double> {
        return context.dataStore.data.map { preferences ->
            preferences[maxCpsKey] ?: 0.0
        }
    }

    suspend fun updateMaxCps(updated: Double) {
        context.dataStore.edit { preferences ->
            preferences[maxCpsKey] = updated
        }
    }
}
