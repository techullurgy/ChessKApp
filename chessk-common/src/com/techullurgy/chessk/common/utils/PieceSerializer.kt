package com.techullurgy.chessk.common.utils

import com.techullurgy.chessk.common.models.PieceShared
import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder

internal object PieceSerializer: KSerializer<PieceShared> {
    override val descriptor: SerialDescriptor
        get() = PrimitiveSerialDescriptor("PieceSerializer", PrimitiveKind.STRING)

    override fun serialize(
        encoder: Encoder,
        value: PieceShared
    ) {
        encoder.encodeString(value.toString())
    }

    override fun deserialize(decoder: Decoder): PieceShared {
        return decoder.decodeString().let {
            PieceShared.decodeFromString(it)!!
        }
    }
}