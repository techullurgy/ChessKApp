package com.techullurgy.chessk.common.requests

import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    val username: String,
    val password: String,
    val avatar: String = "memo_1",
)

@Serializable
data class LoginRequest(
    val username: String,
    val password: String,
)
