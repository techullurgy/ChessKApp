package com.techullurgy.chesskapp.core.data.store

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

internal class DataStoreSessionStore(
    val dataStore: DataStore<Preferences>
): SessionStore {
    override val accessToken: Flow<String?> = dataStore.data
        .map { preferences ->
            preferences[ACCESS_TOKEN]
        }

    override val refreshToken: Flow<String?> = dataStore.data
        .map { preferences ->
            preferences[REFRESH_TOKEN]
        }

    override val clientId: Flow<String?> = dataStore.data
        .map { preferences ->
            preferences[CLIENT_ID]
        }

    override val isLoggedIn: Flow<Boolean> = combine(clientId, accessToken) { a, b ->
        a != null && b != null
    }

    override suspend fun accessToken(accessToken: String?) {
        dataStore.edit { preferences ->
            if(accessToken == null) {
                preferences.remove(ACCESS_TOKEN)
            } else {
                preferences[ACCESS_TOKEN] = accessToken
            }
        }
    }

    override suspend fun refreshToken(refreshToken: String?) {
        dataStore.edit { preferences ->
            if(refreshToken == null) {
                preferences.remove(REFRESH_TOKEN)
            } else {
                preferences[REFRESH_TOKEN] = refreshToken
            }
        }
    }

    override suspend fun clientId(clientId: String?) {
        dataStore.edit { preferences ->
            if(clientId == null) {
                preferences.remove(CLIENT_ID)
            } else {
                preferences[CLIENT_ID] = clientId
            }
        }
    }

    override suspend fun clearSession() {
        dataStore.edit { preferences ->
            preferences.remove(ACCESS_TOKEN)
            preferences.remove(REFRESH_TOKEN)
            preferences.remove(ACCESS_TOKEN)
        }
    }

    private companion object {
        val CLIENT_ID = stringPreferencesKey("client_id")
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
    }
}