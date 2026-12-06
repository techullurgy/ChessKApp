package com.techullurgy.chesskapp

import com.techullurgy.chessk.common.events.baseEventJson
import com.techullurgy.chessk.common.models.PieceColorShared
import com.techullurgy.chessk.common.models.UserShared
import com.techullurgy.chessk.common.responses.AuthResponse
import com.techullurgy.chessk.common.responses.JoinRoomResponse
import com.techullurgy.chesskapp.core.data.remote.ApiException
import com.techullurgy.chesskapp.core.data.remote.ChessKApi
import com.techullurgy.chesskapp.core.data.remote.HttpChessKApi
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.request.HttpResponseData
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlinx.serialization.encodeToString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class ChessKApiTest {
    private val user = UserShared("u1", "alice", "memo_1")
    private val json = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())

    private fun api(handler: MockRequestHandleScope.(HttpRequestData) -> HttpResponseData): Pair<ChessKApi, MutableList<HttpRequestData>> {
        val seen = mutableListOf<HttpRequestData>()
        val client = HttpClient(MockEngine { request -> seen += request; handler(request) }) {
            install(ContentNegotiation) { json(baseEventJson) }
        }
        return HttpChessKApi(client) to seen
    }

    @Test
    fun loginReturnsTokenAndUser() = runTest {
        val body = baseEventJson.encodeToString(AuthResponse("tok", user))
        val (api, seen) = api { respond(body, HttpStatusCode.OK, json) }

        val result = api.login("alice", "secret1")

        assertEquals(AuthResponse("tok", user), result.getOrThrow())
        assertTrue(seen.single().url.encodedPath == "/auth/login")
    }

    @Test
    fun badCredentialsMapTo401WithFriendlyMessage() = runTest {
        val (api, _) = api { respondError(HttpStatusCode.Unauthorized) }
        val error = api.login("alice", "nope").exceptionOrNull()
        assertIs<ApiException>(error)
        assertEquals(401, error.status)
        assertEquals("Invalid username or password.", error.message)
    }

    @Test
    fun usernameTakenMapsTo409() = runTest {
        val (api, _) = api { respondError(HttpStatusCode.Conflict) }
        assertEquals("That username is already taken.", api.register("alice", "secret1", "memo_1").exceptionOrNull()?.message)
    }

    @Test
    fun unreachableServerGivesConnectionMessage() = runTest {
        val (api, _) = api { throw IOException("boom") }
        val error = api.login("a", "b").exceptionOrNull()
        assertIs<ApiException>(error)
        assertEquals(null, error.status)
        assertTrue(error.message.startsWith("Can't reach the server"))
    }

    @Test
    fun joinRoomSendsBearerTokenAndNormalisesCode() = runTest {
        val body = baseEventJson.encodeToString(JoinRoomResponse("ABC234", PieceColorShared.Black))
        val (api, seen) = api { respond(body, HttpStatusCode.OK, json) }

        val response = api.joinRoom("tok", " abc234 ").getOrThrow()

        assertEquals(PieceColorShared.Black, response.assignedColor)
        val request = seen.single()
        assertEquals("Bearer tok", request.headers[HttpHeaders.Authorization])
        assertTrue(request.body.toString().isNotEmpty())
    }
}
