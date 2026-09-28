package com.techullurgy.chessk.common.models

import kotlinx.serialization.Serializable

@Serializable
data class MemberShared(
    val user: UserShared,
    val assignedColor: PieceColorShared,
)
