package dev.mmauro.komposer.serializers

import kotlinx.serialization.KSerializer
import kotlinx.serialization.encoding.Decoder

interface KSerializerUnsupportedDeserialization<T> : KSerializer<T> {

    override fun deserialize(decoder: Decoder): T {
        throw UnsupportedOperationException("deserialization not supported")
    }
}
