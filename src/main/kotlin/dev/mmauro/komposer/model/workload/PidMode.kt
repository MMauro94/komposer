package dev.mmauro.komposer.model.workload

import dev.mmauro.komposer.serializers.KSerializerUnsupportedDeserialization
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.encoding.Encoder

@Serializable(with = PidMode.Serializer::class)
sealed interface PidMode {

    data object Host : PidMode

    data class Container(val container: String) : PidMode

    object Serializer : KSerializerUnsupportedDeserialization<PidMode> {
        override val descriptor = PrimitiveSerialDescriptor("PidMode", PrimitiveKind.STRING)

        override fun serialize(encoder: Encoder, value: PidMode) {
            val encoded = when (value) {
                Host -> "host"
                is Container -> "container:${value.container}"
            }
            encoder.encodeString(encoded)
        }
    }
}
