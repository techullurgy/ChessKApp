package com.techullurgy.chessk.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import org.springframework.stereotype.Component

/** Fans outbound (clientId -> message) pairs out to the websocket handler. */
@Component
class FlowMessageNotifier : MessageNotifier {
    private val flow = MutableSharedFlow<Pair<String, String>>(extraBufferCapacity = 1024)

    override fun observe(): Flow<Pair<String, String>> = flow.asSharedFlow()

    override suspend fun sendMessage(client: String, message: String): Boolean {
        flow.emit(client to message)
        return true
    }
}
