package com.techullurgy.chessk.domain

import kotlinx.coroutines.flow.Flow

interface MessageNotifier {
    /**
     * observe()
     *
     * Returns: Pair <String, String> (ClientId to MessageString)
     */
    fun observe(): Flow<Pair<String, String>>
    suspend fun sendMessage(client: String, message: String): Boolean
}