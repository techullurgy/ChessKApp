package com.techullurgy.chessk.common.models

import kotlinx.serialization.Serializable

@Serializable
data class MoveShared(
    val from: Int,
    val to: Int
)