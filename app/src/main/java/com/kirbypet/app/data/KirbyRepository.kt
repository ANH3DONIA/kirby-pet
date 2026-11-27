package com.kirbypet.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.kirbypet.app.model.KirbySaveState
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json

private val Context.kirbyDataStore: DataStore<Preferences> by preferencesDataStore(name = "kirby_pet_prefs")

class KirbyRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val saveStateKey = stringPreferencesKey("kirby_save_state")

    suspend fun loadState(): KirbySaveState {
        val prefs = context.kirbyDataStore.data.first()
        val raw = prefs[saveStateKey] ?: return KirbySaveState()
        return runCatching {
            json.decodeFromString<KirbySaveState>(raw)
        }.getOrElse {
            KirbySaveState()
        }
    }

    suspend fun saveState(state: KirbySaveState) {
        val encoded = json.encodeToString(KirbySaveState.serializer(), state)
        context.kirbyDataStore.edit { prefs ->
            prefs[saveStateKey] = encoded
        }
    }
}
