package com.techullurgy.chesskapp.core.data.remote

import com.techullurgy.chesskapp.core.data.ServerConfig
import com.techullurgy.chesskapp.core.data.remote.http.HttpException
import com.techullurgy.chessk.common.models.GameRoomShared
import com.techullurgy.chessk.common.models.PieceColorShared
import com.techullurgy.chessk.common.requests.CreateRoomRequest
import com.techullurgy.chessk.common.requests.JoinRoomRequest
import com.techullurgy.chessk.common.requests.LoginRequest
import com.techullurgy.chessk.common.requests.RegisterRequest
import com.techullurgy.chessk.common.responses.AuthResponse
import com.techullurgy.chessk.common.responses.JoinRoomResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.coroutines.CancellationException

/** The backend's REST surface. Every call returns a [Result] whose failure is an [ApiException] with a user-presentable message. */
interface ChessKApi {
    suspend fun register(username: String, password: String, avatar: String): Result<AuthResponse>
    suspend fun login(username: String, password: String): Result<AuthResponse>
    suspend fun createRoom(token: String, timeControlMinutes: Int): Result<GameRoomShared>
    suspend fun joinRoom(token: String, roomCode: String, preferred: PieceColorShared = PieceColorShared.White): Result<JoinRoomResponse>
}

/** Ktor implementation of [ChessKApi]. */
class HttpChessKApi(private val client: HttpClient) : ChessKApi {

    override suspend fun register(username: String, password: String, avatar: String): Result<AuthResponse> =
        call { post("/auth/register", RegisterRequest(username, password, avatar)) }

    override suspend fun login(username: String, password: String): Result<AuthResponse> =
        call { post("/auth/login", LoginRequest(username, password)) }

    override suspend fun createRoom(token: String, timeControlMinutes: Int): Result<GameRoomShared> =
        call { post("/rooms/create", CreateRoomRequest("ChessK game", "$timeControlMinutes min", timeControlMinutes), token) }

    override suspend fun joinRoom(token: String, roomCode: String, preferred: PieceColorShared): Result<JoinRoomResponse> =
        call { post("/rooms/join", JoinRoomRequest(roomCode.trim().uppercase(), preferred), token) }

    private suspend inline fun <reified T> call(crossinline block: suspend () -> io.ktor.client.statement.HttpResponse): Result<T> =
        try {
            val response = block()
            if (!response.status.isSuccess()) throw HttpException(response.status.value, response.bodyAsText())
            Result.success(response.body<T>())
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            Result.failure(ApiException(e.message(), e, e.status))
        } catch (e: Exception) {
            Result.failure(ApiException("Can't reach the server. Check your connection.", e))
        }

    private fun HttpException.message(): String = when (status) {
        400 -> body?.takeIf { it.isNotBlank() && !it.startsWith("{") } ?: "Please check what you entered."
        401 -> "Invalid username or password."
        404 -> "That room doesn't exist or is already full."
        409 -> "That username is already taken."
        else -> "Something went wrong on the server ($status)."
    }

    private suspend inline fun <reified B : Any> post(path: String, body: B, token: String? = null) =
        client.post(ServerConfig.baseUrl + path) {
            contentType(ContentType.Application.Json)
            token?.let { bearerAuth(it) }
            setBody(body)
        }
}

class ApiException(override val message: String, cause: Throwable? = null, val status: Int? = null) : Exception(message, cause)
