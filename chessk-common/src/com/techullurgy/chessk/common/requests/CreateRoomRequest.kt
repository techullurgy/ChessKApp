package com.techullurgy.chessk.common.requests

import kotlinx.serialization.Serializable

@Serializable
data class CreateRoomRequest(
    val name: String,
    val description: String,
    val timeControlMinutes: Int = 10,
)
