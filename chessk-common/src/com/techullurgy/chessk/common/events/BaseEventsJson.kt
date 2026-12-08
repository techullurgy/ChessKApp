package com.techullurgy.chessk.common.events

import com.techullurgy.chessk.common.events.client_to_server.ClientToServerBaseEvent
import com.techullurgy.chessk.common.events.server_to_client.ServerToClientBaseEvent
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

@OptIn(ExperimentalSerializationApi::class)
val baseEventJson = Json {
    serializersModule = SerializersModule {
        polymorphic(ServerToClientBaseEvent::class) {
            subclassesOfSealed<ServerToClientBaseEvent>()
        }

        polymorphic(ClientToServerBaseEvent::class) {
            subclassesOfSealed<ClientToServerBaseEvent>()
        }
    }
}