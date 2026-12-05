package com.techullurgy.chesskapp.core.data

import com.techullurgy.chessk.common.events.baseEventJson
import com.techullurgy.chessk.common.models.UserShared
import com.techullurgy.chessk.common.responses.AuthResponse
import com.techullurgy.chesskapp.core.data.remote.ChessKApi
import com.techullurgy.chesskapp.core.data.remote.GameConnection
import com.techullurgy.chesskapp.core.data.store.InMemorySessionStore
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

    val session: SessionStore = InMemorySessionStore()
    val api: ChessKApi by lazy { ChessKApi(httpClient) }

    val currentUser: StateFlow<UserShared?> field = MutableStateFlow<UserShared?>(null)

    suspend fun onAuthenticated(auth: AuthResponse) {
        session.accessToken(auth.token)
        session.clientId(auth.user.userId)
        currentUser.value = auth.user
    }

    suspend fun signOut() {
        session.clearSession()
        currentUser.value = null
    }

    /** The bearer token, or null when signed out. */
    suspend fun token(): String? = session.accessToken.first()

    fun newGameConnection(token: String) = GameConnection(httpClient, token)
}
