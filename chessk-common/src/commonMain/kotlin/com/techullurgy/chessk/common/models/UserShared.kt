package com.techullurgy.chessk.common.models

import kotlinx.serialization.Serializable

@Serializable
data class UserShared(
    val userId: String,
    val displayName: String,
    val avatarUrl: String,
)
