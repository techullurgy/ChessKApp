package com.techullurgy.chesskapp.core.data.remote

import com.techullurgy.chessk.common.models.PieceColorShared

/** Defers building the real (Ktor) API until the first call, so merely creating the app graph needs no network stack. */
class LazyChessKApi(create: () -> ChessKApi) : ChessKApi {
    private val delegate by lazy(create)
    override suspend fun register(username: String, password: String, avatar: String) = delegate.register(username, password, avatar)
    override suspend fun login(username: String, password: String) = delegate.login(username, password)
    override suspend fun createRoom(token: String, timeControlMinutes: Int) = delegate.createRoom(token, timeControlMinutes)
    override suspend fun joinRoom(token: String, roomCode: String, preferred: PieceColorShared) = delegate.joinRoom(token, roomCode, preferred)
}
