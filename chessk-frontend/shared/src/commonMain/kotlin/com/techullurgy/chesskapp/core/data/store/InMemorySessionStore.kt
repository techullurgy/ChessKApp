package com.techullurgy.chesskapp.core.data.store

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine

/** Session kept for the lifetime of the process. Swap for [DataStoreSessionStore] once a platform DataStore is provided. */
class InMemorySessionStore : SessionStore {
    private val access = MutableStateFlow<String?>(null)
    private val refresh = MutableStateFlow<String?>(null)
    private val client = MutableStateFlow<String?>(null)

    override val accessToken: Flow<String?> = access
    override val refreshToken: Flow<String?> = refresh
    override val clientId: Flow<String?> = client
    override val isLoggedIn: Flow<Boolean> = combine(client, access) { c, a -> c != null && a != null }

    /** Non-suspending restore used at startup. */
    fun restore(token: String, clientId: String) {
        access.value = token
        client.value = clientId
    }

    override suspend fun accessToken(accessToken: String?) { access.value = accessToken }
    override suspend fun refreshToken(refreshToken: String?) { refresh.value = refreshToken }
    override suspend fun clientId(clientId: String?) { client.value = clientId }

    override suspend fun clearSession() {
        access.value = null
        refresh.value = null
        client.value = null
    }
}
