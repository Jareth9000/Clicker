package com.example.myapplication


import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map




val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_data")




class DataStoreManager (private val context: Context) {
    private val cpsKey = doublePreferencesKey("counter_value")




    fun cpsValue(): Flow<Double> {
        return context.dataStore.data.map { preferences ->
            preferences[cpsKey] ?: 0.0
        }
    }




    suspend fun updateMaxCps(updated: Double) {
        context.dataStore.edit { preferences ->
            preferences[cpsKey] = updated
        }
    }
}
