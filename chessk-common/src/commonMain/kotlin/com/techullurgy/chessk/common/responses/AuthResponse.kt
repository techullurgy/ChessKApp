package com.techullurgy.chessk.common.responses

import com.techullurgy.chessk.common.models.UserShared
import kotlinx.serialization.Serializable

/** Returned by register/login. Send [token] as `Authorization: Bearer <token>` (or `?token=` on the websocket). */
@Serializable
data class AuthResponse(
    val token: String,
    val user: UserShared,
)
