package com.techullurgy.chessk.common.models

import kotlinx.serialization.Serializable
import kotlin.time.Instant

@Serializable
data class GameRoomShared(
    val roomId: String,
    val name: String,
    val description: String,
    val players: List<MemberShared>,
    val createdBy: UserShared,
    val createdAt: Instant,
    val isActive: Boolean
)
