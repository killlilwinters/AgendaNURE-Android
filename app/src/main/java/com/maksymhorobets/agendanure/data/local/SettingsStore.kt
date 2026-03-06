package com.maksymhorobets.agendanure.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.maksymhorobets.agendanure.domain.model.Group
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsStore(private val context: Context, private val json: Json) {

    companion object {
        val LAUNCH_TIMES = intPreferencesKey("launchTimes")
        val SAVED_GROUPS = stringPreferencesKey("savedGroups")
    }

    val launchTimesFlow: Flow<Int> = context.dataStore.data
        .map { preferences ->
            preferences[LAUNCH_TIMES] ?: 0
        }

    suspend fun incrementLaunchTimes() {
        context.dataStore.edit { preferences ->
            val current = preferences[LAUNCH_TIMES] ?: 0
            preferences[LAUNCH_TIMES] = current + 1
        }
    }
    
    suspend fun resetLaunchTimes() {
         context.dataStore.edit { preferences ->
            preferences[LAUNCH_TIMES] = 0
        }
    }

    val savedGroupsFlow: Flow<List<Group>> = context.dataStore.data
        .map { preferences ->
            val jsonString = preferences[SAVED_GROUPS] ?: "[]"
            try {
                json.decodeFromString<List<Group>>(jsonString)
            } catch (e: Exception) {
                emptyList()
            }
        }

    suspend fun updateSavedGroups(groups: List<Group>) {
        context.dataStore.edit { preferences ->
            val jsonString = json.encodeToString(groups)
            preferences[SAVED_GROUPS] = jsonString
        }
    }
}
