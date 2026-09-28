package com.techullurgy.chesskapp.core.data.store

import kotlinx.coroutines.flow.Flow

interface SessionStore {
    val accessToken: Flow<String?>
    val refreshToken: Flow<String?>
    val clientId: Flow<String?>

    val isLoggedIn: Flow<Boolean>

    suspend fun accessToken(accessToken: String?)
    suspend fun refreshToken(refreshToken: String?)
    suspend fun clientId(clientId: String?)

    suspend fun clearSession()
}