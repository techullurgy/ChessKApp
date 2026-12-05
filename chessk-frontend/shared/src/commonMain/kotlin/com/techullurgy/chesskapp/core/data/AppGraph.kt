package com.techullurgy.chesskapp.core.data

import com.techullurgy.chessk.common.events.baseEventJson
import com.techullurgy.chessk.common.models.UserShared
import com.techullurgy.chessk.common.responses.AuthResponse
import com.techullurgy.chesskapp.core.data.remote.ChessKApi
import com.techullurgy.chesskapp.core.data.remote.GameConnection
import com.techullurgy.chesskapp.core.data.store.InMemorySessionStore
import com.techullurgy.chesskapp.core.data.store.KeyValueStorage
import com.techullurgy.chesskapp.core.data.store.SessionStore
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first

/** Tiny hand-rolled service locator; the app has no DI framework yet. */
object AppGraph {
    private val httpClient: HttpClient by lazy {
        HttpClient {
            install(ContentNegotiation) { json(baseEventJson) }
            install(WebSockets)
        }
    }

    private val memorySession = InMemorySessionStore()
    val session: SessionStore = memorySession
    val api: ChessKApi by lazy { ChessKApi(httpClient) }

    val currentUser: StateFlow<UserShared?> field = MutableStateFlow<UserShared?>(null)

    private var storage: KeyValueStorage? = null

    /** Call once at startup from the platform entry point to persist the login and restore a previous one. */
    fun install(storage: KeyValueStorage) {
        this.storage = storage
        val token = storage.get(KEY_TOKEN)
        val id = storage.get(KEY_USER_ID)
        val name = storage.get(KEY_USER_NAME)
        if (token != null && id != null && name != null) {
            memorySession.restore(token, id)
            currentUser.value = UserShared(id, name, storage.get(KEY_USER_AVATAR) ?: "memo_1")
        }
    }

    suspend fun onAuthenticated(auth: AuthResponse) {
        session.accessToken(auth.token)
        session.clientId(auth.user.userId)
        currentUser.value = auth.user
        storage?.apply {
            put(KEY_TOKEN, auth.token)
            put(KEY_USER_ID, auth.user.userId)
            put(KEY_USER_NAME, auth.user.displayName)
            put(KEY_USER_AVATAR, auth.user.avatarUrl)
        }
    }

    suspend fun signOut() {
        session.clearSession()
        currentUser.value = null
        storage?.apply {
            put(KEY_TOKEN, null)
            put(KEY_USER_ID, null)
            put(KEY_USER_NAME, null)
            put(KEY_USER_AVATAR, null)
        }
    }

    private const val KEY_TOKEN = "token"
    private const val KEY_USER_ID = "user_id"
    private const val KEY_USER_NAME = "user_name"
    private const val KEY_USER_AVATAR = "user_avatar"

    /** The bearer token, or null when signed out. */
    suspend fun token(): String? = session.accessToken.first()

    fun newGameConnection(token: String) = GameConnection(httpClient, token)
}
